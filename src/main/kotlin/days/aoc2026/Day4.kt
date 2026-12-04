package days.aoc2026

import days.Day
import util.CharArray2d
import kotlin.math.min

class Day4 : Day(2026, 4) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        return input.sumOf { required ->
            calculateMinimumInstructionFor(required)
        }
    }

    private fun calculateMinimumInstructionFor(required: String): Int {
        var minimum = required.length
        val requiredInstructions =
            required.withIndex().groupBy { it.value }.filter { it.key != '?' }
        outer@ for (numberOfInstructions in requiredInstructions.size..required.length) {
            val places = CharArray(numberOfInstructions, { '?' })
            requiredInstructions.forEach { (ch, values) ->
                values.forEach {
                    val index = it.index % numberOfInstructions
                    if (places[index] == '?' || places[index] == ch) {
                        places[index] = ch
                    } else {
                        continue@outer
                    }
                }
            }
            minimum = numberOfInstructions.coerceAtLeast(1)
            break@outer
        }
        return minimum
    }

    fun calculatePartTwo(input: List<String>): Int {
        return calculateMinimumInstructionFor(input.joinToString(separator = ""))
    }
}

/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day4Test and to give the same real-input answers as above
 * (7984 / 1999).
 *
 *   fun calculatePartOne(input: List<String>): Int = input.sumOf(::shortestPattern)
 *
 *   fun calculatePartTwo(input: List<String>): Int = shortestPattern(input.joinToString(""))
 *
 *   // The pattern can't be shorter than the number of distinct letters, and the full
 *   // length always fits, so first {} always finds an answer.
 *   private fun shortestPattern(required: String): Int {
 *       val known = required.withIndex().filter { it.value != '?' }
 *       val shortestPossible = maxOf(1, known.distinctBy { it.value }.size)
 *       return (shortestPossible..required.length).first { length -> fits(known, length) }
 *   }
 *
 *   // Every slot of the pattern must see only one letter. all {} stops at the first conflict.
 *   private fun fits(known: List<IndexedValue<Char>>, length: Int): Boolean {
 *       val slots = CharArray(length) { '?' }
 *       return known.all { (index, letter) ->
 *           val slot = index % length
 *           if (slots[slot] == '?') slots[slot] = letter
 *           slots[slot] == letter
 *       }
 *   }
 *
 * Learnings:
 * - "Find the smallest X that works" is (range).first { works(it) }. That replaces the
 *   labeled outer@ loop, continue@outer, break@outer and the mutable `minimum`. Labels are
 *   a hint that the loop wants to be a function returning a Boolean.
 * - Pull the check into a named predicate (fits). all { } short-circuits on the first
 *   false, just like continue@outer did, so nothing is lost. Part two ran in ~6-9 ms
 *   with this version vs ~32 ms for the original.
 * - The tempting fully declarative check is
 *       known.groupBy({ it.index % length }, { it.value }).values.all { it.distinct().size == 1 }
 *   It reads well ("every slot sees one letter") and gives the same answers, but it builds
 *   a whole map for every candidate length and can't stop early: ~334 ms for part two.
 *   Idiomatic doesn't always mean "no mutable state"; a small local array inside a pure
 *   function is fine.
 * - Filter before you group: the original groups every character, including '?', then
 *   filters the '?' group back out. Filtering first gives a smaller list to work with,
 *   and distinctBy { it.value }.size is all the grouping was used for besides iteration.
 * - Put the floor where it belongs: coerceAtLeast(1) was there only because the range could
 *   start at 0 (an all-'?' line). maxOf(1, ...) on the range start says that directly.
 * - Destructure IndexedValue: { (index, letter) -> ... } instead of it.index / it.value.
 * - Small cleanups: CharArray(n) { '?' } with a trailing lambda instead of
 *   CharArray(n, { '?' }); joinToString("") instead of joinToString(separator = "");
 *   sumOf(::shortestPattern) as a function reference; and the CharArray2d and
 *   kotlin.math.min imports are unused.
 */
