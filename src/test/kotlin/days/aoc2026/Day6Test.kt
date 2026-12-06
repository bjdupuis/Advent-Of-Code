package days.aoc2026

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test
import util.Point2d

class Day6Test {
    val day = Day6()
    val input = """
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
    """.trimIndent().lines()

    @Test
    fun testPartOne() {
        MatcherAssert.assertThat(day.calculatePartOne(input), `is`(6))
    }

    @Test
    fun testPartTwo() {
        MatcherAssert.assertThat(
            day.calculatePartTwo(
                input,
                7,
                listOf(
                    1 to Point2d(11, 20),
                    2 to Point2d(10, 22),
                    3 to Point2d(12, 20)
                )
            ), `is`("12,22")
        )
    }
}