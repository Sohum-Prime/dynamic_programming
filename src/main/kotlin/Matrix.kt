package org.example

/**
 * A square matrix class optimized for divide-and-conquer algorithms like Strassen's.
 *
 * This implementation uses row-major ordering for efficient memory access and cache performance.
 * The underlying data is stored as a linear DoubleArray where element (i,j) is located at
 * index i*n + j.
 *
 * @property n The dimension of the square matrix (n × n)
 * @property data The underlying storage in row-major order
 */
class Matrix(val n: Int) {
    private val data: DoubleArray = DoubleArray(n * n)

    /**
     * Creates a matrix from a 2D array.
     *
     * @param values A 2D array of values. Must be square (same number of rows and columns).
     * @throws IllegalArgumentException if the input is not square
     */
    constructor(values: Array<DoubleArray>) : this(values.size) {
        require(values.all { it.size == n }) { "Matrix must be square" }
        for (i in 0 until n) {
            for (j in 0 until n) {
                this[i, j] = values[i][j]
            }
        }
    }

    /**
     * Gets the value at the specified row and column.
     *
     * @param row The row index (0-based)
     * @param col The column index (0-based)
     * @return The value at position (row, col)
     */
    operator fun get(row: Int, col: Int): Double {
        require(row in 0 until n && col in 0 until n) {
            "Index out of bounds: ($row, $col) for matrix of size $n"
        }
        return data[row * n + col]
    }

    /**
     * Sets the value at the specified row and column.
     *
     * @param row The row index (0-based)
     * @param col The column index (0-based)
     * @param value The value to set
     */
    operator fun set(row: Int, col: Int, value: Double) {
        require(row in 0 until n && col in 0 until n) {
            "Index out of bounds: ($row, $col) for matrix of size $n"
        }
        data[row * n + col] = value
    }

    /**
     * Adds two matrices element-wise.
     *
     * @param other The matrix to add
     * @return A new matrix containing the sum
     * @throws IllegalArgumentException if matrices have different dimensions
     */
    operator fun plus(other: Matrix): Matrix {
        require(n == other.n) { "Matrix dimensions must match for addition" }
        val result = Matrix(n)
        for (i in 0 until n * n) {
            result.data[i] = this.data[i] + other.data[i]
        }
        return result
    }

    /**
     * Subtracts another matrix from this matrix element-wise.
     *
     * @param other The matrix to subtract
     * @return A new matrix containing the difference
     * @throws IllegalArgumentException if matrices have different dimensions
     */
    operator fun minus(other: Matrix): Matrix {
        require(n == other.n) { "Matrix dimensions must match for subtraction" }
        val result = Matrix(n)
        for (i in 0 until n * n) {
            result.data[i] = this.data[i] - other.data[i]
        }
        return result
    }

    /**
     * Divides this matrix into four equal submatrices (quadrants).
     * This is a critical operation for Strassen's algorithm.
     *
     * The matrix is divided as follows:
     * ```
     * | topLeft     topRight    |
     * | bottomLeft  bottomRight |
     * ```
     *
     * @return A Quadrants object containing the four n/2 × n/2 submatrices
     * @throws IllegalArgumentException if n is not even
     */
    fun subdivide(): Quadrants {
        require(n % 2 == 0) { "Matrix dimension must be even for subdivision" }
        val half = n / 2

        val topLeft = Matrix(half)
        val topRight = Matrix(half)
        val bottomLeft = Matrix(half)
        val bottomRight = Matrix(half)

        // Copy data into the four quadrants
        for (i in 0 until half) {
            for (j in 0 until half) {
                topLeft[i, j] = this[i, j]
                topRight[i, j] = this[i, j + half]
                bottomLeft[i, j] = this[i + half, j]
                bottomRight[i, j] = this[i + half, j + half]
            }
        }

        return Quadrants(topLeft, topRight, bottomLeft, bottomRight)
    }

    /**
     * Creates a copy of this matrix.
     *
     * @return A new matrix with the same values
     */
    fun copy(): Matrix {
        val result = Matrix(n)
        data.copyInto(result.data)
        return result
    }

