// This test intentionally uses a wildcard import.
@file:Suppress("WildcardImport", "ktlint:standard:no-wildcard-imports")

package example.consumer

import assertk.assertThat
import assertk.assertions.isEqualTo
import example.protocol.*
import org.junit.jupiter.api.Test

/**
 * Calls a factory function with a star import from another package than the generated code.
 */
class StarImportTest {
    @Test
    fun starImport() {
        assertThat(PresenceChild(value = 1).value).isEqualTo(1)
    }
}
