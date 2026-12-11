package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class ExtensionsObjectConflictTest {
    @Test
    fun compileCheck() {
        // The object for the nested types is renamed to avoid conflicting with the Java class.
        val nested: ExtensionsConflict.Nested = ExtensionsConflictExtensions_.Nested(value = "nested")
        assertThat(nested.value).isEqualTo("nested")

        val message: ExtensionsConflictExtensions = ExtensionsConflictExtensions(value = "value")
        assertThat(message.value).isEqualTo("value")
    }
}
