package inda.zeichnen;

import java.util.concurrent.CountDownLatch;

import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Text;

public class Stift {
  private Canvas canvas;
  private GraphicsContext gc;

  private double stiftX = 0;
  private double stiftY = 0;
  private double winkel = 0; // Winkel in Grad (0 = Rechts, 90 = Oben, 180 = Links, 270 = Unten)
  private boolean runter = true; // True = Stift malt, False = Stift bewegt sich ohne zu malen
  private Color farbe = Color.BLACK;
  private double linienBreite = 1.0;

  // Stiftmodi als Klassenkonstante
  private static final int NORMALMODUS = 0;
  private static final int RADIERMODUS = 1;
  private static final int WECHSELMODUS = 2;

  // Stiftmuster als Klassenkonstante
  private static final int DURCHSICHTIG = 0;
  private static final int GEFUELLT = 1;

  private int schreibModus = NORMALMODUS;
  private int muster = DURCHSICHTIG;

  public Stift(Canvas pCanvas) {
    this.canvas = pCanvas;
    this.gc = canvas.getGraphicsContext2D();
    reset();
  }

  public void reset() {
    if (Platform.isFxApplicationThread()) {
      gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
      applySettings();
    } else {
      Platform.runLater(() -> {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        applySettings();
      });
    }
    stiftX = 0;
    stiftY = 0;
    winkel = 0;
    runter = false;
    farbe = Color.BLACK;
    linienBreite = 1.0;
    schreibModus = NORMALMODUS;
    muster = DURCHSICHTIG;
  }

  private void applySettings() {
    if (schreibModus == RADIERMODUS) {
      gc.setStroke(Color.WHITE);
      gc.setFill(Color.WHITE);
    } else {
      gc.setStroke(farbe);
      gc.setFill(farbe);
    }
    gc.setLineWidth(linienBreite);
  }

  public void bewegenBis(double x, double y) {
    if (runter) {
      if (Platform.isFxApplicationThread()) {
        applySettings();
        gc.strokeLine(stiftX, stiftY, x, y);
      } else {
        double startX = stiftX;
        double startY = stiftY;
        Platform.runLater(() -> {
          applySettings();
          gc.strokeLine(startX, startY, x, y);
        });
      }
    }
    stiftX = x;
    stiftY = y;
  }

  public void bewegeBis(double x, double y) {
    bewegenBis(x, y);
  }

  public void bewegenUm(double distanz) {
    double bogenmass = Math.toRadians(winkel);
    double dX = distanz * Math.cos(bogenmass);
    double dY = -distanz * Math.sin(bogenmass);

    bewegenBis(stiftX + dX, stiftY + dY);
  }

  public void bewegeUm(double distanz) {
    bewegenUm(distanz);
  }

  public void drehenBis(double pWinkel) {
    winkel = pWinkel;
  }

  public void dreheBis(double pWinkel) {
    drehenBis(pWinkel);
  }

  public void drehenUm(double dWinkel) {
    winkel += dWinkel;
  }

  public void dreheUm(double dWinkel) {
    drehenUm(dWinkel);
  }

  public void hoch() {
    runter = false;
  }

  public void runter() {
    runter = true;
  }

  public void normal() {
    schreibModus = NORMALMODUS;
    if (Platform.isFxApplicationThread()) {
      applySettings();
    } else {
      Platform.runLater(this::applySettings);
    }
  }

  public void radiere() {
    schreibModus = RADIERMODUS;
    if (Platform.isFxApplicationThread()) {
      applySettings();
    } else {
      Platform.runLater(this::applySettings);
    }
  }

  // WECHSELMODUS is not directly supported in JavaFX Canvas in a simple way
  public void wechsle() {
    schreibModus = WECHSELMODUS;
  }

  public void setzeFuellmuster(String pMuster) {
    if (pMuster.equalsIgnoreCase("durchsichtig")) {
      muster = DURCHSICHTIG;
    } else if (pMuster.equalsIgnoreCase("gefüllt") || pMuster.equalsIgnoreCase("gefuellt")) {
      muster = GEFUELLT;
    }
  }

  public void setFuellmuster(String pMuster) {
    setzeFuellmuster(pMuster);
  }

  public void setzeFarbe(Color pFarbe) {
    if (Platform.isFxApplicationThread()) {
      farbe = pFarbe;
      if (schreibModus != RADIERMODUS) {
        applySettings();
      } else {
        gc.setStroke(Color.WHITE);
        gc.setFill(Color.WHITE);
      }
    } else {
      Platform.runLater(() -> {
        farbe = pFarbe;
        if (schreibModus != RADIERMODUS) {
          applySettings();
        } else {
          gc.setStroke(Color.WHITE);
          gc.setFill(Color.WHITE);
        }
      });
    }
  }

  public void setFarbe(Color pFarbe) {
    setzeFarbe(pFarbe);
  }

