package inda.datenbank.mysql;

import inda.datenbank.QueryResult;
import inda.linear.Queue;

import java.sql.DriverManager;

/**
 * Klasse DatabaseConnector
 * <p>
 * Ein Objekt der Klasse DatabaseConnector ermöglicht die Abfrage und
 * Manipulation einer MySQL-Datenbank. Beim Erzeugen des Objekts wird eine
 * Datenbankverbindung aufgebaut, sodass anschließend SQL-Anweisungen an diese
 * Datenbank gerichtet werden können.
 *
 * @author M. Minklai
 * @version 2016-01-24
 */
public class DatabaseConnector {
  private java.sql.Connection connection;
  private QueryResult currentQueryResult = null;
  private String message = null;

  /**
   * Ein Objekt vom Typ DatabaseConnector wird erstellt, und eine Verbindung zur
   * Datenbank wird aufgebaut. Mit den Parametern pIP und pPort werden die
   * IP-Adresse und die Port-Nummer übergeben, unter denen die Datenbank mit Namen
   * pDatabase zu erreichen ist. Mit den Parametern pUsername und pPassword werden
   * Benutzername und Passwort für die Datenbank übergeben.
   *
   * @param pIP       IP
   * @param pPort     Port
   * @param pDatabase Datenbank
   * @param pUsername Benutzername
   * @param pPassword Passwort
   */
  public DatabaseConnector(String pIP, int pPort, String pDatabase, String pUsername, String pPassword) {
    try {
      // Verbindung herstellen
      connection = DriverManager.getConnection("jdbc:mysql://" + pIP + ":" + pPort + "/" + pDatabase, pUsername,
          pPassword);

    } catch (Exception e) {
      message = e.getMessage();
    }
  }

  /**
   * Der Auftrag schickt den im Parameter pSQLStatement enthaltenen SQL-Befehl an
   * die Datenbank ab. Handelt es sich bei pSQLStatement um einen SQL-Befehl, der
   * eine Ergebnismenge liefert, so kann dieses Ergebnis anschließend mit der
   * Methode getCurrentQueryResult abgerufen werden.
   *
   * @param pSQLStatement Die SQL-Anfrage
   */
  public void executeStatement(String pSQLStatement) {
    // Altes Ergebnis löschen
    currentQueryResult = null;
    message = null;

    try (var statement = connection.createStatement()) {
      // SQL Anweisung an die DB schicken.
      if (statement.execute(pSQLStatement)) { // Fall 1: Es gibt ein Ergebnis

        // Resultset auslesen
        var resultset = statement.getResultSet();

        // Spaltenanzahl ermitteln
        int columnCount = resultset.getMetaData().getColumnCount();

        // Spaltennamen und Spaltentypen in Felder übertragen
        String[] resultColumnNames = new String[columnCount];
        String[] resultColumnTypes = new String[columnCount];
        for (var i = 0; i < columnCount; i++) {
          resultColumnNames[i] = resultset.getMetaData().getColumnLabel(i + 1);
          resultColumnTypes[i] = resultset.getMetaData().getColumnTypeName(i + 1);
        }

        // Queue für die Zeilen der Ergebnistabelle erstellen
        Queue<String[]> rows = new Queue<>();

        // Daten in Queue übertragen und Zeilen zählen
        var rowCount = 0;
        while (resultset.next()) {
          String[] resultrow = new String[columnCount];
          for (var s = 0; s < columnCount; s++) {
            resultrow[s] = resultset.getString(s + 1);
          }
          rows.enqueue(resultrow);
          rowCount = rowCount + 1;
        }

        // Ergebnisfeld erstellen und Zeilen aus Queue übertragen
        String[][] resultData = new String[rowCount][columnCount];
        var j = 0;
        while (!rows.isEmpty()) {
          resultData[j] = rows.front();
          rows.dequeue();
          j = j + 1;
        }
        currentQueryResult = new QueryResult(resultData, resultColumnNames, resultColumnTypes);
      }
    } catch (Exception e) {
      // Fehlermeldung speichern
      message = e.getMessage();
    }
  }

  /**
   * Die Anfrage liefert das Ergebnis des letzten mit der Methode executeStatement
   * an die Datenbank geschickten SQL-Befehls als Objekt vom Typ QueryResult
   * zurück. Wurde bisher kein SQL-Befehl abgeschickt oder ergab der letzte Aufruf
   * von executeStatement keine Ergebnismenge (z.B. bei einem INSERT-Befehl oder
   * einem Syntaxfehler), so wird null geliefert.
   *
   * @return currentQueryResult
   */
  public QueryResult getCurrentQueryResult() {
    return currentQueryResult;
  }

  /**
   * Die Anfrage liefert null oder eine Fehlermeldung, die sich jeweils auf die
   * letzte zuvor ausgeführte Datenbankoperation bezieht.
   *
   * @return message
   */
  public String getErrorMessage() {
    return message;
  }

  /**
   * Die Datenbankverbindung wird geschlossen.
   */
  public void close() {
    try {
      connection.close();
    } catch (Exception e) {
      message = e.getMessage();
    }
  }

}