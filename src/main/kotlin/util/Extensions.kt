package util

import com.microsoft.z3.AlgebraicNum
import com.microsoft.z3.ArithExpr
import com.microsoft.z3.ArithSort
import com.microsoft.z3.BoolExpr
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.Model
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Sort
import java.math.BigDecimal
import java.math.MathContext

fun Collection<Int>.lcm(): Long {
    val primes = generateSequence(2 to generateSequence(3) {it + 2}) { pair ->
        val currSeq = pair.second.iterator()
        val nextPrime = currSeq.next()
        nextPrime to currSeq.asSequence().filter { it % nextPrime != 0}
    }.iterator()
    var remaining = this.toMutableList()
    val primesFound = mutableListOf<Int>()
    var currentDivisor = primes.next()

    while (remaining.isNotEmpty()) {
        if (remaining.any { it % currentDivisor.first == 0 } ) {
            remaining = remaining.map {
                if (it % currentDivisor.first == 0) {
                    it / currentDivisor.first
                } else {
                    it
                }
            }.toMutableList()
            remaining.removeIf { it == 1 }
            primesFound.add(currentDivisor.first)
        } else {
            currentDivisor = primes.next()
        }
    }

    return primesFound.fold(1) { acc, i -> acc  * i}
}

infix fun Int.downUntil(to: Int): IntProgression {
    if (to >= Int.MAX_VALUE) return IntRange.EMPTY
    return this downTo (to + 1)
}

infix fun Int.toward(to: Int): IntProgression {
    val step = if (this > to) -1 else 1
    return IntProgression.fromClosedRange(this, to, step)
}

fun Int.isOdd(): Boolean = this % 2 == 1
fun Int.isEven(): Boolean = this % 2 == 0

fun <E> MutableList<E>.swapElements(first: E, second: E) {
    val index = indexOf(first)
    val value = this[indexOf(second)]
    this[indexOf(second)] = this[index]
    this[index] = value
}

fun <E> Iterable<E>.combinations(minimum: Int, maximum: Int = minimum): Sequence<List<E>> =
    sequence {
        length@ for (length in minimum..maximum) {
            val pool = this@combinations as? List<E> ?: toList()
            val n = pool.size
            if (length > n) return@sequence
            val indices = IntArray(length) { it }
            while (true) {
                yield(indices.map { pool[it] })
                var i = length
                do {
                    i--
                    if (i == -1) continue@length
                } while (indices[i] == i + n - length)
                indices[i]++
                for (j in i + 1 until length) indices[j] = indices[j - 1] + 1
            }
        }
    }

fun <E> Iterable<E>.product(minimum: Int, maximum: Int = minimum): Sequence<List<E>> =
    sequence {
        require(minimum >= 0)
        val pool = this@product as? List<E> ?: toList()
        val n = pool.size
        length@ for (length in minimum..maximum) {
            if (n == 0 && length > 0) continue@length
            val indices = IntArray(length)
            while (true) {
                yield(indices.map { pool[it] })
                var i = length
                do {
                    i--
                    if (i == -1) continue@length
                } while (indices[i] == n - 1)
                indices[i]++
                for (j in i + 1 until length) indices[j] = 0
            }
        }
    }

fun <E> Iterable<E>.permutations(minimum: Int? = null, maximum: Int? = minimum): Sequence<List<E>> =
    sequence {
        length@ for (length in (minimum ?: this@permutations.count())..(maximum ?: this@permutations.count())) {
            val pool = this@permutations as? List<E> ?: toList()
            val n = pool.size
            if (length > n) return@sequence
            val indices = IntArray(n) { it }
            val cycles = IntArray(length) { n - it }
            yield(List(length) { pool[indices[it]] })
            if (n == 0) continue@length
            cyc@ while (true) {
                for (i in length - 1 downTo 0) {
                    cycles[i]--
                    if (cycles[i] == 0) {
                        val temp = indices[i]
                        for (j in i until n - 1) indices[j] = indices[j + 1]
                        indices[n - 1] = temp
                        cycles[i] = n - i
                    } else {
                        val j = n - cycles[i]
                        indices[i] = indices[j].also { indices[j] = indices[i] }
                        yield(List(length) { pool[indices[it]] })
                        continue@cyc
                    }
                }
                continue@length
            }
        }
    }

fun <E> Iterable<E>.permutationsBreadthFirst(minimum: Int? = null, maximum: Int? = minimum): Sequence<List<E>> = sequence {
    val pool = this@permutationsBreadthFirst as? List<E> ?: toList()
    val min = minimum ?: pool.size
    val max = maximum ?: pool.size
    val queue = mutableListOf(emptyList<E>())
    
    while (queue.isNotEmpty()) {
        val current = queue.removeAt(0)
        if (current.size in min..max) yield(current)
        
        if (current.size < max) {
            for (element in pool) {
                if (element !in current) {
                    queue.add(current + element)
                }
            }
        }
    }
}

fun Long.power(exponent: Int): Long {
    var result = 1L
    for (i in 1..exponent) {
        result *= this
    }
    return result
}

fun LongRange.intersects(range: LongRange): Boolean {
    if (this.first() < range.first()) {
        if (this.last() >= range.first()) {
            return true
        }
    } else if (range.first() < this.first()) {
        if (range.last() >= this.first()) {
            return true
        }
    } else {
        return true
    }
    return false
}

fun <T> List<List<T>>.transpose(): List<List<T>> {
    if (isEmpty() || this[0].isEmpty()) {
        return emptyList()
    }

    val numRows = size
    val numCols = this[0].size

    return List(numCols) { colIndex ->
        List(numRows) { rowIndex ->
            this[rowIndex][colIndex]
        }
    }
}

fun List<String>.splitOnBlank(): List<List<String>> =
    fold(mutableListOf(mutableListOf<String>())) { acc, line ->
        if (line.isEmpty()) acc.add(mutableListOf()) else acc.last().add(line)
        acc
    }

context(ctx: Context)
infix fun <R : Sort> Expr<R>.eq(other: Expr<R>): BoolExpr = ctx.mkEq(this, other)

context(ctx: Context)
infix fun BoolExpr.and(other: BoolExpr): BoolExpr = ctx.mkAnd(this, other)

context(ctx: Context)
operator fun <R : ArithSort> Expr<R>.plus(other: Expr<R>): ArithExpr<R> = ctx.mkAdd(this, other)

context(ctx: Context)
operator fun <R : ArithSort> Expr<R>.minus(other: Expr<R>): ArithExpr<R> = ctx.mkSub(this, other)

context(ctx: Context)
operator fun <R : ArithSort> Expr<R>.times(other: Expr<R>): ArithExpr<R> = ctx.mkMul(this, other)

context(ctx: Context)
operator fun <R : ArithSort> Expr<R>.div(other: Expr<R>): ArithExpr<R> = ctx.mkDiv(this, other)

fun RealExpr.toFloat(model: Model): Float? {
    // Evaluate the expression in the model (true enables model completion)
    return when (val evaluated = model.eval(this, true)) {
        is RatNum -> {
            val num = BigDecimal(evaluated.bigIntNumerator)
            val den = BigDecimal(evaluated.bigIntDenominator)
            num.divide(den, MathContext.DECIMAL64).toFloat()
        }
        is AlgebraicNum -> {
            // For irrational numbers (e.g., sqrt(2)), convert via decimal string
            // Note: toDecimal() appends a '?' to truncated decimals, so we strip it
            val decimalStr = evaluated.toDecimal(16).removeSuffix("?")
            decimalStr.toFloatOrNull()
        }
        else -> null // Expression could not be simplified to a concrete number
    }
}
