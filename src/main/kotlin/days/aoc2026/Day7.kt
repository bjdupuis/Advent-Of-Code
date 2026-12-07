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

/*
 * ---------------------------------------------------------------------------
 * Claude's advice: more idiomatic Kotlin for this solution (Dec 2026)
 * ---------------------------------------------------------------------------
 * Verified to pass Day7Test and to give the same real-input answers as above
 * (10044,11358 / 10292,14807). And z3 isn't a cop-out: part two is about
 * 1,800 linear equations, and choosing a solver over writing your own
 * elimination is good judgement.
 *
 *   sealed interface Rule { val name: String }
 *   data class At(override val name: String, val x: Int, val y: Int) : Rule
 *   data class Offset(override val name: String, val dx: Int, val dy: Int, val from: String) : Rule
 *   data class Between(override val name: String, val first: String, val second: String) : Rule
 *
 *   // "A is at 1,2" / "B is +17,-161 from A" / "D is between E and B"
 *   fun parseRule(line: String): Rule {
 *       val words = line.split(" ")
 *       val name = words[0]
 *       return when (words[2]) {
 *           "at" -> words[3].split(",").let { (x, y) -> At(name, x.toInt(), y.toInt()) }
 *           "between" -> Between(name, words[3], words[5])
 *           else -> words[2].split(",").let { (dx, dy) -> Offset(name, dx.toInt(), dy.toInt(), words[4]) }
 *       }
 *   }
 *
 *   fun calculatePartOne(input: List<String>): String {
 *       val rules = input.map(::parseRule).associateBy { it.name } // last rule per name wins
 *       val known = mutableMapOf<String, Point2d>()
 *       fun positionOf(name: String): Point2d = known.getOrPut(name) {
 *           when (val rule = rules.getValue(name)) {
 *               is At -> Point2d(rule.x, rule.y)
 *               is Offset -> positionOf(rule.from) + Point2d(rule.dx, rule.dy)
 *               is Between -> (positionOf(rule.first) + positionOf(rule.second)) / 2
 *           }
 *       }
 *       return positionOf("SHOVEL").let { "${it.x},${it.y}" }
 *   }
 *
 *   fun calculatePartTwo(input: List<String>): String = solveFor("X", input)
 *
 *   fun solveFor(target: String, input: List<String>): String = Context().use { ctx ->
 *       with(ctx) {
 *           val solver = mkSolver()
 *           for (rule in input.map(::parseRule)) {
 *               val (x, y) = when (rule) {
 *                   is At -> mkReal(rule.x) to mkReal(rule.y)
 *                   is Offset -> mkPoint2df(rule.from).let { it.x + mkReal(rule.dx) to it.y + mkReal(rule.dy) }
 *                   is Between -> {
 *                       val a = mkPoint2df(rule.first)
 *                       val b = mkPoint2df(rule.second)
 *                       (a.x + b.x) / mkReal(2) to (a.y + b.y) / mkReal(2)
 *                   }
 *               }
 *               val point = mkPoint2df(rule.name)
 *               solver.add(point.x eq x, point.y eq y)
 *           }
 *           check(solver.check() == Status.SATISFIABLE) { "No layout satisfies every rule" }
 *
 *           val point = mkPoint2df(target)
 *           val x = solver.model.evaluate(point.x, false) as RatNum
 *           val y = solver.model.evaluate(point.y, false) as RatNum
 *
 *           // SATISFIABLE only means "some answer exists". Rule this one out: if nothing else fits, it's the only one.
 *           solver.add(mkNot((point.x eq x) and (point.y eq y)))
 *           check(solver.check() == Status.UNSATISFIABLE) { "$target isn't pinned down; another position also fits" }
 *           check(x.isWhole && y.isWhole) { "$target is at a fraction: $x,$y" }
 *           "${x.bigIntNumerator},${y.bigIntNumerator}"
 *       }
 *   }
 *
 *   private val RatNum.isWhole get() = bigIntDenominator == BigInteger.ONE
 *
 *   (imports: com.microsoft.z3.RatNum, java.math.BigInteger, util.and, util.div; drop
 *   Point2df, mkPoint2d and times)
 *
 * Learnings:
 * - Parse once, into types. Both parts read the same three kinds of line, but
 *   each part picks the words out by index on its own, and the indexes differ by
 *   one because part one has already dropped "is" (instruction[1]) and part two
 *   hasn't (formula[2]). A sealed Rule parsed in one place gives both parts names
 *   instead of positions (rule.from, rule.first), and `when (rule)` is checked by
 *   the compiler to cover every kind.
 * - Write the rule the way the puzzle says it. "Between" is (a + b) / 2, and on
 *   Reals that division is exact, so it can say exactly that. Building an (x, y)
 *   pair per rule and doing one solver.add(...) for both axes also removes the
 *   paired x/y lines from every branch.
 * - Make the solver prove the answer, not just find one. Yesterday's bug (an X
 *   that wasn't pinned down) would have shown up at once with the "rule it out,
 *   expect UNSATISFIABLE" check. Cheap insurance any time you use z3 for AoC.
 * - Read exact values out of the model. Reals come back as RatNum (a fraction),
 *   so check the denominator is 1 and print the numerator. Going through Float
 *   loses that: Float only keeps about 7 digits, and .toInt() truncates, so an
 *   X of 10292.5 would quietly print as 10292.
 * - Don't call solver.check() just to print it. error("...${solver.check()}")
 *   runs the whole solve a second time. Keep the status in a val, or use
 *   check(...) { message } as above.
 * - with(ctx) once around everything, not once per line. And Context().use { }
 *   returns its lambda's last expression, so the function can be
 *   `= Context().use { ... }` with no `return` statements.
 * - Part one: input.associateBy { it.name } is instructionMapOf in one line.
 *   Name what it does with duplicates (keeps the last), since that's exactly what
 *   bit part two. A local recursive fun plus getOrPut memoizes positionOf, so
 *   every shared point is worked out only once.
 * - `when (words[2]) { "at" -> ... }` (when with a subject) instead of
 *   `when { instruction.first() == "at" -> ... }`.
 * - Bonus: solveFor("SHOVEL", input) also gives 10044,11358, and proves it unique
 *   and whole, so one model answers both parts.
 */
