package src.treegraphics;

import java.awt.*;
import java.awt.geom.Line2D;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JPanel;

import tree.RedBlackTree;

public class TreeDisplay extends JPanel {
    private final int dispWidth;
    private final int dispHeight;
    private final int nodeRadius;
    private int height;
    private boolean error;

    /* Lists to keep track of nodes and lines when drawing the tree */
    private final CopyOnWriteArrayList<CircleNode> leftNodes;
    private final CopyOnWriteArrayList<CircleNode> rightNodes;
    private final CopyOnWriteArrayList<Line> leftLines;
    private final CopyOnWriteArrayList<Line> rightLines;
    private final RedBlackTree<Integer>.Node root;

    /* Constructor */
    public TreeDisplay(RedBlackTree<Integer>.Node node, int w, int h, int r) {
        super();
        root = node;
        dispWidth = w;
        dispHeight = h;
        nodeRadius = r;

        leftNodes = new CopyOnWriteArrayList<>();
        rightNodes = new CopyOnWriteArrayList<>();
        leftLines = new CopyOnWriteArrayList<>();
        rightLines = new CopyOnWriteArrayList<>();
        error = false;
    }

    /* Returns dimensions of the display */
    public Dimension getPreferredSize() {
        return new Dimension(dispWidth, dispHeight);
    }

    /* Main method to draw the tree onto the display */
    public void drawTree(int height) {
        this.height = height;
        boolean success = true, normalize = true;
        int iterations = 0;

        // Draws left subtree
        if (root.getLeft() != null) {
            double slope = 1;

            do {
                if (normalize && slope >= 5.5) {
                    normalize = false;
                    slope = 1;
                }

                leftLines.add(new Line(dispWidth / 2, 2 * nodeRadius,
                        (int) ((double) dispWidth / 2 - (slope * nodeRadius)),
                        3 * nodeRadius));

                drawLeftSubtree(root.getLeft(),
                        (int) ((double) dispWidth / 2 - ((1 + slope) * nodeRadius)),
                        3 * nodeRadius, nodeRadius, slope, normalize, root.getLeft().getColor());

                /* Continues redrawing until the subtree doesn't cross midpoint */
                for (CircleNode circle : leftNodes)
                    if (circle.getX() > dispWidth / 2 - nodeRadius) {
                        success = false;
                        iterations++;
                        slope += 0.4;
                        leftLines.clear();
                        leftNodes.clear();
                        break;
                    }
                    else
                        success = true;

            } while (!success && iterations <= 100);
        }

        // Draws right subtree
        if (root.getRight() != null && iterations <= 100) {
            double slope = 1;
            normalize = true;
            iterations = 0;

            do {
                if (normalize && slope >= 5.5) {
                    normalize = false;
                    slope = 1;
                }

                rightLines.add(new Line(dispWidth / 2 + nodeRadius,
                        2 * nodeRadius,
                        (int) ((double) dispWidth / 2 + ((1 + slope) * nodeRadius)),
                        3 * nodeRadius));

                drawRightSubtree(root.getRight(),
                        (int) ((double) dispWidth / 2 + ((1 + slope) * nodeRadius)),
                        3 * nodeRadius, nodeRadius, slope, normalize, root.getRight().getColor());

                for (CircleNode circle : rightNodes)
                    if (circle.getX() < dispWidth / 2 + nodeRadius) {
                        success = false;
                        iterations++;
                        slope += 0.4;
                        rightLines.clear();
                        rightNodes.clear();
                        break;
                    }
                    else
                        success = true;

            } while (!success && iterations <= 100);
        }

        // Hard-stops after a certain point
        if (iterations > 100)
            error = true;

    }

