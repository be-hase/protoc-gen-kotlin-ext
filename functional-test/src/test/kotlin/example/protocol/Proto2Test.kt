package example.protocol

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import com.google.protobuf.UninitializedMessageException
import example.protocol.Proto2Message.OptionalGroup
import example.protocol.Proto2Message.RepeatedGroup
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class Proto2Test {
    @Test
    fun compileCheck() {
        val message: Proto2Message = Proto2Message(
            optionalString = null,
            optionalInt32 = null,
            requiredString = "required", // required fields are non-nullable
            requiredMessage = Proto2Nested(value = null),
            optionalMessage = null,
            closedEnum = null,
            requiredEnum = Proto2Enum.PROTO2_ENUM_A,
            repeatedStringList = listOf(),
            mapFieldMap = mapOf(),
            oneOfA = null,
            oneOfB = null,
            optionalGroup = null,
            uRLConfig = null,
            repeatedGroupList = listOf(),
        )
        assertThat(message.optionalStringOrNull).isNull()
        assertThat(message.optionalInt32OrNull).isNull()
        assertThat(message.optionalInt32).isEqualTo(42) // [default = 42]
        assertThat(message.closedEnumOrNull).isNull()
        assertThat(message.oneOfAOrNull).isNull()
        assertThat(message.requiredString).isEqualTo("required")

        val messageWithValues: Proto2Message = Proto2Message(
            optionalString = "optional",
            optionalInt32 = 1,
            requiredString = "required",
            requiredMessage = Proto2Nested(value = "nested"),
            optionalMessage = Proto2Nested(value = "nested"),
            closedEnum = Proto2Enum.PROTO2_ENUM_B,
            requiredEnum = Proto2Enum.PROTO2_ENUM_A,
            repeatedStringList = listOf("a"),
            mapFieldMap = mapOf("key" to Proto2Nested(value = "value")),
            oneOfA = null,
            oneOfB = 1,
            optionalGroup = Proto2MessageExtensions.OptionalGroup(value = "group"),
            uRLConfig = Proto2MessageExtensions.URLConfig(value = "url"),
            repeatedGroupList = listOf(Proto2MessageExtensions.RepeatedGroup(value = "group")),
        )
        assertThat(messageWithValues.optionalStringOrNull).isEqualTo("optional")
        assertThat(messageWithValues.optionalInt32OrNull).isEqualTo(1)
        assertThat(messageWithValues.closedEnumOrNull).isEqualTo(Proto2Enum.PROTO2_ENUM_B)
        assertThat(messageWithValues.oneOfBOrNull).isEqualTo(1)
        val optionalGroup: OptionalGroup = messageWithValues.optionalGroup
        assertThat(optionalGroup.valueOrNull).isEqualTo("group")
        val repeatedGroup: RepeatedGroup = messageWithValues.getRepeatedGroup(0)
        assertThat(repeatedGroup.valueOrNull).isEqualTo("group")
    }

    @Test
    fun `OrNull getters work for partially built messages`() {
        val builder = Proto2Message.newBuilder()
        assertThat(builder.requiredStringOrNull).isNull()
        assertFailure { builder.build() }.isInstanceOf(UninitializedMessageException::class)
    }
}
