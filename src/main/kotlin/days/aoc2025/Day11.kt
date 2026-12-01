package days.aoc2025

import days.Day
import util.Pathfinding

class Day11 : Day(2025, 11) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        val nodes = mutableMapOf<String,List<String>>()
        input.forEach { line ->
            nodes[line.substring(0, 3)] = line.drop(5).split(" ")
        }
        val pathfinding = Pathfinding<String>()
        return pathfinding.findAllPaths(
            "you",
            { node -> nodes[node]!! },
            { current, neighbor -> true },
            { it == "out"}
        ).size
    }

    fun calculatePartTwo(input: List<String>): Int {
        val nodes = mutableMapOf<String,List<String>>()
        input.forEach { line ->
            nodes[line.substring(0, 3)] = line.drop(5).split(" ")
        }


        return 0

    }
}