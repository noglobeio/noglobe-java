plugins {
    `java-library`
    `maven-publish`
    signing
}

group = "io.noglobe"
version = "0.5.0"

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
    // Maven Central takes a zip of this folder; see .github/workflows/publish.yml.
    repositories { maven { name = "bundle"; url = uri(layout.buildDirectory.dir("bundle")) } }
    publications {
        create<MavenPublication>("library") {
            artifactId = "noglobe-client"
            from(components["java"])
            pom {
                name = "noglobe client"
                description = "Store files, send links that expire and administer noglobe object storage"
                url = "https://github.com/noglobeio/noglobe-java"
                licenses {
                    license {
                        name = "Apache-2.0"
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                    }
                }
                developers {
                    developer {
                        name = "noglobe"
                        organization = "noglobe"
                        organizationUrl = "https://noglobe.io"
                    }
                }
                scm {
                    url = "https://github.com/noglobeio/noglobe-java"
                    connection = "scm:git:https://github.com/noglobeio/noglobe-java.git"
                }
            }
        }
    }
}

// Only a release is signed; building the library needs no key.
signing {
    val key = System.getenv("SIGNING_KEY")
    isRequired = key != null
    if (key != null) {
        useInMemoryPgpKeys(key, "")
        sign(publishing.publications["library"])
    }
}
