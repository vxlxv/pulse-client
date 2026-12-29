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

// -Ppulse.java=<path to java.exe> swaps the runtime, e.g. for a JDK copy with Mesa's software OpenGL on machines
// without a display.
fun JavaExec.java8() {
    if (project.hasProperty("pulse.java")) {
        executable = project.property("pulse.java") as String
        systemProperty("org.lwjgl.opengl.Display.allowSoftwareOpenGL", "true")
        environment("GALLIUM_DRIVER", "llvmpipe")
    } else {
        javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(8)) })
    }
}

// Loom 0.10's runClient fails Gradle 8 task validation, so launch through its dev injector directly.
// -Ppulse.smoke=true drives the in-client smoke test, which exits non-zero on failure.
tasks.register<JavaExec>("playClient") {
    group = "pulse"
    description = "Launches Minecraft 1.8.9 with Pulse Client (offline dev account)."
    dependsOn("classes", "downloadAssets")
    val smoke = project.hasProperty("pulse.smoke")
    val runDir = file(if (smoke) "build/smoke-run" else "run")
    java8()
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

// Runs the shipped JAR on unmodified Minecraft and Forge, where names are obfuscated and library versions are the
// real ones. This catches refmap, reobfuscation and packaging mistakes that the dev environment hides.
val vanillaLog4j: Configuration by configurations.creating
dependencies {
    vanillaLog4j("org.apache.logging.log4j:log4j-core:2.0-beta9")
}
tasks.register<JavaExec>("playRelease") {
    group = "pulse"
    description = "Launches the release JAR on real Forge 1.8.9."
    dependsOn("remapJar", "downloadAssets")
    val smoke = project.hasProperty("pulse.smoke")
    val runDir = layout.buildDirectory.dir(if (smoke) "release-smoke-run" else "release-run").get().asFile
    val loomCache = gradle.gradleUserHomeDir.resolve("caches/essential-loom")
    val devOnly = listOf("forge-mapped", "minecraft-mapped", "dev-launch-injector", "mappings", "mixin-", "log4j-", "terminalconsoleappender", "jline-reader", "jline-terminal")
    java8()
    classpath = files(
        loomCache.resolve("1.8.9/forge/1.8.9-11.15.1.2318-1.8.9/forge-universal.jar"),
        loomCache.resolve("1.8.9/minecraft-client.jar"),
        vanillaLog4j,
        configurations.runtimeClasspath.get().filter { file -> file.name.endsWith(".jar") && devOnly.none { file.name.startsWith(it) } }
    )
    mainClass.set("net.minecraft.launchwrapper.Launch")
    systemProperty("java.library.path", loomCache.resolve("1.8.9/natives").absolutePath)
    systemProperty("org.lwjgl.librarypath", loomCache.resolve("1.8.9/natives").absolutePath)
    if (smoke) systemProperty("pulse.smoke", "true")
    jvmArgs("-Xmx1536m")
    args("--tweakClass", "net.minecraftforge.fml.common.launcher.FMLTweaker", "--version", "1.8.9", "--username", "PulseDev",
        "--accessToken", "0", "--uuid", "00000000000000000000000000000000", "--userProperties", "{}",
        "--assetsDir", loomCache.resolve("assets").absolutePath, "--assetIndex", "1.8.9-1.8")
    workingDir = runDir
    val releaseJar = remapJar.archiveFile
    doFirst {
        val mods = runDir.resolve("mods")
        mods.deleteRecursively()
        mods.mkdirs()
        releaseJar.get().asFile.copyTo(mods.resolve("pulse-client.jar"))
        // -Ppulse.mods=<jar>;<jar> adds other mods, to test compatibility.
        (findProperty("pulse.mods") as String?)?.split(";")?.map { file(it) }?.forEach { it.copyTo(mods.resolve(it.name)) }
    }
}

tasks.register<Sync>("releaseDir") {
    group = "pulse"
    description = "Collects the release JAR and its documents in release/."
    dependsOn("test")
    from(remapJar)
    from("CHANGELOG.md", "docs/INSTALL.md", "docs/FEATURES.md", "docs/DEPENDENCIES.md")
    from("src/main/resources/assets/pulse/licenses") { into("licenses") }
    from({ zipTree(remapJar.archiveFile) }) {
        include("LICENSE.txt")
        rename { "Mixin-MIT.txt" }
        into("licenses")
    }
    into("release/pulse-client-${project.version}")
}
