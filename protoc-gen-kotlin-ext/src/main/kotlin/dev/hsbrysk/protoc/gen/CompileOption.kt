package dev.hsbrysk.protoc.gen

import com.google.protobuf.compiler.PluginProtos.CodeGeneratorRequest

enum class CompileOption(private val option: String) {
    /**
     * Whether to generate a factory (default: on)
     */
    FACTORY("factory"),

    /**
     * Whether to generate `orNull` extension functions for optional scalar fields (default: on)
     */
    OR_NULL_GETTER("orNullGetter"),

    /**
     * Whether to generate `orNull` extension functions for optional message fields (default: off)
     * Not needed when using protobuf-kotlin.
     */
    MESSAGE_OR_NULL_GETTER("messageOrNullGetter"),

    /**
     * Whether to generate code for proto2 files (default: on)
     * proto2 files were skipped before v1.3.0. Disable it to restore that behavior,
     * e.g. when generated code for proto2 files conflicts with the one for proto3 files.
     */
    PROTO2("proto2"),
    ;

    companion object {
        fun parseOptions(request: CodeGeneratorRequest): Set<CompileOption> {
            val result = mutableSetOf(FACTORY, OR_NULL_GETTER, PROTO2)

            // `request.parameter` will be a comma-separated list like "name1+,name2-".
            // The suffix `+`/`-` toggles enabled/disabled.
            // (I actually wanted to use a prefix, but using `-` as a prefix didn't work)
            request.parameter.split(",").map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { parameter ->
                    require(parameter.endsWith("+") || parameter.endsWith("-")) {
                        "option name must be followed by + or -"
                    }
                    val isOn = parameter.takeLast(1) == "+"
                    val option = parameter.dropLast(1)

                    val optionEnum = requireNotNull(CompileOption.entries.singleOrNull { it.option == option }) {
                        "invalid option name"
                    }
                    optionEnum to isOn
                }
                .forEach {
                    if (it.second) {
                        result.add(it.first)
                    } else {
                        result.remove(it.first)
                    }
                }

            return result
        }
    }
}

/**
 * The generator for the option, or `null` if the option doesn't correspond to a generator.
 *
 * @param reservedClassNames See [FactoryGenerator].
 */
fun CompileOption.generator(reservedClassNames: Set<String> = emptySet()): Generator? = when (this) {
    CompileOption.FACTORY -> FactoryGenerator(reservedClassNames)
    CompileOption.OR_NULL_GETTER -> OrNullGetterGenerator()
    CompileOption.MESSAGE_OR_NULL_GETTER -> MessageOrNullGetterGenerator()
    CompileOption.PROTO2 -> null
}
