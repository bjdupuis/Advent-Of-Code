package util

import org.hamcrest.MatcherAssert
import org.hamcrest.Matchers.`is`
import org.junit.Test

class ExtensionsTest {
    @Test
    fun `combinations provides combinations `() {
        val list = listOf(10, 20, 30, 40, 50)

        list.combinations(3).forEach { combination ->
            println("$combination")
        }
    }

    @Test
    fun `permutations do things`() {
        val list = listOf(10, 20, 30, 40, 50)

        list.permutations(2, 5).forEach { permutation ->
            println("$permutation")
        }

        MatcherAssert.assertThat(list.permutations(3).count(), `is`(5 * 4 * 3))
        MatcherAssert.assertThat(list.permutations(2, 5).count(), `is`(5 * 4 + 5 * 4 * 3 + 5 * 4 * 3 * 2 + 5 * 4 * 3 * 2))
    }

    @Test
    fun `product yields every combination with repeats in odometer order`() {
        val result = listOf("a", "b").product(3).map { it.joinToString("") }.toList()

        MatcherAssert.assertThat(result, `is`(listOf("aaa", "aab", "aba", "abb", "baa", "bab", "bba", "bbb")))
    }

    @Test
    fun `product allows lengths longer than the pool`() {
        MatcherAssert.assertThat(listOf(1, 2, 3).product(5).count().toLong(), `is`(3L.power(5)))
    }

    @Test
    fun `product covers every length in the range`() {
        MatcherAssert.assertThat(listOf("a", "b").product(1, 3).count(), `is`(2 + 4 + 8))
        MatcherAssert.assertThat(
            listOf("a", "b").product(0, 1).toList(),
            `is`(listOf(listOf(), listOf("a"), listOf("b")))
        )
    }

    @Test
    fun `product of an empty pool only yields the empty list for length zero`() {
        val empty = emptyList<Int>()

        MatcherAssert.assertThat(empty.product(0).toList(), `is`(listOf(emptyList())))
        MatcherAssert.assertThat(empty.product(2).toList(), `is`(emptyList()))
        MatcherAssert.assertThat(empty.product(0, 2).toList(), `is`(listOf(emptyList())))
    }
}