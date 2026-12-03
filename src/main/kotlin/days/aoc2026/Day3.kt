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
                    val maxIncrement = (map.maxColumnIndex - x).coerceAtMost(map.maxRowIndex - y)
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

/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day3Test and to give the same real-input answers as above
 * (340 / 1353).
 *
 *   fun calculatePartOne(input: List<String>) = countSquares(input, axisAlignedOnly = true)
 *   fun calculatePartTwo(input: List<String>) = countSquares(input, axisAlignedOnly = false)
 *
 *   // Treat each pair of trees (a, b) as one side of a square, turn that side 90 degrees,
 *   // and check the other two corners. Each square is found once per side (4 times), hence / 4.
 *   private fun countSquares(input: List<String>, axisAlignedOnly: Boolean): Int {
 *       val trees = CharArray2d(input).find('#').toSet()
 *       val found = trees.sumOf { a ->
 *           trees.count { b ->
 *               val side = b - a
 *               val turned = Point2d(-side.y, side.x)
 *               b != a &&
 *                   (!axisAlignedOnly || side.x == 0 || side.y == 0) &&
 *                   (b + turned) in trees &&
 *                   (a + turned) in trees
 *           }
 *       }
 *       return found / 4
 *   }
 *
 * Learnings:
 * - Part one is part two with one restriction (no rotation). When that's true, write
 *   one function with a named Boolean argument; countSquares(input, axisAlignedOnly = true)
 *   reads clearly at the call site.
 * - Work with the points you care about, not the whole grid. CharArray2d.find('#')
 *   already yields every tree; .toSet() makes "is there a tree here?" a fast `in` check.
 *   This also removes all the bounds math: a point off the grid just isn't in the set,
 *   so no isWithin, no coerceAtMost, no `until` vs `..` decisions.
 * - Naming: part one originally paired x with maxRowIndex and y with maxColumnIndex (now
 *   fixed). It was harmless because the maps are always square, but it's the kind of
 *   mix-up that bites on a puzzle where they aren't. Naming loop variables col/row, or
 *   skipping index math entirely, keeps it from coming up.
 * - Use the Point2d operators you already have (b - a, a + turned) instead of building
 *   Point2d(x + increment, y + increment) by hand. Rotating a vector 90 degrees is just
 *   (x, y) -> (-y, x).
 * - Count instead of collecting: squares.add(points) followed by squares.count() keeps
 *   every square in memory only to measure the list. sumOf { count { ... } } (or a plain
 *   Int counter) does the same with nothing stored. And for a List, prefer .size to
 *   .count(); count() without a predicate reads like it does more than it does.
 * - Trade-off: this is O(trees^2) (~2M pairs for 1401 trees), where the original part two
 *   scans offsets for every tree. Fine here; for a much denser grid, iterate the side
 *   vectors from each tree instead.
 */
