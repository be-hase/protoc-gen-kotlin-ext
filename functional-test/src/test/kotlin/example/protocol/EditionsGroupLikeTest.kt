package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import example.protocol.Editions2024PunctuatedNameProto.Editions2024PunctuatedNameMessage
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class EditionsGroupLikeTest {
    @Test
    fun groupLike() {
        val message: EditionsGroupLikeMessage = EditionsGroupLikeMessage(
            groupLike = EditionsGroupLikeMessageExtensions.GroupLike(value = "a"),
            notGroupLikeField = null,
            requiredValue = "required",
        )
        assertThat(message.groupLike.value).isEqualTo("a")
        assertThat(message.hasNotGroupLikeField()).isFalse()
        assertThat(message.requiredValue).isEqualTo("required")
    }

    @Test
    fun punctuatedFileName() {
        val message: Editions2024PunctuatedNameMessage = Editions2024PunctuatedNameMessage(value = "a")
        assertThat(message.value).isEqualTo("a")
    }
}
