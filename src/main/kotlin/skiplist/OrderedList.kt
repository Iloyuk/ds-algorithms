package skiplist

/**
 * A list that preserves ordering properties.
 */
interface OrderedList<E: Comparable<E>, N : OrderedList.Node> {
    /**
     * Inserts [value] into the list.
     */
    fun insert(value: E)

    /**
     * Deletes [value] from the list.
     *
     * @return `true` if the value was successfully deleted, or `false` if the value doesn't exist.
     */
    fun delete(value: E): Boolean

    /**
     * Returns a pointer to the node with [value]. If no node is found,
     * returns a pointer to the closest node less than that value.
     *
     * If no such node exists, returns `null`.
     */
    fun lookup(value: E): N?

    /**
     * A node in an ordered list.
     */
    interface Node
}