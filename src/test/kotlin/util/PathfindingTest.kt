package util

import org.hamcrest.MatcherAssert
import org.hamcrest.core.Is.`is`
import org.junit.Test

class PathfindingTest {

    val input = """
....OOO.O...
..S.O.OOOO..
..OOOO.O.E..
..O..OOO....
..OOOO......
    """.trimIndent().lines()

    @Test
    fun `test that the pathfinder can do a dfs`() {
        val pathfinding = Pathfinding<Point2d>()
        val map = CharArray2d(input)
        val path = pathfinding.dfs(
            map.findFirst('S')!!,
            Point2d::neighbors,
            { _, point -> point.isWithin(map) && map[point] != '.' }) { map[it] == 'E' }
        MatcherAssert.assertThat(path.last(), `is`(Point2d(9, 2)))
        MatcherAssert.assertThat(path.size, `is`(19))
    }

    @Test
    fun `test that the pathfinder can do a bfs`() {
        val pathfinding = Pathfinding<Point2d>()
        val map = CharArray2d(input)
        val path = pathfinding.bfs(
            map.findFirst('S')!!,
            Point2d::neighbors,
            { _, point -> point.isWithin(map) && map[point] != '.' }) { map[it] == 'E' }
        MatcherAssert.assertThat(path.last(), `is`(Point2d(9, 2)))
        MatcherAssert.assertThat(path.size, `is`(13))
    }

    @Test
    fun `test that the pathfinder can do a bfs with diagonals`() {
        val pathfinding = Pathfinding<Point2d>()
        val map = CharArray2d(input)
        val path = pathfinding.bfs(
            map.findFirst('S')!!,
            Point2d::allNeighbors,
            { _, point -> point.isWithin(map) && map[point] != '.' }) { map[it] == 'E' }
        MatcherAssert.assertThat(path.last(), `is`(Point2d(9, 2)))
        MatcherAssert.assertThat(path.size, `is`(8))
    }

    // S at (0,0), E at (2,2). The only shortest route is down the middle column.
    val bfsAllMap = """
S..
#.#
..E
    """.trimIndent().lines()

    private fun openCells(map: CharArray2d) =
        Pathfinding.NeighborFilter<Point2d> { _, point -> point.isWithin(map) && map[point] != '#' }

    @Test
    fun `bfsAll returns the distance to every reachable cell`() {
        val map = CharArray2d(bfsAllMap)
        val result = Pathfinding<Point2d>().bfsAll(Point2d(0, 0), Point2d::neighbors, openCells(map))

        MatcherAssert.assertThat(
            result.distances, `is`(
                mapOf(
                    Point2d(0, 0) to 0,
                    Point2d(1, 0) to 1,
                    Point2d(2, 0) to 2,
                    Point2d(1, 1) to 2,
                    Point2d(1, 2) to 3,
                    Point2d(0, 2) to 4,
                    Point2d(2, 2) to 4,
                )
            )
        )
    }

    @Test
    fun `bfsAll leaves unreachable cells out of the distances`() {
        val map = CharArray2d(listOf("S#."))
        val result = Pathfinding<Point2d>().bfsAll(Point2d(0, 0), Point2d::neighbors, openCells(map))

        MatcherAssert.assertThat(result.distances, `is`(mapOf(Point2d(0, 0) to 0)))
        MatcherAssert.assertThat(result.pathTo(Point2d(2, 0)), `is`(emptyList()))
    }

    @Test
    fun `bfsAll pathTo rebuilds the shortest path from start to target`() {
        val map = CharArray2d(bfsAllMap)
        val result = Pathfinding<Point2d>().bfsAll(Point2d(0, 0), Point2d::neighbors, openCells(map))

        MatcherAssert.assertThat(
            result.pathTo(Point2d(2, 2)),
            `is`(listOf(Point2d(0, 0), Point2d(1, 0), Point2d(1, 1), Point2d(1, 2), Point2d(2, 2)))
        )
        MatcherAssert.assertThat(result.pathTo(Point2d(0, 0)), `is`(listOf(Point2d(0, 0))))
    }

