package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class DeprecatedFieldTest {
    @Test
    fun compileCheck() {
        // The generated code compiles even with `allWarningsAsErrors = true`.
        val message: DeprecatedFieldMessage = DeprecatedFieldMessage(
            deprecatedString = "deprecated",
            deprecatedMessage = null,
        )

        // `*OrNull` of deprecated fields are deprecated as well.
        @Suppress("DEPRECATION")
        assertThat(message.deprecatedStringOrNull).isEqualTo("deprecated")
        @Suppress("DEPRECATION")
        assertThat(message.deprecatedMessageOrNull).isNull()

        // The factory of a deprecated message is deprecated as well.
        @Suppress("DEPRECATION")
        val deprecatedMessage = DeprecatedMessage(value = "value")
        @Suppress("DEPRECATION")
        assertThat(deprecatedMessage.valueOrNull).isEqualTo("value")
    }
}
