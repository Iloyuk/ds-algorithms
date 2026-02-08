package heap

/**
 * A collection of binary trees satisfying the binomial heap properties.
 */
class BinomialHeap : Heap<Int, BinomialHeap.Node> {
    var head: Node? = null

    override fun insert(key: Int): Node {
        val node = Node(key)
        BinomialHeap().apply {
            head = node
        }.also { this.union(it) }
        return node
    }

    override fun minimum(): Node? {
        var current = head
        var minNode: Node? = null
        var minKey = Int.MAX_VALUE
        while (current != null) {
            if (current.key < minKey) {
                minKey = current.key
                minNode = current
            }
            current = current.sibling
        }
        return minNode
    }

    override fun extractMin(): Node? {
        val minNode: Node = minimum() ?: return null

        // Remove minNode from the root list
        var prev: Node? = null
        var current: Node? = head
        while (current !== minNode) {
            prev = current
            current = current?.sibling
        }
        if (prev == null) head = current.sibling // minNode was the head
        else prev.sibling = current.sibling

        // Take minNode's children and reverse their order
        val childrenHead = minNode.child?.reverse()

        // newHeap is the reversed order of minChild's siblings
        val newHeap = BinomialHeap().apply {
            head = childrenHead
        }

        // Delete all the parents from the children
        var child: Node? = childrenHead
        while (child != null) {
            child.parent = null
            child = child.sibling
        }

        this.union(newHeap)
        return minNode
    }

    override fun union(other: Heap<Int, Node>): BinomialHeap {
        require(other is BinomialHeap)
        val thisHead: Node? = this.head
        if (thisHead == null) { // Take the other list's head
            this.head = other.head
            return this
        }
        val otherHead: Node = other.head ?: return this

        // Both heaps are not empty, so we merge and consolidate them
        val merged: Node = thisHead.merge(otherHead)
        this.head = consolidate(merged)
        return this
    }

    override fun decreaseKey(node: Node, newKey: Int) {
        require(node.key > newKey)
        node.key = newKey
        var y: Node = node
        var z: Node? = y.parent
        while (z != null && y.key < z.key) {
            y.key = z.key.also { z.key = y.key }
            y = z
            z = y.parent
        }
    }

    override fun delete(node: Node) {
        decreaseKey(node, Int.MIN_VALUE)
        extractMin()
    }

    /**
     * Consolidates a merged root list, preserving their binomial tree properties.
     */
    private fun consolidate(head: Node): Node {
        var prev: Node? = null
        var current: Node = head
        var next: Node? = current.sibling

        var newHead: Node = head
        while (next != null) {
            val nextSibling: Node? = next.sibling
            if (current.degree != next.degree ||
                (nextSibling != null && nextSibling.degree == current.degree)) {
                prev = current
                current = next
            } else {
                if (current.key <= next.key) {
                    current.sibling = nextSibling
                    next.link(current)
                } else {
                    if (prev == null) newHead = next
                    else prev.sibling = next
                    current.link(next)
                    current = next
                }
            }
            next = current.sibling
        }
        return newHead
    }

    override fun search(key: Int): Node? {
        return searchFrom(head, key)
    }

    private fun searchFrom(node: Node?, key: Int): Node? {
        var current = node
        while (current != null) {
            if (current.key == key) return current
            else if (current.key <= key) {
                val foundInChild = searchFrom(current.child, key)
                if (foundInChild != null) return foundInChild
            }
            current = current.sibling
        }
        return null
    }

    override fun toString(): String {
        val sb = StringBuilder()
        var current: Node? = head
        while (current != null) {
            sb.append("Key: ${current.key}, Degree: ${current.degree}\n")
            current = current.sibling
        }
        return sb.toString()
    }

    /**
     * A node in a binomial heap.
     *
     * @property parent The node's parent.
     * @property key The value it contains.
     * @property degree The number of children this node has.
     * @property child The leftmost child of this node.
     * @property sibling The immediate right sibling of this node.
     */
    inner class Node(
        override var key: Int,
        var parent: Node? = null,
        var degree: Int = 0,
        var child: Node? = null,
        var sibling: Node? = null
    ) : Heap.Node<Int> {
        /**
         * Links `B_(k-1)` tree rooted at `this` node to the `B_(k-1)` tree rooted at [other].
         * At the end, [other] becomes the parent of `this.
         */
        fun link(other: Node) {
            this.parent = other
            this.sibling = other.child
            other.child = this
            other.degree = other.degree + 1
        }

        /**
         * Merges two root lists ordered by degree into a single list (still ordered by degree).
         * Does not fix duplicate roots with the same degree.
         */
        fun merge(other: Node?): Node {
            if (other == null) return this

            var h1: Node? = this
            var h2: Node? = other
            val head: Node
            var tail: Node
            // Figure out which head to start
            if (this.degree <= other.degree) {
                head = this
                h1 = this.sibling
            } else {
                head = other
                h2 = other.sibling
            }
            tail = head

            // Merge operation
            while (h1 != null && h2 != null) {
                if (h1.degree <= h2.degree) {
                    tail.sibling = h1
                    h1 = h1.sibling
                } else {
                    tail.sibling = h2
                    h2 = h2.sibling
                }
                tail = tail.sibling!!
            }

            tail.sibling = h1 ?: h2
            return head
        }

        /**
         * Reverses the node siblings starting at `this` node.
         *
         * @return The new head of the reversed nodes.
         */
        fun reverse(prev: Node? = null): Node {
            val next: Node? = this.sibling
            this.sibling = prev
            return next?.reverse(this) ?: this
        }
    }
}