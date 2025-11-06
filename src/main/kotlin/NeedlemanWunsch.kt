package org.example

/**
 * Implementation of the Needleman-Wunsch algorithm for optimal global sequence alignment.
 *
 * The Needleman-Wunsch algorithm uses dynamic programming to find the best global alignment
 * between two sequences. It's commonly used in bioinformatics for DNA, RNA, and protein
 * sequence alignment.
 *
 * Time Complexity: O(m × n) where m and n are the lengths of the two sequences
 * Space Complexity: O(m × n) for the DP matrix
 */

/**
 * Data class representing an alignment between two sequences.
 *
 * @property alignedSeq1 First sequence with gaps inserted (represented by '-')
 * @property alignedSeq2 Second sequence with gaps inserted (represented by '-')
 * @property score The alignment score
 * @property matches Number of matching positions
 * @property mismatches Number of mismatching positions
 * @property gaps Number of gap positions
 */
data class Alignment(
    val alignedSeq1: String,
    val alignedSeq2: String,
    val score: Int,
    val matches: Int,
    val mismatches: Int,
    val gaps: Int
) {
    /**
     * Calculates the identity percentage (matches / total length).
     */
    val identity: Double
        get() = if (alignedSeq1.isNotEmpty()) {
            (matches.toDouble() / alignedSeq1.length) * 100.0
        } else 0.0

    /**
     * Returns a formatted string showing the alignment with visual indicators.
     */
    fun formatAlignment(lineWidth: Int = 80): String {
        val sb = StringBuilder()

        sb.appendLine("Alignment Score: $score")
        sb.appendLine("Identity: ${"%.2f".format(identity)}% ($matches/$alignedSeq1.length)")
        sb.appendLine("Matches: $matches, Mismatches: $mismatches, Gaps: $gaps")
        sb.appendLine()

        var pos = 0
        while (pos < alignedSeq1.length) {
            val end = minOf(pos + lineWidth, alignedSeq1.length)

            sb.appendLine(alignedSeq1.substring(pos, end))

            // Build the middle line showing matches (|), mismatches (:), and gaps ( )
            val middle = StringBuilder()
            for (i in pos until end) {
                middle.append(when {
                    alignedSeq1[i] == '-' || alignedSeq2[i] == '-' -> ' '
                    alignedSeq1[i] == alignedSeq2[i] -> '|'
                    else -> ':'
                })
            }
            sb.appendLine(middle.toString())

            sb.appendLine(alignedSeq2.substring(pos, end))
            sb.appendLine()

            pos = end
        }

        return sb.toString()
    }
}

/**
 * Performs Needleman-Wunsch global sequence alignment.
 *
 * @property seq1 First sequence to align
 * @property seq2 Second sequence to align
 * @property matchScore Score for matching characters (default: 1)
 * @property mismatchPenalty Penalty for mismatching characters (default: -1)
 * @property gapPenalty Penalty for inserting a gap (default: -2)
 */
