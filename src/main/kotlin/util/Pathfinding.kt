package util

import java.util.PriorityQueue

class Pathfinding<VertexType> {

    fun interface NeighborFilter <VertexType> {
        fun filter(current: VertexType, neighbor: VertexType): Boolean
    }

    fun dfs(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean
    ): List<VertexType> {
        val potentialPath = ArrayDeque<Pair<VertexType, MutableList<VertexType>>>()

        potentialPath.addFirst(Pair(start, mutableListOf()))

        val visited = mutableSetOf<VertexType>()
        while (potentialPath.isNotEmpty()) {
            val current = potentialPath.removeFirst()
            if (terminationCondition(current.first)) {
                return current.second.plus(current.first)
            }

            visited.add(current.first)
            neighborIterator(current.first).filter { it !in visited && neighborFilter.filter(current.first, it) }
                .forEach {
                    potentialPath.addFirst(
                        Pair(
                            it,
                            current.second.plus(current.first).toMutableList()
                        )
                    )
                }
        }

        return listOf()
    }

    data class BfsResult<V>(val distances: Map<V, Int>, val parents: Map<V, V>) {
        fun pathTo(target: V): List<V> =
            if (target !in distances) emptyList()
            else generateSequence(target) { parents[it] }.toList().asReversed()
    }

