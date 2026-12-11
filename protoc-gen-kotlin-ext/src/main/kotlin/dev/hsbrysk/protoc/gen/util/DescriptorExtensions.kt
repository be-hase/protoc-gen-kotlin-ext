package dev.hsbrysk.protoc.gen.util

import com.google.protobuf.ByteString
import com.google.protobuf.DescriptorProtos.Edition
import com.google.protobuf.DescriptorProtos.FeatureSet
import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.EnumDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType
import com.google.protobuf.Descriptors.FileDescriptor
import com.google.protobuf.Descriptors.ServiceDescriptor
import com.google.protobuf.JavaFeaturesProto
import com.google.protobuf.JavaFeaturesProto.JavaFeatures.NestInFileClassFeature.NestInFileClass
import com.squareup.kotlinpoet.BOOLEAN
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.DOUBLE
import com.squareup.kotlinpoet.FLOAT
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.LIST
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.MAP
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.asTypeName

internal val FileDescriptor.javaPackage: String
    get() = if (options.hasJavaPackage()) {
        options.javaPackage
    } else {
        `package`
    }

/**
 * The proto filename without the extension
 */
internal val FileDescriptor.protoFileName: String
    get() {
        // Used to derive the Java file class name, so follow protoc-gen-java.
        // Same as `StripProto` in protoc
        val baseName = name.substringAfterLast('/')
        return when {
            baseName.endsWith(".protodevel") -> baseName.removeSuffix(".protodevel")
            else -> baseName.removeSuffix(".proto")
        }
    }

/**
 * The name of the Kotlin file generated for the proto file (without the extension).
 *
 * e.g. `foo_bar.proto` -> `FooBarKtExtensions`
 */
internal val FileDescriptor.kotlinFileName: String
    get() = name.substringAfterLast('/').removeSuffix(".proto").fileNamePascalCase() + "KtExtensions"

/**
 * Gets the Java package of the class corresponding to the descriptor.
 *
 * e.g.
 * com.example.Hoge -> com.example
 * com.example.Hoge.Bar -> com.example.Hoge
 */
internal val Descriptor.javaPackage: String
    get() = javaPackage(MessageDescriptorWrapper(this))

/**
 * Gets the Java package of the enum corresponding to the descriptor.
 *
 * e.g.
 * com.example.Hoge -> com.example
 * com.example.Hoge.Bar -> com.example.Hoge
 */
internal val EnumDescriptor.javaPackage: String
    get() = javaPackage(EnumDescriptorWrapper(this))

/**
 * Gets the Java package of the class corresponding to the service descriptor
 * (only generated with `java_generic_services = true`).
 */
internal val ServiceDescriptor.javaPackage: String
    get() = javaPackage(ServiceDescriptorWrapper(this))

private fun javaPackage(descriptor: DescriptorWrapper): String {
    var javaPackage = descriptor.file.javaPackage

    if (descriptor.topLevel.isNestedInFileClass) {
        javaPackage += ".${descriptor.file.javaOuterClassName}"
    }

    val enclosingClassNames = enclosingClassNames(mutableListOf(), descriptor)
    if (enclosingClassNames.isNotEmpty()) {
        javaPackage += ".${enclosingClassNames.joinToString(".")}"
    }

    return javaPackage
}

private val FileDescriptor.isEdition2024OrLater: Boolean
    get() = toProto().edition.number >= Edition.EDITION_2024_VALUE

/**
 * Whether the generated Java class of this top-level type is nested in the file class.
 *
 * - proto2 / proto3 / edition 2023: controlled by `java_multiple_files` (default: nested)
 * - edition 2024 or later: controlled by `features.(pb.java).nest_in_file_class` (default: `NO`).
 *   This feature can only be set on top-level messages, enums and services (not on the file).
 *
 * ref: https://protobuf.dev/editions/features/#java-nest_in_file
 */
private val DescriptorWrapper.isNestedInFileClass: Boolean
    get() = if (file.isEdition2024OrLater) {
        features.getExtension(JavaFeaturesProto.java_).nestInFileClass == NestInFileClass.YES
    } else {
        !file.options.javaMultipleFiles
    }

/**
 * The name of the Java file class (a.k.a. outer class) generated for the proto file.
 *
 * - If `java_outer_classname` is specified, it is used as is.
 * - edition 2024 or later: `{FileName}Proto`
 * - proto2 / proto3 / edition 2023: `{FileName}`, or `{FileName}OuterClass` if it conflicts with a type
 *   declared in the file (including nested types).
 *
 * ref: https://protobuf.dev/reference/java/java-proto-names/
 */
