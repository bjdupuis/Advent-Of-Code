package util

import kotlin.math.absoluteValue


open class Array2d<T>(val width: Int, val height: Int, private val default: T?) {
    constructor (width: Int, height: Int, initializer: (Int,Int) -> T?) : this(width, height, null) {
        for (x in 0 until width) {
            for (y in 0 until height) {
                storage[y][x] = initializer.invoke(x, y)
            }
        }
    }

    protected val storage = Array<Array<Any?>>(height) {
        Array(width) { default }
    }

    fun getRow(y: Int): Array<T> =
        storage[y] as Array<T>

    fun swapRows(r1: Int, r2: Int) {
        for (x in columnIndices) {
            val i = storage[r1][x]
            storage[r1][x] = storage[r2][x]
            storage[r2][x] = i
        }
    }

     fun getColumn(x: Int): Array<T> {
         return Array(storage.size) {storage[it][x]} as Array<T>
     }

    operator fun <T> get(point: Point2d): T? {
        return storage[point.y][point.x] as T?
    }

    operator fun <T> set(point: Point2d, value: T?) {
        storage[point.y][point.x] = value
    }

    fun <T> find(value: T): Sequence<Point2d> = sequence {
        for (row in rowIndices) {
            for (col in columnIndices) {
                Point2d(col, row).let {
                    if (get(it) as T? == value) {
                        yield(it)
                    }
                }
            }
        }
    }

    /** Mirror left-to-right: column x becomes column (width - 1 - x). */
    fun flipHorizontal(): Array2d<T> =
        Array2d<T>(width, height) { x, y -> storage[y][maxColumnIndex - x] as T? }

    /** Mirror top-to-bottom: row y becomes row (height - 1 - y). */
    fun flipVertical(): Array2d<T> =
        Array2d<T>(width, height) { x, y -> storage[maxRowIndex - y][x] as T? }

    /** Rotate 90° clockwise. The result is height wide and width tall. */
    fun rotateClockwise(): Array2d<T> =
        Array2d<T>(height, width) { x, y -> storage[maxRowIndex - x][y] as T? }

    /** Rotate 90° counterclockwise. The result is height wide and width tall. */
    fun rotateCounterClockwise(): Array2d<T> =
        Array2d<T>(height, width) { x, y -> storage[x][maxColumnIndex - y] as T? }

    /** Rotate 180°. Same as flipping both horizontally and vertically. */
    fun rotate180(): Array2d<T> =
        Array2d<T>(width, height) { x, y -> storage[maxRowIndex - y][maxColumnIndex - x] as T? }

    val rowIndices: IntRange = (0 until height)
    val columnIndices: IntRange = (0 until width)

    val maxColumnIndex = width - 1
    val maxRowIndex = height - 1
}

class FloatMatrix(width: Int, height: Int, initializer: (Int,Int) -> Float?) : Array2d<Float>(width, height, initializer) {
    fun gaussianJordanReduce(): List<Float> {
        var h = 0
        var k = 0
        while (h <= maxRowIndex && k <= maxColumnIndex) {
            // find the row with the maximum absolute value in our pivot column
            val iMax = (h .. maxRowIndex).maxBy { (storage[it][k] as Float).absoluteValue }
            if (storage[iMax][k] == 0F) {
                k++
            } else {
                swapRows(h, iMax)

                for (i in h + 1 .. maxRowIndex) {
                    val factor = storage[i][k] as Float / storage[h][k] as Float
                    storage[i][k] = 0
                    for (j in k + 1 .. maxColumnIndex) {
                        storage[i][j] = storage[i][j] as Float - (storage[h][j] as Float * factor)
                    }
                }
                h++
                k++
            }
        }

        return getColumn(maxColumnIndex).toList()
    }
}

class CharArray2d(val width: Int, val height: Int, private val default: Char): Cloneable {

    constructor(stringList: List<String>) : this(stringList.maxBy { it.length }.length, stringList.size, ' ') {
        stringList.forEachIndexed { y, s ->
            s.forEachIndexed { x, c ->
                storage[y][x] = c
            }
        }
    }

    public override fun clone(): Any {
        val clone = CharArray2d(width, height, default)
        storage.forEachIndexed { index, chars ->
            clone.storage[index] = CharArray(width) { x -> chars[x] }
        }

        return clone
    }

    private val storage = Array(height) {
        CharArray(width) { default }
    }

    fun getRow(y: Int): CharArray =
        storage[y]


    fun getColumn(x: Int): CharArray {
        return CharArray(storage.size) { storage[it][x] }
    }

    operator fun get(point: Point2d): Char {
        return storage[point.y][point.x]
    }

    operator fun set(point: Point2d, value: Char) {
        storage[point.y][point.x] = value
    }

    fun findFirst(value: Char): Point2d? {
        iterator().forEach {
            if (this[it] == value) {
                return it
            }
        }
        return null
    }

    fun find(value: Char): Sequence<Point2d> = sequence {
        iterator().forEach {
            if (this@CharArray2d[it] == value) {
                yield(it)
            }
        }
    }

    fun iterator(): Iterator<Point2d> = object : Iterator<Point2d> {
        var currentRow = 0
        var currentColumn = 0
        override fun hasNext() =
            currentRow < height && currentColumn < width

        override fun next(): Point2d {
            val point = Point2d(currentColumn, currentRow)
            if (currentColumn == width - 1) {
                currentColumn = 0
                currentRow++
            } else {
                currentColumn++
            }
            return point
        }

    }

    val rowIndices: IntRange = (0 until height)
    val columnIndices: IntRange = (0 until width)

    val maxColumnIndex = width - 1
    val maxRowIndex = height - 1

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CharArray2d

        if (width != other.width) return false
        if (height != other.height) return false
        return storage.contentDeepEquals(other.storage)
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + storage.contentDeepHashCode()
        return result
    }

    fun print() {
        for (y in rowIndices) {
            val row = getRow(y)
            for (x in row.indices) {
                print(row.get(x))
            }
            println()
        }
    }


}