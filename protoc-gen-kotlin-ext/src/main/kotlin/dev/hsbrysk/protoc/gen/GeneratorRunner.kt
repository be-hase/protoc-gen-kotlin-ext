package dev.hsbrysk.protoc.gen

import com.google.protobuf.DescriptorProtos.Edition
import com.google.protobuf.Descriptors.FileDescriptor
import com.google.protobuf.ExtensionRegistry
import com.google.protobuf.JavaFeaturesProto
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorResponse
import com.google.protobuf.compiler.PluginProtos.CodeGeneratorResponse.Feature
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import dev.hsbrysk.protoc.gen.util.javaClassFiles
import dev.hsbrysk.protoc.gen.util.javaPackage
import dev.hsbrysk.protoc.gen.util.javaTopLevelClassNames
import dev.hsbrysk.protoc.gen.util.kotlinFileNames
import dev.hsbrysk.protoc.gen.util.path

object GeneratorRunner {
    @JvmStatic
    fun main(args: Array<String>) {
        val generatorRequest = parseGeneratorRequest()

        val fileSpecs = generateFileSpecs(generatorRequest)

        val generatorResponse = CodeGeneratorResponse.newBuilder()
            .setSupportedFeatures(
                Feature.FEATURE_PROTO3_OPTIONAL_VALUE.toLong() or
                    Feature.FEATURE_SUPPORTS_EDITIONS_VALUE.toLong(),
            )
            .setMinimumEdition(Edition.EDITION_PROTO2_VALUE)
            .setMaximumEdition(Edition.EDITION_2026_VALUE)
            .addAllFile(
                fileSpecs.map {
                    CodeGeneratorResponse.File.newBuilder()
                        .setName(it.path.toString())
                        .setContent(it.toString())
                        .build()
                },
            )
            .build()

        writeGeneratorResponse(generatorResponse)
    }

    /**
     * Parse `CodeGeneratorRequest` from stdin.
     * ref: https://github.com/protocolbuffers/protobuf/blob/8f831e973a93a1c204abd27b545622ae1d82cae0/src/google/protobuf/compiler/plugin.proto
     */
    private fun parseGeneratorRequest(): CodeGeneratorRequest = System.`in`.buffered().use {
        CodeGeneratorRequest.parseFrom(it, extensionRegistry)
    }

    /**
     * Register `pb.java` features so that `features.(pb.java).*` options can be read from descriptors.
     */
    private val extensionRegistry: ExtensionRegistry = ExtensionRegistry.newInstance().apply {
        JavaFeaturesProto.registerAllExtensions(this)
    }

    /**
     * Generate multiple `FileSpec` (kotlinpoet) from `CodeGeneratorRequest`.
     */
    private fun generateFileSpecs(request: CodeGeneratorRequest): List<FileSpec> {
        val compileOptions = CompileOption.parseOptions(request)
        val fileDescriptorMap = buildFileDescriptorMap(request)

        val filesToGenerate = request.fileToGenerateList.map { fileDescriptorMap.getValue(it) }
        val reservedClassNames = javaClassFiles(filesToGenerate).flatMap { it.javaTopLevelClassNames }.toSet()
        val generators = compileOptions.mapNotNull { it.generator(reservedClassNames) }

        val targetFiles = filesToGenerate.filter { CompileOption.PROTO2 in compileOptions || !it.isProto2 }
        val kotlinFileNames = kotlinFileNames(targetFiles)

        return targetFiles
            .map { fileDescriptor ->
                val fileSpecBuilder = FileSpec.builder(
                    fileDescriptor.javaPackage,
                    kotlinFileNames.getValue(fileDescriptor),
                )
                // The generated code calls deprecated Java APIs for deprecated fields / messages.
                // Suppress the warnings only in the generated file (declarations themselves are marked
                // `@Deprecated`, so callers still get warnings).
                fileSpecBuilder.addAnnotation(
                    AnnotationSpec.builder(Suppress::class).addMember("%S", "DEPRECATION").build(),
                )
                generators.forEach { it.apply(fileSpecBuilder, fileDescriptor) }
                fileSpecBuilder.build()
            }
    }

    // `syntax` is empty for proto2 files without a `syntax` statement.
    private val FileDescriptor.isProto2: Boolean
        get() = toProto().syntax !in setOf("proto3", "editions")

    /**
     * key: proto file, value FileDescriptor
     * ref: https://github.com/grpc/grpc-kotlin/blob/ffdac372efe9a289ec504677cc0e58c9ed9f87f9/compiler/src/main/java/io/grpc/kotlin/generator/protoc/CodeGenerators.kt#L28-L42
     */
    private fun buildFileDescriptorMap(request: CodeGeneratorRequest): Map<String, FileDescriptor> {
        val descriptorsByName = mutableMapOf<String, FileDescriptor>()
        for (protoFile in request.protoFileList) {
            // we should have visited all the dependencies, so they should be present in the map
            val dependencies = protoFile.dependencyList.map(descriptorsByName::getValue)

            // build and link the descriptor for this file to its dependencies
            val fileDescriptor = FileDescriptor.buildFrom(protoFile, dependencies.toTypedArray())

            descriptorsByName[protoFile.name] = fileDescriptor
        }
        return descriptorsByName
    }

    /**
     * Output `CodeGeneratorResponse` to stdout.
     */
    private fun writeGeneratorResponse(generatorResponse: CodeGeneratorResponse) {
        System.out.buffered().use { output ->
            generatorResponse.writeTo(output)
        }
    }
}
