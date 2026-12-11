package dev.hsbrysk.protoc.gen.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.google.protobuf.ByteString
import com.google.protobuf.DescriptorProtos.DescriptorProto
import com.google.protobuf.DescriptorProtos.Edition
import com.google.protobuf.DescriptorProtos.EnumDescriptorProto
import com.google.protobuf.DescriptorProtos.EnumOptions
import com.google.protobuf.DescriptorProtos.EnumValueDescriptorProto
import com.google.protobuf.DescriptorProtos.FeatureSet
import com.google.protobuf.DescriptorProtos.FieldDescriptorProto
import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.DescriptorProtos.FileOptions
import com.google.protobuf.DescriptorProtos.MessageOptions
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto
import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.EnumDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType
import com.google.protobuf.Descriptors.FileDescriptor
import com.google.protobuf.JavaFeaturesProto
import com.google.protobuf.JavaFeaturesProto.JavaFeatures
import com.google.protobuf.JavaFeaturesProto.JavaFeatures.NestInFileClassFeature.NestInFileClass
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.asTypeName
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

class DescriptorExtensionsTest {
    @Test
    fun `FileDescriptor javaPackage`() {
        assertThat(
            FileDescriptor.buildFrom(
                FileDescriptorProto.newBuilder().setOptions(FileOptions.newBuilder().build()).setPackage("com.example")
                    .build(),
                arrayOf(),
            ).javaPackage,
        ).isEqualTo("com.example")

        assertThat(
            FileDescriptor.buildFrom(
                FileDescriptorProto.newBuilder()
                    .setOptions(FileOptions.newBuilder().setJavaPackage("com.example.java").build())
                    .setPackage("com.example").build(),
                arrayOf(),
            ).javaPackage,
        ).isEqualTo("com.example.java")
    }

    @Test
    fun `FileDescriptor protoFileName`() {
        assertThat(
            FileDescriptor.buildFrom(
                FileDescriptorProto.newBuilder().setName("hoge.proto").build(),
                arrayOf(),
            ).protoFileName,
        ).isEqualTo("hoge")

        assertThat(
            FileDescriptor.buildFrom(
                FileDescriptorProto.newBuilder().setName("com/example/hoge.proto").build(),
                arrayOf(),
            ).protoFileName,
        ).isEqualTo("hoge")

        // `.protodevel` is also stripped, like protoc.
        assertThat(
            FileDescriptor.buildFrom(
                FileDescriptorProto.newBuilder().setName("com/example/hoge.protodevel").build(),
                arrayOf(),
            ).protoFileName,
        ).isEqualTo("hoge")
    }

