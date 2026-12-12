package days.aoc2026

import days.Day
import util.CharArray2d
import util.Pathfinding
import util.Point2d

class Day12 : Day(2026, 12) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Long {
        val roomMap = parseRooms(input)
        return 0
    }

    fun calculatePartTwo(input: List<String>): Int {
        return 0
    }

    data class Room(val recursiveModeMap: CharArray2d, val mundaneModeMap: CharArray2d) {
        val mundaneDistances: Map<Pair<Point2d.Direction, Point2d.Direction>, Int>

        init {
            val pathfinding = Pathfinding<Point2d>()
            mundaneDistances = mutableMapOf()

        }
    }

    fun parseRooms(input: List<String>): Map<String, Room> {
        val roomMap = mutableMapOf<String, Room>()
        var index = 0
        do {
            val roomName = input[index].split(" ").last().dropLast(1).removeSurrounding("\"")
            index += 2
            val recursiveModeMap = CharArray2d(input.drop(index).takeWhile { it.isNotEmpty() })
            index += recursiveModeMap.maxRowIndex + 1
            val mundaneModeMap = CharArray2d(input.drop(index).takeWhile { it.isNotEmpty() })
            index += mundaneModeMap.maxRowIndex + 1

            roomMap[roomName] = Room(recursiveModeMap, mundaneModeMap)
        } while (index < input.lastIndex)

        return roomMap
    }
}