  public void setFarbe(String pFarbe) {
    final Color neueFarbe;
    switch (pFarbe.toLowerCase(java.util.Locale.getDefault())) {
    case "blau":
    case "blue":
      neueFarbe = Color.BLUE;
      break;
    case "cyan":
      neueFarbe = Color.CYAN;
      break;
    case "dunkelgrau":
    case "darkgrey":
      neueFarbe = Color.DARKGRAY;
      break;
    case "grau":
    case "grey":
      neueFarbe = Color.GRAY;
      break;
    case "gruen":
    case "grün":
    case "green":
      neueFarbe = Color.GREEN;
      break;
    case "hellgrau":
    case "lightgrey":
      neueFarbe = Color.LIGHTGRAY;
      break;
    case "magenta":
      neueFarbe = Color.MAGENTA;
      break;
    case "orange":
      neueFarbe = Color.ORANGE;
      break;
    case "pink":
      neueFarbe = Color.DEEPPINK;
      break;
    case "rot":
    case "red":
      neueFarbe = Color.RED;
      break;
    case "weiss":
    case "weiß":
    case "white":
      neueFarbe = Color.WHITE;
      break;
    case "gelb":
    case "yellow":
      neueFarbe = Color.YELLOW;
      break;
    case "braun":
    case "brown":
      neueFarbe = Color.SADDLEBROWN;
      break;
    case "lila":
    case "purple":
      neueFarbe = Color.DARKORCHID;
      break;
    case "rosa":
    case "rose":
      neueFarbe = Color.HOTPINK;
      break;
    case "dunkelblau":
    case "darkblue":
      neueFarbe = Color.MIDNIGHTBLUE;
      break;
    default:
      neueFarbe = Color.BLACK;
      break;
    }

    setzeFarbe(neueFarbe);
  }

  public void setzeLinienbreite(double pBreite) {
    if (pBreite <= 0) {
      return;
    }

    Runnable task = () -> {
      linienBreite = pBreite;
      applySettings();
    };

    if (Platform.isFxApplicationThread()) {
      task.run();
    } else {
      Platform.runLater(task);
    }
  }

  public void setLinienbreite(double pBreite) {
    setzeLinienbreite(pBreite);
  }

  public void zeichneKreis(double radius) {
    final double x = stiftX;
    final double y = stiftY;
    Runnable drawAction = () -> {
      applySettings();
      if (muster == DURCHSICHTIG) {
        gc.strokeOval(x - radius, y - radius, 2 * radius, 2 * radius);
      } else {
        gc.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
      }
    };

    if (Platform.isFxApplicationThread()) {
      drawAction.run();
    } else {
      Platform.runLater(drawAction);
    }
  }

  public void zeichneRechteck(double breite, double hoehe) {
    final double x = stiftX;
    final double y = stiftY;
    Runnable drawAction = () -> {
      applySettings();
      if (muster == DURCHSICHTIG) {
        gc.strokeRect(x, y, breite, hoehe);
      } else {
        gc.fillRect(x, y, breite, hoehe);
      }
    };

    if (Platform.isFxApplicationThread()) {
      drawAction.run();
    } else {
      Platform.runLater(drawAction);
    }
  }

  public void zeichnePolygon(double[] pX, double[] pY) {
    Runnable drawAction = () -> {
      applySettings();
      if (muster == DURCHSICHTIG) {
        gc.strokePolygon(pX, pY, pX.length);
      } else {
        gc.fillPolygon(pX, pY, pX.length);
      }
    };

    if (Platform.isFxApplicationThread()) {
      drawAction.run();
    } else {
      Platform.runLater(drawAction);
    }
  }

  public void zeichneDreieck(double px1, double px2, double px3, double py1, double py2, double py3) {
    double[] xpos = { px1, px2, px3 };
    double[] ypos = { py1, py2, py3 };
    zeichnePolygon(xpos, ypos);
  }

  public void schreibe(String text) {
    Runnable drawAction = () -> {
      applySettings();
      Text helper = new Text(text);
      helper.setFont(gc.getFont());
      gc.fillText(text, stiftX, stiftY);
      stiftX += helper.getBoundsInLocal().getWidth();
    };

    if (Platform.isFxApplicationThread()) {
      drawAction.run();
    } else {
      CountDownLatch latch = new CountDownLatch(1);
      Platform.runLater(() -> {
        try {
          drawAction.run();
        } finally {
          latch.countDown();
        }
      });
      try {
        latch.await();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  public void schreibe(char text) {
    schreibe(String.valueOf(text));
  }

  public void schreibeZahl(double zahl) {
    schreibe(String.valueOf(zahl));
  }

  public void schreibeZahl(int zahl) {
    schreibe(String.valueOf(zahl));
  }

  public double getXPosition() {
    return stiftX;
  }

  public double getYPosition() {
    return stiftY;
  }

  public double getWinkel() {
    return winkel;
  }

  public void zeichneKreisbogen(double radius, double winkelBogen) {
    final double x = stiftX;
    final double y = stiftY;

    final double startAngle = winkel;
    final double extent = winkelBogen;

    Runnable drawAction = () -> {
      applySettings();
      gc.strokeArc(x - radius, y - radius, 2 * radius, 2 * radius, startAngle, extent, ArcType.OPEN);
    };

    if (Platform.isFxApplicationThread()) {
      drawAction.run();
    } else {
      Platform.runLater(drawAction);
    }
  }

  public void zeichneKreissektor(double radius, double winkelBogen) {
    final double x = stiftX;
    final double y = stiftY;
    final double startAngle = winkel;
    final double extent = winkelBogen;

    Runnable drawAction = () -> {
      applySettings();
      if (muster == DURCHSICHTIG) {
        gc.strokeArc(x - radius, y - radius, 2 * radius, 2 * radius, startAngle, extent, ArcType.ROUND);
      } else {
        gc.fillArc(x - radius, y - radius, 2 * radius, 2 * radius, startAngle, extent, ArcType.ROUND);
      }
    };

    if (Platform.isFxApplicationThread()) {
      drawAction.run();
    } else {
      Platform.runLater(drawAction);
    }
  }
}
