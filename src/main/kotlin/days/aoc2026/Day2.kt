package days.aoc2026

import days.Day

class Day2 : Day(2026, 2) {
    override fun partOne(): Any {
        return calculatePartOne(inputList.first())
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList.first())
    }

    fun calculatePartOne(input: String): Int {
        val position = Position()
        input.forEach { position.moveTo(it) }
        return position.current
    }

    fun calculatePartTwo(input: String): Int {
        val position = Position()
        var inputLeft = input.groupBy { it }
            .map { it.key to it.value.size }
            .toMap()
            .toMutableMap()
        while (inputLeft.isNotEmpty()) {
            val bestMove = inputLeft
                .maxBy { position.distanceTo(it.key) }
            inputLeft[bestMove.key] = inputLeft[bestMove.key]!! - 1
            if (inputLeft[bestMove.key] == 0) {
                inputLeft.remove(bestMove.key)
            }
            position.moveTo(bestMove.key)
        }
        return position.current
    }
}

private class Position {
    var current = 0
        private set
    val waypoints = "roygbv"

    fun moveTo(next: Char) {
        val initial = current;
        while (true) {
            current++
            val waypoint = waypoints[current % waypoints.length]
            if (waypoint == next) {
                return
            }
        }
    }

    fun distanceTo(next: Char): Int {
        var temp = current
        while (true) {
            temp++
            val waypoint = waypoints[temp % waypoints.length]
            if (waypoint == next) {
                return temp - current
            }
        }
    }
}