    @Test
    fun `bfsAll with several starts gives the distance to the nearest one`() {
        val map = CharArray2d(bfsAllMap)
        val result = Pathfinding<Point2d>().bfsAll(
            listOf(Point2d(0, 0), Point2d(2, 2)), Point2d::neighbors, openCells(map)
        )

        MatcherAssert.assertThat(
            result.distances, `is`(
                mapOf(
                    Point2d(0, 0) to 0,
                    Point2d(2, 2) to 0,
                    Point2d(1, 0) to 1,
                    Point2d(1, 2) to 1,
                    Point2d(2, 0) to 2,
                    Point2d(1, 1) to 2,
                    Point2d(0, 2) to 2,
                )
            )
        )
        // Each path starts at whichever source was nearer
        MatcherAssert.assertThat(result.pathTo(Point2d(0, 2)), `is`(listOf(Point2d(2, 2), Point2d(1, 2), Point2d(0, 2))))
    }

    @Test
    fun `bfsAll stops expanding once the termination condition is met`() {
        val map = CharArray2d(bfsAllMap)
        val result = Pathfinding<Point2d>().bfsAll(
            Point2d(0, 0), Point2d::neighbors, openCells(map)
        ) { it == Point2d(1, 1) }

        MatcherAssert.assertThat(result.distances[Point2d(1, 1)], `is`(2))
        // (1,1) is never expanded, so nothing past it is discovered
        MatcherAssert.assertThat(Point2d(1, 2) in result.distances, `is`(false))
        MatcherAssert.assertThat(Point2d(2, 2) in result.distances, `is`(false))
    }

    @Test
    fun `bfs returns an empty path when the target is unreachable`() {
        val map = CharArray2d(listOf("S#E"))
        val path = Pathfinding<Point2d>().bfs(Point2d(0, 0), Point2d::neighbors, openCells(map)) { map[it] == 'E' }

        MatcherAssert.assertThat(path, `is`(emptyList()))
    }

    val dijkstraMap = """
012345
111134
237145
223133
444112
    """.trimIndent().lines()
    @Test
    fun `test that dijkstra does something`() {
        val pathfinding = Pathfinding<Point2d>()
        val map = CharArray2d(dijkstraMap)
        val result = pathfinding.dijkstraShortestPathCost(
            start = Point2d(0, 0),
            neighborIterator = Point2d::neighbors,
            neighborFilter = { _, neighbor -> neighbor.isWithin(map) },
            edgeCost = { _, destination -> map[destination].digitToInt()},
            terminationCondition = { it == Point2d(map.maxColumnIndex, map.maxRowIndex)}
        )

        MatcherAssert.assertThat(result, `is`(10))
    }

    @Test
    fun `countAllPaths counts paths through shared descendants`() {
        // Two diamonds in a row: A->{B,C}->D->{E,F}->G gives 2 * 2 = 4 paths
        val graph = mapOf(
            "A" to listOf("B", "C"),
            "B" to listOf("D"),
            "C" to listOf("D"),
            "D" to listOf("E", "F"),
            "E" to listOf("G"),
            "F" to listOf("G"),
        )
        val count = Pathfinding<String>().countAllPaths(
            "A",
            { graph[it] ?: emptyList() },
            { _, _ -> true }) { it == "G" }

        MatcherAssert.assertThat(count, `is`(4L))
    }

    @Test
    fun `countAllPaths returns zero when the target is unreachable`() {
        val graph = mapOf("A" to listOf("B", "C"), "B" to listOf("C"))
        val count = Pathfinding<String>().countAllPaths(
            "A",
            { graph[it] ?: emptyList() },
            { _, _ -> true }) { it == "Z" }

        MatcherAssert.assertThat(count, `is`(0L))
    }

    @Test(expected = IllegalStateException::class)
    fun `countAllPaths rejects a cycle instead of overflowing the stack`() {
        val graph = mapOf("A" to listOf("B"), "B" to listOf("A"))
        Pathfinding<String>().countAllPaths(
            "A",
            { graph[it] ?: emptyList() },
            { _, _ -> true }) { it == "Z" }
    }

}