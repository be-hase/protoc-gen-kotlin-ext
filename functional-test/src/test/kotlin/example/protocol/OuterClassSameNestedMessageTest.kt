package example.protocol

import assertk.assertThat
import assertk.assertions.isNull
import example.protocol.OuterClassSameNestedMessageOuterClass.OuterClassSameNestedMessageEnclosing
import example.protocol.OuterClassSameNestedMessageOuterClass.OuterClassSameNestedMessageEnclosing.OuterClassSameNestedMessage
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class OuterClassSameNestedMessageTest {
    @Test
    fun compileCheck() {
        // If there is a nested class with the same name as the outer class, it will be named {OuterClassName}OuterClass.

        val enclosing: OuterClassSameNestedMessageEnclosing = OuterClassSameNestedMessageEnclosing(null, null)
        assertThat(enclosing.nameOrNull).isNull()
        assertThat(enclosing.nestedOrNull).isNull()
    }
}
