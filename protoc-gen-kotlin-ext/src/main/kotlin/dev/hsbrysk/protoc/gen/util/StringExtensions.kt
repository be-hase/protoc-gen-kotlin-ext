package dev.hsbrysk.protoc.gen.util

/**
 * Convert kebab case or snake case to Pascal case (a.k.a. upper camel case).
 * Any character other than letters and digits (e.g. `-`, `.`) is treated as a word separator,
 * like `UnderscoresToCamelCase` in protoc-gen-java.
 */
internal fun String.pascalCase(): String = buildString {
    var capitalizeNext = true
    for (c in normalizeSeparators()) {
        when {
            c == '_' -> {
                capitalizeNext = true
            }
            c.isDigit() -> {
                append(c)
                capitalizeNext = true
            }
            else -> {
                append(if (capitalizeNext) c.uppercase() else c)
                capitalizeNext = false
            }
        }
    }
}

/**
 * Convert kebab case or snake case to camel case.
 */
internal fun String.camelCase(): String = buildString {
    var capitalizeNext = false
    for ((i, c) in normalizeSeparators().withIndex()) {
        when {
            c == '_' -> {
                capitalizeNext = true
            }
            i == 0 -> {
                append(c.lowercase())
            }
            c.isDigit() -> {
                append(c)
                capitalizeNext = true
            }
            else -> {
                append(if (capitalizeNext) c.uppercase() else c)
                capitalizeNext = false
            }
        }
    }
}

// Treat any character other than letters and digits (e.g. `-`, `.`) as `_`.
private fun String.normalizeSeparators() = map { if (it.isLetterOrDigit()) it else '_' }.joinToString("")
