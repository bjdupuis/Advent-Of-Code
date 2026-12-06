package days.aoc2026

import days.Day
import util.Array2d
import util.Pathfinding
import util.Point2d
import kotlin.collections.getOrPut

class Day6 : Day(2026, 6) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    @OptIn(ExperimentalStdlibApi::class)
    fun calculatePartOne(input: List<String>): Int {
        val pathfinding = Pathfinding<Int>()
        return treeOf(input).let { tree ->
            tree.firstNotNullOf { lightAndConnections ->
                if (lightAndConnections.value.size == 4 && lightAndConnections.value.map { light ->
                        pathfinding.dijkstraShortestPathCost(
                            light,
                            { tree[it]!!.toList() },
                            { _, _ -> true },
                            { _, _ -> 1 },
                            { tree[it]!!.size == 3 }
                        )
                    }.allEqual()) lightAndConnections.key else null
            }
        }
    }

    fun calculatePartTwo(input: List<String>): String {
        return calculatePartTwo(input,
            2026,
            listOf(
                1 to Point2d(47, 30),
                2 to Point2d(29, 59),
                3 to Point2d(56, 35)
            )
        )
    }

    fun calculatePartTwo(input: List<String>, lightToFind: Int, coords: List<Pair<Int, Point2d>>): String {
        var layout = constructLayout(input)

        val neededDeltas = listOf(
            coords[0].second - coords[1].second,
            coords[1].second - coords[2].second,
            coords[2].second - coords[0].second
        )

        fun knownPoints() = coords.map { it to layout.find(it.first).first() }
        fun deltas(): List<Point2d> {
            val knownPoints = knownPoints()
            return listOf(
                knownPoints[0].second - knownPoints[1].second,
                knownPoints[1].second - knownPoints[2].second,
                knownPoints[2].second - knownPoints[0].second
            )
        }

        fun answer() = layout.find(lightToFind).first().run { knownPoints()[0].let { "${this.x + (it.first.second.x - it.second.x)},${this.y + (it.first.second.y - it.second.y)}" } }

        if (deltas() == neededDeltas)
            return answer()
        layout = layout.flipVertical()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        layout = layout.flipHorizontal()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        if (deltas() == neededDeltas)
            return answer()
        layout = layout.rotateClockwise()
        if (deltas() == neededDeltas)
            return answer()

        return ""
    }

    fun constructLayout(input: List<String>): Array2d<Int> {
        val tree = treeOf(input)
        val corners = tree.filter { it.value.size == 2 }
        val pathfinding = Pathfinding<Int>()

        val sideLength = pathfinding.dijkstraShortestPathCost(
            corners.keys.first(),
            { tree[it]!!.toList() },
            { _, neighbor -> tree[neighbor]!!.size < 4 },
            { _, _ -> 1 },
            { it != corners.keys.first() && it in corners }
        ) + 1
        val layout = Array2d(sideLength, sideLength, 0)

        var current = corners.keys.first()
        var rowStart = current
        val seen = mutableSetOf<Int>()
        for (row in 0 until sideLength) {
            seen.add(rowStart)
            layout[Point2d(0, row)] = rowStart
            current = rowStart
            for (col in 1 until sideLength) {
                if (row == 0) {
                    current = tree[current]!!.filter { it !in seen }.first { tree[it]!!.size < 4}
                } else {
                    current = tree[current]!!.filter { it !in seen }.first { tree[it]!!.count { it in seen } == 2}
                }
                seen.add(current)
                layout[Point2d(col, row)] = current
            }
            if (row < sideLength - 1) {
                rowStart = tree[rowStart]!!.first { it !in seen }
            }
        }
        return layout
    }

    fun treeOf(input: List<String>): Map<Int, Set<Int>> {
        val map = mutableMapOf<Int, MutableSet<Int>>()

        input.forEach { nodeConnections ->
            val parts = nodeConnections.split("-")
            val baseLight = parts[0].toInt()
            val set = map.getOrPut(baseLight) { mutableSetOf() }
            parts[1].split(",").map(String::toInt).forEach { light ->
                set.add(light)
                map.getOrPut(light) { mutableSetOf() }.add(baseLight)
            }
        }
        return map
    }
}

