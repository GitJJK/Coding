module oberstufe {
  requires transitive javafx.controls;
  requires transitive javafx.graphics;
  requires javafx.fxml;
  requires transitive java.desktop;
  requires java.sql;
  requires java.logging;

  exports inda;
  exports inda.baum;
  exports inda.datenbank;
  exports inda.datenbank.mysql;
  exports inda.datenbank.sqlite;
  exports inda.graph;
  exports inda.linear;
  exports inda.netzwerk;
  exports inda.zeichnen;
}
