package org.example

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

/**
 * Test suite for the Matrix class.
 * Tests basic operations, subdivision, and edge cases.
 */
class MatrixTest {

    @Test
    fun `test matrix creation with size`() {
        val matrix = Matrix(3)
        assertEquals(3, matrix.n)

        // All elements should be initialized to 0
        for (i in 0 until 3) {
            for (j in 0 until 3) {
                assertEquals(0.0, matrix[i, j], 1e-10)
            }
        }
    }

    @Test
    fun `test matrix creation from 2D array`() {
        val values = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0),
            doubleArrayOf(7.0, 8.0, 9.0)
        )
        val matrix = Matrix(values)

        assertEquals(3, matrix.n)
        assertEquals(1.0, matrix[0, 0])
        assertEquals(5.0, matrix[1, 1])
        assertEquals(9.0, matrix[2, 2])
        assertEquals(6.0, matrix[1, 2])
    }

    @Test
    fun `test matrix creation from non-square array throws exception`() {
        val nonSquare = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0)
        )

        assertThrows<IllegalArgumentException> {
            Matrix(nonSquare)
        }
    }

    @Test
    fun `test get and set operations`() {
        val matrix = Matrix(2)

        matrix[0, 0] = 1.5
        matrix[0, 1] = 2.5
        matrix[1, 0] = 3.5
        matrix[1, 1] = 4.5

        assertEquals(1.5, matrix[0, 0])
        assertEquals(2.5, matrix[0, 1])
        assertEquals(3.5, matrix[1, 0])
        assertEquals(4.5, matrix[1, 1])
    }

    @Test
    fun `test get with out of bounds throws exception`() {
        val matrix = Matrix(3)

        assertThrows<IllegalArgumentException> {
            matrix[3, 0]
        }

        assertThrows<IllegalArgumentException> {
            matrix[0, 3]
        }

        assertThrows<IllegalArgumentException> {
            matrix[-1, 0]
        }
    }

    @Test
    fun `test set with out of bounds throws exception`() {
        val matrix = Matrix(3)

        assertThrows<IllegalArgumentException> {
            matrix[3, 0] = 1.0
        }

        assertThrows<IllegalArgumentException> {
            matrix[0, -1] = 1.0
        }
    }

    @Test
    fun `test matrix addition`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(5.0, 6.0),
            doubleArrayOf(7.0, 8.0)
        ))

        val result = a + b

        assertEquals(6.0, result[0, 0])
        assertEquals(8.0, result[0, 1])
        assertEquals(10.0, result[1, 0])
        assertEquals(12.0, result[1, 1])
    }

    @Test
    fun `test matrix subtraction`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(5.0, 6.0),
            doubleArrayOf(7.0, 8.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val result = a - b

        assertEquals(4.0, result[0, 0])
        assertEquals(4.0, result[0, 1])
        assertEquals(4.0, result[1, 0])
        assertEquals(4.0, result[1, 1])
    }

    @Test
    fun `test addition with mismatched dimensions throws exception`() {
        val a = Matrix(2)
        val b = Matrix(3)

        assertThrows<IllegalArgumentException> {
            a + b
        }
    }

    @Test
    fun `test subtraction with mismatched dimensions throws exception`() {
        val a = Matrix(2)
        val b = Matrix(3)

        assertThrows<IllegalArgumentException> {
            a - b
        }
    }

    @Test
    fun `test subdivide creates four equal quadrants`() {
        val matrix = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 4.0),
            doubleArrayOf(5.0, 6.0, 7.0, 8.0),
            doubleArrayOf(9.0, 10.0, 11.0, 12.0),
            doubleArrayOf(13.0, 14.0, 15.0, 16.0)
        ))

        val quadrants = matrix.subdivide()

        // Check top-left quadrant
        assertEquals(2, quadrants.topLeft.n)
        assertEquals(1.0, quadrants.topLeft[0, 0])
        assertEquals(2.0, quadrants.topLeft[0, 1])
        assertEquals(5.0, quadrants.topLeft[1, 0])
        assertEquals(6.0, quadrants.topLeft[1, 1])

        // Check top-right quadrant
        assertEquals(3.0, quadrants.topRight[0, 0])
        assertEquals(4.0, quadrants.topRight[0, 1])
        assertEquals(7.0, quadrants.topRight[1, 0])
        assertEquals(8.0, quadrants.topRight[1, 1])

        // Check bottom-left quadrant
        assertEquals(9.0, quadrants.bottomLeft[0, 0])
        assertEquals(10.0, quadrants.bottomLeft[0, 1])
        assertEquals(13.0, quadrants.bottomLeft[1, 0])
        assertEquals(14.0, quadrants.bottomLeft[1, 1])

        // Check bottom-right quadrant
        assertEquals(11.0, quadrants.bottomRight[0, 0])
        assertEquals(12.0, quadrants.bottomRight[0, 1])
        assertEquals(15.0, quadrants.bottomRight[1, 0])
        assertEquals(16.0, quadrants.bottomRight[1, 1])
    }

    @Test
    fun `test subdivide with odd dimension throws exception`() {
        val matrix = Matrix(3)

        assertThrows<IllegalArgumentException> {
            matrix.subdivide()
        }
    }

    @Test
    fun `test combine reconstructs original matrix`() {
        val topLeft = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(5.0, 6.0)
        ))

        val topRight = Matrix(arrayOf(
            doubleArrayOf(3.0, 4.0),
            doubleArrayOf(7.0, 8.0)
        ))

        val bottomLeft = Matrix(arrayOf(
            doubleArrayOf(9.0, 10.0),
            doubleArrayOf(13.0, 14.0)
        ))

        val bottomRight = Matrix(arrayOf(
            doubleArrayOf(11.0, 12.0),
            doubleArrayOf(15.0, 16.0)
        ))

        val quadrants = Matrix.Quadrants(topLeft, topRight, bottomLeft, bottomRight)
        val combined = Matrix.combine(quadrants)

        assertEquals(4, combined.n)
        assertEquals(1.0, combined[0, 0])
        assertEquals(4.0, combined[0, 3])
        assertEquals(13.0, combined[3, 0])
        assertEquals(16.0, combined[3, 3])
        assertEquals(7.0, combined[1, 2])
    }

    @Test
    fun `test subdivide and combine are inverse operations`() {
        val original = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 4.0),
            doubleArrayOf(5.0, 6.0, 7.0, 8.0),
            doubleArrayOf(9.0, 10.0, 11.0, 12.0),
            doubleArrayOf(13.0, 14.0, 15.0, 16.0)
        ))

        val quadrants = original.subdivide()
        val reconstructed = Matrix.combine(quadrants)

        assertEquals(original, reconstructed)
    }

    @Test
    fun `test copy creates independent matrix`() {
        val original = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val copy = original.copy()

        // Verify initial equality
        assertEquals(original, copy)

        // Modify the copy
        copy[0, 0] = 99.0

        // Verify original is unchanged
        assertEquals(1.0, original[0, 0])
        assertEquals(99.0, copy[0, 0])
        assertNotEquals(original, copy)
    }

    @Test
    fun `test identity matrix`() {
        val identity = Matrix.identity(3)

        assertEquals(3, identity.n)

        // Check diagonal elements are 1
        for (i in 0 until 3) {
            assertEquals(1.0, identity[i, i])
        }

        // Check off-diagonal elements are 0
        for (i in 0 until 3) {
            for (j in 0 until 3) {
                if (i != j) {
                    assertEquals(0.0, identity[i, j])
                }
            }
        }
    }

    @Test
    fun `test zeros matrix`() {
        val zeros = Matrix.zeros(4)

        assertEquals(4, zeros.n)

        for (i in 0 until 4) {
            for (j in 0 until 4) {
                assertEquals(0.0, zeros[i, j])
            }
        }
    }

    @Test
    fun `test matrix equality`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val c = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 5.0)
        ))

        assertEquals(a, b)
        assertNotEquals(a, c)
    }

    @Test
    fun `test matrix equality with floating point tolerance`() {
        val a = Matrix(2)
        a[0, 0] = 1.0
        a[0, 1] = 2.0
        a[1, 0] = 3.0
        a[1, 1] = 4.0

        val b = Matrix(2)
        b[0, 0] = 1.0 + 1e-11
        b[0, 1] = 2.0 - 1e-11
        b[1, 0] = 3.0 + 1e-12
        b[1, 1] = 4.0 - 1e-12

        // Should be equal within tolerance
        assertEquals(a, b)
    }

    @Test
    fun `test toString formatting`() {
        val matrix = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.5)
        ))

        val str = matrix.toString()

        assertTrue(str.contains("1.000"))
        assertTrue(str.contains("2.000"))
        assertTrue(str.contains("3.000"))
        assertTrue(str.contains("4.500"))
    }

    @Test
    fun `test large matrix subdivision`() {
        val matrix = Matrix(8)

        // Fill with identifiable values
        for (i in 0 until 8) {
            for (j in 0 until 8) {
                matrix[i, j] = (i * 8 + j).toDouble()
            }
        }

        val quadrants = matrix.subdivide()

        // Each quadrant should be 4x4
        assertEquals(4, quadrants.topLeft.n)
        assertEquals(4, quadrants.topRight.n)
        assertEquals(4, quadrants.bottomLeft.n)
        assertEquals(4, quadrants.bottomRight.n)

        // Verify a few values from each quadrant
        assertEquals(0.0, quadrants.topLeft[0, 0])
        assertEquals(4.0, quadrants.topRight[0, 0])
        assertEquals(32.0, quadrants.bottomLeft[0, 0])
        assertEquals(36.0, quadrants.bottomRight[0, 0])
    }

    @Test
    fun `test standard matrix multiplication`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(5.0, 6.0),
            doubleArrayOf(7.0, 8.0)
        ))

        val result = a.multiply(b)

        assertNotNull(result)
        assertEquals(19.0, result!![0, 0])  // 1*5 + 2*7
        assertEquals(22.0, result[0, 1])    // 1*6 + 2*8
        assertEquals(43.0, result[1, 0])    // 3*5 + 4*7
        assertEquals(50.0, result[1, 1])    // 3*6 + 4*8
    }

    @Test
    fun `test multiply with identity gives original matrix`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0),
            doubleArrayOf(7.0, 8.0, 9.0)
        ))

        val identity = Matrix.identity(3)
        val result = a.multiply(identity)

        assertEquals(a, result)
    }

    @Test
    fun `test multiply with zero matrix gives zero matrix`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val zero = Matrix.zeros(2)
        val result = a.multiply(zero)

        assertEquals(zero, result)
    }

    @Test
    fun `test multiply with incompatible dimensions returns null`() {
        val a = Matrix(2)
        val b = Matrix(3)

        assertNull(a.multiply(b))
    }

    @Test
    fun `test strassen multiply basic case`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(5.0, 6.0),
            doubleArrayOf(7.0, 8.0)
        ))

        val result = a.strassenMultiply(b, threshold = 1)

        assertNotNull(result)
        assertEquals(19.0, result!![0, 0], 1e-9)
        assertEquals(22.0, result[0, 1], 1e-9)
        assertEquals(43.0, result[1, 0], 1e-9)
        assertEquals(50.0, result[1, 1], 1e-9)
    }

    @Test
    fun `test strassen multiply equals standard multiply`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 4.0),
            doubleArrayOf(5.0, 6.0, 7.0, 8.0),
            doubleArrayOf(9.0, 10.0, 11.0, 12.0),
            doubleArrayOf(13.0, 14.0, 15.0, 16.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(16.0, 15.0, 14.0, 13.0),
            doubleArrayOf(12.0, 11.0, 10.0, 9.0),
            doubleArrayOf(8.0, 7.0, 6.0, 5.0),
            doubleArrayOf(4.0, 3.0, 2.0, 1.0)
        ))

        val standard = a.multiply(b)
        val strassen = a.strassenMultiply(b, threshold = 2)

        assertNotNull(standard)
        assertNotNull(strassen)

        // Compare element by element with tolerance for floating point errors
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                assertEquals(standard!![i, j], strassen!![i, j], 1e-9,
                    "Mismatch at position ($i, $j)")
            }
        }
    }

    @Test
    fun `test strassen multiply with odd dimension`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0),
            doubleArrayOf(7.0, 8.0, 9.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(9.0, 8.0, 7.0),
            doubleArrayOf(6.0, 5.0, 4.0),
            doubleArrayOf(3.0, 2.0, 1.0)
        ))

        val standard = a.multiply(b)
        val strassen = a.strassenMultiply(b, threshold = 2)

        assertNotNull(standard)
        assertNotNull(strassen)

        for (i in 0 until 3) {
            for (j in 0 until 3) {
                assertEquals(standard!![i, j], strassen!![i, j], 1e-9,
                    "Mismatch at position ($i, $j)")
            }
        }
    }

    @Test
    fun `test strassen multiply large random matrices`() {
        val n = 64
        val a = Matrix.random(n)
        val b = Matrix.random(n)

        val standard = a.multiply(b)
        val strassen = a.strassenMultiply(b, threshold = 32)

        assertNotNull(standard)
        assertNotNull(strassen)

        // Verify results match within tolerance
        for (i in 0 until n) {
            for (j in 0 until n) {
                assertEquals(standard!![i, j], strassen!![i, j], 1e-6,
                    "Mismatch at position ($i, $j)")
            }
        }
    }

    @Test
    fun `test operator overload for multiplication`() {
        val a = Matrix(arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(3.0, 4.0)
        ))

        val b = Matrix(arrayOf(
            doubleArrayOf(5.0, 6.0),
            doubleArrayOf(7.0, 8.0)
        ))

        val result = a * b

        assertEquals(19.0, result[0, 0])
        assertEquals(22.0, result[0, 1])
        assertEquals(43.0, result[1, 0])
        assertEquals(50.0, result[1, 1])
    }

    @Test
    fun `test operator overload with incompatible dimensions throws exception`() {
        val a = Matrix(2)
        val b = Matrix(3)

        assertThrows<IllegalArgumentException> {
            a * b
        }
    }

    @Test
    fun `test random matrix generation`() {
        val matrix = Matrix.random(5)

        assertEquals(5, matrix.n)

        // Verify all values are between 0 and 1
        for (i in 0 until 5) {
            for (j in 0 until 5) {
                val value = matrix[i, j]
                assertTrue(value >= 0.0 && value <= 1.0)
            }
        }
    }

    @Test
    fun `test strassen with power of 2 dimensions`() {
        for (power in 2..6) {
            val n = 1 shl power  // 2^power
            val a = Matrix.random(n)
            val b = Matrix.random(n)

            val standard = a.multiply(b)
            val strassen = a.strassenMultiply(b, threshold = 32)

            assertNotNull(standard)
            assertNotNull(strassen)

            for (i in 0 until n) {
                for (j in 0 until n) {
                    assertEquals(standard!![i, j], strassen!![i, j], 1e-6,
                        "Mismatch at position ($i, $j) for n=$n")
                }
            }
        }
    }
}