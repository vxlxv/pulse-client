plugins { id("net.fabricmc.fabric-loom") version "1.20-SNAPSHOT" }

fun setting(name: String) = providers.gradleProperty(name).get()

base { archivesName = "pulse-client-mc${setting("minecraft")}" }
repositories { mavenCentral() }

dependencies {
    minecraft("com.mojang:minecraft:${setting("minecraft")}")
    implementation("net.fabricmc:fabric-loader:${setting("loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${setting("fabricApi")}")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

// Everything that is the same as for 1.21.11 comes from ../fabric. Files in src/ replace the ones with the same path there.
// @minecraft@ and the like stand for the values in gradle.properties, so a new version only has to be entered there.
val tokens = listOf("minecraft", "serverSha1", "serverSize").associate { "@$it@" to setting(it) }
fun fill(line: String) = tokens.entries.fold(line) { text, (token, value) -> text.replace(token, value) }
val shared = file("../fabric/src")
val renames = file("renames.txt").readLines().filter { " =>" in it && !it.startsWith("#") }.map { it.split(" =>", limit = 2).let { (from, to) -> Regex(from) to to.removePrefix(" ") } }
// Mixins that are not in the list of this version are left out.
val mixins = file("src/main/resources/pulse.core.mixins.json").readText()
fun isUnusedMixin(path: String) = "/mixin/" in path && "\"" + path.substringAfter("/mixin/").removeSuffix(".java").replace('/', '.') + "\"" !in mixins
for (set in listOf("main", "test")) {
    for (kind in listOf("java", "resources")) {
        val merge = tasks.register<Sync>("merge${set.replaceFirstChar(Char::uppercase)}${kind.replaceFirstChar(Char::uppercase)}") {
            val own = file("src/$set/$kind")
            inputs.property("renames", renames.joinToString())
            inputs.property("tokens", tokens)
            inputs.property("mixins", mixins)
            from(shared.resolve("$set/$kind")) {
                exclude { !it.isDirectory && (own.resolve(it.path).exists() || isUnusedMixin(it.path)) }
                if (kind == "java") filter { line -> renames.fold(line) { text, (from, to) -> from.replace(text, to) }.let(::fill) }
            }
            from(own) { filesMatching(listOf("**/*.java", "*.json")) { filter { line -> fill(line) } } }
            filteringCharset = "UTF-8"
            into(layout.buildDirectory.dir("merged/$set/$kind"))
        }
        sourceSets[set].run { if (kind == "java") java else resources }.setSrcDirs(listOf(merge))
    }
}

java { toolchain.languageVersion = JavaLanguageVersion.of(setting("java").toInt()) }
tasks.withType<JavaCompile> { options.compilerArgs.addAll(listOf("-Xmaxerrs", "1000")); options.encoding = "UTF-8"; options.release = setting("java").toInt() }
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
