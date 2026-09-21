package inda.baum;

import java.io.Serializable;

/**
 * Generische Klasse BinarySearchTree<ContentType>
 * <p>
 * Mithilfe der generischen Klasse BinarySearchTree können beliebig viele
 * Objekte in einem Binärbaum (binärer Suchbaum) entsprechend einer
 * Ordnungsrelation verwaltet werden. Ein Objekt der Klasse stellt entweder
 * einen leeren binären Suchbaum dar oder verwaltet ein Inhaltsobjekt sowie
 * einen linken und einen rechten Teilbaum, die ebenfalls Objekte der Klasse
 * BinarySearchTree sind. Die Klasse der Objekte, die in dem Suchbaum verwaltet
 * werden sollen, muss das generische Interface ComparableContent
 * implementieren. Dabei muss durch Überschreiben der drei Vergleichsmethoden
 * isLess, isEqual, isGreater (s. Dokumentation des Interfaces) eine eindeutige
 * Ordnungsrelation festgelegt sein. Alle Objekte im linken Teilbaum sind
 * kleiner als das Inhaltsobjekt des binären Suchbaums. Alle Objekte im rechten
 * Teilbaum sind größer als das Inhaltsobjekt des binären Suchbaums. Diese
 * Bedingung gilt (rekursiv) auch in beiden Teilbäumen. Hinweis: In dieser
 * Version wird die Klasse BinaryTree nicht benutzt.
 *
 * @param <ContentType> Der ContentType der zu verwaltenden Klasse
 * @author M. Minklai
 * @version 2017-11-28
 */
public class BinarySearchTree<ContentType extends ComparableContent<ContentType>> implements Serializable {
  private BSTNode<ContentType> node;

  /**
   * Der Konstruktor erzeugt einen leeren Suchbaum.
   */
  public BinarySearchTree() {
    this.node = null;
  }

  /**
   * Diese Anfrage liefert den Wahrheitswert true, wenn der Suchbaum leer ist,
   * sonst liefert sie den Wert false.
   *
   * @return true, wenn der binäre Suchbaum leer ist, sonst false
   */
  public boolean isEmpty() {
    return this.node == null;
  }

  /**
   * Falls der Parameter null ist, geschieht nichts. Falls ein bezüglich der
   * verwendeten Vergleichsmethode isEqual mit pContent übereinstimmendes Objekt
   * im geordneten binären Suchbau enthalten ist, passiert nichts. Achtung: hier
   * wird davon ausgegangen, dass isEqual genau dann true liefert, wenn isLess und
   * isGreater false liefern. Andernfalls (isLess oder isGreater) wird das Objekt
   * pContent entsprechend der vorgegebenen Ordnungsrelation in den
   * BinarySearchTree eingeordnet.
   *
   * @param pContent einzufügendes Objekt vom Typ ContentType
   */
  public void insert(ContentType pContent) {
    if (pContent != null) {
      if (isEmpty()) {
        this.node = new BSTNode<>(pContent);
      } else if (pContent.isLess(this.node.content)) {
        this.node.left.insert(pContent);
      } else if (pContent.isGreater(this.node.content)) {
        this.node.right.insert(pContent);
      }
    }
  }

  /**
   * Diese Anfrage liefert den linken Teilbaum des binären Suchbaumes. Wenn er
   * leer ist, wird null zurückgegeben.
   *
   * @return den linken Teilbaum (Objekt vom Typ BinarySearchTree<ContentType>)
   *         bzw. null, wenn der Suchbaum leer ist
   */
  public BinarySearchTree<ContentType> getLeftTree() {
    if (this.isEmpty()) {
      return null;
    } else {
      return this.node.left;
    }
  }

  /**
   * Diese Anfrage liefert das Inhaltsobjekt des Suchbaumes. Wenn der Suchbaum
   * leer ist, wird null zurückgegeben.
   *
   * @return das Inhaltsobjekt vom Typ ContentType bzw. null, wenn der aktuelle
   *         Suchbaum leer ist
   */
  public ContentType getContent() {
    if (this.isEmpty()) {
      return null;
    } else {
      return this.node.content;
    }
  }

  /**
   * Diese Anfrage liefert den rechten Teilbaum des binären Suchbaumes. Wenn er
   * leer ist, wird null zurückgegeben.
   *
   * @return den rechten Teilbaum (Objekt vom Typ BinarySearchTree<ContentType>)
   *         bzw. null, wenn der aktuelle Suchbaum leer ist
   */
  public BinarySearchTree<ContentType> getRightTree() {
    if (this.isEmpty()) {
      return null;
    } else {
      return this.node.right;
    }
  }

