package days.aoc2026

import com.microsoft.z3.Context
import com.microsoft.z3.Status
import days.Day
import util.Point2d
import util.Point2df
import util.mkPoint2d
import util.times
import util.plus
import util.eq
import util.mkPoint2df

class Day7 : Day(2026, 7) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): String {
        val instructionMap = instructionMapOf(input)

        return positionOf("SHOVEL", instructionMap).let {
            "${it.x},${it.y}"
        }
    }

    fun calculatePartTwo(input: List<String>): String {
        // cop out... I'm not writing a solver.
        Context().use { ctx ->
            val solver = ctx.mkSolver()

            input.forEach {
                val key = it.split(" ").first()
                val formula = it.split(" ").drop(1)
                with(ctx) {
                    val variable = mkPoint2df(key)
                    when (formula.drop(1).first()) {
                        "at" -> {
                            val (x, y) = formula[2].split(",")
                            solver.add(variable.x eq mkReal(x.toInt()))
                            solver.add(variable.y eq mkReal(y.toInt()))
                        }

                        "between" -> {
                            val other1 = mkPoint2df(formula[2])
                            val other2 = mkPoint2df(formula[4])
                            solver.add(variable.x * mkReal(2) eq (other1.x + other2.x))
                            solver.add(variable.y * mkReal(2) eq (other1.y + other2.y))
                        }

                        else -> {
                            val (x, y) = formula[1].split(",")
                            val other = mkPoint2df(formula[3])
                            solver.add(variable.x eq (other.x + mkReal(x)))
                            solver.add(variable.y eq (other.y + mkReal(y)))
                        }
                    }
                }
            }

            if (solver.check() == Status.SATISFIABLE) {
                return ctx.mkPoint2df("X").eval(solver.model).let { point ->
                    "${point.x.toInt()},${point.y.toInt()}"
                }
            } else {
                error("Solver isn't satisfiable: ${solver.check()}")
            }
        }
    }

    fun positionOf(location: String, instructionMap: Map<String, List<String>>): Point2d {
        val instruction = instructionMap[location]?.drop(1) ?: error("Key '${location}' not found ")
        return when {
            instruction.first() == "at" -> {
                val (x,y) = instruction[1].split(",")
                Point2d(x.toInt(), y.toInt())
            }
            instruction.first() == "between" -> (positionOf(instruction[1], instructionMap) + (positionOf(instruction[3], instructionMap))) / 2
            else -> {
                val (x,y) = instruction[0].split(",")
                val delta = Point2d(x.toInt(), y.toInt())
                delta + positionOf(instruction[2], instructionMap)
            }
        }
    }

    fun instructionMapOf(input:List<String>): Map<String,List<String>> {
        val map = mutableMapOf<String,List<String>>()
        input.forEach { instruction ->
            instruction.split(" ").let { separated ->
                map[separated.first()] = separated.drop(1)
            }
        }
        return map
    }
}