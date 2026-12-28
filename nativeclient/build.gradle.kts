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
    }
}

intellijPlatform { instrumentCode = false }
