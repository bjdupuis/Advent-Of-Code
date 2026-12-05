package days.aoc2026

import days.Day
import util.combinations
import util.permutations
import util.product

class Day5 : Day(2026, 5) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        val buttons = parseButtons(input.first())
        val resultSet = mutableSetOf<Int>()
        buttons.product(1, 3).forEach { product ->
            resultSet.add(pressButtons(product))
        }
        return resultSet.sum()
    }

    fun calculatePartTwo(input: List<String>): Long {
        val buttons = parseButtons(input.first())
        val results = mutableSetOf<Long>()
        var seenChanges: Boolean
        results.add(0L)

        do {
            seenChanges = false
            results.toList().forEach { current ->
                buttons.forEach { button ->
                    val result = pressButton(button, current.toString())
                    if (result.length <= 4) {
                        if (results.add(result.toLong())) {
                            seenChanges = true
                        }
                    }
                }
            }
        } while (seenChanges)

        return results.sum()
    }

    open class Button

    class Numeric(val value: String) : Button()

    class DivideBy(val denominator: Int): Button()

    class MultiplyBy(val multiplicand: Int): Button()

    class Swap(val from: Char, val to: Char): Button()

    class Oct: Button()

    class Bksp: Button()

    fun parseButtons(input: String): List<Button> {
        return input.split(" ")
            .map { it.drop(1).dropLast(1) }
            .map {
                when {
                    it == "oct" -> Oct()
                    it == "bksp" -> Bksp()
                    it.first() == '*' -> MultiplyBy(it.last().digitToInt())
                    it.first() == '/' -> DivideBy(it.last().digitToInt())
                    it.contains("->") -> Swap(it.first(), it.last())
                    it.first() in '0' .. '9' -> Numeric(it)
                    else -> throw IllegalStateException("unexpected input [$it]")
                }
            }
    }

    fun pressButtons(buttons: List<Button>): Int {
        var result = "0"

        buttons.forEach { button ->
            result = pressButton(button, result)
        }

        return result.toInt()
    }

    fun pressButton(button: Button, current: String): String {
        var result = current

        when(button) {
            is Numeric -> if (result == "0") result = button.value else result += button.value
            is MultiplyBy -> result = (result.toInt() * button.multiplicand).toString()
            is DivideBy -> result = (result.toInt() / button.denominator).toString()
            is Swap -> result = result.replace(button.from, button.to)
            is Oct -> result = result.toInt().toString(8)
            is Bksp -> result = if (result.length == 1) "0" else result.dropLast(1)
        }
        return result
    }
}