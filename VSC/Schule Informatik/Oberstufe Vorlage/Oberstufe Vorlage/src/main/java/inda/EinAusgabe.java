package inda;

import javax.swing.*;
import java.io.*;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Eine I/O-Klasse. Die Klasse bietet Methoden für die Bereiche
 * <ul>
 * <li>O für Pop-Up-Fenster aus einem Frame/ JFrame</li>
 * <li>I/O für das Dateisystem (Speichern von Objekten)</li>
 * <li>O für WAV-Dateien</li>
 * </ul>
 *
 * @author M. Minklai
 * @version 01.12.2014
 */
public class EinAusgabe {

  private EinAusgabe() {
  }

  /**
   * Ein Fenster-Pop-Up wird erzeugt.
   *
   * @param pFrame     Die Instanz, die das Pop-Up aufruft
   * @param pNachricht Die Nachricht, die gegeben werden soll.
   * @param pTitel     Titel des Pop-Ups.
   * @param pTyp       Als Typ stehen zu Auswahl:
   *                   <ul>
   *                   <li>Fehler</li>
   *                   <li>Information</li>
   *                   <li>Warnung</li>
   *                   <li>Frage</li>
   *                   </ul>
   */
  public static void nachricht(JFrame pFrame, String pNachricht, String pTitel, String pTyp) {
    String lTyp = pTyp.toLowerCase(Locale.getDefault());
    int optionType = JOptionPane.ERROR_MESSAGE;
    switch (lTyp) {
    case "information":
      optionType = JOptionPane.INFORMATION_MESSAGE;
      break;
    case "warnung":
      optionType = JOptionPane.WARNING_MESSAGE;
      break;
    case "frage":
      optionType = JOptionPane.QUESTION_MESSAGE;
      break;
    default:
    }
    JOptionPane.showMessageDialog(pFrame, pNachricht, pTitel, optionType);
  }

  /**
   * Schreibe das Objekt in die angegebene Datei.
   *
   * @param pObjekt    Das Objekt welches gespeichert werden soll.
   * @param pDateiname Der Name der Datei, in der das Objekt gespeichert werden
   *                   soll.
   */
  public static void schreibeDatei(Object pObjekt, String pDateiname) {
    try (var fos = new FileOutputStream(pDateiname); var out = new ObjectOutputStream(fos)) {
      out.writeObject(pObjekt);
    } catch (IOException ex) {
      Logger.getLogger(EinAusgabe.class.getName()).log(Level.SEVERE, null, ex);
    }
  }

  /**
   * Liest das Objekt aus der angegebenen Datei ein.
   *
   * @param pDateiname Der Name der Datei, in der das Objekt gespeichert ist.
   * @return Die Datei als Object
   */
  public static Object liesDatei(String pDateiname) {
    Object lObject = null;
    try (var fis = new FileInputStream(pDateiname); var in = new ObjectInputStream(fis)) {
      lObject = in.readObject();
      return lObject;
    } catch (IOException | ClassNotFoundException ex) {
      Logger.getLogger(EinAusgabe.class.getName()).log(Level.SEVERE, null, ex);
    }
    return lObject;
  }
}
