package days.aoc2016

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test

class Day9Test {
    val day = Day9()

    @Test
    fun testPartOne() {
        MatcherAssert.assertThat(day.calculatePartOne("ADVENT"), `is`(6))
        MatcherAssert.assertThat(day.calculatePartOne("A(1x5)BC"), `is`(7))
        MatcherAssert.assertThat(day.calculatePartOne("(3x3)XYZ"), `is`(9))
        MatcherAssert.assertThat(day.calculatePartOne("A(2x2)BCD(2x2)EFG"), `is`(11))
        MatcherAssert.assertThat(day.calculatePartOne("(6x1)(1x3)A"), `is`(6))
        MatcherAssert.assertThat(day.calculatePartOne("X(8x2)(3x3)ABCY"), `is`(18))
    }

    @Test
    fun testPartTwo() {
/*        MatcherAssert.assertThat(day.calculatePartTwo("(3x3)XYZ"), `is`(9))
        MatcherAssert.assertThat(day.calculatePartTwo("X(8x2)(3x3)ABCY"), `is`("XABCABCABCABCABCABCY".length))
        MatcherAssert.assertThat(day.calculatePartTwo("(27x12)(20x12)(13x14)(7x10)(1x12)A"), `is`(241920))
        MatcherAssert.assertThat(day.calculatePartTwo("(25x3)(3x3)ABC(2x3)XY(5x2)PQRSTX(18x9)(3x2)TWO(5x7)SEVEN"), `is`(445))*/
    }
}