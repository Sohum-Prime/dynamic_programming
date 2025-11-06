package org.example

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Test suite for the Needleman-Wunsch algorithm implementation.
 */
class NeedlemanWunschTest {

    @Test
    fun `test simple exact match`() {
        val seq1 = "ACGT"
        val seq2 = "ACGT"

        val alignment = align(seq1, seq2)

        assertEquals("ACGT", alignment.alignedSeq1)
        assertEquals("ACGT", alignment.alignedSeq2)
        assertEquals(4, alignment.matches)
        assertEquals(0, alignment.mismatches)
        assertEquals(0, alignment.gaps)
        assertEquals(4, alignment.score)  // 4 matches * 1
    }

    @Test
    fun `test single mismatch`() {
        val seq1 = "ACGT"
        val seq2 = "ACCT"

        val alignment = align(seq1, seq2)

        assertEquals("ACGT", alignment.alignedSeq1)
        assertEquals("ACCT", alignment.alignedSeq2)
        assertEquals(3, alignment.matches)
        assertEquals(1, alignment.mismatches)
        assertEquals(0, alignment.gaps)
        assertEquals(2, alignment.score)  // 3*1 + 1*(-1) = 2
    }

    @Test
    fun `test single insertion`() {
        val seq1 = "ACGT"
        val seq2 = "ACT"

        val alignment = align(seq1, seq2)

        // Should have one gap in seq2
        assertEquals(1, alignment.gaps)
        assertEquals(3, alignment.matches)
        assertEquals(4, alignment.alignedSeq1.length)
        assertEquals(4, alignment.alignedSeq2.length)
    }

    @Test
    fun `test single deletion`() {
        val seq1 = "ACT"
        val seq2 = "ACGT"

        val alignment = align(seq1, seq2)

        // Should have one gap in seq1
        assertEquals(1, alignment.gaps)
        assertEquals(3, alignment.matches)
        assertEquals(4, alignment.alignedSeq1.length)
        assertEquals(4, alignment.alignedSeq2.length)
    }

    @Test
    fun `test empty sequences`() {
        val seq1 = ""
        val seq2 = ""

        val alignment = align(seq1, seq2)

        assertEquals("", alignment.alignedSeq1)
        assertEquals("", alignment.alignedSeq2)
        assertEquals(0, alignment.score)
    }

    @Test
    fun `test one empty sequence`() {
        val seq1 = "ACGT"
        val seq2 = ""

        val alignment = align(seq1, seq2)

        assertEquals(4, alignment.gaps)
        assertEquals(0, alignment.matches)
        assertEquals(-8, alignment.score)  // 4 gaps * -2
    }

    @Test
    fun `test known alignment example`() {
        val seq1 = "GATTACA"
        val seq2 = "GCATGCU"

        val alignment = align(seq1, seq2)

        // Verify alignment length is consistent
        assertEquals(alignment.alignedSeq1.length, alignment.alignedSeq2.length)

        // Verify statistics sum correctly
        assertEquals(
            alignment.alignedSeq1.length,
            alignment.matches + alignment.mismatches + alignment.gaps
        )

        // Verify no gaps in both sequences at same position
        for (i in alignment.alignedSeq1.indices) {
            assertFalse(
                alignment.alignedSeq1[i] == '-' && alignment.alignedSeq2[i] == '-',
                "Both sequences cannot have gap at position $i"
            )
        }
    }

    @Test
    fun `test custom scoring parameters`() {
        val seq1 = "ACT"
        val seq2 = "ACT"

        // Higher match score
        val alignment = align(seq1, seq2, matchScore = 5, mismatchPenalty = -1, gapPenalty = -2)

        assertEquals(15, alignment.score)  // 3 matches * 5
        assertEquals(3, alignment.matches)
    }

    @Test
    fun `test alignment with multiple gaps`() {
        val seq1 = "AGTACGCA"
        val seq2 = "TATGC"

        val alignment = align(seq1, seq2)

        // Both sequences should have same length after alignment
        assertEquals(alignment.alignedSeq1.length, alignment.alignedSeq2.length)

        // Should have some gaps
        assertTrue(alignment.gaps > 0)

        // Verify score calculation
        val expectedScore = alignment.matches * 1 +
                alignment.mismatches * (-1) +
                alignment.gaps * (-2)
        assertEquals(expectedScore, alignment.score)
    }