internal val FileDescriptor.javaOuterClassName: String
    get() {
        if (options.javaOuterClassname.isNotEmpty()) {
            return options.javaOuterClassname
        }
        val defaultName = protoFileName.pascalCase()
        if (isEdition2024OrLater) {
            // protoc reports an error instead of appending `OuterClass` when a conflict occurs.
            return defaultName + "Proto"
        }
        return if (hasConflictingClassName(defaultName)) defaultName + "OuterClass" else defaultName
    }

private fun FileDescriptor.hasConflictingClassName(className: String): Boolean =
    enumTypes.any { it.name == className } ||
        services.any { it.name == className } ||
        messageTypes.any { it.hasConflictingClassName(className) }

private fun Descriptor.hasConflictingClassName(className: String): Boolean = name == className ||
    enumTypes.any { it.name == className } ||
    nestedTypes.any { it.hasConflictingClassName(className) }

private val DescriptorWrapper.topLevel: DescriptorWrapper
    get() {
        var topLevel = this
        while (true) {
            val containingType = topLevel.containingType ?: return topLevel
            topLevel = MessageDescriptorWrapper(containingType)
        }
    }

// The method signature is not ideal...
private fun enclosingClassNames(
    result: MutableList<String>,
    descriptor: DescriptorWrapper,
): List<String> {
    if (descriptor.containingType == null) {
        return result.reversed()
    }
    val containingType = checkNotNull(descriptor.containingType)
    result.add(containingType.name)
    return enclosingClassNames(result, MessageDescriptorWrapper(containingType))
}

/**
 * The field name in Java
 *
 * e.g.
 * string first_name -> firstName
 * repeated string first_name -> firstNameList
 */
internal val FieldDescriptor.javaName: String
    get() {
        val name = escapedCamelName + conflictSuffix
        return when {
            isMapField -> name + "Map" // Actually, maps are internally repeated, so they should be checked first.
            isRepeated -> name + "List"
            else -> name
        }
    }

/**
 * The PascalCase field name used to build Java accessor method names
 * (e.g. `set{Name}`, `has{Name}`, `addAll{Name}`).
 */
internal val FieldDescriptor.javaPascalName: String
    get() = escapedPascalName + conflictSuffix

private val FieldDescriptor.escapedCamelName: String
    get() = if (isForbiddenJavaName) {
        javaBaseName.camelCase() + "_"
    } else {
        javaBaseName.camelCase()
    }

private val FieldDescriptor.escapedPascalName: String
    get() = if (isForbiddenJavaName) {
        javaBaseName.pascalCase() + "_"
    } else {
        javaBaseName.pascalCase()
    }

// protoc's Java generator uses the message type name instead of the field name for "group-like" fields
// (e.g. `FooBar foobar = 1 [features.message_encoding = DELIMITED];` generates `getFooBar()`).
// Keep in sync with `IsGroupLike` in protobuf's src/google/protobuf/descriptor.cc
private val FieldDescriptor.javaBaseName: String
    get() = if (isGroupLike) messageType.name else name

private val FieldDescriptor.isGroupLike: Boolean
    get() = type == FieldDescriptor.Type.GROUP &&
        !isExtension &&
        name == messageType.name.lowercase() &&
        messageType.file == file &&
        messageType.containingType == containingType

// protoc's Java generator appends the field number to the accessors of both fields when
// two fields in the same message would generate conflicting accessor names
// (e.g. `string foo_list = 1;` and `repeated string foo = 2;` both generate `getFooList()`).
// Keep in sync with `InitializeFieldGeneratorInfoForFields` / `IsConflicting` in
// protobuf's src/google/protobuf/compiler/java/context.cc
private val FieldDescriptor.conflictSuffix: String
    get() {
        val myName = escapedPascalName
        val conflicting = containingType.fields.any { other ->
            other !== this && isConflicting(this, myName, other, other.escapedPascalName)
        }
        return if (conflicting) number.toString() else ""
    }

private fun isConflicting(
    field1: FieldDescriptor,
    name1: String,
    field2: FieldDescriptor,
    name2: String,
): Boolean = name1 == name2 ||
    isConflictingOneWay(field1, name1, field2, name2) ||
    isConflictingOneWay(field2, name2, field1, name1)

private fun isConflictingOneWay(
    field1: FieldDescriptor,
    name1: String,
    field2: FieldDescriptor,
    name2: String,
): Boolean = isRepeatedFieldConflicting(field1, name1, field2, name2) ||
    isEnumFieldConflicting(field1, name1, name2)

