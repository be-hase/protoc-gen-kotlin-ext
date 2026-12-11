package example.consumer

import assertk.assertThat
import assertk.assertions.isEqualTo
import example.protocol.NoFieldsMessage
import example.protocol.Person
import example.protocol.PersonOuterClass.Gender
import example.protocol.PersonOuterClass.Person
import example.protocol.PresenceChild
import org.junit.jupiter.api.Test

/**
 * Calls factory functions from another package than the generated code (as users do).
 */
@Suppress("RedundantExplicitType")
class FactoryImportTest {
    @Test
    fun `class not nested in the file class`() {
        // `example.protocol.PresenceChild` is both the Java class and the factory function, so one import is enough.
        val child: PresenceChild = PresenceChild(value = 1)
        assertThat(child.value).isEqualTo(1)

        // Positional arguments
        assertThat(PresenceChild(2).value).isEqualTo(2)

        // Fully qualified call
        assertThat(example.protocol.PresenceChild(value = 3).value).isEqualTo(3)
    }

    @Test
    fun `class nested in the file class`() {
        // The Java class `example.protocol.PersonOuterClass.Person` and the factory function `example.protocol.Person`
        // are imported separately.
        val person: Person = Person(
            firstName = "first",
            lastName = "last",
            middleName = null,
            gender = Gender.MALE,
            nickname = null,
            primaryAddress = null,
        )
        assertThat(person.firstName).isEqualTo("first")
    }

    @Test
    fun `message without fields`() {
        // Resolves to the factory function, not the private no-arg constructor of the Java class.
        val message: NoFieldsMessage = NoFieldsMessage()
        assertThat(message).isEqualTo(NoFieldsMessage.getDefaultInstance())
    }
}
