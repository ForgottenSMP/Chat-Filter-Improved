plugins {
    java
    id("com.gradleup.shadow") version "9.3.1"
}

group = "a4.papers.chatfilter"
version = "2.0.15"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://oss.sonatype.org/content/groups/public/")
    maven("https://jitpack.io")
}

dependencies {
    // Minecraft 26.2 / CanvasMC (Folia fork). paper-api ships the Folia region
    // schedulers, so this is the correct compile target for a Folia-family server.
    // No NMS is used anywhere in this project, so paperweight is not needed.
    compileOnly("io.papermc.paper:paper-api:26.2.build.112-stable")
    implementation("com.github.Anon8281:UniversalScheduler:0.1.7")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    processResources {
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }

    shadowJar {
        archiveClassifier.set("") // Produces plain jar
        // Use runtimeClasspath instead of implementation to fix Gradle 8+ issue
        configurations = listOf(project.configurations.runtimeClasspath.get())
        relocate(
            "com.github.Anon8281.universalScheduler",
            "a4.papers.chatfilter.universalScheduler"
        )
    }

    build {
        dependsOn(shadowJar)
    }
}
