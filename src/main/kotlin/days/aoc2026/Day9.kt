package days.aoc2026

import days.Day
import util.CharArray2d
import util.Point2d

class Day9 : Day(2026, 9) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Long {
        val traceMap = CharArray2d(input)
        traceMap.print()
        println()

        traceMap.fixObviousTraces()

        var cost = 0L
        traceMap.iterator().forEach {
            if (traceMap[it] !in setOf('.', '#')) {
                cost += traceMap.microsecondsToPrint(it)
            }
        }

        traceMap.print()
        println("----------------")

        return cost
    }

    fun calculatePartTwo(input: List<String>): Long {
        val traceMap = CharArray2d(input)
        traceMap.print()
        println()

        traceMap.fixObviousTraces()
        traceMap.createSingleConnectedCircuit()

        var cost = 0L
        traceMap.iterator().forEach {
            if (traceMap[it] !in setOf('.', '#')) {
                cost += traceMap.microsecondsToPrint(it)
            }
        }

        traceMap.print()
        println("----------------")

        return cost
    }

    fun CharArray2d.fixObviousTraces() {
        var changesMade: Boolean
        do {
            changesMade = false
            for (row in rowIndices) {
                for (col in columnIndices) {
                    val point = Point2d(col, row)
                    if (this[point] != '.')
                        continue
                    val neighborsToConsider = point.neighbors().filter {
                        it.isWithin(this) && point.traceIsReachableFrom(it, this)
                    }
                    val neighborsSolidified = neighborsToConsider.filter { this[it] != '.' }
                    if (neighborsSolidified.size == 2) {
                        this[point] = point.appropriateTraceFor(neighborsSolidified, this)
                        changesMade = true
                    }
                    if (neighborsToConsider.size == 2) {
                        this[point] = point.appropriateTraceFor(neighborsToConsider, this)
                        changesMade = true
                    }
                }
            }
        } while(changesMade)
    }

    fun CharArray2d.createSingleConnectedCircuit() {

    }

    fun Point2d.traceIsReachableFrom(other: Point2d, traceMap: CharArray2d): Boolean {
        val (me, otherTrace) = traceMap[this] to traceMap[other]
        return when (other) {
            southernNeighbor -> me in setOf('.', '|', '7', 'F') && otherTrace in setOf('.', '|', 'J', 'L')
            northernNeighbor -> me in setOf('.', '|', 'J', 'L') && otherTrace in setOf('.', '|', '7', 'F')
            easternNeighbor -> me in setOf('.', '-', 'F', 'L') && otherTrace in setOf('.', '-', '7', 'J')
            westernNeighbor -> me in setOf('.', '-', '7', 'J') && otherTrace in setOf('.', '-', 'F', 'L')
            else -> error("shouldn't get here")
        }
    }

    fun Point2d.appropriateTraceFor(neighbors: List<Point2d>, traceMap: CharArray2d): Char {
        return if (neighbors.all { it == easternNeighbor || it == southernNeighbor }) {
            'F'
        } else if (neighbors.all { it == easternNeighbor || it == northernNeighbor }) {
            'L'
        } else if (neighbors.all { it == westernNeighbor || it == southernNeighbor }) {
            '7'
        } else if (neighbors.all { it == westernNeighbor || it == northernNeighbor }) {
            'J'
        } else if (neighbors.all { it == southernNeighbor || it == northernNeighbor }) {
            '|'
        } else if (neighbors.all { it == easternNeighbor || it == westernNeighbor }) {
            '-'
        } else {
            error("shouldn't get here")
        }
    }

    fun microsecondsToPrint(trace: Char): Int = when(trace) {
        '|' -> 2
        '-' -> 3
        'F' -> 5
        '7' -> 7
        'L' -> 11
        'J' -> 13
        else -> error("unexpected trace $trace")
    }

    fun CharArray2d.microsecondsToPrint(location: Point2d): Int =
        (1 + location.y + (1000 * location.x)) * microsecondsToPrint(get(location))
}