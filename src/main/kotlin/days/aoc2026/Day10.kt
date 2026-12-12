package days.aoc2026

import days.Day
import util.CharArray2d
import util.Pathfinding
import util.Point2d
import util.transpose

class Day10 : Day(2026, 10) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Long {
        return parseMaps(input).map { map ->
            countStepsForRobots(map).toLong()
        }.reduce { acc, i -> acc * i }
    }

    fun calculatePartTwo(input: List<String>): Long {
        return parseMaps(input).map { map ->
            countStepsForAllRobots(map).toLong()
        }.reduce { acc, i -> acc * i }
    }

    fun parseMaps(input: List<String>): List<CharArray2d> {
        var currentMap = mutableListOf<String>()
        val maps = mutableListOf<CharArray2d>()
        input.forEach { line ->
            if (line.isNotEmpty()) {
                currentMap.add(line)
            } else {
                maps.add(CharArray2d(currentMap))
                currentMap = mutableListOf()
            }
        }
        maps.add(CharArray2d(currentMap))
        return maps
    }

    fun countStepsForRobots(map: CharArray2d): Int {
        return map.find('@').sumOf { countStepsForRobot(map, it) }
    }

    fun countStepsForRobot(map: CharArray2d, robot: Point2d): Int {
        val pathfinding = Pathfinding<Point2d>()
        return pathfinding.dijkstraShortestPathCost(
            robot,
            { point -> point.neighbors() },
            { _, neighbor -> neighbor.isWithin(map) && map[neighbor] in setOf('.', 'S') },
            { _, _ -> 1 })
        { point -> map[point] == 'S' }
    }

    fun countStepsForAllRobots(map: CharArray2d): Int {
        val set = setOf('.', 'S', '@')
        val robots = map.find('@').toSet()
        val distancePathfinding = Pathfinding<Point2d>()
        val fromSafetyToValidPlaces = map.find('S').map {
            distancePathfinding.bfsAll(
                it,
                { point ->
                    point.neighbors().map { possible ->
                        if (possible.isWithin(map) && map[possible] in set)
                            possible
                        else
                            point
                    }
                },
                { _, _ -> true },
            )
        }.toSet()
        val pathfinding = Pathfinding<Set<Point2d>>()
        val result = pathfinding.dijkstraShortestPathCost(
            robots,
            { robots ->
                robots.map { robot ->
                    robot.neighbors().map { possible ->
                        if (fromSafetyToValidPlaces.any { it.distances.any { it.key == possible } })
                            possible
                        else
                            robot
                    }
                }.transpose().map { it.toSet() }
            },
            { _, _ -> true },
            { _, _ -> 1 },
            { robots ->
                robots.maxOf { robot ->
                    fromSafetyToValidPlaces.first { it.distances.keys.contains(robot) }.distances[robot]!!
                }
            })
        { robots -> robots.all { map[it] == 'S' } }

        println("Cost is $result")
        return result
    }
}