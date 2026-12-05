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

/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day5Test and to give the same real-input answers as above
 * (27045 / 40365486).
 *
 *   fun calculatePartOne(input: List<String>): Int =
 *       parseButtons(input.first())
 *           .product(1, 3)
 *           .map(::pressButtons)
 *           .distinct()
 *           .sum()
 *
 *   // Every value of up to 4 digits reachable from 0. Breadth-first: each value is
 *   // expanded exactly once, when it is first seen.
 *   fun calculatePartTwo(input: List<String>): Long {
 *       val buttons = parseButtons(input.first())
 *       val seen = mutableSetOf(0L)
 *       val toVisit = ArrayDeque(listOf(0L))
 *       while (toVisit.isNotEmpty()) {
 *           val display = toVisit.removeFirst().toString()
 *           for (button in buttons) {
 *               val next = pressButton(button, display)
 *               if (next.length <= 4 && seen.add(next.toLong())) toVisit.addLast(next.toLong())
 *           }
 *       }
 *       return seen.sum()
 *   }
 *
 *   sealed interface Button
 *   data class Numeric(val value: String) : Button
 *   data class DivideBy(val denominator: Int) : Button
 *   data class MultiplyBy(val multiplicand: Int) : Button
 *   data class Swap(val from: Char, val to: Char) : Button
 *   data object Oct : Button
 *   data object Bksp : Button
 *
 *   fun parseButtons(input: String): List<Button> =
 *       input.split(" ").map { parseButton(it.removeSurrounding("[", "]")) }
 *
 *   private fun parseButton(label: String): Button = when {
 *       label == "oct" -> Oct
 *       label == "bksp" -> Bksp
 *       label.startsWith('*') -> MultiplyBy(label.drop(1).toInt())
 *       label.startsWith('/') -> DivideBy(label.drop(1).toInt())
 *       "->" in label -> Swap(label.first(), label.last())
 *       label.first().isDigit() -> Numeric(label)
 *       else -> error("unexpected input [$label]")
 *   }
 *
 *   fun pressButtons(buttons: List<Button>): Int =
 *       buttons.fold("0") { display, button -> pressButton(button, display) }.toInt()
 *
 *   fun pressButton(button: Button, display: String): String = when (button) {
 *       is Numeric -> if (display == "0") button.value else display + button.value
 *       is MultiplyBy -> (display.toInt() * button.multiplicand).toString()
 *       is DivideBy -> (display.toInt() / button.denominator).toString()
 *       is Swap -> display.replace(button.from, button.to)
 *       Oct -> display.toInt().toString(8)
 *       Bksp -> display.dropLast(1).ifEmpty { "0" }
 *   }
 *
 * Learnings:
 * - sealed interface instead of open class: the compiler then knows every kind of Button,
 *   so `when (button)` is checked for exhaustiveness. Add a new button type and every
 *   `when` that forgets it becomes a compile error instead of a silent no-op.
 * - Stateless variants are `data object` (Oct, Bksp): one shared instance, a readable
 *   toString(), and you match them as `Oct ->` with no `is`. Variants with fields are
 *   `data class`, which gives equals/hashCode/toString for free (handy in tests and sets).
 * - Make `when` an expression. pressButton assigned to a `var result` in every branch; with
 *   `= when (button) { ... }` each branch just *is* the new display, and there's no var.
 * - Folding over a list with a running value is fold: buttons.fold("0") { display, b -> ... }
 *   replaces `var result = "0"` + forEach.
 * - Collecting into a mutableSetOf() just to dedupe and sum is .distinct().sum() (or
 *   .toSet().sum()). Works directly on the Sequence that product() returns.
 * - Part two's do/while re-presses every known value on every pass (results.toList() each
 *   round) until a pass adds nothing. That's a fixed-point search; the standard shape is a
 *   worklist: an ArrayDeque of values not yet expanded, plus the `seen` set. Each value is
 *   expanded once, and seen.add() returning false is the "already had it" check. ~35 ms vs
 *   ~70 ms here, and the gap grows with the search space.
 * - Parsing helpers worth knowing: removeSurrounding("[", "]") instead of
 *   drop(1).dropLast(1); startsWith('*') instead of first() == '*'; "->" in label instead of
 *   label.contains("->"); isDigit() instead of `in '0'..'9'`; error("...") instead of
 *   throw IllegalStateException("..."). drop(1).toInt() also handles multi-digit factors,
 *   where last().digitToInt() only reads one digit.
 * - Bksp: dropLast(1).ifEmpty { "0" } says "remove a digit; an empty display shows 0".
 * - One subtle thing to keep in mind: part one keeps the display as a String between
 *   presses, while part two turns it into a number and back (toLong/toString) after every
 *   press. They only agree when no button can make a leading zero (no swap to '0', no number
 *   button starting with 0). True for this input; if a later puzzle can, pick one
 *   representation for both parts.
 * - Unused imports: combinations and permutations.
 */
