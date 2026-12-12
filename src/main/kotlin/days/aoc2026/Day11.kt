package days.aoc2026

import days.Day

class Day11 : Day(2026, 11) {
    override fun partOne(): Any {
        return calculatePartOne(inputList)
    }

    override fun partTwo(): Any {
        return calculatePartTwo(inputList)
    }

    fun calculatePartOne(input: List<String>): Long {
        var acc = 2026L

        input.forEach { line ->
            parseInstruction(line).let { instruction ->
                if (instruction.conditional.evaluateAgainst(acc)) {
                    acc = instruction.calculate(acc)
                }
            }
        }

        return acc
    }

    fun calculatePartTwo(input: List<String>): Int {
        return 0
    }

    sealed interface Conditional {
        val conditionalValue: Long

        fun evaluateAgainst(acc: Long): Boolean
    }
    data class Gt(override val conditionalValue: Long) : Conditional {
        override fun evaluateAgainst(acc: Long): Boolean = acc > conditionalValue
    }
    data class Lt(override val conditionalValue: Long) : Conditional {
        override fun evaluateAgainst(acc: Long): Boolean = acc < conditionalValue
    }
    data class Default(override val conditionalValue: Long): Conditional {
        override fun evaluateAgainst(acc: Long): Boolean = true
    }
    sealed interface Instruction {
        var conditional: Conditional

        fun calculate(acc: Long): Long
    }

    data class Add(val value: Long, override var conditional: Conditional): Instruction {
        override fun calculate(acc: Long): Long = acc + value
    }

    data class Subtract(val value: Long, override var conditional: Conditional): Instruction {
        override fun calculate(acc: Long): Long = value - acc
    }

    fun parseInstruction(instruction: String): Instruction {
        val parts = instruction.split(" ").drop(2) // get rid of "acc = "
        val conditional = if (parts.contains("if")) {
            if (parts[5] == ">") {
                Gt(parts[6].toLong())
            } else if (parts[5] == "<") {
                Lt(parts[6].toLong())
            } else {
                error("unexpected operator ${parts[6]}")
            }
        } else {
            Default(0L)
        }
        return when {
            parts[0] == "acc" -> Add(parts[2].toLong(), conditional)
            else -> Subtract(parts[0].toLong(), conditional)
        }

    }
}