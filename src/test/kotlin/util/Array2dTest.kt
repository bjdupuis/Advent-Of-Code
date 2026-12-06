package util

import org.hamcrest.MatcherAssert
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.`is`
import org.junit.Test

class Array2dTest {

    @Test
    fun `find operator finds things`() {
        val map = CharArray2d("""
............
........0...
.....0......
.......0....
....0.......
......A.....
............
............
........A...
.........A..
............
............
        """.trimIndent().lines())

        val sequence = map.find('0')
        MatcherAssert.assertThat(sequence.first(), `is`(Point2d(8,1)))
        MatcherAssert.assertThat(sequence.toList(), contains(Point2d(8,1),Point2d(5,2), Point2d(7,3), Point2d(4,4)))
    }

    // 1 2 3
    // 4 5 6
    private fun sample() = Array2d<Int>(3, 2) { x, y -> y * 3 + x + 1 }

    private fun Array2d<Int>.rows(): List<List<Int>> = rowIndices.map { getRow(it).toList() }

    @Test
    fun `flipHorizontal mirrors columns`() {
        MatcherAssert.assertThat(sample().flipHorizontal().rows(), `is`(listOf(listOf(3, 2, 1), listOf(6, 5, 4))))
    }

    @Test
    fun `flipVertical mirrors rows`() {
        MatcherAssert.assertThat(sample().flipVertical().rows(), `is`(listOf(listOf(4, 5, 6), listOf(1, 2, 3))))
    }

    @Test
    fun `rotateClockwise swaps dimensions`() {
        val rotated = sample().rotateClockwise()
        MatcherAssert.assertThat(rotated.width, `is`(2))
        MatcherAssert.assertThat(rotated.height, `is`(3))
        MatcherAssert.assertThat(rotated.rows(), `is`(listOf(listOf(4, 1), listOf(5, 2), listOf(6, 3))))
    }

    @Test
    fun `rotateCounterClockwise swaps dimensions`() {
        val rotated = sample().rotateCounterClockwise()
        MatcherAssert.assertThat(rotated.width, `is`(2))
        MatcherAssert.assertThat(rotated.height, `is`(3))
        MatcherAssert.assertThat(rotated.rows(), `is`(listOf(listOf(3, 6), listOf(2, 5), listOf(1, 4))))
    }

    @Test
    fun `rotate180 reverses everything`() {
        MatcherAssert.assertThat(sample().rotate180().rows(), `is`(listOf(listOf(6, 5, 4), listOf(3, 2, 1))))
    }

    @Test
    fun `generic find returns x and y in the right order`() {
        // 1 2 3
        // 4 5 6
        MatcherAssert.assertThat(sample().find(2).toList(), contains(Point2d(1, 0)))
        MatcherAssert.assertThat(sample().find(6).toList(), contains(Point2d(2, 1)))
    }

    @Test
    fun `four clockwise rotations return the original`() {
        val result = sample().rotateClockwise().rotateClockwise().rotateClockwise().rotateClockwise()
        MatcherAssert.assertThat(result.rows(), `is`(sample().rows()))
        MatcherAssert.assertThat(sample().rotateClockwise().rotateCounterClockwise().rows(), `is`(sample().rows()))
    }
}