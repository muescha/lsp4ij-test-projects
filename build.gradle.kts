plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

allprojects {
    apply(plugin = "java")
    version = "1.0"
    tasks.withType<JavaCompile> { options.release = 21 }
}

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

val contentModules = when (val setup = property("setup")) {
    "content-modules" -> true
    "optional-depends" -> false
    else -> error("Unknown setup: $setup")
}

dependencies {
    intellijPlatform {
        local(property("ide").toString())
        // Only for the sandbox: the code of this project doesn't use LSP4IJ, only the subproject lsp4ij does
        plugin("com.redhat.devtools.lsp4ij", property("lsp4ijVersion").toString())

        pluginComposedModule(implementation(project(":shared")))
        if (contentModules) {
            // A jar of its own for each client, in lib/modules
            pluginModule(implementation(project(":nativeclient")))
            pluginModule(implementation(project(":lsp4ij")))
        } else {
            // Everything in the main jar
            pluginComposedModule(implementation(project(":nativeclient")))
            pluginComposedModule(implementation(project(":lsp4ij")))
        }
    }
}

if (!contentModules) {
    sourceSets.main { resources.setSrcDirs(listOf("optional-depends")) }
}

intellijPlatform {
    sandboxContainer = layout.buildDirectory.dir("sandbox/${property("setup")}")
    buildSearchableOptions = false
    // Otherwise Gradle sets it to the version of the IDE of the build
    pluginConfiguration { ideaVersion { sinceBuild = "253" } }
}
