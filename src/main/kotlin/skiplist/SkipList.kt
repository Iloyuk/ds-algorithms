package skiplist

import kotlin.random.Random

/**
 * A skip list data structure with ordering properties.
 */
class SkipList : OrderedList<Int, SkipList.Node> {
    var head: Node = Node(Int.MIN_VALUE)

    override fun insert(value: Int) {
        var prev: Node = lookup(value) ?: head // Closest node less than value

        // Go to the bottom layer of the node
        var nodeDown: Node? = prev.down
        while (nodeDown != null) {
            prev = nodeDown
            nodeDown = nodeDown.down
        }

        // markedNode is the bottom-layer node that is adjacent-left to the new value
        val next = prev.next
        val newNode = Node(value, prev = prev, next = next)
        prev.next = newNode
        if (next != null) {
            next.prev = newNode
        }

        // Randomly insert new layers
        if (flipCoin()) insertLayer(newNode)
    }

    override fun delete(value: Int): Boolean {
        var markedNode: Node? = lookup(value) // Closest node less than value
        if (markedNode == null || markedNode.key != value) {
            return false // Value doesn't exist
        }

        // Climb up the stack and unlink/fix pointers
        while (markedNode != null) {
            val left = markedNode.prev
            val right = markedNode.next
            left?.next = right
            right?.prev = left
            markedNode = markedNode.up
        }
        return true
    }

    override fun lookup(value: Int): Node? {
        var current: Node = head
        while (true) {
            if (current != head && current.key == value) { // Found the node
                while (current.down != null) {
                    current = current.down
                }
                return current // Return the lowest-layer node
            }

            val nextRight: Node? = current.next
            val nextDown: Node? = current.down

            current = if (nextRight != null && nextRight.key <= value) nextRight else nextDown
                // If we are at the lowest layer, return where we are.
                ?: return if (current.key == Int.MIN_VALUE) null else current
        }
    }

    private fun insertLayer(node: Node) {
        val newNode = Node(node.key, down = node) // newNode is directly above node
        node.up = newNode

        // Find a node to our left that has an up pointer
        var highestLeft: Node? = node.prev
        while (highestLeft != null && highestLeft.up == null) {
            highestLeft = highestLeft.prev
        }
        if (highestLeft == null) highestLeft = head // We are too far left

        if (highestLeft == head && head.up == null) { // head IS the highestLeft
            // Create another head that's one layer up from the current layer
            val newHead = Node(Int.MIN_VALUE, down = head)
            head.up = newHead
            head = newHead
            newHead.next = newNode
            newNode.prev = newHead
        } else {
            // There is a non-head node to our left that has an above level
            val leftAbove: Node = highestLeft.up!!
            val leftAboveNext: Node? = leftAbove.next
            newNode.next = leftAboveNext
            if (leftAboveNext != null) {
                leftAboveNext.prev = newNode
            }
            leftAbove.next = newNode
            newNode.prev = leftAbove
        }

        if (flipCoin()) insertLayer(newNode)
    }

    override fun toString(): String {
        var current: Node? = head
        while (current?.down != null) { // Traverse to the lowest layer
            current = current.down
        }
        current = current?.next // Skip the head

        val sb = StringBuilder("[")
        while (current != null) { // Traverse like a normal list
            sb.append(" ${current.key}")
            current = current.next
        }
        return sb.append(" ]").toString()
    }

    /**
     * Prints the full skip list, including all the node layers.
     */
    fun toStringFull(): String {
        val sb = StringBuilder()

        // Collect heads in all layers from top to bottom
        val heads = mutableListOf<Node>()
        var layerHead: Node? = head
        while (layerHead != null) {
            heads.add(layerHead)
            layerHead = layerHead.down
        }

        // Print each level
        for (i in heads.indices) {
            var current: Node? = heads[i]
            while (current != null) {
                val v = when (current.key) {
                    Int.MIN_VALUE -> "-∞"
                    else -> current.key.toString()
                }
                sb.append(v)
                current = current.next
                if (current != null) sb.append(" -> ")
            }
            if (i != heads.lastIndex) sb.append('\n')
        }

        return sb.toString()
    }

    /**
     * Has a 50% chance of returning `true`, and 50% chance of returning `false`.
     */
    private fun flipCoin(): Boolean = Random.nextInt(100) < 50

    /**
     * A node for a skip list.
     * @property key The value it holds.
     * @property up Pointer to the node above.
     * @property down Pointer to the node down.
     * @property prev Pointer to the previous node.
     * @property next Pointer to the next node.
     */
    inner class Node(
        var key: Int,
        var up: Node? = null,
        val down: Node? = null,
        var prev: Node? = null,
        var next: Node? = null
    ) : Comparable<Node>, OrderedList.Node {
        override fun compareTo(other: Node): Int = this.key.compareTo(other.key)
    }
}