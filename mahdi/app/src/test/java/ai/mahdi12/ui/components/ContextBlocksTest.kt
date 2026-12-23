package ai.mahdi12.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

/** The user-message marker counts the context blocks MAHDI added to a sent prompt (a plain search, no regex). */
class ContextBlocksTest {

    @Test
    fun countsWholeExpansionTagsOnly() {
        assertEquals(0, countContextBlocks("just a prompt"))
        assertEquals(1, countContextBlocks("<mahdi-expansion command=\"\">ctx</mahdi-expansion>\nhi"))
        assertEquals(2, countContextBlocks("<mahdi-expansion>a</mahdi-expansion><mahdi-expansion>b</mahdi-expansion>"))
        // a longer tag name is another tag (as the old `\b` pattern had it); the closing tag is not counted
        assertEquals(0, countContextBlocks("<mahdi-expansions>x</mahdi-expansions>"))
        // at the very end, and before a non-word character
        assertEquals(1, countContextBlocks("text <mahdi-expansion"))
        assertEquals(1, countContextBlocks("<mahdi-expansion-v2>"))
    }
}
