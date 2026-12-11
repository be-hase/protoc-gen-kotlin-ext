package dev.hsbrysk.protoc.gen.util

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import com.google.protobuf.DescriptorProtos.DescriptorProto
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto
import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.DescriptorProtos.FileOptions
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

    private fun buildFile(javaMultipleFiles: Boolean): FileDescriptor = FileDescriptor.buildFrom(
        FileDescriptorProto.newBuilder()
            .setName("hoge_bar.proto")
            .setPackage("com.example")
            .setSyntax("proto3")
            .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(javaMultipleFiles))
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
