package days.aoc2026

import days.Day
import util.CharArray2d
import util.Point2d

class Day3 : Day(2026, 3) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        val map = CharArray2d(input)
        var squares = 0
        for (x in map.columnIndices) {
            for (y in map.rowIndices) {
                if (map[Point2d(x, y)] == '#') {
                    val maxIncrement = (map.maxRowIndex - x).coerceAtMost(map.maxColumnIndex - y)
                    for (increment in 1 .. maxIncrement) {
                        if (map[Point2d(x + increment, y)] == '#'
                            && map[Point2d(x, y + increment)] == '#'
                                && map[Point2d(x + increment, y + increment)] == '#') {
                           squares++
                        }
                    }
                }
            }
        }
        return squares
    }

    fun calculatePartTwo(input: List<String>): Int {
        val map = CharArray2d(input)
        val squares = mutableListOf<List<Point2d>>()
        for (x in 0 until map.maxColumnIndex) {
            for (y in 0 until map.maxRowIndex) {
                if (map[Point2d(x,y)] == '#') {
                    for (delta1 in 1 ..map.maxColumnIndex - x) {
                        for (delta2 in 0 .. map.maxRowIndex - y) {
                            val points = listOf(
                                Point2d(x + delta1, y + delta2),
                                Point2d(x + (delta1 - delta2), y + (delta1 + delta2)),
                                Point2d(x - delta2, y + delta1)
                            )
                            if (points.all { it.isWithin(map) } && points.all { map[it] == '#' }) {
                                squares.add(points)
                            }
                        }
                    }
                }
            }
        }
        return squares.count()
    }
}