/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day6Test and to give the same real-input answers as above
 * (1315 / 33,51). Your insight was the hard part, and it's still the core
 * here: the lights are a square grid (corners have 2 links, edges 3, inside 4),
 * and you only know the layout up to a turn or a flip, so try all 8. What
 * changes is how much bookkeeping Kotlin carries for you.
 *
 *   fun calculatePartOne(input: List<String>): Int {
 *       val positions = gridPositions(connectionsOf(input))
 *       val side = sqrt(positions.size.toDouble()).toInt()
 *       val middle = Point2d(side / 2, side / 2)
 *       return positions.entries.first { it.value == middle }.key
 *   }
 *
 *   fun calculatePartTwo(input: List<String>, lightToFind: Int, coords: List<Pair<Int, Point2d>>): String {
 *       val positions = gridPositions(connectionsOf(input))
 *       val (anchorLight, anchorCoord) = coords.first()
 *
 *       // Where a light lands if the grid is turned/flipped by `orientation` and pinned at the anchor.
 *       fun place(light: Int, orientation: (Point2d) -> Point2d): Point2d =
 *           anchorCoord + orientation(positions.getValue(light) - positions.getValue(anchorLight))
 *
 *       val orientation = orientations.first { o -> coords.all { (light, coord) -> place(light, o) == coord } }
 *       return place(lightToFind, orientation).let { "${it.x},${it.y}" }
 *   }
 *
 *   // The 8 ways to turn or flip a square, applied to the offset between two lights.
 *   private val orientations: List<(Point2d) -> Point2d> = listOf(
 *       { (x, y) -> Point2d(x, y) },  { (x, y) -> Point2d(-y, x) },
 *       { (x, y) -> Point2d(-x, -y) }, { (x, y) -> Point2d(y, -x) },
 *       { (x, y) -> Point2d(-x, y) }, { (x, y) -> Point2d(y, x) },
 *       { (x, y) -> Point2d(x, -y) }, { (x, y) -> Point2d(-y, -x) },
 *   )
 *
 *   // Two walks place every light. Call corner A (0, 0) and a neighbouring corner B (edge, 0).
 *   // Then steps from A = x + y and steps from B = (edge - x) + y; solve those for x and y.
 *   fun gridPositions(connections: Map<Int, Set<Int>>): Map<Int, Point2d> {
 *       val edge = sqrt(connections.size.toDouble()).toInt() - 1
 *       val corners = connections.filterValues { it.size == 2 }.keys
 *       val fromA = stepsFrom(corners.first(), connections)
 *       val fromB = stepsFrom(corners.first { fromA.getValue(it) == edge }, connections)
 *       return connections.keys.associateWith { light ->
 *           val a = fromA.getValue(light)
 *           val b = fromB.getValue(light)
 *           Point2d((a - b + edge) / 2, (a + b - edge) / 2)
 *       }
 *   }
 *
 *   // Breadth-first walk: the number of steps from start to every light.
 *   private fun stepsFrom(start: Int, connections: Map<Int, Set<Int>>): Map<Int, Int> {
 *       val steps = mutableMapOf(start to 0)
 *       val toVisit = ArrayDeque(listOf(start))
 *       while (toVisit.isNotEmpty()) {
 *           val light = toVisit.removeFirst()
 *           for (next in connections.getValue(light)) {
 *               if (next !in steps) {
 *                   steps[next] = steps.getValue(light) + 1
 *                   toVisit.addLast(next)
 *               }
 *           }
 *       }
 *       return steps
 *   }
 *
 *   // Each line lists one light's links; record every link in both directions.
 *   fun connectionsOf(input: List<String>): Map<Int, Set<Int>> =
 *       input.flatMap { line ->
 *           val (light, others) = line.split("-")
 *           others.split(",").flatMap { other ->
 *               listOf(light.toInt() to other.toInt(), other.toInt() to light.toInt())
 *           }
 *       }.groupBy({ it.first }, { it.second })
 *           .mapValues { it.value.toSet() }
 *
 *   (imports: util.Point2d, kotlin.math.sqrt)
 *
 * Learnings:
 * - Keep the data in the shape the question asks about. Both parts ask "where is
 *   light N?", so a Map<Int, Point2d> (light -> position) answers that directly.
 *   An Array2d<Int> answers the opposite question (what's at this spot?), which is
 *   why the original needed layout.find(...) for every lookup.
 * - Turn the offsets, not the grid. Once you have positions, a turn or a flip is
 *   just a small function on a Point2d offset, and (x, y) -> (-y, x) is a quarter
 *   turn. Testing an orientation then means comparing three points, not building
 *   a new 41x41 array each time.
 * - A list plus first {} instead of repeated if-blocks. I checked your sequence,
 *   and it does reach all 8 orientations (it checks the unchanged one twice), but
 *   that took tracing nine steps. With a list of 8 you can see it's complete at a
 *   glance. And first {} throws if nothing matches, where `return ""` would hide
 *   a bug as a blank answer.
 * - The x + y trick: in a grid, walking distance from a corner is x + y. Distances
 *   from two neighbouring corners give two equations, enough to solve for x and y.
 *   That replaces the row-by-row walk with its `seen` set and the "has two seen
 *   neighbours" rule, which was clever but hard to get right (as you found!).
 * - When every step costs 1, Dijkstra is just breadth-first search. A plain BFS
 *   that returns the steps to *every* light (Map<Int, Int>) can be reused: here
 *   it's two walks in total, where the original part one ran Dijkstra four times
 *   for each of ~1,500 inside lights.
 * - Part one comes for free once you have positions: it's the middle square.
 *   Timing on your input: about 6 ms per part (warm), versus about 235 ms / 22 ms.
 * - Since the map is always square, side = sqrt(light count). That replaces the
 *   Dijkstra walk along the edge just to measure it.
 * - Naming: it's not really a tree (a grid has loops, and trees don't), so
 *   connections or graph says more. And getValue(it) beats tree[it]!!: same
 *   result, but it fails with a message naming the missing key.
 * - Building the map: flatMap each line into (a to b) and (b to a), then
 *   groupBy({ it.first }, { it.second }). That replaces the getOrPut mutation.
 *   Your getOrPut version was fine, but this one has no mutable state to track.
 * - Destructuring: `val (light, others) = line.split("-")`, and because Point2d is
 *   a data class, `{ (x, y) -> ... }` works in a lambda too.
 * - Small: `import kotlin.collections.getOrPut` isn't needed (kotlin.collections
 *   is imported by default), and Pathfinding and Array2d drop out of this file.
 */
