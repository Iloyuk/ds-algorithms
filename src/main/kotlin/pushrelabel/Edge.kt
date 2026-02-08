package pushrelabel

/**
 * A directed edge of two vertices [u] and [v] in a flow-network context,
 * containing a current [flow] and maximum [capacity].
 */
class Edge(
    val u: Vertex,
    val v: Vertex,
    val capacity: Int
) {
    var flow = 0

    /**
     * Returns the vertex on the other side of [from].
     */
    fun getOther(from: Vertex): Vertex {
        return if (from == u) v else u
    }

    /**
     * Returns the residual flow of [from].
     */
    fun getResidualFlow(from: Vertex): Int {
        return if (from == u) capacity - flow else flow
    }

    /**
     * Pushes the provided [amount] of flow starting from vertex [from].
     */
    fun addResidualFlow(from: Vertex, amount: Int) {
        if (from == u) flow += amount // Pushing flow forward
        else flow -= amount // Pushing flow backward
    }

    override fun toString(): String {
        return "(${u.id}, ${v.id}): $flow/$capacity"
    }
}