package dev.hsbrysk.protoc.gen.util

import com.squareup.kotlinpoet.AnnotationSpec

/**
 * `@Deprecated(message)` for generated declarations corresponding to deprecated fields / messages.
 */
internal fun deprecatedAnnotation(message: String): AnnotationSpec =
    AnnotationSpec.builder(Deprecated::class).addMember("%S", message).build()
