package org.example

import kotlin.compareTo
import kotlin.text.format

/**
 * Benchmark runner for comparing standard matrix multiplication vs Strassen's algorithm.
 *
 * This program performs two types of analysis:
 * 1. Direct comparison of standard vs Strassen multiplication across various matrix sizes
 * 2. Hybrid threshold optimization to find the best crossover point
 */

/**
 * Data class to store benchmark results for a single run.
 */
data class BenchmarkResult(
    val size: Int,
    val standardTimeMs: Double,
    val strassenTimeMs: Double,
    val threshold: Int? = null
) {
    val speedup: Double
        get() = standardTimeMs / strassenTimeMs
}

/**
 * Measures the execution time of a matrix multiplication operation.
 *
 * @param a First matrix
 * @param b Second matrix
 * @param operation The multiplication function to benchmark
 * @param warmupRuns Number of warmup iterations before timing
 * @param timedRuns Number of timed iterations
 * @return Average execution time in milliseconds
 */
fun benchmarkMultiplication(
    a: Matrix,
    b: Matrix,
    operation: (Matrix, Matrix) -> Matrix?,
    warmupRuns: Int = 2,
    timedRuns: Int = 5
): Double {
    // Warmup phase to let JIT compiler optimize
    repeat(warmupRuns) {
        operation(a, b)
    }

    // Timed phase
    val times = mutableListOf<Long>()
    repeat(timedRuns) {
        val start = System.nanoTime()
        operation(a, b)
        val end = System.nanoTime()
        times.add(end - start)
    }

    // Return average time in milliseconds
    return times.average() / 1_000_000.0
}

/**
 * Compares standard and Strassen multiplication for a given matrix size.
 *
 * @param size The dimension of the square matrices
 * @param threshold The threshold for Strassen's hybrid approach
 * @return BenchmarkResult containing timing information
 */
fun compareMethods(size: Int, threshold: Int = 64): BenchmarkResult {
    println("Testing size $size...")

    val a = Matrix.random(size)
    val b = Matrix.random(size)

    val standardTime = benchmarkMultiplication(a, b, { x, y -> x.multiply(y) })
    val strassenTime = benchmarkMultiplication(a, b, { x, y -> x.strassenMultiply(y, threshold) })

    return BenchmarkResult(size, standardTime, strassenTime, threshold)
}

/**
 * Finds the optimal threshold for switching from Strassen to standard multiplication.
 *
 * Tests various thresholds on a fixed matrix size to determine which gives best performance.
 *
 * @param testSize The size of matrices to use for threshold testing
 * @param thresholds List of threshold values to test
 * @return Pair of (optimal threshold, execution time)
 */
fun findOptimalThreshold(testSize: Int = 512, thresholds: List<Int>): Pair<Int, Double> {
    println("\n=== Finding Optimal Threshold (test size: $testSize) ===")
    println("%-12s %12s".format("Threshold", "Time (ms)"))
    println("-".repeat(26))

    val a = Matrix.random(testSize)
    val b = Matrix.random(testSize)

    var bestThreshold = thresholds.first()
    var bestTime = Double.MAX_VALUE

    for (threshold in thresholds) {
        val time = benchmarkMultiplication(
            a, b,
            { x, y -> x.strassenMultiply(y, threshold) },
            warmupRuns = 1,
            timedRuns = 3
        )

        println("%-12d %12.2f".format(threshold, time))

        if (time.compareTo(bestTime) < 0) {
            bestTime = time
            bestThreshold = threshold
        }
    }

    println("\nOptimal threshold: $bestThreshold (${bestTime.format(2)} ms)")
    return Pair(bestThreshold, bestTime)
}

/**
 * Runs a comprehensive benchmark suite comparing standard and Strassen multiplication.
 */
fun runBenchmarkSuite() {
    println("=== Matrix Multiplication Benchmark Suite ===\n")

    // Test sizes: small to large
    val sizes = listOf(32, 64, 128, 256, 512, 1024)
    val results = mutableListOf<BenchmarkResult>()

    println("=== Performance Comparison ===")
    println("%-8s %15s %15s %12s".format("Size", "Standard (ms)", "Strassen (ms)", "Speedup"))
    println("-".repeat(52))

    for (size in sizes) {
        val result = compareMethods(size)
        results.add(result)

        println("%-8d %15.2f %15.2f %12.2fx".format(
            result.size,
            result.standardTimeMs,
            result.strassenTimeMs,
            result.speedup
        ))
    }

    // Find optimal threshold
    val thresholds = listOf(16, 32, 64, 128, 256)
    val (optimalThreshold, _) = findOptimalThreshold(512, thresholds)

    // Re-test with optimal threshold
    println("\n=== Performance with Optimal Threshold ($optimalThreshold) ===")
    println("%-8s %15s %15s %12s".format("Size", "Standard (ms)", "Strassen (ms)", "Speedup"))
    println("-".repeat(52))

    for (size in sizes) {
        val result = compareMethods(size, optimalThreshold)
        println("%-8d %15.2f %15.2f %12.2fx".format(
            result.size,
            result.standardTimeMs,
            result.strassenTimeMs,
            result.speedup
        ))
    }

    // Analysis
    println("\n=== Analysis ===")
    println("Observations:")
    println("1. Strassen's algorithm has overhead from recursion and extra additions")
    println("2. For small matrices, standard multiplication is typically faster")
    println("3. For large matrices, Strassen's O(n^2.807) complexity advantage emerges")
    println("4. The optimal threshold balances these trade-offs")
    println("5. Recommended threshold: $optimalThreshold (based on this hardware)")
}

/**
 * Helper extension function for formatting doubles.
 */
fun Double.format(decimals: Int): String = "%.${decimals}f".format(this)

/**
 * Main function to run benchmarks.
 */
fun main() {
    runBenchmarkSuite()
}