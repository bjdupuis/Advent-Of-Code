package days.aoc2026

import days.Day

class Day8 : Day(2026, 8) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): String {
        val seed = input[0].split(" ").last()
        val start = input[1].split(" ").last().toInt()
        val length = input[2].split(" ").last().toInt()
        var password = seed

        for (index in 1 .. start + length) {
            password += password.substring(index - 1, (index - 1) + index).reversed()
        }

        return password.substring(start - 1, (start - 1) + length)
    }

    fun calculatePartTwo(input: List<String>): String {
        val seed = input[0].split(" ").last()
        val start = input[1].split(" ").last().toLong() + 100000000000000L
        val length = input[2].split(" ").last().toInt()
        var password = seed

        return ""
    }
}