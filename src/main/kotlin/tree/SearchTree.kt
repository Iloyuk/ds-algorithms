package tree

/**
 * Interface for a tree-like data structure that supports operations for sorting and searching.
 */
interface SearchTree<E : Comparable<E>, N : SearchTree.Node<E>> {
    var root: N?

    /**
     * Inserts [value] into the tree.
     *
     * @return A pointer to the node which got inserted.
     */
    fun insert(value: E): N

    /**
     * Deletes [value] from the tree. If there are multiple nodes with the same [value],
     * the first-found node gets deleted.
     *
     * @return `true` if the value was successfully deleted, or `false` if the value doesn't exist.
     */
    fun delete(value: E): Boolean

    /**
     * Performs an inorder tree walk, starting from the [root].
     *
     * @return A string representing the list of elements, in order.
     */
    fun sort(): String

    /**
     * Searches for [value] in the tree.
     *
     * @return The node associated with that value, or `null` if it doesn't exist.
     */
    fun search(value: E): N?

    /**
     * Finds the node with the smallest element in a tree or subtree, given a root/subroot [node]
     */
    fun min(node: N): N

    /**
     * Finds the node with the biggest element in a tree or subtree, given a root/subroot [node]
     */
    fun max(node: N): N

    /**
     * Finds the next-adjacent node greater than the provided [node]'s value.
     */
    fun successor(node: N): N?

    /**
     * Finds the next-adjacent node smaller than the provided [node]'s value.
     */
    fun predecessor(node: N): N?

    /**
     * A node in the search tree.
     */
    open class Node<E>(
        open var value: E,
        vararg var children: Node<E>?
    ) {
        override fun equals(other: Any?): Boolean {
            return if (other is Node<E>) {
                this.value == other.value
            } else {
                false
            }
        }

        override fun hashCode(): Int = value?.hashCode() ?: 0
    }
}