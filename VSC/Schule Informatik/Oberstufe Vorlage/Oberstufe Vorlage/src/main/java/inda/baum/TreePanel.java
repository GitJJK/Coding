package inda.baum;

import javax.swing.*;
import java.awt.*;

public class TreePanel extends JPanel {

  private static final Color FILL_COL = new Color(204, 204, 255);
  private static final Color HIGHLIGHT_COL = new Color(204, 255, 204);
  private BinaryTree<?> bt;
  private BinaryTree<?> highlight;

  public TreePanel(LayoutManager layout, boolean isDoubleBuffered) {
    super(layout, isDoubleBuffered);
  }

  public TreePanel(LayoutManager layout) {
    super(layout);
  }

  public TreePanel(boolean isDoubleBuffered) {
    super(isDoubleBuffered);
  }

  public TreePanel() {
  }

  public static <T extends ComparableContent<T>> BinaryTree<T> binarySearchTree2BinaryTree(BinarySearchTree<T> bst) {
    if (bst == null) {
      return null;
    }
    return new BinaryTree<>(bst.getContent(), binarySearchTree2BinaryTree(bst.getLeftTree()),
        binarySearchTree2BinaryTree(bst.getRightTree()));
  }

  private static <T> void binaryTree2JPanelRecursive(BinaryTree<T> b, BinaryTree<?> highlight, Graphics2D g,
      FontMetrics fm, int xVorfahr, int x, int y) {
    if ((b != null) && (!b.isEmpty())) {
      int dx = Math.abs(x - xVorfahr) / 2;
      int dy = fm.getHeight() * 3;
      int xNeuLinks = x - dx;
      int yNeuLinks = y + dy;
      int xNeuRechts = x + dx;
      int yNeuRechts = y + dy;

      if (!b.getLeftTree().isEmpty()) {
        g.setColor(Color.BLACK);
        g.drawLine(x, y, xNeuLinks, yNeuLinks);
      }
      if (!b.getRightTree().isEmpty()) {
        g.setColor(Color.BLACK);
        g.drawLine(x, y, xNeuRechts, yNeuRechts);
      }

      var str = b.getContent().toString();
      int strWidth = fm.stringWidth(str);
      int fontHeight = fm.getHeight();

      boolean isHighlighted = (b == highlight)
          || (highlight != null && highlight.getContent() != null && highlight.getContent().equals(b.getContent()));

      if (isHighlighted) {
        g.setColor(HIGHLIGHT_COL);
      } else {
        g.setColor(FILL_COL);
      }

      int ovalX = x - strWidth / 2 - 6;
      int ovalY = y - 6;
      int ovalWidth = strWidth + 12;
      int ovalHeight = fontHeight + 12;

      g.fillOval(ovalX, ovalY, ovalWidth, ovalHeight);
      g.setColor(Color.BLACK);
      g.drawOval(ovalX, ovalY, ovalWidth, ovalHeight);

      g.drawString(str, x - strWidth / 2 + 1, y + fontHeight * 3 / 4);

      binaryTree2JPanelRecursive(b.getLeftTree(), highlight, g, fm, x, xNeuLinks, yNeuLinks);
      binaryTree2JPanelRecursive(b.getRightTree(), highlight, g, fm, x, xNeuRechts, yNeuRechts);
    }
  }

  public <T extends ComparableContent<T>> void setModel(BinarySearchTree<T> bt, BinarySearchTree<T> highlight) {
    setModel(binarySearchTree2BinaryTree(bt), binarySearchTree2BinaryTree(highlight));
  }

  public <T> void setModel(BinaryTree<T> bt, BinaryTree<?> highlight) {
    setDoubleBuffered(true);
    this.bt = bt;
    this.highlight = highlight;
    repaint();
  }

  public <T> void paintBinaryTree(BinaryTree<T> bt) {
    setModel(bt, null);
  }

  public <T> void paintBinaryTree(BinaryTree<T> bt, BinaryTree<T> highlight) {
    setModel(bt, highlight);
  }

  public <T extends ComparableContent<T>> void paintBinaryTree(BinarySearchTree<T> bt) {
    setModel(bt, null);
  }

  public <T extends ComparableContent<T>> void paintBinaryTree(BinarySearchTree<T> bt, BinarySearchTree<T> highlight) {
    setModel(bt, highlight);
  }

  @Override
  protected void paintComponent(Graphics gr) {
    super.paintComponent(gr);
    if (this.bt != null) {
      Graphics2D g = (Graphics2D) gr;
      g.setColor(Color.BLACK);
      g.setBackground(Color.WHITE);
      g.clearRect(2, 2, getWidth() - 4, getHeight() - 4);
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      var font = new Font("Serif", Font.BOLD, 13);
      g.setFont(font);
      var fm = g.getFontMetrics(font);
      int left = (int) (getWidth() * 0.1D);
      int right = (int) (getWidth() * 0.9D);

      var stroke1 = new BasicStroke(2.0F, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER);
      g.setStroke(stroke1);

      binaryTree2JPanelRecursive(this.bt, this.highlight, g, fm, right, (right + left) / 2, 20);
    }
  }
}