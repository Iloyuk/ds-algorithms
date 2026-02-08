package heap

import kotlin.random.Random
import kotlin.test.*

class BinomialHeapTest {
    @Test
    fun `test minimums on empty heap`() {
        val heap = BinomialHeap()
        assertNull(heap.minimum())
        assertNull(heap.extractMin())
    }

    @Test
    fun `test minimum on inserting one value`() {
        val heap = BinomialHeap()
        heap.insert(10)

        val minNode = heap.minimum()
        assertNotNull(minNode)
        assertEquals(10, minNode.key)
    }

    @Test
    fun `test inserting and extracting numerous values`() {
        val heap = BinomialHeap()

        // Insert keys in random order
        val randomInts = List(50000) { Random.nextInt(100000) }
        randomInts.forEach {
            heap.insert(it)
        }
        print(heap)

        // Sort the list now
        val sortedInts = randomInts.sorted()

        // Check minimum
        assertEquals(sortedInts.min(), heap.minimum()!!.key)

        // Extract in sorted order
        val extractedKeys = mutableListOf<Int>()
        while (true) {
            val extractedNode = heap.extractMin() ?: break
            extractedKeys.add(extractedNode.key)
        }

        // Check all the extracted keys
        assertEquals(sortedInts, extractedKeys)
        assertNull(heap.minimum())
    }

    @Test
    fun `test union on two heaps`() {
        val h1 = BinomialHeap()
        val h2 = BinomialHeap()

        // h1 heap and nodes
        h1.insert(10)
        h1.insert(5)

        // h2 heap and nodes
        h2.insert(7)
        h2.insert(1)

        // Union h1 and h2
        val mergedHeap = h1.union(h2)

        // Min of the union should be 1
        assertEquals(1, mergedHeap.minimum()!!.key)

        // Extract heap in order of minimum elements
        val extractedKeys = mutableListOf<Int>()
        while (true) {
            val extractedNode = mergedHeap.extractMin() ?: break
            extractedKeys.add(extractedNode.key)
        }

        assertEquals(listOf(1, 5, 7, 10), extractedKeys)
    }

    @Test
    fun `test decreasing key works`() {
        val heap = BinomialHeap()
        // Insert the nodes
        heap.insert(10)
        heap.insert(20)
        val node30 = heap.insert(30)

        // Min value should be 10
        assertEquals(10, heap.minimum()!!.key)

        // Decrease key of n30 to 1
        heap.decreaseKey(node30, 1)

        // Min value should be 1
        val minNode = heap.minimum()
        assertNotNull(minNode)
        assertEquals(1, minNode.key)

        // Extract min should have a value of 1
        val extractedNode = heap.extractMin()
        assertNotNull(extractedNode)
        assertEquals(1, extractedNode.key)

        assertEquals(10, heap.minimum()!!.key)
    }

    @Test
    fun `test deleting key and then extracting keys works`() {
        val heap = BinomialHeap()
        val n10 = heap.Node(10)

        // Insert the nodes
        heap.insert(10)
        heap.insert(20)
        heap.insert(30)

        // Min value should be 10
        assertEquals(10, heap.minimum()!!.key)

        // Delete node with key 10
        heap.delete(n10)

        // New minimum should be 20
        assertNotNull(heap.minimum())
        assertEquals(20, heap.minimum()!!.key)

        // Extract all remaining keys
        val remainingKeys = mutableListOf<Int>()
        while (true) {
            val extractedNode = heap.extractMin() ?: break
            remainingKeys.add(extractedNode.key)
        }

        remainingKeys.sort()
        assertEquals(listOf(20, 30), remainingKeys)
    }

    @Test
    fun `test assorted heap operations`() {
        // Heap 1
        val heap1 = BinomialHeap()
        heap1.insert(8)
        heap1.insert(10)
        val node11 = heap1.insert(11)
        val node20 = heap1.insert(20)
        heap1.insert(15)
        heap1.insert(-1)
        heap1.insert(1)

        val min1 = heap1.extractMin()
        assertNotNull(min1)
        assertEquals(-1, min1.key)

        val min2 = heap1.extractMin()
        assertNotNull(min2)
        assertEquals(1, min2.key)

        heap1.decreaseKey(node11, -5)
        val min3 = heap1.extractMin()
        assertNotNull(min3)
        assertEquals(-5, min3.key)

        heap1.delete(node20)

        // Heap 2
        val heap2 = BinomialHeap()
        heap2.insert(-10)
        heap2.insert(50)
        val node10two = heap2.insert(10)

        // Merge heaps
        val newHeap = heap1.union(heap2)
        val newMin = newHeap.extractMin()
        assertNotNull(newMin)
        assertEquals(-10, newMin.key)

        // Decrease another key and test
        newHeap.decreaseKey(node10two, -100)
        val newNewMin = newHeap.extractMin()
        assertNotNull(newNewMin)
        assertEquals(-100, newNewMin.key)
    }
}