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

    fun calculatePartOne(input: List<String>): Long {
        val nodes = mutableMapOf<String,List<String>>()
        input.forEach { line ->
            nodes[line.substring(0, 3)] = line.drop(5).split(" ")
        }
        val pathfinding = Pathfinding<String>()
        return pathfinding.countAllPaths(
            "you",
            { node -> nodes[node]!! },
            { current, neighbor -> true },
            { it == "out"}
        )
    }

    fun calculatePartTwo(input: List<String>): Long {
        val nodes = mutableMapOf<String,List<String>>()
        input.forEach { line ->
            nodes[line.substring(0, 3)] = line.drop(5).split(" ")
        }
        val pathfinding = Pathfinding<String>()

        return pathfinding.countAllPaths(
            "svr",
            { node -> nodes[node]?: emptyList() },
            { _, _ -> true },
            { it == "dac" }) *
                pathfinding.countAllPaths(
                    "dac",
                    { node -> nodes[node]?: emptyList() },
                    { _, _ -> true },
                    { it == "fft" }) *
                pathfinding.countAllPaths(
                    "fft",
                    { node -> nodes[node]?: emptyList() },
                    { _, _ -> true },
                    { it == "out" }) +
                pathfinding.countAllPaths(
                    "svr",
                    { node -> nodes[node]?: emptyList() },
                    { _, _ -> true },
                    { it == "fft" }) *
                pathfinding.countAllPaths(
                    "fft",
                    { node -> nodes[node]?: emptyList() },
                    { _, _ -> true },
                    { it == "dac" }) *
                pathfinding.countAllPaths(
                    "dac",
                    { node -> nodes[node]?: emptyList() },
                    { _, _ -> true },
                    { it == "out" })

    }
}