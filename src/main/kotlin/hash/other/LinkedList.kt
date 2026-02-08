package hash.other

/**
 * Doubly linked list implementation, with a head pointer.
 */
open class LinkedList<E>() : AbstractMutableList<E>() {
    override var size: Int = 0
    var head: Node<E>? = null

    /**
     * Adds [element] to the front of the list.
     *
     * @return `true`, always.
     */
    override fun add(element: E): Boolean {
        val newNode: Node<E> = Node(element, null, head)
        head?.let { it.prev = newNode }
        head = newNode
        size++
        return true
    }

    override fun remove(element: E): Boolean {
        val markedNode: Node<E>? = search(element)
        if (markedNode != null) {
            if (markedNode.prev != null) {
                markedNode.prev?.next = markedNode.next
            } else {
                head = markedNode.next
            }
            if (markedNode.next != null) {
                markedNode.next?.prev = markedNode.prev
            }
            size--
            return true
        } else {
            return false
        }
    }

    override fun removeAt(index: Int): E {
        TODO("Implementation not needed for this assignment")
    }

    override fun add(index: Int, element: E) {
        TODO("Implementation not needed for this assignment")
    }

    override fun get(index: Int): E {
        var current: Node<E>? = head
        for (i in 0..index) {
            if (current == null) throw IndexOutOfBoundsException("Invalid index provided")
            if (i == index) return current.key
            current = current.next
        }
        throw IndexOutOfBoundsException("Invalid index parameter")
    }

    override fun set(index: Int, element: E): E {
        var current: Node<E>? = head
        for (i in 0..index) {
            if (current == null) throw IndexOutOfBoundsException("Invalid index provided")
            if (i == index) {
                val old: E = current.key // Previous element
                current.key = element // Replace it with new
                return old
            }
            current = current.next
        }
        throw IndexOutOfBoundsException("Invalid index provided")
    }

    override fun toString(): String {
        var current: Node<E>? = head
        val output: StringBuilder = StringBuilder("[ ")

        while (current != null) {
            output.append(current.key.toString()).append(" ")
            current = current.next
        }
        output.append("]")
        return output.toString()
    }

    /**
     * Returns the node pointer [key] is found, otherwise returns `null`.
     */
    fun search(key: E): Node<E>? {
        var current: Node<E>? = head
        while (current != null && current.key != key) {
            current = current.next
        }
        return current
    }

    /**
     * Inner node class for the `LinkedList` object.
     * @property key Holds the value of the node.
     * @property prev Pointer to the previous list node.
     * @property next Pointer to the next list node.
     */
    inner class Node<E>(
        var key: E,
        var prev: Node<E>? = null,
        var next: Node<E>? = null
    )
}