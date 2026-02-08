package hash

import hash.other.LinkedList
import kotlin.math.abs
import kotlin.random.Random

/**
 * Concrete implementation of a data structure that uses hashing to store information.
 */
class TextHash(
    val size: Int
) : Hash<String, Int> {
    // Randomized values for hashing, a and b are different upon each object creation
    private val a: Int = Random.nextInt(1, PRIME_VAL)
    private val b: Int = Random.nextInt(0, PRIME_VAL)

    // Table of buckets and list of all the keys
    val table: MutableList<LinkedList<TableEntry>> = MutableList(size) { LinkedList() }
    val keys: MutableList<String> = LinkedList()

    companion object {
        const val PRIME_VAL: Int = 27644437
    }

    override fun insert(key: String, value: Int) {
        val bucket: LinkedList<TableEntry> = table[abs(key.hash()) % size]
        val entry = bucket.search(TableEntry(key))

        if (entry == null) { // If this is a new entry
            bucket.add(TableEntry(key, value))
            // Add the key into the list of keys
            keys.add(key)
        } else { // If the entry already exists, overwrite its existing value
            entry.key.value = value
        }
    }

    override fun delete(key: String): Boolean {
        // Delete the key from the list of keys
        keys.remove(key)
        // Delete the entry from the bucket
        val bucket: LinkedList<TableEntry> = table[abs(key.hash()) % size]
        return bucket.remove(TableEntry(key))
    }

    override fun increase(key: String): Boolean {
        val entry = table[abs(key.hash()) % size].search(TableEntry(key))
        if (entry == null) {
            return false
        } else {
            entry.key.value++
            return true
        }
    }

    override fun find(key: String): Int? {
        return table[abs(key.hash()) % size]
            .search(TableEntry(key))
            ?.key
            ?.value
    }

    override fun listAllKeys(): List<String> = keys

    /**
     * @return A numerical hash of the key.
     */
    private fun String.hash(): Int {
        val k: Int = this.sumOf { it.code }
        return ((a * k + b) % PRIME_VAL) % size
    }

    /**
     * A container class for storing [key]-[value] pairs.
     */
    inner class TableEntry(val key: String, var value: Int) {
        constructor(key: String) : this(key, 0)

        override fun equals(other: Any?): Boolean {
            return if (other is TableEntry) this.key == other.key else false
        }

        override fun hashCode(): Int = key.hash()
    }
}