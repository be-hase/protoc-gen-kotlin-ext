package dev.hsbrysk.protoc.gen.util

import com.google.protobuf.Descriptors.FileDescriptor

/**
 * The names of the Kotlin files (without the extension) generated for [files], which are unique in each package.
 *
 * - By default, the name is derived from the proto file name ([kotlinFileName], e.g. `FooKtExtensions`).
 * - If multiple files have the same default name in the same Java package (e.g. `a/foo.proto` and `b/foo.proto`
 *   with different `java_outer_classname`), the name is derived from the Java file class name instead
 *   (e.g. `FooAKtExtensions`), which is unique in the Java package. A number is appended if it still conflicts.
 *
 * Names are compared ignoring case, because Kotlin capitalizes the first letter of the JVM class name of a file
 * (`bazKtExtensions.kt` -> `BazKtExtensionsKt`), and file systems may be case-insensitive.
 */
internal fun kotlinFileNames(files: List<FileDescriptor>): Map<FileDescriptor, String> {
    fun key(
        file: FileDescriptor,
        name: String,
    ) = file.javaPackage to name.lowercase()

    val conflicting = files.groupBy { key(it, it.kotlinFileName) }
        .values
        .filter { it.size > 1 }
        .flatten()
        .toSet()

    // Files without conflicts keep the default names.
    val usedNames = files.filterNot { it in conflicting }
        .map { key(it, it.kotlinFileName) }
        .toMutableSet()

    return files.associateWith { file ->
        if (file !in conflicting) {
            file.kotlinFileName
        } else {
            val base = file.javaOuterClassName + "KtExtensions"
            val name = generateSequence(1) { it + 1 }
                .map { if (it == 1) base else "$base$it" }
                .first { key(file, it) !in usedNames }
            usedNames.add(key(file, name))
            name
        }
    }
}
