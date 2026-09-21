package inda.zeichnen;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Zeichenflaeche extends Application {

  protected Canvas leinwand;
  protected Button jBtStart;
  protected Button jBtStopp;
  protected Button jBtEnde;
  protected volatile boolean stopped = false;
  protected volatile boolean threadSuspended = true;

  private String titel = "Zeichenfläche";
  private int timeout = 30;

  public Zeichenflaeche() {
    // Leerer Standardkonstruktor, Titel kann überschrieben werden.
  }

  public Zeichenflaeche(String pTitel) {
    this.titel = pTitel;
  }

  @Override
  public void start(Stage primaryStage) {
    BorderPane root = new BorderPane();

    // Canvas (Leinwand) in der Mitte
    leinwand = new Canvas(800, 600);
    GraphicsContext gc = leinwand.getGraphicsContext2D();
    gc.setFill(Color.WHITE);
    gc.fillRect(0, 0, leinwand.getWidth(), leinwand.getHeight());
    root.setCenter(leinwand);

    // Buttons unten
    jBtStart = new Button("Start");
    jBtStart.setOnAction(e -> {
      Thread zeichenThread = new Thread(this::jBtStartActionPerformed, "ZeichnenThread");
      zeichenThread.setDaemon(true);
      zeichenThread.start();
    });

    jBtStopp = new Button("Stopp");
    jBtStopp.setOnAction(e -> jBtStoppActionPerformed(null));

    jBtEnde = new Button("Ende");
    jBtEnde.setOnAction(e -> jBtEndeActionPerformed(null));

    HBox buttonBox = new HBox(10, jBtStart, jBtStopp, jBtEnde);
    buttonBox.setAlignment(Pos.CENTER);
    buttonBox.setStyle("-fx-padding: 10px; -fx-background-color: #f0f0f0;");
    root.setBottom(buttonBox);

    Scene scene = new Scene(root, 805, 680);

    primaryStage.setTitle(titel);
    primaryStage.setScene(scene);
    primaryStage.show();

    // Custom Init-Logik der Kinder aufrufen, nachdem Canvas bereit ist
    initZeichenflaeche();

    Thread animation = new Thread(this::run, "AnimationsThread");
    animation.setDaemon(true);
    animation.start();
  }

  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      synchronized (this) {
        while (threadSuspended) {
          try {
            wait();
          } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return;
          }
        }
      }
      try {
        Thread.sleep(timeout);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        return;
      }
      Platform.runLater(this::bewegen);
    }
  }

  public void bewegen() {
    // Wird von Unterklassen überschrieben
  }

  public void jBtStartActionPerformed(javafx.event.ActionEvent evt) {
    threadSuspended = false;
    synchronized (this) {
      this.notifyAll();
    }
  }

  public void jBtStoppActionPerformed(javafx.event.ActionEvent evt) {
    threadSuspended = true;
  }

  public void jBtEndeActionPerformed(javafx.event.ActionEvent evt) {
    System.exit(0);
  }

  public void jBtStartActionPerformed() {
    threadSuspended = false;
    synchronized (this) {
      this.notifyAll();
    }
  }

  public static void warten(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  /**
   * Hook für Kinder, um eigene Setups nach Application-Start durchzuführen.
   */
  protected void initZeichenflaeche() {
  }

  public void loescheZeichenflaeche() {
    GraphicsContext gc = leinwand.getGraphicsContext2D();
    gc.setFill(Color.WHITE);
    gc.fillRect(0, 0, leinwand.getWidth(), leinwand.getHeight());
  }

  public void setKnoepfeSichtbar(boolean sichtbar) {
    jBtStart.setVisible(sichtbar);
    jBtStopp.setVisible(sichtbar);
    jBtEnde.setVisible(sichtbar);
  }

  public void setTimeout(int timeout) {
    this.timeout = timeout;
  }
}