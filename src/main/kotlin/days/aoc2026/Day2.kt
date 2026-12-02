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


/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day2Test and to give the same real-input answers as above.
 *
 *   private const val WAYPOINTS = "roygbv"
 *
 *   // Steps forward from position to the next color; landing on the same color is a full lap (6).
 *   private fun stepsTo(position: Int, color: Char): Int =
 *       (WAYPOINTS.indexOf(color) - position - 1).mod(WAYPOINTS.length) + 1
 *
 *   fun calculatePartOne(input: String): Int =
 *       input.fold(0) { position, color -> position + stepsTo(position, color) }
 *
 *   fun calculatePartTwo(input: String): Int {
 *       val remaining = input.groupingBy { it }.eachCount().toMutableMap()
 *       var position = 0
 *       while (remaining.isNotEmpty()) {
 *           val color = remaining.keys.maxBy { stepsTo(position, it) }
 *           position += stepsTo(position, color)
 *           val left = remaining.getValue(color) - 1
 *           if (left == 0) remaining.remove(color) else remaining[color] = left
 *       }
 *       return position
 *   }
 *
 * Learnings:
 * - Compute, don't walk: moveTo and distanceTo step one at a time in while(true)
 *   loops, but the distance is just the index difference around the ring.
 * - Use Int.mod() instead of % for wrap-around. mod() is never negative, so going
 *   past 'v' back to 'r' just works. The "- 1 ... + 1" makes landing on the same
 *   color count as a full lap (6) instead of 0.
 * - Once the step count is a pure function, part one is a fold and the mutable
 *   Position class goes away entirely.
 * - groupingBy { it }.eachCount().toMutableMap() replaces
 *   groupBy { it }.map { it.key to it.value.size }.toMap().toMutableMap().
 * - map.getValue(key) instead of map[key]!!: it throws a clear "key missing" error
 *   and avoids the !! noise.
 * - Use val unless the reference itself is reassigned (inputLeft is only mutated,
 *   never reassigned).
 * - maxBy over keys when you only need the key, not the entry.
 * - Small cleanups: "val initial = current;" in moveTo is unused (and Kotlin doesn't
 *   need the ;), and a fixed string like waypoints belongs in a top-level
 *   private const val.
 */