    /**
     * Checks if this matrix equals another matrix (within a small tolerance for floating point comparison).
     *
     * @param other The object to compare with
     * @return true if the matrices are equal, false otherwise
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Matrix) return false
        if (n != other.n) return false

        // Use a small epsilon for floating point comparison
        val epsilon = 1e-10
        for (i in 0 until n * n) {
            if (kotlin.math.abs(data[i] - other.data[i]) > epsilon) {
                return false
            }
        }
        return true
    }

    override fun hashCode(): Int {
        var result = n
        result = 31 * result + data.contentHashCode()
        return result
    }

    /**
     * Returns a string representation of the matrix.
     *
     * @return A formatted string showing the matrix contents
     */
    override fun toString(): String {
        val sb = StringBuilder()
        for (i in 0 until n) {
            sb.append("[ ")
            for (j in 0 until n) {
                sb.append(String.format("%8.3f ", this[i, j]))
            }
            sb.append("]\n")
        }
        return sb.toString()
    }

    /**
     * Data class to hold the four quadrants of a subdivided matrix.
     *
     * @property topLeft The top-left quadrant
     * @property topRight The top-right quadrant
     * @property bottomLeft The bottom-left quadrant
     * @property bottomRight The bottom-right quadrant
     */
    data class Quadrants(
        val topLeft: Matrix,
        val topRight: Matrix,
        val bottomLeft: Matrix,
        val bottomRight: Matrix
    )

    /**
     * Multiplies this matrix by another matrix using standard algorithm.
     * Uses the traditional O(n³) matrix multiplication algorithm.
     *
     * @param other The matrix to multiply with
     * @return The product matrix, or null if dimensions are incompatible
     */
    fun multiply(other: Matrix): Matrix? {
        if (this.n != other.n) return null

        val result = Matrix(n)

        // Standard matrix multiplication: C[i,j] = sum over k of A[i,k] * B[k,j]
        for (i in 0 until n) {
            for (j in 0 until n) {
                var sum = 0.0
                for (k in 0 until n) {
                    sum += this[i, k] * other[k, j]
                }
                result[i, j] = sum
            }
        }

        return result
    }

    /**
     * Multiplies this matrix by another matrix using Strassen's algorithm.
     *
     * Strassen's algorithm reduces the number of recursive multiplications from 8 to 7,
     * achieving O(n^2.807) complexity instead of O(n³). For small matrices, the overhead
     * of recursion makes it slower than standard multiplication, so we use a hybrid approach.
     *
     * @param other The matrix to multiply with
     * @param threshold The size below which to use standard multiplication (default: 64)
     * @return The product matrix, or null if dimensions are incompatible
     */
    fun strassenMultiply(other: Matrix, threshold: Int = 64): Matrix? {
        if (this.n != other.n) return null

        // Use standard multiplication for small matrices
        if (n <= threshold) {
            return multiply(other)
        }

        // Strassen's algorithm requires even dimensions
        // For odd dimensions, pad to next even size
        if (n % 2 != 0) {
            val paddedSize = n + 1
            val paddedA = Matrix(paddedSize)
            val paddedB = Matrix(paddedSize)

            // Copy original matrices into padded versions
            for (i in 0 until n) {
                for (j in 0 until n) {
                    paddedA[i, j] = this[i, j]
                    paddedB[i, j] = other[i, j]
                }
            }

            // Multiply padded matrices
            val paddedResult = paddedA.strassenMultiplyInternal(paddedB, threshold)

            // Extract the n×n result
            val result = Matrix(n)
            for (i in 0 until n) {
                for (j in 0 until n) {
                    result[i, j] = paddedResult[i, j]
                }
            }
            return result
        }

        return strassenMultiplyInternal(other, threshold)
    }

