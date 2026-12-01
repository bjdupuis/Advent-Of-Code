package days.aoc2026

import days.Day

class Day1 : Day(2026, 1) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupBy { it }
            .values.sortedBy { it.size }
            .reversed()
            .take(3)
            .map { it.first() }
            .reduce { acc, i -> acc * i }
    }

    fun calculatePartTwo(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupBy { it }
            .values.sortedBy { it.size }
            .take(3)
            .map { it.first() }
            .reduce { acc, i -> acc * i }
    }
}