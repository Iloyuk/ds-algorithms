package pushrelabel

import kotlin.math.min

class PushRelabel(
    val vertices: List<Vertex>,
    val edges: List<Edge>,
    val source: Vertex,
    val sink: Vertex
) {
    private val queue = ArrayDeque<Vertex>() // Tracks overflowing vertices
    private val overflowingVertices = mutableSetOf<Vertex>() // Constant time vertex lookup
    // Stores the index of the next edge during the discharge procedure
    private val currentEdgeIndex = mutableMapOf<String, Int>()
    val maxFlow
        get() = sink.excess

    init {
        require(source in vertices) {
            print("${source.id}, the source, is not in the vertices list.")
        }
        require(sink in vertices) {
            print("${sink.id}, the sink, is not in the vertices list.")
        }
        initializePreflow(source)
        execute()
    }

    /**
     * Initializes preflow from the source [s].
     */
    private fun initializePreflow(s: Vertex) {
        println("All initial edges:")
        for (edge in edges) {
            println(edge)
        }

        println("\n----------Initializing preflow----------")
        for (vertex in vertices) {
            vertex.height = 0
            vertex.excess = 0
            currentEdgeIndex[vertex.id] = 0
        }
        for (edge in edges) {
            edge.flow = 0
        }
        s.height = vertices.size
        for (edge in s.edges) {
            if (edge.u == s) { // Only create outgoing preflows
                val v: Vertex = edge.getOther(s)
                val flow: Int = edge.capacity
                edge.flow = flow
                v.excess = flow
                s.excess -= flow
                println("Added flow to $edge")
            }
        }
    }

    /**
     * Main loop using the Discharge procedure.
     */
    private fun execute() {
        println("\n----------Queueing initial overflowing vertices----------")
        vertices.forEach {
            if (isQueueable(it)) {
                enqueue(it)
                println("Queued $it to overflowing list")
            }
        }

        println("\n----------Running main push-relabel procedure----------")
        while (queue.isNotEmpty()) {
            val u: Vertex = dequeue()
            discharge(u)
            println("Queued vertices remaining: ${queue.map { it.id } }\n")
        }

        println("----------End of procedure----------")
        println("Sink edges:")
        sink.edges.forEach {
            println("$it")
        }
    }

    /**
     * Pushes all of [u]'s excess flow through admissible edges to neighboring vertices.
     * Relabels [u] if necessary to continue causing edges to be admissible.
     */
    private fun discharge(u: Vertex) {
        println("Discharging $u")
        while (u.excess > 0) {
            val index: Int = currentEdgeIndex.getOrDefault(u.id, 0)
            if (index >= u.edges.size) { // If we there are no neighbors left, then we relabel
                println("No admissible edges left for $u, relabeling")
                relabel(u)
                println("Relabeled $u")
                // Reset the current edge index to its head after relabeling
                currentEdgeIndex[u.id] = 0
            } else { // Push to an edge
                val edge: Edge = u.edges[index]
                if (canPush(u, edge)) {
                    push(u, edge)
                    // Check if the neighbor is now overflowing
                    val v: Vertex = edge.getOther(u)
                    if (isQueueable(v)) {
                        enqueue(v)
                        println("$v is now overflowing and queued")
                    }
                } else currentEdgeIndex[u.id] = index + 1
            }
        }
        println("Finished discharging $u")
    }

    /**
     * Checks if [u]'s flow can be pushed onto the other end of its [edge].
     */
    private fun canPush(u: Vertex, edge: Edge): Boolean {
        return edge.getResidualFlow(u) > 0 && u.height == edge.getOther(u).height + 1
    }

    /**
     * Pushes flow from vertex [u] to its other end of the [edge].
     */
    private fun push(u: Vertex, edge: Edge) {
        val v: Vertex = edge.getOther(u)
        val pushAmount: Int = min(u.excess, edge.getResidualFlow(u))
        edge.addResidualFlow(u, pushAmount)
        u.excess -= pushAmount
        v.excess += pushAmount
        println("Pushed $pushAmount flow through $edge")
    }

    /**
     * Increases the height of [u].
     */
    private fun relabel(u: Vertex) {
        val height: Int = u.edges
            .filter { edge -> edge.getResidualFlow(u) > 0 }
            .minOf { edge -> edge.getOther(u).height }
        u.height = height + 1
    }

    /**
     * Returns `true` if [u] is not the source nor the sink, it has excess flow, and it is not
     * yet being stored as an overflowing vertex.
     */
    private fun isQueueable(u: Vertex): Boolean {
        return u != source && u != sink && u.excess > 0 && u !in overflowingVertices
    }

    private fun enqueue(u: Vertex) {
        queue.add(u)
        overflowingVertices.add(u)
    }

    private fun dequeue(): Vertex {
        val u: Vertex = queue.removeFirst()
        overflowingVertices.remove(u)
        return u
    }
}