    fun bfsAll(
        starts: Collection<VertexType>,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean = { false },
    ): BfsResult<VertexType> {
        val distances = starts.associateWithTo(mutableMapOf()) { 0 }
        val parents = mutableMapOf<VertexType, VertexType>()
        val queue = ArrayDeque(starts)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (terminationCondition(current)) break
            val next = distances.getValue(current) + 1
            for (neighbor in neighborIterator(current)) {
                if (neighbor !in distances && neighborFilter.filter(current, neighbor)) {
                    distances[neighbor] = next      // marks it visited when queued
                    parents[neighbor] = current
                    queue.addLast(neighbor)
                }
            }
        }
        return BfsResult(distances, parents)
    }

    fun bfsAll(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean = { false },
    ) = bfsAll(listOf(start), neighborIterator, neighborFilter, terminationCondition)

    fun bfs(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean
    ): List<VertexType> {
        var found: VertexType? = null
        val result = bfsAll(start, neighborIterator, neighborFilter) { v -> terminationCondition(v).also { if (it) found = v } }
        return found?.let(result::pathTo) ?: emptyList()
    }

    fun dijkstraShortestPathCost(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        edgeCost: (VertexType, VertexType) -> Int,
        heuristic: (VertexType) -> Int = { 0 },          // 0 = plain Dijkstra
        terminationCondition: (VertexType) -> Boolean
    ): Int {
        val frontier = PriorityQueue(compareBy<Pair<VertexType, Int>> { it.second })
        val costSoFar = mutableMapOf(start to 0)
        val visited = mutableSetOf<VertexType>()
        frontier.add(start to heuristic(start))
        while (frontier.isNotEmpty()) {
            val (current, _) = frontier.poll()
            if (!visited.add(current)) continue
            val g = costSoFar.getValue(current)
            if (terminationCondition(current)) return g
            for (neighbor in neighborIterator(current)) {
                if (!neighborFilter.filter(current, neighbor)) continue
                val cost = g + edgeCost(current, neighbor)
                if (cost < (costSoFar[neighbor] ?: Int.MAX_VALUE)) {
                    costSoFar[neighbor] = cost
                    frontier.add(neighbor to cost + heuristic(neighbor))   // priority is g + h; the real cost stays in costSoFar
                }
            }
        }
        return Int.MAX_VALUE
    }

    internal data class PathInfo<E>(val vertex: E, val list: List<E>, val costSoFar: Int)

    fun dijkstraShortestPath(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        edgeCost: (VertexType, VertexType) -> Int,
        terminationCondition: (VertexType) -> Boolean
    ): Pair<List<VertexType>, Int> {
        var success = false
        val frontier = PriorityQueue(compareBy<PathInfo<VertexType>> { it.costSoFar })
        val costSoFar = mutableMapOf<VertexType, Int>()
        costSoFar[start] = 0
        frontier.add(PathInfo(start, listOf(start), 0))
        var current: PathInfo<VertexType>? = null
        while (frontier.isNotEmpty()) {
            current = frontier.poll()
            if (terminationCondition(current.vertex)) {
                success = true
                break
            } else {
                neighborIterator(current.vertex).filter { neighborFilter.filter(current.vertex, it) }.forEach { neighbor ->
                    val cost = costSoFar[current.vertex]!!.plus(edgeCost(current.vertex, neighbor))
                    if (!costSoFar.containsKey(neighbor) || cost < costSoFar[neighbor]!!) {
                        costSoFar[neighbor] = cost
                        frontier.add(PathInfo(neighbor, current.list.plus(neighbor), cost))
                    }
                }
            }
        }

        return if (success) current!!.list to costSoFar[current.vertex]!!  else listOf<VertexType>() to Int.MAX_VALUE
    }

    fun dijkstraShortestPathAllVertices(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        edgeCost: (VertexType, VertexType) -> Int,
        terminationCondition: (VertexType) -> Boolean
    ): Pair<List<VertexType>, Int> {
        var success = false
        val frontier = PriorityQueue(compareBy<PathInfo<VertexType>> { it.costSoFar })
        val predecessors = mutableMapOf<VertexType, Set<VertexType>>()
        val costSoFar = mutableMapOf<VertexType, Int>()
        costSoFar[start] = 0
        frontier.add(PathInfo(start, listOf(start), 0))
        var current: PathInfo<VertexType>? = null
        while (frontier.isNotEmpty()) {
            current = frontier.poll()
            if (terminationCondition(current.vertex)) {
                success = true
                break
            } else {
                neighborIterator(current.vertex).filter { neighborFilter.filter(current.vertex, it) }.forEach { neighbor ->
                    val cost = costSoFar[current.vertex]!!.plus(edgeCost(current.vertex, neighbor))
                    if (!costSoFar.containsKey(neighbor) || cost <= costSoFar[neighbor]!!) {
                        costSoFar[neighbor] = cost
                        frontier.add(PathInfo(neighbor, current.list.plus(neighbor), cost))
                        predecessors[neighbor] = predecessors.getOrDefault(neighbor, setOf()).plus(current.vertex)
                    }
                }
            }
        }

        val set = mutableSetOf<VertexType>()
        val toProcess = mutableListOf<VertexType>()
        toProcess.add(current!!.vertex)
        while (toProcess.isNotEmpty()) {
            val processing = toProcess.removeFirst()
            set.add(processing)
            predecessors[processing]?.let {
                toProcess.addAll(it)
            }
        }

        return if (success) set.toList() to costSoFar[current.vertex]!!  else listOf<VertexType>() to Int.MAX_VALUE
    }

    fun findAllPaths(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean
    ): List<List<VertexType>> {
        val completedPaths = mutableListOf<List<VertexType>>()
        val potentialPath = ArrayDeque<Pair<VertexType, List<VertexType>>>()
        potentialPath.addFirst(Pair(start, listOf()))

        while (potentialPath.isNotEmpty()) {
            val current = potentialPath.removeFirst()
            if (terminationCondition(current.first)) {
                completedPaths.add(current.second.plus(current.first))
            } else {
                neighborIterator(current.first).filter { neighborFilter.filter(current.first, it) }
                    .filter { !current.second.contains(it) }.forEach {
                    potentialPath.addFirst(it to current.second.plus(current.first))
                }
            }
        }

        return completedPaths
    }

    fun countAllPaths(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean
    ): Long {
        val memoize = mutableMapOf<VertexType, Long>()
        val inProgress = mutableSetOf<VertexType>()

        fun numberOfPathsTo(
            current: VertexType
        ): Long {
            return if (terminationCondition(current)) {
                1
            } else {
                memoize.getOrPut(current) {
                    check(inProgress.add(current)) { "Cycle detected at ${current}. This utility only works on DAGs." }

                    val result = neighborIterator(current).filter { neighborFilter.filter(current, it) }.sumOf {
                        numberOfPathsTo(it)
                    }
                    inProgress.remove(current)
                    result
                }
            }
        }

        return numberOfPathsTo(start)
    }

    fun longestPath(
        start: VertexType,
        neighborIterator: (VertexType) -> List<VertexType>,
        neighborFilter: NeighborFilter<VertexType>,
        terminationCondition: (VertexType) -> Boolean
    ): List<VertexType>? {
        var longestPath: List<VertexType>? = null
        val potentialPath = ArrayDeque<Pair<VertexType, List<VertexType>>>()
        potentialPath.addFirst(Pair(start, listOf()))

        while (potentialPath.isNotEmpty()) {
            val current = potentialPath.removeFirst()
            if (terminationCondition(current.first)) {
                current.second.plus(current.first).let {
                    if ((longestPath?.size ?: 0) < it.size) {
                        longestPath = it
                    }
                }
            } else {
                neighborIterator(current.first).filter { neighborFilter.filter(current.first, it) }
                    .filter { !current.second.contains(it) }.forEach {
                        potentialPath.addFirst(it to current.second.plus(current.first))
                    }
            }
        }

        return longestPath
    }
}