package tree.other

import tree.SearchTree

abstract class AbstractBinarySearchTree<E : Comparable<E>,
        N : AbstractBinarySearchTree.AbstractBinaryNode<E, N>>(
    final override var root: N?
) : SearchTree<E, N> {
    /**
     * Factory method for creating a new binary tree node.
     */
    protected abstract fun makeNode(value: E): N

    override fun insert(value: E): N {
        val newNode: N = makeNode(value)
        insertNode(newNode)
        return newNode
    }

    override fun delete(value: E): Boolean {
        val markedNode: N = search(value) ?: return false
        deleteNode(markedNode)
        return true
    }

    override fun search(value: E): N? {
        var current: N? = root
        while (current != null && value != current.value) {
            current = if (value <= current.value) current.left else current.right
        }
        return current
    }

    override fun min(node: N): N = repeat(node) { it.left }

    override fun max(node: N): N = repeat(node) { it.right }

    override fun successor(node: N): N? {
        var current: N = node
        val rightChild: N? = current.right
        if (rightChild != null) return min(rightChild) // Leftmost node in right subtree

        // Find the lowest ancestor of current whose left child is an ancestor of current
        var ancestor: N? = current.parent
        while (ancestor != null && current == ancestor.right) {
            current = ancestor
            ancestor = ancestor.parent
        }
        return ancestor
    }

    override fun predecessor(node: N): N? {
        var current: N = node
        val leftChild: N? = current.left
        if (leftChild != null) return max(leftChild) // Rightmost node in left subtree

        // Find the lowest ancestor of current whose right child is an ancestor of current
        var ancestor: N? = current.parent
        while (ancestor != null && current == ancestor.left) {
            current = ancestor
            ancestor = ancestor.parent
        }
        return ancestor
    }

    override fun sort(): String {
        val sb = StringBuilder().append("[")
        treeWalk(root, sb)
        return sb.append("]").toString()
    }

    /**
     * Inserts a node [z] into the tree.
     */
    protected fun insertNode(z: N) {
        var current: N? = root
        var y: N? = null

        while (current != null) {
            y = current
            current = if (z.value <= current.value) current.left else current.right
        }

        z.parent = y
        if (y == null) root = z
        else if (z.value < y.value) y.left = z
        else y.right = z
    }

    /**
     * Deletes a node [z] from the tree.
     */
    protected fun deleteNode(z: N) {
        if (z.left == null) {
            transplant(z, z.right) // Replace z by its right child
        } else if (z.right == null) {
            transplant(z, z.left) // Replace z by its left child
        } else {
            val y = min(z.right!!) // y is z's successor
            if (y != z.right) {
                transplant(y, y.right)
                y.right = z.right
                y.right!!.parent = y
            }
            transplant(z, y)
            y.left = z.left
            y.left!!.parent = y
        }
    }

    /**
     * Replaces the subtree rooted at [u] with the subtree rooted at [v].
     * Essentially, [u]'s parent becomes [v]'s parent.
     */
    private fun transplant(u: N, v: N?) {
        val p: N? = u.parent
        if (p == null) root = v
        else if (u == p.left) p.left = v
        else p.right = v
        v?.parent = p
    }

    /**
     * Helper method for performing an inorder tree walk.
     */
    private fun treeWalk(current: N?, sb: StringBuilder) {
        if (current != null) {
            treeWalk(current.left, sb)
            sb.append(" ${current.value} ")
            treeWalk(current.right, sb)
        }
    }

    /**
     * Repeats the provided function [next] to a starting node [start] until it reaches `null`.
     *
     * @return The final node, prior to reaching `null`.
     */
    private fun repeat(start: N, next: (N) -> N?): N {
        var current: N = start
        var next: N? = next(current)
        while (next != null) {
            current = next
            next = next(current)
        }
        return current
    }

    /**
     * Abstract class for a tree node containing two children.
     */
    abstract class AbstractBinaryNode<E, N : AbstractBinaryNode<E, N>>(
        override var value: E,
        open var parent: N? = null,
        open var left: N? = null,
        open var right: N? = null
    ) : SearchTree.Node<E>(value, left, right)
}