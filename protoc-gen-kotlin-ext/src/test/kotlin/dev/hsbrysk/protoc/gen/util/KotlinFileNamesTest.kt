package dev.hsbrysk.protoc.gen.util

import assertk.assertThat
import assertk.assertions.containsExactly
import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.DescriptorProtos.FileOptions
import com.google.protobuf.Descriptors.FileDescriptor
import org.junit.jupiter.api.Test

class KotlinFileNamesTest {
    @Test
    fun `default names without conflicts`() {
        val foo = file("a/foo.proto", "com.example")
        val bar = file("a/bar.proto", "com.example")
        // Same name, but in a different package
        val otherFoo = file("b/foo.proto", "com.example.other")

        assertThat(kotlinFileNames(listOf(foo, bar, otherFoo)).values.toList()).containsExactly(
            "FooKtExtensions",
            "BarKtExtensions",
            "FooKtExtensions",
        )
    }

    @Test
    fun `names derived from the file class names on conflicts`() {
        val fooA = file("a/foo.proto", "com.example", outerClassName = "FooA")
        val fooB = file("b/foo.proto", "com.example", outerClassName = "FooB")
        val bar = file("a/bar.proto", "com.example")

        assertThat(kotlinFileNames(listOf(fooA, fooB, bar)).values.toList()).containsExactly(
            "FooAKtExtensions",
            "FooBKtExtensions",
            "BarKtExtensions",
        )
    }

    @Test
    fun `a number is appended if the name derived from the file class name still conflicts`() {
        val fooA = file("a/foo.proto", "com.example", outerClassName = "Baz")
        val fooB = file("b/foo.proto", "com.example", outerClassName = "FooB")
        // The default name `BazKtExtensions` is kept, because it doesn't conflict with other default names.
        val baz = file("baz.proto", "com.example", outerClassName = "Qux")

        assertThat(kotlinFileNames(listOf(fooA, fooB, baz)).values.toList()).containsExactly(
            "BazKtExtensions2",
            "FooBKtExtensions",
            "BazKtExtensions",
        )
    }

    @Test
    fun `names are compared ignoring case`() {
        val fooA = file("a/foo.proto", "com.example", outerClassName = "baz")
        val fooB = file("b/foo.proto", "com.example", outerClassName = "FooB")
        // `bazKtExtensions` and `BazKtExtensions` both declare the JVM class `BazKtExtensionsKt`.
        val baz = file("baz.proto", "com.example", outerClassName = "Qux")

        assertThat(kotlinFileNames(listOf(fooA, fooB, baz)).values.toList()).containsExactly(
            "bazKtExtensions2",
            "FooBKtExtensions",
            "BazKtExtensions",
        )
    }

    private fun file(
        name: String,
        javaPackage: String,
        outerClassName: String? = null,
    ): FileDescriptor = FileDescriptor.buildFrom(
        FileDescriptorProto.newBuilder()
            .setName(name)
            .setSyntax("proto3")
            .setOptions(
                FileOptions.newBuilder().setJavaPackage(javaPackage).apply {
                    outerClassName?.let { setJavaOuterClassname(it) }
                },
            )
            .build(),
        arrayOf(),
    )
}
