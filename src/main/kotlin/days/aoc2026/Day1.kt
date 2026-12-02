package days.aoc2026

import days.Day

class Day1 : Day(2026, 1) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupBy { it }
            .values.sortedBy { it.size }
            .reversed()
            .take(3)
            .map { it.first() }
            .reduce { acc, i -> acc * i }
    }

    fun calculatePartTwo(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupBy { it }
            .values.sortedBy { it.size }
            .take(3)
            .map { it.first() }
            .reduce { acc, i -> acc * i }
    }
}

/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day1Test and to give the same real-input answers as above.
 *
 *   fun calculatePartOne(input: List<String>) = productOfThree(input, compareByDescending { it.value })
 *   fun calculatePartTwo(input: List<String>) = productOfThree(input, compareBy { it.value })
 *
 *   private fun productOfThree(input: List<String>, order: Comparator<Map.Entry<Int, Int>>): Int =
 *       input.map(String::toInt)
 *           .groupingBy { it }
 *           .eachCount()
 *           .entries
 *           .sortedWith(order)
 *           .take(3)
 *           .map { it.key }
 *           .reduce(Int::times)
 *
 * Learnings:
 * - groupingBy { it }.eachCount() gives Map<value, count> directly. groupBy builds a
 *   List for every value only to read .size and .first() from it.
 * - sortedByDescending / compareByDescending beats sortedBy { }.reversed(): one sort,
 *   and it says what it means. Note: reversed() also flips the order of tied counts,
 *   while a descending sort keeps first-seen order. Doesn't matter for this input
 *   (no ties at the top-3 or bottom-3 cutoff), but it can matter elsewhere.
 * - When two parts differ by one detail (here, sort direction), pass that detail in
 *   (a Comparator) instead of duplicating the whole chain.
 * - Function references read cleaner: reduce(Int::times), map(String::toInt).
 * - Overflow watch: max product here is 997^3 ~ 9.9e8, which fits in Int but not by
 *   much. Reach for Long when inputs get bigger.
 */
