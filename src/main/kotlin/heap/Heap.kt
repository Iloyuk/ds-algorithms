package heap

/**
 * Interface for a heap object satisfying heap properties.
 */
interface Heap<E : Comparable<E>, N : Heap.Node<E>> {
    /**
     * Inserts [key] into the heap.
     *
     * @return A pointer to the node that has [key].
     */
    fun insert(key: E): N

    /**
     * Returns a pointer to the node with the smallest key, or `null` if the heap is empty.
     */
    fun minimum(): N?

    /**
     * Removes the node with the smallest key from the heap.
     *
     * @return A pointer to the removed node, or `null` if the heap is empty.
     */
    fun extractMin(): N?

    /**
     * Returns a new heap that contains all the nodes of the two heaps provided.
     */
    fun union(other: Heap<E, N>): Heap<E, N>

    /**
     * Assigns [newKey] to the provided [node]. Requires the new key to be greater than
     * the current key.
     */
    fun decreaseKey(node: N, newKey: E)

    /**
     * Deletes [node] from the heap.
     */
    fun delete(node: N)

    /**
     * Finds [key] in the heap.
     *
     * @return A pointer to the node that contains [key], or `none` if it doesn't exist.
     */
    fun search(key: E): N?

    /**
     * A node in a heap structure.
     *
     * @property key The value it contains.
     */
    interface Node<E : Comparable<E>> : Comparable<Node<E>> {
        var key: E
        override fun compareTo(other: Node<E>): Int = this.key.compareTo(other.key)
    }
}