    @Test
    fun `test DNA sequences with common subsequence`() {
        val seq1 = "TGGCGACAACCG"
        val seq2 = "TGGCCACCACGA"

        val alignment = align(seq1, seq2)

        // Should find common subsequences
        assertTrue(alignment.matches > 0)

        // Alignment should be valid
        assertEquals(alignment.alignedSeq1.length, alignment.alignedSeq2.length)
    }

    @Test
    fun `test identical long sequences`() {
        val seq = "A".repeat(100)

        val alignment = align(seq, seq)

        assertEquals(100, alignment.matches)
        assertEquals(0, alignment.mismatches)
        assertEquals(0, alignment.gaps)
        assertEquals(100, alignment.score)
    }

    @Test
    fun `test completely different sequences`() {
        val seq1 = "AAAA"
        val seq2 = "TTTT"

        val alignment = align(seq1, seq2)

        assertEquals(0, alignment.matches)
        assertEquals(4, alignment.mismatches)
        assertEquals(0, alignment.gaps)
        assertEquals(-4, alignment.score)  // 4 mismatches * -1
    }

    @Test
    fun `test alignment format contains all sequences`() {
        val seq1 = "ACGT"
        val seq2 = "ACCT"

        val alignment = align(seq1, seq2)
        val formatted = alignment.formatAlignment()

        // Formatted output should contain aligned sequences
        assertTrue(formatted.contains("ACGT"))
        assertTrue(formatted.contains("ACCT"))
        assertTrue(formatted.contains("Score"))
    }

    @Test
    fun `test identity percentage calculation`() {
        val seq1 = "ACGT"
        val seq2 = "ACGT"

        val alignment = align(seq1, seq2)

        assertEquals(100.0, alignment.identity, 0.01)
    }

    @Test
    fun `test identity percentage with mismatches`() {
        val seq1 = "ACGT"
        val seq2 = "ACCT"

        val alignment = align(seq1, seq2)

        assertEquals(75.0, alignment.identity, 0.01)  // 3 out of 4 match
    }

    @Test
    fun `test matrix initialization`() {
        val seq1 = "ACG"
        val seq2 = "ACT"

        val nw = NeedlemanWunsch(seq1, seq2)
        nw.align()

        val matrix = nw.getMatrix()

        // Check dimensions
        assertEquals(4, matrix.size)  // m + 1
        assertEquals(4, matrix[0].size)  // n + 1

        // Check base cases
        assertEquals(0, matrix[0][0])
        assertEquals(-2, matrix[1][0])  // 1 gap
        assertEquals(-4, matrix[2][0])  // 2 gaps
    }

    @Test
    fun `test score consistency`() {
        val seq1 = "ACGTACGT"
        val seq2 = "ACCTACCT"

        val alignment = align(seq1, seq2)

        // Manually calculate expected score
        val expectedScore = alignment.matches * 1 +
                alignment.mismatches * (-1) +
                alignment.gaps * (-2)

        assertEquals(expectedScore, alignment.score)
    }

    @Test
    fun `test alignment preserves sequence order`() {
        val seq1 = "ABCDEF"
        val seq2 = "ACDEFF"

        val alignment = align(seq1, seq2)

        // Remove gaps and verify original sequences
        val seq1WithoutGaps = alignment.alignedSeq1.replace("-", "")
        val seq2WithoutGaps = alignment.alignedSeq2.replace("-", "")

        assertEquals(seq1, seq1WithoutGaps)
        assertEquals(seq2, seq2WithoutGaps)
    }

    @Test
    fun `test no double gaps at same position`() {
        val seq1 = "ACGTACGT"
        val seq2 = "ACCTACCT"

        val alignment = align(seq1, seq2)

        // Check that we never have gaps in both sequences at the same position
        for (i in alignment.alignedSeq1.indices) {
            assertFalse(
                alignment.alignedSeq1[i] == '-' && alignment.alignedSeq2[i] == '-',
                "Both sequences have gap at position $i"
            )
        }
    }

    @Test
    fun `test medium length DNA sequences`() {
        val seq1 = "TGGCGACAACCGTAGCGGAATATTTTCGCGACCAGGGAAA"
        val seq2 = "TGGCCACCACGATAGCAGAATTTTTTCGCGATAATGGAAAG"

        val alignment = align(seq1, seq2)

        // Should have reasonable identity
        assertTrue(alignment.identity > 50.0)

        // Both aligned sequences should have same length
        assertEquals(alignment.alignedSeq1.length, alignment.alignedSeq2.length)

        // Score should be reasonable (more matches than mismatches/gaps)
        assertTrue(alignment.score > 0)
    }
}