class NeedlemanWunsch(
    private val seq1: String,
    private val seq2: String,
    private val matchScore: Int = 1,
    private val mismatchPenalty: Int = -1,
    private val gapPenalty: Int = -2
) {
    private val m = seq1.length
    private val n = seq2.length

    // DP matrix storing optimal scores
    private val dpMatrix = Array(m + 1) { IntArray(n + 1) }

    /**
     * Computes the score for aligning two characters.
     *
     * @param c1 Character from first sequence
     * @param c2 Character from second sequence
     * @return Match score if characters match, mismatch penalty otherwise
     */
    private fun score(c1: Char, c2: Char): Int {
        return if (c1 == c2) matchScore else mismatchPenalty
    }

    /**
     * Fills the dynamic programming matrix using the Needleman-Wunsch recurrence.
     *
     * For each cell D[i][j], we compute:
     * D[i][j] = max(
     *     D[i-1][j-1] + score(seq1[i], seq2[j]),  // match/mismatch
     *     D[i-1][j] + gapPenalty,                  // gap in seq2
     *     D[i][j-1] + gapPenalty                   // gap in seq1
     * )
     */
    private fun fillMatrix() {
        // Initialize base cases
        // D[0][0] = 0 (already initialized)
        for (i in 1..m) {
            dpMatrix[i][0] = i * gapPenalty  // Gaps in seq2
        }
        for (j in 1..n) {
            dpMatrix[0][j] = j * gapPenalty  // Gaps in seq1
        }

        // Fill the matrix using dynamic programming
        for (i in 1..m) {
            for (j in 1..n) {
                val matchMismatch = dpMatrix[i - 1][j - 1] + score(seq1[i - 1], seq2[j - 1])
                val deleteGap = dpMatrix[i - 1][j] + gapPenalty
                val insertGap = dpMatrix[i][j - 1] + gapPenalty

                dpMatrix[i][j] = maxOf(matchMismatch, deleteGap, insertGap)
            }
        }
    }

    /**
     * Performs traceback from the bottom-right corner to reconstruct the optimal alignment.
     *
     * Starting from D[m][n], we move towards D[0][0] by following the path that
     * led to each cell's optimal score.
     *
     * @return Alignment object containing the aligned sequences and statistics
     */
    private fun traceback(): Alignment {
        val aligned1 = StringBuilder()
        val aligned2 = StringBuilder()

        var i = m
        var j = n

        var matches = 0
        var mismatches = 0
        var gaps = 0

        // Traceback from bottom-right to top-left
        while (i > 0 || j > 0) {
            when {
                // At top edge: can only move left (gap in seq1)
                i == 0 -> {
                    aligned1.append('-')
                    aligned2.append(seq2[j - 1])
                    gaps++
                    j--
                }
                // At left edge: can only move up (gap in seq2)
                j == 0 -> {
                    aligned1.append(seq1[i - 1])
                    aligned2.append('-')
                    gaps++
                    i--
                }
                // Check which direction we came from
                else -> {
                    val currentScore = dpMatrix[i][j]
                    val diagonalScore = dpMatrix[i - 1][j - 1] + score(seq1[i - 1], seq2[j - 1])
                    val upScore = dpMatrix[i - 1][j] + gapPenalty
                    val leftScore = dpMatrix[i][j - 1] + gapPenalty

                    when {
                        // Came from diagonal (match or mismatch)
                        currentScore == diagonalScore -> {
                            aligned1.append(seq1[i - 1])
                            aligned2.append(seq2[j - 1])
                            if (seq1[i - 1] == seq2[j - 1]) {
                                matches++
                            } else {
                                mismatches++
                            }
                            i--
                            j--
                        }
                        // Came from above (gap in seq2)
                        currentScore == upScore -> {
                            aligned1.append(seq1[i - 1])
                            aligned2.append('-')
                            gaps++
                            i--
                        }
                        // Came from left (gap in seq1)
                        currentScore == leftScore -> {
                            aligned1.append('-')
                            aligned2.append(seq2[j - 1])
                            gaps++
                            j--
                        }
                        else -> {
                            // Should not happen if algorithm is correct
                            throw IllegalStateException("Traceback error at ($i, $j)")
                        }
                    }
                }
            }
        }

        // Reverse the strings since we built them backwards
        val finalAligned1 = aligned1.reverse().toString()
        val finalAligned2 = aligned2.reverse().toString()

        return Alignment(
            alignedSeq1 = finalAligned1,
            alignedSeq2 = finalAligned2,
            score = dpMatrix[m][n],
            matches = matches,
            mismatches = mismatches,
            gaps = gaps
        )
    }

    /**
     * Performs the complete Needleman-Wunsch alignment.
     *
     * This is the main entry point that fills the DP matrix and performs traceback.
     *
     * @return Alignment object containing the optimal global alignment
     */
    fun align(): Alignment {
        fillMatrix()
        return traceback()
    }

    /**
     * Returns the DP matrix for visualization or debugging.
     *
     * @return A copy of the DP matrix
     */
    fun getMatrix(): Array<IntArray> {
        return dpMatrix.map { it.clone() }.toTypedArray()
    }

    /**
     * Prints the DP matrix in a formatted way.
     * Useful for debugging and understanding the algorithm.
     */
    fun printMatrix() {
        print("      ")
        for (j in 0 until n) {
            print("%4c".format(seq2[j]))
        }
        println()

        for (i in 0..m) {
            if (i == 0) {
                print("  ")
            } else {
                print("%c ".format(seq1[i - 1]))
            }

            for (j in 0..n) {
                print("%4d".format(dpMatrix[i][j]))
            }
            println()
        }
    }
}

/**
 * Helper function to perform alignment with default parameters.
 *
 * @param seq1 First sequence
 * @param seq2 Second sequence
 * @return Alignment result
 */
fun align(seq1: String, seq2: String): Alignment {
    val nw = NeedlemanWunsch(seq1, seq2)
    return nw.align()
}

/**
 * Helper function to perform alignment with custom scoring.
 *
 * @param seq1 First sequence
 * @param seq2 Second sequence
 * @param matchScore Score for matching characters
 * @param mismatchPenalty Penalty for mismatching characters
 * @param gapPenalty Penalty for gaps
 * @return Alignment result
 */
fun align(
    seq1: String,
    seq2: String,
    matchScore: Int,
    mismatchPenalty: Int,
    gapPenalty: Int
): Alignment {
    val nw = NeedlemanWunsch(seq1, seq2, matchScore, mismatchPenalty, gapPenalty)
    return nw.align()
}