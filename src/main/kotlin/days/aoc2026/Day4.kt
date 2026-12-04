package days.aoc2026

import days.Day
import util.CharArray2d
import kotlin.math.min

class Day4 : Day(2026, 4) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        return input.sumOf { required ->
            calculateMinimumInstructionFor(required)
        }
    }

    private fun calculateMinimumInstructionFor(required: String): Int {
        var minimum = required.length
        val requiredInstructions =
            required.withIndex().groupBy { it.value }.filter { it.key != '?' }
        outer@ for (numberOfInstructions in requiredInstructions.size..required.length) {
            val places = CharArray(numberOfInstructions, { '?' })
            requiredInstructions.forEach { (ch, values) ->
                values.forEach {
                    val index = it.index % numberOfInstructions
                    if (places[index] == '?' || places[index] == ch) {
                        places[index] = ch
                    } else {
                        continue@outer
                    }
                }
            }
            minimum = numberOfInstructions.coerceAtLeast(1)
            break@outer
        }
        return minimum
    }

    fun calculatePartTwo(input: List<String>): Int {
        return calculateMinimumInstructionFor(input.joinToString(separator = ""))
    }
}