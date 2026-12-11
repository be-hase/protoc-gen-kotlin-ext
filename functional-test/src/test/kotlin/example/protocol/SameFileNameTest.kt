package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class SameFileNameTest {
    @Test
    fun `files with the same name in the same package`() {
        assertThat(SameNameAMessage(value = "a").valueOrNull).isEqualTo("a")
        assertThat(SameNameBMessage(value = "b").valueOrNull).isEqualTo("b")

        // The Kotlin files are named after the Java file classes.
        Class.forName("example.protocol.SameNameAKtExtensionsKt")
        Class.forName("example.protocol.SameNameBKtExtensionsKt")
    }
}
