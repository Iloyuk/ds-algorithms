import hash.TextHash
import heap.BinomialHeap
import org.jetbrains.kotlinx.kandy.dsl.plot
import org.jetbrains.kotlinx.kandy.letsplot.export.save
import org.jetbrains.kotlinx.kandy.letsplot.feature.layout
import org.jetbrains.kotlinx.kandy.letsplot.layers.bars
import org.jetbrains.kotlinx.kandy.letsplot.layers.hLine
import org.jetbrains.kotlinx.kandy.letsplot.settings.LineType
import org.jetbrains.kotlinx.kandy.util.color.Color
import skiplist.SkipList
import src.treegraphics.TreeDisplay
import tree.RedBlackTree
import java.io.File
import javax.swing.JFrame
import kotlin.system.exitProcess

fun main() {
    try {
        print("Enter 1 for hash, 2 for red-black tree, 3 for skip list, enter anything else to exit: ")
        when (readln().toInt()) {
            1 -> doTextHash()
            2 -> doRedBlackTree()
            3 -> doSkipList()
            else -> exitProcess(0)
        }
    } catch (_: NumberFormatException) {
        exitProcess(0)
    }
}

private fun doTextHash() {
    print("First copy word text into src/main/resources. Then enter max size of hash table: ")
    val hashSize = readln().toInt()
    val hash = TextHash(hashSize)
    File("src/main/resources/text.txt")
        .readText()
        .splitToSequence(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .forEach {
            if (hash.find(it) == null) hash.insert(it, 1) else hash.increase(it)
        }

    val indices: List<Int> = (0..<hash.size).toList()
    val freq: List<Int> = hash.table.map { bucket -> bucket.sumOf { it.value } }
    val alpha: Double = freq.sum().toDouble() / hashSize
    plot {
        bars {
            x(indices)
            y(freq)
            fillColor = Color.LIGHT_GREEN
        }
        hLine {
            yIntercept.constant(alpha)
            color = Color.RED
            type = LineType.DASHED
        }
        layout {
            title = "Bucket Frequency Counts (α = $alpha)"
            xAxisLabel = "Bucket Index"
            yAxisLabel = "Frequency"
            size = (25 * hashSize).coerceAtLeast(500) to 500
        }
    }.save("text-hash-plot-size-$hashSize.svg")
    println("The plot text-hash-plot-size-$hashSize.svg file is saved to lets-plot-images.")
    print("Longest 10% list lengths: ${freq.topPercent(10.0)}")
}

private fun doRedBlackTree() {
    val tree = RedBlackTree<Int>()
    println("Red-black tree operations: insert x, delete x, min, max, or sort. Enter q to exit.")
    while (true) {
        try {
            print("Enter command: ")
            val input = readln()
            if (input == "q") exitProcess(0)
            val splitInput: List<String> = input.split(" ")
            when {
                input.startsWith("insert") -> tree.insert(splitInput[1].toInt())
                input.startsWith("delete") -> {
                    val number: Int = splitInput[1].toInt()
                    val deleted: Boolean = tree.delete(number)
                    if (deleted) println("Successfully deleted $number.")
                    else println("$number does not exist and can't be deleted.")
                }
                input == "max" -> {
                    val root: RedBlackTree<Int>.Node? = tree.root
                    if (root == null) println("Tree is empty.")
                    else println("The maximum value is ${tree.max(root).value}")
                }
                input == "min" -> {
                    val root: RedBlackTree<Int>.Node? = tree.root
                    if (root == null) println("Tree is empty.")
                    else println("The minimum value is ${tree.min(root).value}")
                }
                input == "sort" -> println(tree.sort())
                else -> throw IllegalArgumentException()
            }
            val treeHeight = tree.height
            println("Tree height: $treeHeight")

            // Draw the tree graphically
            val display = TreeDisplay(tree.root, 1800, 1000, 50)
            JFrame("Tree").apply {
                contentPane = display
                defaultCloseOperation = JFrame.EXIT_ON_CLOSE
                this.pack()
                isVisible = true
            }
            display.drawTree(treeHeight)
        } catch (_: IllegalArgumentException) {
            println("Invalid command entered.")
        } catch (_: NumberFormatException) {
            println("Invalid command entered.")
        }
    }
}

private fun doSkipList() {
    val list = SkipList()
    println("Skip list operations: insert x, delete x, lookup x, print or p. Enter q to exit.")
    while (true) {
        try {
            print("Enter command: ")
            val input = readln()
            if (input == "q") exitProcess(0)
            val splitInput: List<String> = input.split(" ")
            when {
                input.startsWith("insert") -> list.insert(splitInput[1].toInt())
                input.startsWith("delete") -> {
                    val number: Int = splitInput[1].toInt()
                    val deleted: Boolean = list.delete(number)
                    if (deleted) println("Successfully deleted $number.")
                    else println("$number does not exist and can't be deleted.")
                }
                input.startsWith("lookup") -> {
                    val number: Int = splitInput[1].toInt()
                    val node: SkipList.Node? = list.lookup(number)
                    if (node == null) println("Could not find node.")
                    else println("The node closest to/equal to $number is ${node.key}.")
                }
                input == "print" || input == "p" -> println(list.toStringFull())
                else -> throw IllegalArgumentException()
            }
        } catch (_: IllegalArgumentException) {
            println("Invalid command entered.")
        } catch (_: NumberFormatException) {
            println("Invalid command entered.")
        }
    }
}

private fun <E : Comparable<E>> List<E>.topPercent(percent: Double): List<E> {
    if (isEmpty()) return emptyList()
    val k: Int = (size * percent / 100).toInt().coerceAtLeast(1)
    return this.sortedDescending().take(k)
}