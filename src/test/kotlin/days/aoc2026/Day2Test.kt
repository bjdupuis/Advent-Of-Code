package days.aoc2026

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test

class Day2Test {
    val day = Day2()
    val input = """
obbvb
roygbv
vbgyor
vvvvvv
    """.trimIndent().lines()

    @Test
    fun testPartOne() {
        MatcherAssert.assertThat(day.calculatePartOne(input[0]), `is`(16))
        MatcherAssert.assertThat(day.calculatePartOne(input[1]), `is`(11))
        MatcherAssert.assertThat(day.calculatePartOne(input[2]), `is`(30))
        MatcherAssert.assertThat(day.calculatePartOne(input[3]), `is`(35))
    }

    val input2 = """
rybryb
vrvbvg
groovyyoyo
roygbvroygbvroygbv
    """.trimIndent().lines()

    @Test
    fun testPartTwo() {
        MatcherAssert.assertThat(day.calculatePartTwo(input2[0]), `is`(32))
        MatcherAssert.assertThat(day.calculatePartTwo(input2[1]), `is`(33))
        MatcherAssert.assertThat(day.calculatePartTwo(input2[2]), `is`(55))
        MatcherAssert.assertThat(day.calculatePartTwo(input2[3]), `is`(103))
    }
}