package org.example

/**
 * Runner for performing Needleman-Wunsch alignment on the provided Salmonella genome sequences.
 *
 * This program aligns targetGenome with testAgainst from the Genome.kt file and produces
 * a detailed alignment report suitable for submission.
 */

/**
 * Performs alignment and prints detailed results.
 */
fun runGenomeAlignment() {
    println("╔════════════════════════════════════════════════════════════════════╗")
    println("║         Needleman-Wunsch Genome Sequence Alignment                ║")
    println("║                  Salmonella Genome Analysis                        ║")
    println("╚════════════════════════════════════════════════════════════════════╝")
    println()

    println("Sequence Information:")
    println("  Target Genome Length: ${targetGenome.length} bp")
    println("  Test Sequence Length: ${testAgainst.length} bp")
    println()

    // Use biologically relevant scoring parameters for DNA alignment
    // Match: +2 (reward strong matches)
    // Mismatch: -1 (moderate penalty for point mutations)
    // Gap: -2 (penalty for insertions/deletions)
    val matchScore = 2
    val mismatchPenalty = -1
    val gapPenalty = -2

    println("Alignment Parameters:")
    println("  Match Score: +$matchScore")
    println("  Mismatch Penalty: $mismatchPenalty")
    println("  Gap Penalty: $gapPenalty")
    println()

    println("Running Needleman-Wunsch algorithm...")
    println("(This may take a moment for long sequences)")
    println()

    val startTime = System.currentTimeMillis()
    val nw = NeedlemanWunsch(
        targetGenome,
        testAgainst,
        matchScore,
        mismatchPenalty,
        gapPenalty
    )
    val alignment = nw.align()
    val endTime = System.currentTimeMillis()

    println("Alignment completed in ${endTime - startTime} ms")
    println()

    // Print summary statistics
    println("═".repeat(70))
    println("ALIGNMENT RESULTS")
    println("═".repeat(70))
    println()
    println("Alignment Score: ${alignment.score}")
    println("Alignment Length: ${alignment.alignedSeq1.length} bp")
    println()
    println("Statistics:")
    println("  Matches:    ${alignment.matches} (${"%.2f".format(alignment.identity)}%)")
    println("  Mismatches: ${alignment.mismatches} (${"%.2f".format(alignment.mismatches.toDouble() / alignment.alignedSeq1.length * 100)}%)")
    println("  Gaps:       ${alignment.gaps} (${"%.2f".format(alignment.gaps.toDouble() / alignment.alignedSeq1.length * 100)}%)")
    println()

    // Interpretation
    println("Interpretation:")
    when {
        alignment.identity >= 90.0 -> {
            println("  ✓ Excellent match - sequences are highly similar")
            println("  ✓ Likely from the same or very closely related strains")
        }
        alignment.identity >= 70.0 -> {
            println("  ✓ Good match - sequences share significant similarity")
            println("  ✓ Likely from related regions of the genome")
        }
        alignment.identity >= 50.0 -> {
            println("  ~ Moderate match - sequences have some similarity")
            println("  ~ May represent related but diverged regions")
        }
        else -> {
            println("  ✗ Low similarity - sequences are quite different")
            println("  ✗ May represent different genes or distant homologs")
        }
    }
    println()

    // Print formatted alignment (first 500 characters as preview)
    println("═".repeat(70))
    println("ALIGNMENT VISUALIZATION (Preview)")
    println("═".repeat(70))
    println()

    val previewLength = minOf(500, alignment.alignedSeq1.length)
    println("Showing first $previewLength bp of alignment:")
    println()

    printAlignmentPreview(
        alignment.alignedSeq1.substring(0, previewLength),
        alignment.alignedSeq2.substring(0, previewLength)
    )

    if (alignment.alignedSeq1.length > previewLength) {
        println("... (alignment continues for ${alignment.alignedSeq1.length - previewLength} more bp)")
        println()
    }

    // Save full alignment to file (simulation - just print statement)
    println("═".repeat(70))
    println("FULL ALIGNMENT")
    println("═".repeat(70))
    println()
    println(alignment.formatAlignment(80))

    // Additional analysis
    analyzeAlignment(alignment)
}

/**
 * Prints a preview of the alignment with visual indicators.
 */
