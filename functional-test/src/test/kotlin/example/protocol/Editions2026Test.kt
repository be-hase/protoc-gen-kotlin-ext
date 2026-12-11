package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import example.protocol.Editions2026Proto.Editions2026NestedInFileMessage
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class Editions2026Test {
    @Test
    fun compileCheck() {
        val message: Editions2026Message = Editions2026Message(
            implicitString = "",
            explicitString = null,
            nested = null,
            enumFd = null,
            nestedInFile = null,
            repeatedStringList = listOf(),
            mapFieldMap = mapOf(),
            oneOfA = null,
            oneOfB = null,
            groupLike = null,
            requiredValue = "required",
        )
        assertThat(message.explicitStringOrNull).isNull()
        assertThat(message.nestedOrNull).isNull()
        assertThat(message.enumFdOrNull).isNull()
        assertThat(message.nestedInFileOrNull).isNull()
        assertThat(message.oneOfAOrNull).isNull()
        assertThat(message.requiredValue).isEqualTo("required")

        // nest_in_file_class = YES: nested in `{FileName}Proto`
        val nestedInFile: Editions2026NestedInFileMessage = Editions2026NestedInFileMessage(value = "nested_in_file")
        val messageWithValues: Editions2026Message = Editions2026Message(
            implicitString = "implicit",
            explicitString = "explicit",
            nested = Editions2026MessageExtensions.Nested(value = "nested"),
            enumFd = Editions2026Enum.EDITIONS2026_ENUM_A,
            nestedInFile = nestedInFile,
            repeatedStringList = listOf("a"),
            mapFieldMap = mapOf("key" to "value"),
            oneOfA = "one_of_a",
            oneOfB = null,
            groupLike = Editions2026MessageExtensions.GroupLike(value = "group_like"),
            requiredValue = "required",
        )
        assertThat(messageWithValues.explicitStringOrNull).isEqualTo("explicit")
        assertThat(messageWithValues.nestedOrNull).isNotNull()
        assertThat(messageWithValues.enumFdOrNull).isEqualTo(Editions2026Enum.EDITIONS2026_ENUM_A)
        assertThat(messageWithValues.nestedInFileOrNull).isNotNull()
        assertThat(messageWithValues.oneOfAOrNull).isEqualTo("one_of_a")
        assertThat(messageWithValues.groupLike.value).isEqualTo("group_like")
    }
}
