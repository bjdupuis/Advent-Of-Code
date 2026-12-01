package days.aoc2016

import days.Day

class Day9 : Day(2016, 9) {
    override fun partOne(): Any {
        return calculatePartOne(inputString)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputString)
    }

    fun calculatePartOne(input: String): Int {
        var result = ""
        var current = input

        while (current.isNotEmpty()) {
            if (current.first() == '(') {
                val marker = current.drop(1).takeWhile { it != ')' }
                val (size, repeats) = marker.split("x").map(String::toInt)
                current = current.dropWhile { it != ')' }.drop(1)
                repeat (repeats) {
                    result += current.take(size)
                }
                current = current.substring(size)
            } else {
                result += current.first()
                current = current.drop(1)
            }
        }
        return result.length
    }

    fun calculatePartTwo(input: String): Long {
        return 0L //lengthOfCompressedData(input)
    }

    /*
    private fun lengthOfCompressedData(start: String): Long {
        return if (start.isEmpty()) {
            0L
        } else {
            val firstParens = start.indexOfFirst { it == '(' }
            if (firstParens >= 0) {
                firstParens + start.dropWhile { it != '(' }.let {
                    val marker = it.drop(1).takeWhile { it != ')' }
                    val (size, repeats) = marker.split("x").map(String::toInt)
                    var total = 0L
                    total += repeats * lengthOfCompressedData(start.dropWhile { it != ')' }.drop(1).take(size))
                    total + lengthOfCompressedData(start.dropWhile { it != ')' }.drop(1).drop(size))
                }

            } else {
                start.length
            }
        }
    }

     */
}