fun printAlignmentPreview(seq1: String, seq2: String, lineWidth: Int = 70) {
    var pos = 0
    while (pos < seq1.length) {
        val end = minOf(pos + lineWidth, seq1.length)

        // Print position marker
        println("Position ${pos + 1}:")

        // Print first sequence
        println("Target:  ${seq1.substring(pos, end)}")

        // Print match indicators
        val indicators = StringBuilder("         ")
        for (i in pos until end) {
            indicators.append(when {
                seq1[i] == '-' || seq2[i] == '-' -> ' '
                seq1[i] == seq2[i] -> '|'
                else -> '.'
            })
        }
        println(indicators.toString())

        // Print second sequence
        println("Test:    ${seq2.substring(pos, end)}")
        println()

        pos = end
    }
}

/**
 * Performs additional analysis on the alignment.
 */
fun analyzeAlignment(alignment: Alignment) {
    println("═".repeat(70))
    println("DETAILED ANALYSIS")
    println("═".repeat(70))
    println()

    // Find longest continuous match
    var currentRun = 0
    var longestRun = 0
    var longestRunStart = 0
    var currentRunStart = 0

    for (i in alignment.alignedSeq1.indices) {
        if (alignment.alignedSeq1[i] == alignment.alignedSeq2[i] &&
            alignment.alignedSeq1[i] != '-') {
            if (currentRun == 0) {
                currentRunStart = i
            }
            currentRun++
            if (currentRun > longestRun) {
                longestRun = currentRun
                longestRunStart = currentRunStart
            }
        } else {
            currentRun = 0
        }
    }

    println("Longest Perfect Match:")
    println("  Length: $longestRun bp")
    println("  Position: $longestRunStart to ${longestRunStart + longestRun}")
    if (longestRun > 0) {
        val matchSeq = alignment.alignedSeq1.substring(
            longestRunStart,
            minOf(longestRunStart + longestRun, longestRunStart + 50)
        )
        println("  Sequence: $matchSeq${if (longestRun > 50) "..." else ""}")
    }
    println()

    // Gap analysis
    val gapsInTarget = alignment.alignedSeq1.count { it == '-' }
    val gapsInTest = alignment.alignedSeq2.count { it == '-' }

    println("Gap Distribution:")
    println("  Gaps in Target: $gapsInTarget")
    println("  Gaps in Test:   $gapsInTest")
    println("  Total Gaps:     ${alignment.gaps}")
    println()

    // Base composition in matched regions
    val matchedBases = mutableMapOf('A' to 0, 'T' to 0, 'G' to 0, 'C' to 0)
    for (i in alignment.alignedSeq1.indices) {
        if (alignment.alignedSeq1[i] == alignment.alignedSeq2[i] &&
            alignment.alignedSeq1[i] != '-') {
            val base = alignment.alignedSeq1[i]
            matchedBases[base] = matchedBases.getOrDefault(base, 0) + 1
        }
    }

    println("Base Composition in Matched Regions:")
    println("  A: ${matchedBases['A']} (${"%.1f".format(matchedBases['A']!!.toDouble() / alignment.matches * 100)}%)")
    println("  T: ${matchedBases['T']} (${"%.1f".format(matchedBases['T']!!.toDouble() / alignment.matches * 100)}%)")
    println("  G: ${matchedBases['G']} (${"%.1f".format(matchedBases['G']!!.toDouble() / alignment.matches * 100)}%)")
    println("  C: ${matchedBases['C']} (${"%.1f".format(matchedBases['C']!!.toDouble() / alignment.matches * 100)}%)")
    println()

    // GC content
    val gcCount = matchedBases['G']!! + matchedBases['C']!!
    val gcContent = if (alignment.matches > 0) {
        (gcCount.toDouble() / alignment.matches * 100)
    } else 0.0

    println("GC Content in Matched Regions: ${"%.2f".format(gcContent)}%")
    println()
}

/**
 * Validates that the genome snippets are contained as expected.
 */
fun validateGenomeContainment() {
    println("═".repeat(70))
    println("GENOME CONTAINMENT VALIDATION")
    println("═".repeat(70))
    println()

    // Check if genomeSnippet is in targetGenome
    val snippetInTarget = targetGenome.contains(genomeSnippet)
    println("genomeSnippet in targetGenome: ${if (snippetInTarget) "✓ YES" else "✗ NO"}")

    if (snippetInTarget) {
        val index = targetGenome.indexOf(genomeSnippet)
        println("  Position: $index to ${index + genomeSnippet.length}")
        println("  Verification: Perfect substring match confirmed")
    }
    println()
}

/**
 * Main entry point.
 */
fun main() {
    // First validate the genome containment as mentioned in the instructions
    validateGenomeContainment()

    // Then perform the alignment
    runGenomeAlignment()
}