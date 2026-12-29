plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

val baseGroup: String by project
val mcVersion: String by project
val version: String by project
val modid: String by project
// One mixin config per area, so parallel work does not collide.
val pulseMixins = listOf("core", "visual", "gameplay", "chat", "social").map { "mixins.$modid.$it.json" }

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

loom {
    log4jConfigs.from(file("log4j2.xml"))
    launchConfigs {
        "client" {
            arg("--tweakClass", "org.spongepowered.asm.launch.MixinTweaker")
        }
    }
    runConfigs {
        remove(getByName("server"))
    }
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
        pulseMixins.forEach { mixinConfig(it) }
    }
    mixin {
        defaultRefmapName.set("mixins.$modid.refmap.json")
    }
}

// Forge 1.8.9 expects classes and resources of a mod in one directory.
sourceSets.main {
    output.setResourcesDir(sourceSets.main.flatMap { it.java.classesDirectory })
}

repositories {
    mavenCentral()
    maven("https://repo.spongepowered.org/maven/")
}

val shadowImpl: Configuration by configurations.creating {
    configurations.implementation.get().extendsFrom(this)
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")

    shadowImpl("org.spongepowered:mixin:0.7.11-SNAPSHOT") {
        isTransitive = false
    }
    annotationProcessor("org.spongepowered:mixin:0.8.5-SNAPSHOT")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.3")
}

tasks.withType(JavaCompile::class) {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType(org.gradle.jvm.tasks.Jar::class) {
    archiveBaseName.set("pulse-client")
    manifest.attributes.run {
        this["FMLCorePluginContainsFMLMod"] = "true"
        this["ForceLoadAsMod"] = "true"
        this["TweakClass"] = "org.spongepowered.asm.launch.MixinTweaker"
        this["MixinConfigs"] = pulseMixins.joinToString(",")
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("mcversion", mcVersion)
    filesMatching("mcmod.info") {
        expand("version" to project.version, "mcversion" to mcVersion)
    }
}

val remapJar by tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    archiveClassifier.set("")
    from(tasks.shadowJar)
    input.set(tasks.shadowJar.get().archiveFile)
}

tasks.jar {
    archiveClassifier.set("without-deps")
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
}

tasks.shadowJar {
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    archiveClassifier.set("dev")
    configurations = listOf(shadowImpl)
}

tasks.assemble.get().dependsOn(tasks.remapJar)

// Loom 0.10's runClient fails Gradle 8 task validation, so launch through its dev injector directly.
// -Ppulse.smoke=true drives the in-client smoke test, which exits non-zero on failure.
tasks.register<JavaExec>("playClient") {
    group = "pulse"
    description = "Launches Minecraft 1.8.9 with Pulse Client (offline dev account)."
    dependsOn("classes", "downloadAssets")
    val smoke = project.hasProperty("pulse.smoke")
    val runDir = file(if (smoke) "build/smoke-run" else "run")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(8)) })
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("net.fabricmc.devlaunchinjector.Main")
    systemProperty("fabric.dli.config", file(".gradle/loom-cache/launch.cfg").absolutePath)
    systemProperty("fabric.dli.env", "client")
    systemProperty("fabric.dli.main", "net.minecraft.launchwrapper.Launch")
    if (smoke) systemProperty("pulse.smoke", "true")
    jvmArgs("-Xmx1536m")
    args("--username", "PulseDev")
    workingDir = runDir
    doFirst { runDir.mkdirs() }
}