    @Test
    fun `Descriptor javaPackage`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setPackage("com.example")
                .addMessageType(DescriptorProto.newBuilder().setName("Hoge").build())
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(true).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example")
    }

    @Test
    fun `Descriptor javaPackage outerClass`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setPackage("com.example")
                .addMessageType(DescriptorProto.newBuilder().setName("Bar").build()).setOptions(
                    FileOptions.newBuilder().setJavaMultipleFiles(false).setJavaOuterClassname("Hoge").build(),
                ).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.Hoge")
    }

    @Test
    fun `Descriptor javaPackage same outerClass`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("hoge.proto").setPackage("com.example")
                .addMessageType(DescriptorProto.newBuilder().setName("Hoge").build())
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(false).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.HogeOuterClass")
    }

    @Test
    fun `Descriptor javaPackage same outerClass as nested type`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("hoge.proto").setPackage("com.example")
                .addMessageType(
                    DescriptorProto.newBuilder().setName("Fuga")
                        .addNestedType(DescriptorProto.newBuilder().setName("Piyo"))
                        .addEnumType(
                            EnumDescriptorProto.newBuilder().setName("Hoge")
                                .addValue(
                                    EnumValueDescriptorProto.newBuilder().setName("HOGE_UNSPECIFIED").setNumber(0),
                                ),
                        )
                        .build(),
                )
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(false).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.HogeOuterClass")
    }

    @Test
    fun `Descriptor javaPackage edition 2023 follows java_multiple_files`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            editionFile(Edition.EDITION_2023)
                .addMessageType(DescriptorProto.newBuilder().setName("Fuga").build())
                .build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.HogeBar")
        assertThat(fileDescriptor.javaOuterClassName).isEqualTo("HogeBar")
    }

    @Test
    fun `Descriptor javaPackage edition 2024 default is not nested`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            editionFile(Edition.EDITION_2024)
                .addMessageType(
                    DescriptorProto.newBuilder().setName("Fuga")
                        .addNestedType(DescriptorProto.newBuilder().setName("Piyo"))
                        .build(),
                )
                .addEnumType(
                    EnumDescriptorProto.newBuilder().setName("Moge")
                        .addValue(EnumValueDescriptorProto.newBuilder().setName("MOGE_UNSPECIFIED").setNumber(0)),
                )
                .build(),
            arrayOf(),
        )

        val fuga = fileDescriptor.messageTypes.first()
        assertThat(fuga.javaPackage).isEqualTo("com.example")
        assertThat(fuga.nestedTypes.first().javaPackage).isEqualTo("com.example.Fuga")
        assertThat(fileDescriptor.enumTypes.first().javaPackage).isEqualTo("com.example")
        assertThat(fileDescriptor.javaOuterClassName).isEqualTo("HogeBarProto")
    }

    @Test
    fun `Descriptor javaPackage edition 2024 nest_in_file_class YES`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            editionFile(Edition.EDITION_2024)
                .addMessageType(
                    DescriptorProto.newBuilder().setName("Fuga")
                        .setOptions(MessageOptions.newBuilder().setFeatures(nestInFileClass(NestInFileClass.YES)))
                        .addNestedType(DescriptorProto.newBuilder().setName("Piyo"))
                        .build(),
                )
                .addEnumType(
                    EnumDescriptorProto.newBuilder().setName("Moge")
                        .setOptions(EnumOptions.newBuilder().setFeatures(nestInFileClass(NestInFileClass.YES)))
                        .addValue(EnumValueDescriptorProto.newBuilder().setName("MOGE_UNSPECIFIED").setNumber(0)),
                )
                .build(),
            arrayOf(),
        )

        val fuga = fileDescriptor.messageTypes.first()
        assertThat(fuga.javaPackage).isEqualTo("com.example.HogeBarProto")
        assertThat(fuga.nestedTypes.first().javaPackage).isEqualTo("com.example.HogeBarProto.Fuga")
        assertThat(fileDescriptor.enumTypes.first().javaPackage).isEqualTo("com.example.HogeBarProto")
    }

    @Test
    fun `Descriptor javaPackage edition 2024 nest_in_file_class YES with java_outer_classname`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            editionFile(Edition.EDITION_2024)
                .setOptions(FileOptions.newBuilder().setJavaOuterClassname("Custom"))
                .addMessageType(
                    DescriptorProto.newBuilder().setName("Fuga")
                        .setOptions(MessageOptions.newBuilder().setFeatures(nestInFileClass(NestInFileClass.YES)))
                        .build(),
                )
                .build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.Custom")
    }

    @Test
    fun `Descriptor javaPackage edition 2026 is the same as edition 2024`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            editionFile(Edition.EDITION_2026)
                .addMessageType(
                    DescriptorProto.newBuilder().setName("Fuga")
                        .addNestedType(DescriptorProto.newBuilder().setName("Piyo"))
                        .build(),
                )
                .addMessageType(
                    DescriptorProto.newBuilder().setName("Moge")
                        .setOptions(MessageOptions.newBuilder().setFeatures(nestInFileClass(NestInFileClass.YES)))
                        .build(),
                )
                .build(),
            arrayOf(),
        )

        val (fuga, moge) = fileDescriptor.messageTypes
        assertThat(fuga.javaPackage).isEqualTo("com.example")
        assertThat(fuga.nestedTypes.first().javaPackage).isEqualTo("com.example.Fuga")
        assertThat(moge.javaPackage).isEqualTo("com.example.HogeBarProto")
        assertThat(fileDescriptor.javaOuterClassName).isEqualTo("HogeBarProto")
    }

    private fun editionFile(edition: Edition): FileDescriptorProto.Builder = FileDescriptorProto.newBuilder()
        .setName("hoge_bar.proto")
        .setPackage("com.example")
        .setSyntax("editions")
        .setEdition(edition)

    private fun nestInFileClass(value: NestInFileClass): FeatureSet = FeatureSet.newBuilder()
        .setExtension(
            JavaFeaturesProto.java_,
            JavaFeatures.newBuilder().setNestInFileClass(value).build(),
        )
        .build()

    @Test
    fun `Descriptor javaPackage outerClass derived from proto filename`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("hoge_bar.proto").setPackage("com.example")
                .addMessageType(DescriptorProto.newBuilder().setName("Fuga").build())
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(false).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.HogeBar")
    }

    @Test
    fun `Descriptor javaPackage same outerClass as enum`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("hoge.proto").setPackage("com.example")
                .addEnumType(
                    EnumDescriptorProto.newBuilder().setName("Hoge")
                        .addValue(EnumValueDescriptorProto.newBuilder().setName("HOGE_UNSPECIFIED").setNumber(0))
                        .build(),
                )
                .addMessageType(DescriptorProto.newBuilder().setName("Fuga").build())
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(false).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.HogeOuterClass")
    }

    @Test
    fun `Descriptor javaPackage same outerClass as service`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("hoge.proto").setPackage("com.example")
                .addService(ServiceDescriptorProto.newBuilder().setName("Hoge").build())
                .addMessageType(DescriptorProto.newBuilder().setName("Fuga").build())
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(false).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.messageTypes.first().javaPackage).isEqualTo("com.example.HogeOuterClass")
    }

    @Test
    fun `EnumDescriptor javaPackage`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("sample.proto").setPackage("com.example")
                .addEnumType(
                    EnumDescriptorProto.newBuilder().setName("Hoge")
                        .addValue(EnumValueDescriptorProto.newBuilder().setName("HOGE_UNSPECIFIED").setNumber(0))
                        .build(),
                )
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(false).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.enumTypes.first().javaPackage).isEqualTo("com.example.Sample")
    }

    @Test
    fun `EnumDescriptor javaPackage multiple files`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setName("sample.proto").setPackage("com.example")
                .addEnumType(
                    EnumDescriptorProto.newBuilder().setName("Hoge")
                        .addValue(EnumValueDescriptorProto.newBuilder().setName("HOGE_UNSPECIFIED").setNumber(0))
                        .build(),
                )
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(true).build()).build(),
            arrayOf(),
        )

        assertThat(fileDescriptor.enumTypes.first().javaPackage).isEqualTo("com.example")
    }

    @Test
    fun `Descriptor javaPackage recursively`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setPackage("com.example")
                .setOptions(FileOptions.newBuilder().setJavaMultipleFiles(true).build()).build(),
            arrayOf(),
        )
        val descriptor1: Descriptor = mockk {
            every { file } returns fileDescriptor
            every { name } returns "Descriptor1"
            every { containingType } returns null
        }
        val descriptor2: Descriptor = mockk {
            every { name } returns "Descriptor2"
            every { containingType } returns descriptor1
        }
        val descriptor3: Descriptor = mockk {
            every { file } returns fileDescriptor
            every { name } returns "Descriptor3"
            every { containingType } returns descriptor2
        }

        assertThat(descriptor3.javaPackage).isEqualTo("com.example.Descriptor1.Descriptor2")
    }

    @Test
    fun `FieldDescriptor javaName`() {
        val noOtherFields: Descriptor = mockk {
            every { fields } returns emptyList()
        }

        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns false
                every { isRepeated } returns false
                every { name } returns "hoge_bar"
                every { type } returns FieldDescriptor.Type.STRING
                every { containingType } returns noOtherFields
            }.javaName,
        ).isEqualTo("hogeBar")

        // When repeated, a List suffix is added.
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns false
                every { isRepeated } returns true
                every { name } returns "hoge_bar"
                every { type } returns FieldDescriptor.Type.STRING
                every { containingType } returns noOtherFields
            }.javaName,
        ).isEqualTo("hogeBarList")

        // When map, a Map suffix is added.
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns true
                every { isRepeated } returns true
                every { name } returns "hoge_bar"
                every { type } returns FieldDescriptor.Type.STRING
                every { containingType } returns noOtherFields
            }.javaName,
        ).isEqualTo("hogeBarMap")
    }

    @Test
    fun `FieldDescriptor javaName conflicting accessor names`() {
        // `string foo_list = 1;` and `repeated string foo = 2;` both generate `getFooList()`,
        // so protoc appends the field number to both.
        val listConflict = buildMessage(
            stringField("foo_list", 1),
            stringField("foo", 2, repeated = true),
        )
        assertThat(listConflict.fields[0].javaName).isEqualTo("fooList1")
        assertThat(listConflict.fields[1].javaName).isEqualTo("foo2List")

        val countConflict = buildMessage(
            stringField("bar_count", 1),
            stringField("bar", 2, repeated = true),
        )
        assertThat(countConflict.fields[0].javaName).isEqualTo("barCount1")
        assertThat(countConflict.fields[1].javaName).isEqualTo("bar2List")

        // Fields whose capitalized names are identical also conflict.
        // (Only possible in proto2; proto3 rejects it as a JSON name conflict.)
        val sameName = buildProto2Message(
            stringField("foo_bar", 1),
            stringField("fooBar", 2),
        )
        assertThat(sameName.fields[0].javaName).isEqualTo("fooBar1")
        assertThat(sameName.fields[1].javaName).isEqualTo("fooBar2")

        // Both singular: no conflict, no field number.
        val noConflict = buildMessage(
            stringField("baz_list", 1),
            stringField("baz", 2),
        )
        assertThat(noConflict.fields[0].javaName).isEqualTo("bazList")
        assertThat(noConflict.fields[1].javaName).isEqualTo("baz")

        // Both repeated: repeated `foo_list` generates `getFooListList()` while repeated `foo`
        // generates `getFooList()`, so the actual accessors don't conflict and no field number
        // is appended.
        val bothRepeated = buildMessage(
            stringField("foo_list", 1, repeated = true),
            stringField("foo", 2, repeated = true),
        )
        assertThat(bothRepeated.fields[0].javaName).isEqualTo("fooListList")
        assertThat(bothRepeated.fields[1].javaName).isEqualTo("fooList")
    }

    @Test
    fun `FieldDescriptor javaName enum value conflict`() {
        // An open enum field `color` and a `color_value` field both generate `getColorValue()`,
        // so protoc appends the field number to both.
        val messageDescriptor = buildEnumValueMessage("proto3")

        assertThat(messageDescriptor.fields[0].javaName).isEqualTo("color1")
        assertThat(messageDescriptor.fields[1].javaName).isEqualTo("colorValue2")
    }

    @Test
    fun `FieldDescriptor javaName closed enum value no conflict`() {
        // proto2 enums are closed, so protoc doesn't generate `getColorValue()` for the enum
        // field and `color` / `color_value` keep their names without field numbers.
        val messageDescriptor = buildEnumValueMessage("proto2")

        assertThat(messageDescriptor.fields[0].javaName).isEqualTo("color")
        assertThat(messageDescriptor.fields[1].javaName).isEqualTo("colorValue")
    }

    // A message with an enum field `color` and a string field `color_value`.
    private fun buildEnumValueMessage(syntax: String): Descriptor = FileDescriptor.buildFrom(
        FileDescriptorProto.newBuilder().setName("conflict.proto").setSyntax(syntax)
            .addEnumType(
                EnumDescriptorProto.newBuilder().setName("Color")
                    .addValue(EnumValueDescriptorProto.newBuilder().setName("COLOR_UNSPECIFIED").setNumber(0))
                    .build(),
            )
            .addMessageType(
                DescriptorProto.newBuilder().setName("Conflict")
                    .addField(
                        FieldDescriptorProto.newBuilder()
                            .setName("color")
                            .setNumber(1)
                            .setType(FieldDescriptorProto.Type.TYPE_ENUM)
                            .setTypeName(".Color")
                            .setLabel(FieldDescriptorProto.Label.LABEL_OPTIONAL),
                    )
                    .addField(stringField("color_value", 2)),
            )
            .build(),
        arrayOf(),
    ).messageTypes.first()

    @Test
    fun `FieldDescriptor javaName forbidden names`() {
        // protoc appends "_" to fields whose PascalCase name collides with methods of
        // the generated message's base classes.
        val messageDescriptor = buildMessage(
            stringField("class", 1),
            stringField("serialized_size", 2),
            stringField("unknown_fields", 3, repeated = true),
        )

        assertThat(messageDescriptor.fields[0].javaName).isEqualTo("class_")
        assertThat(messageDescriptor.fields[1].javaName).isEqualTo("serializedSize_")
        assertThat(messageDescriptor.fields[2].javaName).isEqualTo("unknownFields_List")
        assertThat(messageDescriptor.fields[0].javaPascalName).isEqualTo("Class_")
        assertThat(messageDescriptor.fields[2].javaPascalName).isEqualTo("UnknownFields_")
    }

    @TestFactory
    fun `FieldDescriptor typeName basic 2`(): List<DynamicTest> {
        data class TestCase(
            val javaType: JavaType,
            val typeName: TypeName,
        )

        val testCases = listOf(
            TestCase(JavaType.BOOLEAN, Boolean::class.asTypeName()),
            TestCase(JavaType.INT, Int::class.asTypeName()),
            TestCase(JavaType.LONG, Long::class.asTypeName()),
            TestCase(JavaType.FLOAT, Float::class.asTypeName()),
            TestCase(JavaType.DOUBLE, Double::class.asTypeName()),
            TestCase(JavaType.STRING, String::class.asTypeName()),
            TestCase(JavaType.BYTE_STRING, ByteString::class.asTypeName()),
        )

        return testCases.map { tc ->
            DynamicTest.dynamicTest("$tc") {
                assertThat(
                    mockk<FieldDescriptor> {
                        every { isMapField } returns false
                        every { isRepeated } returns false
                        every { hasPresence() } returns false
                        every { javaType } returns tc.javaType
                    }.typeName,
                ).isEqualTo(tc.typeName)
            }
        }
    }

    @Test
    fun `FieldDescriptor typeName enum`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setPackage("com.example").build(),
            arrayOf(),
        )
        val enumDescriptor: EnumDescriptor = mockk {
            every { file } returns fileDescriptor
            every { name } returns "HogeEnum"
            every { containingType } returns null
        }
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns false
                every { isRepeated } returns false
                every { hasPresence() } returns false
                every { javaType } returns JavaType.ENUM
                every { enumType } returns enumDescriptor
            }.typeName.toString(),
        ).isEqualTo(ClassName("com.example", "HogeEnum").toString())
    }

    @Test
    fun `FieldDescriptor typeName message`() {
        val fileDescriptor = FileDescriptor.buildFrom(
            FileDescriptorProto.newBuilder().setPackage("com.example").build(),
            arrayOf(),
        )
        val messageDescriptor: Descriptor = mockk {
            every { file } returns fileDescriptor
            every { name } returns "Hoge"
            every { containingType } returns null
        }
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns false
                every { isRepeated } returns false
                every { hasPresence() } returns false
                every { javaType } returns JavaType.MESSAGE
                every { messageType } returns messageDescriptor
            }.typeName.toString(),
        ).isEqualTo(ClassName("com.example", "Hoge").toString())
    }

    @Test
    fun `FieldDescriptor typeName map`() {
        val keyDescriptor: FieldDescriptor = mockk {
            every { javaType } returns JavaType.STRING
        }
        val valueDescriptor: FieldDescriptor = mockk {
            every { javaType } returns JavaType.INT
        }
        val messageDescriptor: Descriptor = mockk {
            every { findFieldByName("key") } returns keyDescriptor
            every { findFieldByName("value") } returns valueDescriptor
        }
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns true
                every { messageType } returns messageDescriptor
            }.typeName,
        ).isEqualTo(MAP.parameterizedBy(String::class.asTypeName(), Int::class.asTypeName()))
    }

    @Test
    fun `FieldDescriptor typeName repeated`() {
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns false
                every { isRepeated } returns true
                every { javaType } returns JavaType.STRING
            }.typeName,
        ).isEqualTo(LIST.parameterizedBy(String::class.asTypeName()))
    }

    private fun buildMessage(vararg fields: FieldDescriptorProto): Descriptor = buildMessage("proto3", *fields)

    // proto2 is only needed for conflict cases that proto3 rejects at the protoc level
    // (e.g. identical capitalized names).
    private fun buildProto2Message(vararg fields: FieldDescriptorProto): Descriptor = buildMessage("proto2", *fields)

    private fun buildMessage(
        syntax: String,
        vararg fields: FieldDescriptorProto,
    ): Descriptor = FileDescriptor.buildFrom(
        FileDescriptorProto.newBuilder().setName("conflict.proto").setSyntax(syntax)
            .addMessageType(DescriptorProto.newBuilder().setName("Conflict").addAllField(fields.toList()))
            .build(),
        arrayOf(),
    ).messageTypes.first()

    private fun stringField(
        name: String,
        number: Int,
        repeated: Boolean = false,
    ): FieldDescriptorProto = FieldDescriptorProto.newBuilder()
        .setName(name)
        .setNumber(number)
        .setType(FieldDescriptorProto.Type.TYPE_STRING)
        .setLabel(
            if (repeated) {
                FieldDescriptorProto.Label.LABEL_REPEATED
            } else {
                FieldDescriptorProto.Label.LABEL_OPTIONAL
            },
        )
        .build()

    @Test
    fun `FieldDescriptor typeName hasPresence`() {
        assertThat(
            mockk<FieldDescriptor> {
                every { isMapField } returns false
                every { isRepeated } returns false
                every { hasPresence() } returns true
                every { javaType } returns JavaType.STRING
            }.typeName,
        ).isEqualTo(String::class.asTypeName().copy(nullable = true))
    }
}
