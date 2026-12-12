package days.aoc2026

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test

class Day9Test {
    val day = Day9()
    val input1 = """
...#..
......
F...F.
L..7..
......
...#..
    """.trimIndent().lines()

    val input2 = """
F-7
|#|
L-J
    """.trimIndent().lines()

    val input3 = """
..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
    """.trimIndent().lines()

    @Test
    fun testPartOne() {
        MatcherAssert.assertThat(day.calculatePartOne(input1), `is`(290521L))
        MatcherAssert.assertThat(day.calculatePartOne(input2), `is`(50104L))
        MatcherAssert.assertThat(day.calculatePartOne(input3), `is`(1853455L))
    }

    @Test
    fun testPartTwo() {
        MatcherAssert.assertThat(day.calculatePartTwo(input1), `is`(662985L))
        MatcherAssert.assertThat(day.calculatePartTwo(input3), `is`(2663193L))
    }
}