    /**
     * Internal implementation of Strassen's algorithm.
     * Assumes matrices are square and have even dimensions.
     */
    private fun strassenMultiplyInternal(other: Matrix, threshold: Int): Matrix {
        // Base case: use standard multiplication for small matrices
        if (n <= threshold) {
            return multiply(other)!!
        }

        // Subdivide both matrices into quadrants
        val a = this.subdivide()
        val b = other.subdivide()

        // Compute the 7 Strassen products
        // M1 = (A11 + A22) * (B11 + B22)
        val m1 = (a.topLeft + a.bottomRight).strassenMultiplyInternal(
            b.topLeft + b.bottomRight, threshold
        )

        // M2 = (A21 + A22) * B11
        val m2 = (a.bottomLeft + a.bottomRight).strassenMultiplyInternal(
            b.topLeft, threshold
        )

        // M3 = A11 * (B12 - B22)
        val m3 = a.topLeft.strassenMultiplyInternal(
            b.topRight - b.bottomRight, threshold
        )

        // M4 = A22 * (B21 - B11)
        val m4 = a.bottomRight.strassenMultiplyInternal(
            b.bottomLeft - b.topLeft, threshold
        )

        // M5 = (A11 + A12) * B22
        val m5 = (a.topLeft + a.topRight).strassenMultiplyInternal(
            b.bottomRight, threshold
        )

        // M6 = (A21 - A11) * (B11 + B12)
        val m6 = (a.bottomLeft - a.topLeft).strassenMultiplyInternal(
            b.topLeft + b.topRight, threshold
        )

        // M7 = (A12 - A22) * (B21 + B22)
        val m7 = (a.topRight - a.bottomRight).strassenMultiplyInternal(
            b.bottomLeft + b.bottomRight, threshold
        )

        // Combine the products to get the four quadrants of the result
        // C11 = M1 + M4 - M5 + M7
        val c11 = m1 + m4 - m5 + m7

        // C12 = M3 + M5
        val c12 = m3 + m5

        // C21 = M2 + M4
        val c21 = m2 + m4

        // C22 = M1 - M2 + M3 + M6
        val c22 = m1 - m2 + m3 + m6

        // Combine quadrants into final result
        return combine(Quadrants(c11, c12, c21, c22))
    }

    /**
     * Operator overload for matrix multiplication using standard algorithm.
     *
     * @param other The matrix to multiply with
     * @return The product matrix
     * @throws IllegalArgumentException if dimensions are incompatible
     */
    operator fun times(other: Matrix): Matrix {
        return multiply(other) ?: throw IllegalArgumentException(
            "Matrix dimensions incompatible for multiplication"
        )
    }

    companion object {
        /**
         * Creates an identity matrix of size n × n.
         *
         * @param n The dimension of the identity matrix
         * @return An identity matrix with 1s on the diagonal and 0s elsewhere
         */
        fun identity(n: Int): Matrix {
            val result = Matrix(n)
            for (i in 0 until n) {
                result[i, i] = 1.0
            }
            return result
        }

        /**
         * Creates a matrix filled with zeros.
         *
         * @param n The dimension of the zero matrix
         * @return A matrix with all elements set to 0
         */
        fun zeros(n: Int): Matrix {
            return Matrix(n)
        }

        /**
         * Creates a random matrix with values between 0 and 1.
         *
         * @param n The dimension of the matrix
         * @return A matrix filled with random values
         */
        fun random(n: Int): Matrix {
            val result = Matrix(n)
            for (i in 0 until n) {
                for (j in 0 until n) {
                    result[i, j] = Math.random()
                }
            }
            return result
        }

        /**
         * Combines four quadrants into a single matrix.
         * This is the inverse operation of subdivide().
         *
         * @param quadrants The four submatrices to combine
         * @return A matrix of size 2k × 2k where k is the size of each quadrant
         */
        fun combine(quadrants: Quadrants): Matrix {
            val half = quadrants.topLeft.n
            require(quadrants.topRight.n == half &&
                    quadrants.bottomLeft.n == half &&
                    quadrants.bottomRight.n == half) {
                "All quadrants must have the same size"
            }

            val n = half * 2
            val result = Matrix(n)

            // Copy each quadrant into the result matrix
            for (i in 0 until half) {
                for (j in 0 until half) {
                    result[i, j] = quadrants.topLeft[i, j]
                    result[i, j + half] = quadrants.topRight[i, j]
                    result[i + half, j] = quadrants.bottomLeft[i, j]
                    result[i + half, j + half] = quadrants.bottomRight[i, j]
                }
            }

            return result
        }
    }
}