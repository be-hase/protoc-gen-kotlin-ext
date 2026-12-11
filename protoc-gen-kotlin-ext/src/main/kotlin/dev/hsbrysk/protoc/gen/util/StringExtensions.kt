package dev.hsbrysk.protoc.gen.util

/**
 * Convert kebab case or snake case to Pascal case (a.k.a. upper camel case).
 */
internal fun String.pascalCase(): String = underscoresToCamelCase(capitalizeFirstLetter = true)

/**
 * Convert kebab case or snake case to camel case.
 */
internal fun String.camelCase(): String = underscoresToCamelCase(capitalizeFirstLetter = false)

// Same as `UnderscoresToCamelCase` in protoc-gen-java, which is used to derive Java names from file / field names:
// - Only ASCII letters and digits are kept; any other character (e.g. `-`, `.`, non-ASCII) is a word separator.
// - A letter after a digit is capitalized.
// - A trailing `_` is appended if the input ends with `#`.
private fun String.underscoresToCamelCase(capitalizeFirstLetter: Boolean): String = buildString {
    var capitalizeNext = capitalizeFirstLetter
    for ((i, c) in this@underscoresToCamelCase.withIndex()) {
        when (c) {
            in 'a'..'z' -> {
                append(if (capitalizeNext) c.uppercaseChar() else c)
                capitalizeNext = false
            }
            in 'A'..'Z' -> {
                append(if (i == 0 && !capitalizeNext) c.lowercaseChar() else c)
                capitalizeNext = false
            }
            in '0'..'9' -> {
                append(c)
                capitalizeNext = true
            }
            else -> {
                capitalizeNext = true
            }
        }
    }
    if (this@underscoresToCamelCase.endsWith('#')) {
        append('_')
    }
}

/**
 * Convert a file name to Pascal case for Kotlin file names.
 * Unlike [pascalCase], letters other than ASCII are kept, and any other character (e.g. `-`, `.`) is a word separator.
 */
internal fun String.fileNamePascalCase(): String = buildString {
    var capitalizeNext = true
    for (c in this@fileNamePascalCase) {
        when {
            c.isDigit() -> {
                append(c)
                capitalizeNext = true
            }
            c.isLetter() -> {
                append(if (capitalizeNext) c.uppercase() else c)
                capitalizeNext = false
            }
            else -> {
                capitalizeNext = true
            }
        }
    }
}
