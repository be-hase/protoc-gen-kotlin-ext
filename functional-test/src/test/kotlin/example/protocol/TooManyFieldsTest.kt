package example.protocol

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

class TooManyFieldsTest {
    // Loading the class fails with `ClassFormatError` if a method has too many parameters.
    private val topLevelMethods = Class.forName("example.protocol.TooManyFieldsKtExtensionsKt").methods.map { it.name }
    private val nestedMethods = ManyFieldsHolderExtensions::class.java.methods.map { it.name }

    @Test
    fun `factory functions are generated only within the JVM limit`() {
        assertThat(topLevelMethods.filter { it == "ManyFieldsAtLimit" }).isNotEmpty()
        assertThat(topLevelMethods.filter { it == "ManyFieldsOverLimit" }).isEmpty()
        assertThat(topLevelMethods.filter { it == "ManyLongFieldsOverLimit" }).isEmpty()

        assertThat(nestedMethods.filter { it == "NestedAtLimit" }).isNotEmpty()
        assertThat(nestedMethods.filter { it == "NestedOverLimit" }).isEmpty()
    }

    @Test
    fun `other extensions are still generated`() {
        assertThat(ManyFieldsOverLimit.getDefaultInstance().f256OrNull).isNull()
        assertThat(ManyFieldsHolder.NestedOverLimit.getDefaultInstance().f255OrNull).isNull()
    }
}
