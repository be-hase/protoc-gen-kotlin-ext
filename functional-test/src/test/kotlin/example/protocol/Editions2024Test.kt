package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import example.protocol.Editions2024CustomOuter.Editions2024OuterClassnameMessage
import example.protocol.Editions2024Proto.Editions2024NestedInFileEnum
import example.protocol.Editions2024Proto.Editions2024NestedInFileMessage
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class Editions2024Test {
    @Test
    fun compileCheck() {
        // nest_in_file_class = NO (default): top-level class
        val message: Editions2024Message = Editions2024Message(
            implicitString = "",
            explicitString = null,
            nested = null,
            enumFd = null,
            nestedInFile = null,
            nestedInFileEnum = null,
        )
        assertThat(message.explicitStringOrNull).isNull()
        assertThat(message.nestedOrNull).isNull()
        assertThat(message.enumFdOrNull).isNull()
        assertThat(message.nestedInFileOrNull).isNull()
        assertThat(message.nestedInFileEnumOrNull).isNull()

        val nested: Editions2024Message.Nested = Editions2024MessageExtensions.Nested(value = "nested")
        // nest_in_file_class = YES: nested in `{FileName}Proto`
        val nestedInFile: Editions2024NestedInFileMessage = Editions2024NestedInFileMessage(
            value = "nested_in_file",
            nested = Editions2024NestedInFileMessageExtensions.Nested(value = "nested"),
        )
        val messageWithValues: Editions2024Message = Editions2024Message(
            implicitString = "implicit",
            explicitString = "explicit",
            nested = nested,
            enumFd = Editions2024Enum.EDITIONS2024_ENUM_A,
            nestedInFile = nestedInFile,
            nestedInFileEnum = Editions2024NestedInFileEnum.EDITIONS2024_NESTED_IN_FILE_ENUM_A,
        )
        assertThat(messageWithValues.explicitStringOrNull).isEqualTo("explicit")
        assertThat(messageWithValues.nestedOrNull).isNotNull()
        assertThat(messageWithValues.enumFdOrNull).isEqualTo(Editions2024Enum.EDITIONS2024_ENUM_A)
        assertThat(messageWithValues.nestedInFileOrNull?.nestedOrNull).isNotNull()
        assertThat(messageWithValues.nestedInFileEnumOrNull)
            .isEqualTo(Editions2024NestedInFileEnum.EDITIONS2024_NESTED_IN_FILE_ENUM_A)

        // java_outer_classname + nest_in_file_class = YES
        val withOuterClassname: Editions2024OuterClassnameMessage = Editions2024OuterClassnameMessage(value = "value")
        assertThat(withOuterClassname.value).isEqualTo("value")
    }
}
