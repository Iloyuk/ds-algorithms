package tree

import tree.other.AbstractBinarySearchTree
import tree.RotationalTree
import java.awt.Color

/**
 * A red-black tree with self-balancing properties.
 *
 * @param root The root node of the binary tree.
 */
class RedBlackTree<E: Comparable<E>>(
    root: Node? = null
) : AbstractBinarySearchTree<E, RedBlackTree<E>.Node>(root),
    RotationalTree<E, RedBlackTree<E>.Node> {
    val height: Int
        get() = getHeight(root)

    override fun makeNode(value: E): Node = Node(value, color = Color.RED)

    override fun insert(value: E): Node {
        val newNode: Node = super.insert(value)
        insertFixup(newNode)
        return newNode
    }

    override fun delete(value: E): Boolean {
        return super.delete(value)
    }

    override fun leftRotate(node: Node) {
        val other: Node = node.right ?: return

        node.right = other.left
        if (other.left != null) other.left!!.parent = node

        other.parent = node.parent
        if (node.parent == null) root = other
        else if (node == node.parent!!.left) node.parent!!.left = other
        else node.parent!!.right = other

        other.left = node
        node.parent = other
    }

    override fun rightRotate(node: Node) {
        val other: Node = node.left ?: return

        node.left = other.right
        if (other.right != null) other.right!!.parent = node

        other.parent = node.parent
        if (node.parent == null) root = other
        else if (node == node.parent!!.right) node.parent!!.right = other
        else node.parent!!.left = other

        other.right = node
        node.parent = other
    }

    private fun insertFixup(node: Node) {
        var z: Node = node

        while (z.parent?.color == Color.RED) {
            val p: Node = z.parent ?: break // z's parent
            val gp: Node = p.parent ?: break // z's parent's parent

            if (p == gp.left) { // If z's parent is a left child
                val y: Node? = gp.right // y is z's uncle
                if (y?.color == Color.RED) { // If z's parent and uncle are both red
                    p.color = Color.BLACK
                    y.color = Color.BLACK
                    gp.color = Color.RED
                    z = gp
                } else {
                    if (z == p.right) {
                        z = p
                        leftRotate(z)
                    }
                    p.color = Color.BLACK
                    gp.color = Color.RED
                    rightRotate(gp)
                }
            } else if (p == gp.right) {
                val y: Node? = gp.left
                if (y?.color == Color.RED) {
                    p.color = Color.BLACK
                    y.color = Color.BLACK
                    gp.color = Color.RED
                    z = gp
                } else {
                    if (z == p.left) {
                        z = p
                        rightRotate(z)
                    }
                    p.color = Color.BLACK
                    gp.color = Color.RED
                    leftRotate(gp)
                }
            }
        }
        root?.color = Color.BLACK
    }

    private fun getHeight(root: Node?): Int {
        if (root == null) return -1
        val leftHeight: Int = getHeight(root.left)
        val rightHeight: Int = getHeight(root.right)
        return 1 + kotlin.math.max(leftHeight, rightHeight)
    }

    /**
     * A node in a red-black tree, having a [color] property.
     */
    inner class Node(
        value: E,
        parent: Node? = null,
        left: Node? = null,
        right: Node? = null,
        var color: Color = Color.RED
    ) : AbstractBinaryNode<E, Node>(value, parent, left, right)
}