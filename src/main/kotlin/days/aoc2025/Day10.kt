package days.aoc2025

import days.Day
import util.FloatMatrix
import util.Pathfinding
import util.permutations
import util.permutationsBreadthFirst
import util.power
import util.toward
import kotlin.math.min

class Day10 : Day(2025, 10) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        return input.sumOf { line ->
            var minMoves = Int.MAX_VALUE
            """\[(.*)] (.*) \{(.*)\}""".toRegex().matchEntire(line)?.destructured?.let { (diagram, schematics, requirements) ->
                val desired = diagram.mapIndexed { index, ch ->
                    when (ch) {
                        '#' -> 2L.power(index)
                        else -> 0
                    }
                }.sum().toInt()
                val buttons = schematics.split(" ").map {
                    it.drop(1).dropLast(1)
                }.map {
                    it.split(",").map { it.toInt() }
                }.map { ints ->
                    ints.sumOf { 2L.power(it).toInt() }
                }

                val pathfinding = Pathfinding<Int>()
                val path = pathfinding.bfs(
                    start = 0,
                    neighborIterator = { current -> buttons.map { current xor it } },
                    neighborFilter = { _, _ -> true },
                    terminationCondition = { it == desired }
                )
                minMoves = path.size - 1
            }

            minMoves
        }
    }


    fun calculatePartTwo(input: List<String>): Int {
        return input.sumOf { line ->
            var minMoves = Int.MAX_VALUE
            """\[(.*)] (.*) \{(.*)\}""".toRegex().matchEntire(line)?.destructured?.let { (diagram, schematics, requirements) ->
                val desiredJoltages = requirements.split(",").map { it.toInt() }
                val buttons = schematics.split(" ").map {
                    it.drop(1).dropLast(1)
                }.map {
                    it.split(",").map { it.toInt() }
                }

                val matrix = FloatMatrix(buttons.size + 1, desiredJoltages.size) { x, y ->
                    if (x > buttons.lastIndex) {
                        desiredJoltages[y].toFloat()
                    } else {
                        if (buttons[x].contains(y)) 1F else 0F
                    }
                }

                minMoves = matrix.gaussianJordanReduce().sum().toInt()
            }

            println("Min presses is $minMoves")
            minMoves
        }
    }

    private fun joltagesAfterPressingButton(current: List<Int>, button: List<Int>, times: Int): List<Int> {
        return current.mapIndexed { index, lever ->
            if (button.contains(index)) {
                lever + times
            } else {
                lever
            }
        }
    }
}