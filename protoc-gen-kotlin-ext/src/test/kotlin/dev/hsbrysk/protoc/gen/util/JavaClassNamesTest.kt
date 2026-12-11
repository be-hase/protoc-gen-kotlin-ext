package dev.hsbrysk.protoc.gen.util

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.doesNotContain
import com.google.protobuf.DescriptorProtos.DescriptorProto
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto
import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.DescriptorProtos.FileOptions
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto
import com.google.protobuf.Descriptors.FileDescriptor
import org.junit.jupiter.api.Test

class JavaClassNamesTest {
    @Test
    fun `javaTopLevelClassNames multiple files`() {
        val fileDescriptor = buildFile(javaMultipleFiles = true)

        assertThat(fileDescriptor.javaTopLevelClassNames).containsExactlyInAnyOrder(
            "com.example.HogeBar",
            "com.example.Fuga",
            "com.example.Piyo",
        )
    }

    @Test
    fun `javaTopLevelClassNames nested in the file class`() {
        val fileDescriptor = buildFile(javaMultipleFiles = false)

        // Messages and enums are nested in the file class, so they are not top-level classes.
        assertThat(fileDescriptor.javaTopLevelClassNames).containsExactlyInAnyOrder(
            "com.example.HogeBar",
            "com.example.HogeBar.Fuga",
            "com.example.HogeBar.Piyo",
        )
    }

    @Test
    fun `javaTopLevelClassNames generic services`() {
        assertThat(buildFile(javaMultipleFiles = true, javaGenericServices = true).javaTopLevelClassNames)
            .containsExactlyInAnyOrder(
                "com.example.HogeBar",
                "com.example.Fuga",
                "com.example.Piyo",
                "com.example.Moge",
            )
        assertThat(buildFile(javaMultipleFiles = false, javaGenericServices = true).javaTopLevelClassNames)
            .containsExactlyInAnyOrder(
                "com.example.HogeBar",
                "com.example.HogeBar.Fuga",
                "com.example.HogeBar.Piyo",
                "com.example.HogeBar.Moge",
            )
    }

    @Test
    fun `javaClassFiles includes transitive dependencies`() {
        val dep2 = FileDescriptor.buildFrom(FileDescriptorProto.newBuilder().setName("dep2.proto").build(), arrayOf())
        val dep1 = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("dep1.proto").addDependency("dep2.proto").build(),
            arrayOf(dep2),
        )
        val target = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("target.proto").addDependency("dep1.proto").build(),
            arrayOf(dep1),
        )
        // Not a dependency of the target (e.g. a file imported only with `import option`).
        val unrelated = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("unrelated.proto").build(),
            arrayOf(),
        )

        assertThat(javaClassFiles(listOf(target)).map { it.name })
            .containsExactlyInAnyOrder("target.proto", "dep1.proto", "dep2.proto")
        assertThat(javaClassFiles(listOf(target)).map { it.name }).doesNotContain(unrelated.name)
    }

    private fun buildFile(
        javaMultipleFiles: Boolean,
        javaGenericServices: Boolean = false,
    ): FileDescriptor = FileDescriptor.buildFrom(
        FileDescriptorProto.newBuilder()
            .setName("hoge_bar.proto")
            .setPackage("com.example")
            .setSyntax("proto3")
            .setOptions(
                FileOptions.newBuilder()
                    .setJavaMultipleFiles(javaMultipleFiles)
                    .setJavaGenericServices(javaGenericServices),
            )
            .addService(ServiceDescriptorProto.newBuilder().setName("Moge"))
            .addMessageType(
                DescriptorProto.newBuilder().setName("Fuga")
                    .addNestedType(DescriptorProto.newBuilder().setName("Nested")),
            )
            .addEnumType(
                EnumDescriptorProto.newBuilder().setName("Piyo")
                    .addValue(EnumValueDescriptorProto.newBuilder().setName("PIYO_UNSPECIFIED").setNumber(0)),
            )
            .build(),
        arrayOf(),
    )
}
