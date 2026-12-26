plugins {
    `java-library`
    `maven-publish`
}

group = "io.noglobe"
version = "0.2.0"

repositories { mavenCentral() }

dependencies {
    api("com.fasterxml.jackson.core:jackson-databind:2.20.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<JavaCompile> {
    options.release = 17
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

tasks.javadoc { (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:all,-missing", "-quiet") }

tasks.test { useJUnitPlatform() }

publishing {
    publications {
        create<MavenPublication>("library") {
            artifactId = "noglobe-client"
            from(components["java"])
            pom {
                name = "noglobe client"
                description = "Client for the management API of noglobe, a self-hosted object store"
                url = "https://github.com/noglobeio/noglobe-java"
            }
        }
    }
}
