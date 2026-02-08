package pushrelabel

/**
 * A vertex in a flow-network context.
 */
class Vertex(
    val id: String,
    var height: Int = 0,
    var excess: Int = 0
) {
    // Holds both incoming and outgoing edges
    val edges: MutableList<Edge> = mutableListOf()

    /**
     * Pairs `this` vertex to [that] vertex, with a specified [capacity].
     */
    fun pairTo(that: Vertex, capacity: Int): Edge {
        val edge = Edge(this, that, capacity)
        this.edges.add(edge)
        that.edges.add(edge)
        return edge
    }

    override fun toString(): String {
        return "$id: height $height, excess $excess"
    }

    override fun equals(other: Any?): Boolean {
        return if (other is Vertex) this.id == other.id
        else false
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}