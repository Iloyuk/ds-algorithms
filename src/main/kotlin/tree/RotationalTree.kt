package tree

/**
 * A tree with rotational properties.
 */
interface RotationalTree<E : Comparable<E>, N : SearchTree.Node<E>> {
    /**
     * Performs a left rotation on the subtrees in the given [node]. Assumes that [node]'s
     * right child exists and that the root's parent is null.
     *
     * If these properties are not met, this method does nothing.
     */
    fun leftRotate(node: N)

    /**
     * Performs a right rotation on the subtrees in the given [node]. Assumes that [node]'s
     * left child exists and that the root's parent is null.
     *
     * If these properties are not met, this method does nothing.
     */
    fun rightRotate(node: N)
}