    /* Helper method for drawing the left subtree */
    private void drawLeftSubtree(RedBlackTree<Integer>.Node node, int x, int y, int r,
                                 double slope, boolean normalize, Color c) {
        leftNodes.add(new CircleNode(x, y, r, node.getValue().toString(), c));
        slope *= 0.45;

        if (normalize && slope < 0.35)
            slope += 0.8;
        else if (!normalize)
            slope *= 0.75;

        if (node.getLeft() != null) {
            leftLines.add(new Line(x, y + r, (int) (x - (slope * r)),
                    y + (2 * r)));
            drawLeftSubtree(node.getLeft(), (int)(x - ((1 + slope) * r)),
                    y + (2 * r), r, slope, normalize, node.getLeft().getColor());
        }

        if (node.getRight() != null) {
            leftLines.add(new Line(x + r, y + r, (int) (x + ((1 + slope) * r)),
                    y + (2 * r)));
            drawLeftSubtree(node.getRight(), (int)(x + ((1 + slope) * r)),
                    y + (2 * r), r, slope, normalize, node.getRight().getColor());
        }
    }

    /* Helper method for drawing the right subtree */
    private void drawRightSubtree(RedBlackTree<Integer>.Node node, int x, int y, int r,
                                  double slope, boolean normalize, Color c) {
        rightNodes.add(new CircleNode(x, y, r, node.getValue().toString(), c));
        slope *= 0.45;

        if (normalize && slope < 0.35)
            slope += 0.8;
        else if (!normalize)
            slope *= 0.75;

        if (node.getLeft() != null) {
            rightLines.add(new Line(x, y + r, (int) (x - (slope * r)),
                    y + (2 * r)));
            drawRightSubtree(node.getLeft(), (int)(x - ((1 + slope) * r)),
                    y + (2 * r), r, slope, normalize, node.getLeft().getColor());
        }

        if (node.getRight() != null) {
            rightLines.add(new Line(x + r, y + r, (int) (x + ((1 + slope) * r)),
                    y + (2 * r)));
            drawRightSubtree(node.getRight(), (int)(x + ((1 + slope) * r)),
                    y + (2 * r), r, slope, normalize, node.getRight().getColor());
        }
    }

    /* Draws all the shapes and tree info to the screen */
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.ITALIC, 28));
        g2.drawString("Height: " + height, 20, 37);

        if (!error) {
            leftNodes.add(new CircleNode(dispWidth / 2, 50, nodeRadius,
                    root.getValue().toString(), root.getColor()));

            for (CircleNode node : leftNodes)
                node.drawCircle(g2);

            for (CircleNode node : rightNodes)
                node.drawCircle(g2);

            for (Line line : leftLines)
                line.drawLine(g2);

            for (Line line : rightLines)
                line.drawLine(g2);
        }
        else {
            g2.setFont(new Font("SansSerif", Font.BOLD, 42));
            g2.drawString("Tree was too complex to draw :(",
                    (int) (dispWidth/3.5), dispHeight/2);
        }
    }

    /**
     * A graphical circle representing a node in the tree drawing.
     */
    public static class CircleNode {
        private final int x;
        private final int y;
        private final int r;
        private final String l;
        private final Color c;

        public CircleNode(int xCoord, int yCoord, int radius, String letter, Color color) {
            c = color;
            x = xCoord;
            y = yCoord;
            r = radius;
            l = letter;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        /**
         * Draws circle with radius r. The top left of the circle is (x, y).
         *
         * @param g The graphics 2D class.
         */
        public void drawCircle(Graphics2D g) {
            g.setColor(c);
            g.drawOval(x, y, r, r);
            g.setFont(new Font("SansSerif", Font.PLAIN, 20));
            g.drawString(l, (int)(x + (0.2 * r)), (int)(y + (0.67 * r)));
        }
    }

    /**
     * A graphical line in the tree drawing.
     */
    public static class Line {
        private final int x1;
        private final int y1;
        private final int x2;
        private final int y2;

        public Line(int x1Coord, int y1Coord, int x2Coord, int y2Coord) {
            x1 = x1Coord;
            y1 = y1Coord;
            x2 = x2Coord;
            y2 = y2Coord;
        }

        public void drawLine(Graphics2D g) {
            g.setColor(Color.BLACK);
            g.draw(new Line2D.Float(x1, y1, x2, y2));
        }
    }
}