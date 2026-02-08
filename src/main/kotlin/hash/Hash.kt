package hash

/**
 * Interface for a data structure that uses hashing to store key-value pairs, with the value
 * being a `Number`.
 */
interface Hash<K, V : Number> {
    /**
     * Inserts [key] with an associated [value] into the structure.
     * If the same [key] is inserted again, then its old [value] is overwritten with the new value.
     */
    fun insert(key: K, value: V)

    /**
     * Deletes [key] from the structure.
     *
     * @return `true` if the key was successfully deleted, or `false` if the key doesn't exist.
     */
    fun delete(key: K): Boolean

    /**
     * Increases the value of [key] by a specific amount. The amount incremented by is
     * usually one, but it depends on the implementation.
     *
     * @return `true` if the value was successfully increased, or `false` if the key doesn't exist.
     */
    fun increase(key: K): Boolean

    /**
     * @return The value associated with [key], or `null` if the key doesn't exist.
     */
    fun find(key: K): V?

    /**
     * @return A list of all the current keys in the structure.
     */
    fun listAllKeys(): List<K>
}