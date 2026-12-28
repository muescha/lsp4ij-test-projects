plugins {
    id("java")
    id("org.jetbrains.intellij.platform.module")
}

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    // Only to compile: the classes are in the main jar
    compileOnly(project(":shared"))
    intellijPlatform {
        local(property("ide").toString())
        plugin("com.redhat.devtools.lsp4ij", property("lsp4ijVersion").toString())
    }
}

intellijPlatform { instrumentCode = false }

// The LSP4J of the IDE is also on the classpath, and comes first. Compile against the one of LSP4IJ, as at runtime.
tasks.compileJava {
    val all = classpath
    classpath = all.filter { it.name.startsWith("org.eclipse.lsp4j") } + all
}
