package pushrelabel

/**
 * EXAMPLE DECLARATION OF VERTICES OF EDGES FOR PUSH-RELABEL ALGORITHM
 */
fun main() {
    val s = Vertex("s")
    val v1 = Vertex("v1")
    val v2 = Vertex("v2")
    val v3 = Vertex("v3")
    val v4 = Vertex("v4")
    val t = Vertex("t")
    val vertices = listOf(s, v1, v2, v3, v4, t)

    val edges = listOf(
        s to v1 capacity 16,
        s to v2 capacity 13,
        v2 to v1 capacity 4,
        v1 to v3 capacity 12,
        v3 to v2 capacity 9,
        v2 to v4 capacity 14,
        v4 to v3 capacity 7,
        v3 to t capacity 20,
        v4 to t capacity 4
    )

    print("Maximum flow is ${
        PushRelabel(vertices, edges, s, t).maxFlow
    }")
}

infix fun Pair<Vertex, Vertex>.capacity(capacity: Int): Edge {
    return this.first.pairTo(this.second, capacity)
}