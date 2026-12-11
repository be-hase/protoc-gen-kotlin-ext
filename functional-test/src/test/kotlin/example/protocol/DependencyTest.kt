package example.protocol

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import example.protocol.dependency.DependencyMessage
import example.protocol.dependency.DependencyMessageExtensions
import example.protocol.dependency.DependencyTypes.DependencyEnum
import example.protocol.dependency.DependencyTypes.DependencyMessage
import org.junit.jupiter.api.Test

@Suppress("RedundantExplicitType")
class DependencyTest {
    @Test
    fun `types of another file in a different Java package`() {
        val user: DependencyUser = DependencyUser(
            message = DependencyMessage(value = "message"),
            nested = DependencyMessageExtensions.Nested(value = "nested"),
            nestedEnum = DependencyMessage.NestedEnum.NESTED_ENUM_A,
            enumValue = DependencyEnum.DEPENDENCY_ENUM_A,
            nestedListList = listOf(DependencyMessageExtensions.Nested(value = "nested")),
            enumMapMap = mapOf("key" to DependencyEnum.DEPENDENCY_ENUM_A),
        )
        assertThat(user.nestedEnumOrNull).isEqualTo(DependencyMessage.NestedEnum.NESTED_ENUM_A)
        assertThat(user.enumValueOrNull).isEqualTo(DependencyEnum.DEPENDENCY_ENUM_A)

        val empty: DependencyUser = DependencyUser(
            message = null,
            nested = null,
            nestedEnum = null,
            enumValue = null,
            nestedListList = listOf(),
            enumMapMap = mapOf(),
        )
        assertThat(empty.enumValueOrNull).isNull()
    }
}
