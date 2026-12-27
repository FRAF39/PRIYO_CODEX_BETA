package ai.pskcodx.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

/** The user-message marker counts the context blocks PRIYO CODEX added to a sent prompt (a plain search, no regex). */
class ContextBlocksTest {

    @Test
    fun countsWholeExpansionTagsOnly() {
        assertEquals(0, countContextBlocks("just a prompt"))
        assertEquals(1, countContextBlocks("<pskcodx-expansion command=\"\">ctx</pskcodx-expansion>\nhi"))
        assertEquals(2, countContextBlocks("<pskcodx-expansion>a</pskcodx-expansion><pskcodx-expansion>b</pskcodx-expansion>"))
        // a longer tag name is another tag (as the old `\b` pattern had it); the closing tag is not counted
        assertEquals(0, countContextBlocks("<pskcodx-expansions>x</pskcodx-expansions>"))
        // at the very end, and before a non-word character
        assertEquals(1, countContextBlocks("text <pskcodx-expansion"))
        assertEquals(1, countContextBlocks("<pskcodx-expansion-v2>"))
    }
}