  /**
   * Falls ein bezüglich der verwendeten Vergleichsmethode mit pContent
   * übereinstimmendes Objekt im binären Suchbaum enthalten ist, wird dieses
   * entfernt. Falls der Parameter null ist, ändert sich nichts.
   *
   * @param pContent zu entfernendes Objekt vom Typ ContentType
   */
  public void remove(ContentType pContent) {
    if (isEmpty() || pContent == null) {
      // Abbrechen, da kein Element zum Entfernen vorhanden ist.
      return;
    }

    if (pContent.isLess(node.content)) {
      // Element ist im linken Teilbaum zu löschen.
      node.left.remove(pContent);
    } else if (pContent.isGreater(node.content)) {
      // Element ist im rechten Teilbaum zu löschen.
      node.right.remove(pContent);
    } else {
      // Element ist gefunden.
      if (node.left.isEmpty()) {
        if (node.right.isEmpty()) {
          // Es gibt keinen Nachfolger.
          node = null;
        } else {
          // Es gibt nur rechts einen Nachfolger.
          node = getNodeOfRightSuccessor();
        }
      } else if (node.right.isEmpty()) {
        // Es gibt nur links einen Nachfolger.
        node = getNodeOfLeftSuccessor();
      } else {
        // Es gibt links und rechts einen Nachfolger.
        if (getNodeOfRightSuccessor().left.isEmpty()) {
          // Der rechte Nachfolger hat keinen linken Nachfolger.
          node.content = getNodeOfRightSuccessor().content;
          node.right = getNodeOfRightSuccessor().right;
        } else {
          BinarySearchTree<ContentType> previous = node.right.ancestorOfSmallRight();
          BinarySearchTree<ContentType> smallest = previous.node.left;
          this.node.content = smallest.node.content;
          previous.remove(smallest.node.content);
        }
      }
    }
  }

  /**
   * Falls ein bezüglich der verwendeten Vergleichsmethode isEqual mit pContent
   * übereinstimmendes Objekt im binären Suchbaum enthalten ist, liefert die
   * Anfrage dieses, ansonsten wird null zurückgegeben. Falls der Parameter null
   * ist, wird null zurückgegeben.
   *
   * @param pContent zu suchendes Objekt vom Typ ContentType
   * @return das gefundene Objekt vom Typ ContentType, bei erfolgloser Suche null
   */
  public ContentType search(ContentType pContent) {
    if (this.isEmpty() || pContent == null) {
      // Abbrechen, da es kein Element zu suchen gibt.
      return null;
    } else {
      ContentType content = this.getContent();
      if (pContent.isLess(content)) {
        // Element wird im linken Teilbaum gesucht.
        return this.getLeftTree().search(pContent);
      } else if (pContent.isGreater(content)) {
        // Element wird im rechten Teilbaum gesucht.
        return this.getRightTree().search(pContent);
      } else if (pContent.isEqual(content)) {
        // Element wurde gefunden.
        return content;
      } else {
        // Dieser Fall sollte nicht auftreten.
        return null;
      }
    }
  }

  /**
   * Die Methode liefert denjenigen Baum, dessen linker Nachfolger keinen linken
   * Nachfolger mehr hat. Es ist also später möglich, in einem Baum im rechten
   * Nachfolger den Vorgänger des am linkesten Nachfolgers zu finden.
   */
  private BinarySearchTree<ContentType> ancestorOfSmallRight() {
    if (getNodeOfLeftSuccessor().left.isEmpty()) {
      return this;
    } else {
      return node.left.ancestorOfSmallRight();
    }
  }

  /* ----------- Weitere private Methoden -------------- */

  private BSTNode<ContentType> getNodeOfLeftSuccessor() {
    return node.left.node;
  }

  private BSTNode<ContentType> getNodeOfRightSuccessor() {
    return node.right.node;
  }

  /**
   * Durch diese innere Klasse kann man dafür sorgen, dass ein leerer Baum null
   * ist, ein nicht-leerer Baum jedoch immer eine nicht-null-Wurzel sowie
   * nicht-null-Teilbäume hat.
   */
  private static class BSTNode<CT extends ComparableContent<CT>> implements Serializable {

    private static final long serialVersionUID = 5043477122507237156L;
    private final BinarySearchTree<CT> left;
    private CT content;
    private BinarySearchTree<CT> right;

    public BSTNode(CT pContent) {
      // Der Knoten hat einen linken und rechten Teilbaum, die
      // beide von null verschieden sind. Also hat ein Blatt immer zwei
      // leere Teilbäume unter sich.
      this.content = pContent;
      left = new BinarySearchTree<>();
      right = new BinarySearchTree<>();
    }
  }
}
