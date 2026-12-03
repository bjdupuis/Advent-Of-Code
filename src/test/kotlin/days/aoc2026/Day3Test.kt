package days.aoc2026

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test

class Day3Test {
    val day = Day3()
    val input1 = """
#...#
.....
.....
.....
#...#

.#..#
.....
.....
.#..#
.....

.....
.....
.##..
.##..
.....

#.###
.##.#
##.##
.#.#.
.##.#
    """.trimIndent().lines()

    val input2 = """
#..#
.##.
.##.
#..#

#...#
.....
..#.#
.....
#.#.#

#...#..
.......
..#...#
.......
#...#..
.......
..#...#

.##..
.##.#
.....
#.##.
..##.
    """.trimIndent().lines()

    val input3 = """
#.#.#
.....
#.#.#
.....
#.#.#
    """.trimIndent().lines()

    val input4 = """
#####
#####
#####
#####
#####
    """.trimIndent().lines()

    @Test
    fun testPartOne() {
        input1
            .fold(mutableListOf(mutableListOf<String>())) { acc, line ->
                if (line.isBlank()) {
                    // Only start a new group if the current one isn't empty
                    if (acc.last().isNotEmpty()) {
                        acc.add(mutableListOf())
                    }
                } else {
                    acc.last().add(line)
                }
                acc
            }
            .filter { it.isNotEmpty() } // Removes trailing empty list if input ended with a blank line
            .forEach { input ->
                MatcherAssert.assertThat(day.calculatePartOne(input), `is`(1))
            }
        input2
            .fold(mutableListOf(mutableListOf<String>())) { acc, line ->
                if (line.isBlank()) {
                    // Only start a new group if the current one isn't empty
                    if (acc.last().isNotEmpty()) {
                        acc.add(mutableListOf())
                    }
                } else {
                    acc.last().add(line)
                }
                acc
            }
            .filter { it.isNotEmpty() } // Removes trailing empty list if input ended with a blank line
            .forEach { input ->
                MatcherAssert.assertThat(day.calculatePartOne(input), `is`(2))
            }
        MatcherAssert.assertThat(day.calculatePartOne(input3), `is`(5))
        MatcherAssert.assertThat(day.calculatePartOne(input4), `is`(30))

    }

    val input5 = """
#...#
.....
.....
.....
#...#

.#...
....#
.....
#....
...#.

..#..
.....
#...#
.....
..#..

....#..
.......
#......
.......
......#
.......
..#....
    """.trimIndent().lines()

    val input6 = """
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#

..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
    """.trimIndent().lines()

    val input7 = """
#.###
.##.#
##.##
.#.#.
.##.#
    """.trimIndent().lines()

    val input8 = """
#######
#######
#######
#######
#######
#######
#######
    """.trimIndent().lines()

    @Test
    fun testPartTwo() {
        input5
            .fold(mutableListOf(mutableListOf<String>())) { acc, line ->
                if (line.isBlank()) {
                    // Only start a new group if the current one isn't empty
                    if (acc.last().isNotEmpty()) {
                        acc.add(mutableListOf())
                    }
                } else {
                    acc.last().add(line)
                }
                acc
            }
            .filter { it.isNotEmpty() } // Removes trailing empty list if input ended with a blank line
            .forEach { input ->
                MatcherAssert.assertThat(day.calculatePartTwo(input), `is`(1))
            }
        input6
            .fold(mutableListOf(mutableListOf<String>())) { acc, line ->
                if (line.isBlank()) {
                    // Only start a new group if the current one isn't empty
                    if (acc.last().isNotEmpty()) {
                        acc.add(mutableListOf())
                    }
                } else {
                    acc.last().add(line)
                }
                acc
            }
            .filter { it.isNotEmpty() } // Removes trailing empty list if input ended with a blank line
            .forEach { input ->
                MatcherAssert.assertThat(day.calculatePartTwo(input), `is`(6))
            }
        MatcherAssert.assertThat(day.calculatePartTwo(input7), `is`(5))
        MatcherAssert.assertThat(day.calculatePartTwo(input8), `is`(196))
    }
}

/*
 * Claude's advice (Dec 2026): the blank-line grouping fold is repeated four times above.
 * Pull it into one small extension, so each test reads as input -> expected:
 *
 *   private fun List<String>.splitOnBlankLines(): List<List<String>> =
 *       joinToString("\n").split("\n\n").map { it.lines() }
 *
 *   input1.splitOnBlankLines().forEach { assertThat(day.calculatePartOne(it), `is`(1)) }
 *
 * Verified to produce the same groups as the fold for input1 and input6. It assumes groups
 * are separated by exactly one blank line (true for these inputs); for messier input, split
 * on Regex("\n\\s*\n") instead.
 */
