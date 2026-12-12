package days.aoc2025

import com.microsoft.z3.Context
import com.microsoft.z3.IntNum
import com.microsoft.z3.Status
import days.Day
import util.FloatMatrix
import util.Pathfinding
import util.eq
import util.permutations
import util.permutationsBreadthFirst
import util.power
import util.toward
import kotlin.math.min

class Day10 : Day(2025, 10) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Int {
        return input.sumOf { line ->
            var minMoves = Int.MAX_VALUE
            """\[(.*)] (.*) \{(.*)\}""".toRegex().matchEntire(line)?.destructured?.let { (diagram, schematics, requirements) ->
                val desired = diagram.mapIndexed { index, ch ->
                    when (ch) {
                        '#' -> 2L.power(index)
                        else -> 0
                    }
                }.sum().toInt()
                val buttons = schematics.split(" ").map {
                    it.drop(1).dropLast(1)
                }.map {
                    it.split(",").map { it.toInt() }
                }.map { ints ->
                    ints.sumOf { 2L.power(it).toInt() }
                }

                val pathfinding = Pathfinding<Int>()
                val path = pathfinding.bfs(
                    start = 0,
                    neighborIterator = { current -> buttons.map { current xor it } },
                    neighborFilter = { _, _ -> true },
                    terminationCondition = { it == desired }
                )
                minMoves = path.size - 1
            }

            minMoves
        }
    }


    fun calculatePartTwo(input: List<String>): Long {
        return input.sumOf { line ->
            var sum = 0L
            Context().use { ctx ->
                with(ctx) {
                    val solver = mkOptimize()
                    """\[(.*)] (.*) \{(.*)\}""".toRegex().matchEntire(line)?.destructured?.let { (_, schematics, requirements) ->
                        val desiredJoltages = requirements.split(",").map(String::toInt)
                        val buttonCountersImpacted = schematics.split(" ").map {
                            it.drop(1).dropLast(1)
                        }.map {
                            it.split(",").map(String::toInt)
                        }

                        desiredJoltages.forEachIndexed { index, joltage ->
                            val buttonsToPress = buttonCountersImpacted.withIndex().filter { joltagesImpacted -> joltagesImpacted.value.contains(index) }.map { it.index }
                            val expr = if (buttonsToPress.size > 1) {
                                mkAdd(*buttonsToPress.map { mkIntConst("Button_${it}") }.toTypedArray())
                            } else {
                                mkIntConst("Button_${buttonsToPress.first()}")
                            }
                            solver.Add(mkInt(joltage) eq expr )
                        }

                        // don't allow negative button presses
                        buttonCountersImpacted.forEachIndexed { index, _ ->
                            solver.Add(mkGe(mkIntConst("Button_$index"), mkInt(0)))
                        }

                        // minimize based on total presses
                        solver.MkMinimize(mkAdd(*(buttonCountersImpacted.withIndex().map { mkIntConst("Button_${it.index}")}.toTypedArray())))

                        if (solver.Check() == Status.SATISFIABLE) {
                            sum = buttonCountersImpacted.indices.sumOf { index ->
                                (solver.model.eval(
                                    mkIntConst("Button_${index}"),
                                    false
                                ) as IntNum).int64
                            }
                        } else {
                            error("Model isn't satisfiable")
                        }
                    }
                }
                sum
            }
        }
    }
}