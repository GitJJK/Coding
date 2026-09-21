package inda.baum;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class TreePanelfx extends Pane {

  private static final Color FILL_COL = Color.rgb(204, 204, 255);
  private static final Color HIGHLIGHT_COL = Color.rgb(204, 255, 204);

  private final Canvas canvas = new Canvas();
  private BinaryTree<?> bt;
  private BinaryTree<?> highlight;

  public TreePanelfx() {
    // Canvas der Pane hinzufügen
    getChildren().add(canvas);

    // Binde die Canvas-Größe dynamisch an die Größe des Pane-Containers
    canvas.widthProperty().bind(widthProperty());
    canvas.heightProperty().bind(heightProperty());

    // Neu zeichnen, wenn sich die Fenstergröße verändert
    widthProperty().addListener((obs, oldVal, newVal) -> redraw());
    heightProperty().addListener((obs, oldVal, newVal) -> redraw());
  }

  public static <T extends ComparableContent<T>> BinaryTree<T> binarySearchTree2BinaryTree(BinarySearchTree<T> bst) {
    if (bst == null) {
      return null;
    }
    return new BinaryTree<>(bst.getContent(), binarySearchTree2BinaryTree(bst.getLeftTree()),
        binarySearchTree2BinaryTree(bst.getRightTree()));
  }

  public <T extends ComparableContent<T>> void setModel(BinarySearchTree<T> bt, BinarySearchTree<T> highlight) {
    setModel(binarySearchTree2BinaryTree(bt), binarySearchTree2BinaryTree(highlight));
  }

  public <T> void setModel(BinaryTree<T> bt, BinaryTree<?> highlight) {
    this.bt = bt;
    this.highlight = highlight;
    redraw();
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

  /**
   * Zeichnet den Binärbaum neu auf der JavaFX Canvas-Zeichenfläche.
   */
  private void redraw() {
    GraphicsContext gc = canvas.getGraphicsContext2D();
    double width = getWidth();
    double height = getHeight();

    // Zeichenfläche leeren
    gc.clearRect(0, 0, width, height);

    if (this.bt != null && width > 0 && height > 0) {
      // Rahmen / Hintergrund säubern
      gc.setFill(Color.WHITE);
      gc.fillRect(2, 2, width - 4, height - 4);

      // Schriftart und Ausrichtung konfigurieren
      Font font = Font.font("Serif", FontWeight.BOLD, 13);
      gc.setFont(font);
      gc.setLineWidth(2.0);

      double left = width * 0.1;
      double right = width * 0.9;

      binaryTree2CanvasRecursive(this.bt, this.highlight, gc, font, right, (right + left) / 2.0, 20.0);
    }
  }

  private <T> void binaryTree2CanvasRecursive(BinaryTree<T> b, BinaryTree<?> highlight, GraphicsContext gc, Font font,
      double xVorfahr, double x, double y) {
    if (b != null && !b.isEmpty()) {
      // Hilfstext-Objekt zur Berechnung der genauen Textbreite/-höhe in JavaFX
      Text textDummy = new Text(b.getContent().toString());
      textDummy.setFont(font);
      double strWidth = textDummy.getLayoutBounds().getWidth();
      double fontHeight = textDummy.getLayoutBounds().getHeight();

      double dx = Math.abs(x - xVorfahr) / 2.0;
      double dy = fontHeight * 3.0;
      double xNeuLinks = x - dx;
      double yNeuLinks = y + dy;
      double xNeuRechts = x + dx;
      double yNeuRechts = y + dy;

      // Verbindungslinien zu den Kinderknoten zeichnen
      if (!b.getLeftTree().isEmpty()) {
        gc.setStroke(Color.BLACK);
        gc.strokeLine(x, y, xNeuLinks, yNeuLinks);
      }
      if (!b.getRightTree().isEmpty()) {
        gc.setStroke(Color.BLACK);
        gc.strokeLine(x, y, xNeuRechts, yNeuRechts);
      }

      // Prüfen, ob der Knoten hervorgehoben werden soll
      boolean isHighlighted = (b == highlight)
          || (highlight != null && highlight.getContent() != null && highlight.getContent().equals(b.getContent()));

      if (isHighlighted) {
        gc.setFill(HIGHLIGHT_COL);
      } else {
        gc.setFill(FILL_COL);
      }

      double ovalX = x - strWidth / 2.0 - 6.0;
      double ovalY = y - 6.0;
      double ovalWidth = strWidth + 12.0;
      double ovalHeight = fontHeight + 12.0;

      // Knoten-Oval zeichnen
      gc.fillOval(ovalX, ovalY, ovalWidth, ovalHeight);
      gc.setStroke(Color.BLACK);
      gc.strokeOval(ovalX, ovalY, ovalWidth, ovalHeight);

      // Text im Oval platzieren
      gc.setFill(Color.BLACK);
      gc.setTextAlign(TextAlignment.CENTER);
      gc.setTextBaseline(VPos.CENTER);
      gc.fillText(b.getContent().toString(), x, ovalY + ovalHeight / 2.0);

      // Rekursiver Aufruf für linken und rechten Teilbaum
      binaryTree2CanvasRecursive(b.getLeftTree(), highlight, gc, font, x, xNeuLinks, yNeuLinks);
      binaryTree2CanvasRecursive(b.getRightTree(), highlight, gc, font, x, xNeuRechts, yNeuRechts);
    }
  }
}