package days.aoc2025

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test
class Day10Test {
    val day = Day10()
    // n4 + n5 = 3
    // n1 + n5 = 5
    // n2 + n3 + n4 = 4
    // n0 + n1 + n3 = 7
    val input = """
[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}
    """.trimIndent().lines()

    @Test
    fun testPartOne() {
        MatcherAssert.assertThat(day.calculatePartOne(input), `is`(7))
    }

    @Test
    fun testPartTwo() {
//        MatcherAssert.assertThat(day.calculatePartTwo(input), `is`(33))
    }
}