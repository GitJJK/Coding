package inda.linear;

import java.io.Serializable;

/**
 * Generische Klasse Stack<ContentType>
 * <p>
 * Objekte der generischen Klasse Stack (Keller, Stapel) verwalten beliebige
 * Objekte vom Typ ContentType nach dem Last-In-First-Out-Prinzip, d.h., das
 * zuletzt abgelegte Objekt wird als Erstes wieder entnommen. Alle Methoden
 * haben eine konstante Laufzeit, unabhängig von der Anzahl der verwalteten
 * Objekte.
 *
 * @author M. Minklai
 * @version 2014-02-21
 */
public class Stack<ContentType> implements Serializable {

  /* --------- Anfang der privaten inneren Klasse -------------- */

  private StackNode head;

  /* ----------- Ende der privaten inneren Klasse -------------- */

  /**
   * Ein leerer Stapel wird erzeugt. Objekte, die in diesem Stapel verwaltet
   * werden, müssen vom Typ ContentType sein.
   */
  public Stack() {
    head = null;
  }

  /**
   * Die Anfrage liefert den Wert true, wenn der Stapel keine Objekte enthält,
   * sonst liefert sie den Wert false.
   *
   * @return true, falls der Stapel leer ist, sonst false
   */
  public boolean isEmpty() {
    return (head == null);
  }

  /**
   * Das Objekt pContentType wird oben auf den Stapel gelegt. Falls pContentType
   * gleich null ist, bleibt der Stapel unverändert.
   *
   * @param pContent das einzufügende Objekt vom Typ ContentType
   */
  public void push(ContentType pContent) {
    if (pContent != null) {
      var node = new StackNode(pContent);
      node.setNext(head);
      head = node;
    }
  }

  /**
   * Das zuletzt eingefügte Objekt wird von dem Stapel entfernt. Falls der Stapel
   * leer ist, bleibt er unverändert.
   */
  public void pop() {
    if (!isEmpty()) {
      head = head.getNext();
    }
  }

  /**
   * Die Anfrage liefert das oberste Stapelobjekt. Der Stapel bleibt unverändert.
   * Falls der Stapel leer ist, wird null zurückgegeben.
   *
   * @return das oberste Stack-Element vom Typ ContentType oder null, falls der
   *         Stack leer ist
   */
  public ContentType top() {
    if (!isEmpty()) {
      return head.getContent();
    } else {
      return null;
    }
  }

  private class StackNode {

    private final ContentType content;
    private StackNode nextNode;

    /**
     * Ein neues Objekt vom Typ StackNode<ContentType> wird erschaffen. Der Inhalt
     * wird per Parameter gesetzt. Der Verweis ist leer.
     *
     * @param pContent der Inhalt des Knotens
     */
    public StackNode(ContentType pContent) {
      content = pContent;
      nextNode = null;
    }

    /**
     * @return das Objekt, auf das der aktuelle Verweis zeigt
     */
    public StackNode getNext() {
      return nextNode;
    }

    /**
     * Der Verweis wird auf das Objekt, das als Parameter übergeben wird, gesetzt.
     *
     * @param pNext der Nachfolger des Knotens
     */
    public void setNext(StackNode pNext) {
      nextNode = pNext;
    }

    /**
     * @return das Inhaltsobjekt vom Typ ContentType
     */
    public ContentType getContent() {
      return content;
    }
  }
}
