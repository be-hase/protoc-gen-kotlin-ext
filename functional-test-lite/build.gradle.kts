import com.google.protobuf.gradle.id
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("conventions.kotlin")
    alias(libs.plugins.protobuf)
}

description = "Function test module for protoc-gen-kotlin-ext with protobuf-javalite"

val withProtocGenKotlin = providers.gradleProperty("withProtocGenKotlin").isPresent

// Run the same protos and tests as `functional-test`, but with the lite runtime (`--java_out=lite`).
// (Lint is done in `functional-test`.)
val functionalTest = rootProject.layout.projectDirectory.dir("functional-test/src")
sourceSets {
    main {
        proto {
            srcDir(functionalTest.dir("main/proto"))
            srcDir(functionalTest.dir("editions/proto"))
        }
    }
    test {
        kotlin {
            srcDir(functionalTest.dir("test/kotlin"))
        }
    }
}

// Compile the generated code (main source set) for Java 8, like many Android projects (`jvmTarget = 1.8`),
// to make sure that it doesn't depend on newer JVM targets. Tests are compiled and run with the Java 17 toolchain.
tasks.compileJava {
    options.release = 8
}
tasks.compileKotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_1_8
    }
}

dependencies {
    implementation(libs.protobuf.javalite)
    if (withProtocGenKotlin) {
        implementation(libs.protobuf.kotlin.lite)
    }
    // protobuf-javalite doesn't contain `google/protobuf/java_features.proto` used by editions protos,
    // so extract it from protobuf-java (only as an import path for protoc, not on the classpath).
    "compileProtoPath"(libs.protobuf.java)
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}"
    }
    plugins {
        id("kotlin-ext") {
            path = project(":protoc-gen-kotlin-ext").layout.buildDirectory.asFile.get()
                .resolve("install/protoc-gen-kotlin-ext/bin/protoc-gen-kotlin-ext").path
        }
    }
    generateProtoTasks {
        all().forEach { task ->
            task.dependsOn(":protoc-gen-kotlin-ext:installDist")

            // Same as the example in README.
            task.builtins {
                maybeCreate("java").option("lite")
                if (withProtocGenKotlin) {
                    maybeCreate("kotlin").option("lite")
                }
            }
            task.plugins {
                id("kotlin-ext") {
                    outputSubDir = "kotlin"
                    if (!withProtocGenKotlin) {
                        option("messageOrNullGetter+")
                    }
                }
            }
        }
    }
}
