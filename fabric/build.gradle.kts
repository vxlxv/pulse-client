plugins { id("fabric-loom") version "1.14.10" }

fun setting(name: String) = providers.gradleProperty(name).get()

base { archivesName = "pulse-client-mc${setting("minecraft")}" }
repositories { mavenCentral() }

dependencies {
    minecraft("com.mojang:minecraft:${setting("minecraft")}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${setting("loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${setting("fabricApi")}")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

java { toolchain.languageVersion = JavaLanguageVersion.of(21) }
tasks.withType<JavaCompile> { options.compilerArgs.addAll(listOf("-Xmaxerrs", "1000")); options.encoding = "UTF-8"; options.release = 21 }
tasks.test { useJUnitPlatform() }
tasks.processResources {
    val version = project.version.toString()
    inputs.property("version", version)
    filesMatching("fabric.mod.json") { expand("version" to version) }
}

loom {
    runs {
        named("client") { runDir("build/run") }
        create("smoke") {
            client()
            runDir("build/smoke-run")
            vmArg("-Dpulse.smoke=true")
            ideConfigGenerated(false)
        }
    }
}

/** Writes the options that start the test client, so several parts can run at the same time without Gradle. */
tasks.register("smokeCommand") {
    val run = tasks.named<JavaExec>("runSmoke")
    dependsOn("classes", "generateLog4jConfig", "generateDLIConfig")
    val target = layout.buildDirectory.file("smoke.args")
    outputs.file(target)
    outputs.upToDateWhen { false }
    doLast {
        val task = run.get()
        val options = (task.allJvmArgs.filterNot { it.startsWith("-Dpulse.smoke") || it.startsWith("@") } + listOf("-cp", task.classpath.asPath, task.mainClass.get()) + task.args.orEmpty())
        target.get().asFile.writeText(options.joinToString("\n") { "\"" + it.replace("\\", "\\\\") + "\"" })
    }
}