// Both a repeated field `foo` and a singular field `foo_count`/`foo_list` would generate
// `getFooCount()`/`getFooList()`.
private fun isRepeatedFieldConflicting(
    field1: FieldDescriptor,
    name1: String,
    field2: FieldDescriptor,
    name2: String,
): Boolean = field1.isRepeated && !field2.isRepeated && (name2 == name1 + "Count" || name2 == name1 + "List")

// Both an open enum field `foo` and a regular field `foo_value` would generate `getFooValue()`.
private fun isEnumFieldConflicting(
    field1: FieldDescriptor,
    name1: String,
    name2: String,
): Boolean = field1.type == FieldDescriptor.Type.ENUM &&
    !field1.legacyEnumFieldTreatedAsClosed() &&
    name2 == name1 + "Value"

// protoc's Java generator appends a trailing "_" to fields whose PascalCase name would
// collide with methods of the generated message's base classes (java.lang.Object,
// MessageLite, MessageOrBuilder).
// Keep in sync with `kForbiddenNames` in protobuf's src/google/protobuf/compiler/java/names.cc
private val forbiddenJavaNames = setOf(
    // java.lang.Object:
    "Class",
    // com.google.protobuf.MessageLiteOrBuilder:
    "DefaultInstanceForType",
    // com.google.protobuf.MessageLite:
    "ParserForType",
    "SerializedSize",
    // com.google.protobuf.MessageOrBuilder:
    "AllFields",
    "DescriptorForType",
    "InitializationErrorString",
    "UnknownFields",
    // obsolete. kept for backwards compatibility of generated code
    "CachedSize",
)

private val FieldDescriptor.isForbiddenJavaName: Boolean
    get() = javaBaseName.pascalCase() in forbiddenJavaNames

/**
 * kotlinpoetのTypeName
 */
internal val FieldDescriptor.typeName: TypeName
    get() = when {
        isMapField -> {
            val keyDescriptor = messageType.findFieldByName("key")
            val valueDescriptor = messageType.findFieldByName("value")
            // Map keys and values can't be null in protobuf-java, so they are non-nullable.
            MAP.parameterizedBy(typeName(keyDescriptor), typeName(valueDescriptor))
        }
        isRepeated -> LIST.parameterizedBy(typeName(this))
        hasPresence() -> typeName(this).copy(nullable = true)
        else -> typeName(this)
    }

private fun typeName(descriptor: FieldDescriptor): TypeName {
    @Suppress("WHEN_ENUM_CAN_BE_NULL_IN_JAVA")
    return when (descriptor.javaType) {
        JavaType.BOOLEAN -> BOOLEAN
        JavaType.INT -> INT
        JavaType.LONG -> LONG
        JavaType.FLOAT -> FLOAT
        JavaType.DOUBLE -> DOUBLE
        JavaType.STRING -> STRING
        JavaType.BYTE_STRING -> ByteString::class.asTypeName()
        JavaType.ENUM -> ClassName(descriptor.enumType.javaPackage, descriptor.enumType.name)
        JavaType.MESSAGE -> ClassName(descriptor.messageType.javaPackage, descriptor.messageType.name)
    }
}

private interface DescriptorWrapper {
    val file: FileDescriptor
    val containingType: Descriptor?

    /**
     * Features explicitly declared on the descriptor (not resolved).
     *
     * Note: `getOptions().features` cannot be used because protobuf-java strips features from options
     * when building descriptors.
     */
    val features: FeatureSet
}

class MessageDescriptorWrapper(private val delegate: Descriptor) : DescriptorWrapper {
    override val file: FileDescriptor
        get() = delegate.file
    override val containingType: Descriptor?
        get() = delegate.containingType
    override val features: FeatureSet
        get() = delegate.toProto().options.features
}

class EnumDescriptorWrapper(private val delegate: EnumDescriptor) : DescriptorWrapper {
    override val file: FileDescriptor
        get() = delegate.file
    override val containingType: Descriptor?
        get() = delegate.containingType
    override val features: FeatureSet
        get() = delegate.toProto().options.features
}

class ServiceDescriptorWrapper(private val delegate: ServiceDescriptor) : DescriptorWrapper {
    override val file: FileDescriptor
        get() = delegate.file
    override val containingType: Descriptor?
        get() = null // services are always top-level
    override val features: FeatureSet
        get() = delegate.toProto().options.features
}
