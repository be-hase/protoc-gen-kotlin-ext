package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import example.protocol.FileNameRules_.FileNameRulesMessage
import example.protocol.ParameterShadowsOuterClass.ParameterShadowNested
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class NamingEdgeCaseTest {
    @Test
    fun `factory parameter with the same name as the message class`() {
        val message: ParameterShadow = ParameterShadow(ParameterShadow = "a")
        assertThat(message.ParameterShadowOrNull).isEqualTo("a")

        val nested: ParameterShadow.NestedShadow = ParameterShadowExtensions.NestedShadow(NestedShadow = "b")
        assertThat(nested.NestedShadowOrNull).isEqualTo("b")

        val nestedInFileClass: ParameterShadowNested = ParameterShadowNested(ParameterShadowNested = "c")
        assertThat(nestedInFileClass.ParameterShadowNestedOrNull).isEqualTo("c")

        val packageShadow: ParameterShadowPackage = ParameterShadowPackage(ParameterShadowPackage = "d", example = "e")
        assertThat(packageShadow.exampleOrNull).isEqualTo("e")

        // The alias avoids the class name `_ParameterShadowAlias`.
        val aliasShadow: ParameterShadowAlias = ParameterShadowAlias(
            ParameterShadowAlias = "f",
            other = _ParameterShadowAlias(value = "g"),
        )
        assertThat(aliasShadow.other.value).isEqualTo("g")
    }

    @Test
    fun `file class name follows protoc-gen-java rules`() {
        val message: FileNameRulesMessage = FileNameRulesMessage(value = "a")
        assertThat(message.valueOrNull).isEqualTo("a")
    }
}
