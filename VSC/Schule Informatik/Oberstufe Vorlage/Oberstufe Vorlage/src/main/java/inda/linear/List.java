package inda.linear;

import java.io.Serializable;

/**
 * Generische Klasse List<ContentType>
 * <p>
 * Objekt der generischen Klasse List verwalten beliebig viele linear
 * angeordnete Objekte vom Typ ContentType. Auf höchstens ein Listenobjekt,
 * aktuellesObjekt genannt, kann jeweils zugegriffen werden. Wenn eine Liste
 * leer ist, vollständig durchlaufen wurde oder das aktuelle Objekt am Ende der
 * Liste gelöscht wurde, gibt es kein aktuelles Objekt. Das erste oder das
 * letzte Objekt einer Liste können durch einen Auftrag zum aktuellen Objekt
 * gemacht werden. Außerdem kann das dem aktuellen Objekt folgende Listenobjekt
 * zum neuen aktuellen Objekt werden. Das aktuelle Objekt kann gelesen,
 * verändert oder gelöscht werden. Außerdem kann vor dem aktuellen Objekt ein
 * Listenobjekt eingefügt werden.
 *
 * @param <ContentType> Der ContentType der zu verwaltenden Klasse
 * @author M. Minklai
 * @version 2015-10-25
 */
public class List<ContentType> implements Serializable {

  /* --------- Anfang der privaten inneren Klasse -------------- */

  // erstes Element der Liste
  ListNode first;

  /* ----------- Ende der privaten inneren Klasse -------------- */
  // letztes Element der Liste
  ListNode last;
  // aktuelles Element der Liste
  ListNode current;

  /**
   * Eine leere Liste wird erzeugt.
   */
  public List() {
    first = null;
    last = null;
    current = null;
  }

  /**
   * Die Anfrage liefert den Wert true, wenn die Liste keine Objekte enthält,
   * sonst liefert sie den Wert false.
   *
   * @return true, wenn die Liste leer ist, sonst false
   */
  public boolean isEmpty() {
    // Die Liste ist leer, wenn es kein erstes Element gibt.
    return first == null;
  }

  /**
   * Die Anfrage liefert den Wert true, wenn es ein aktuelles Objekt gibt, sonst
   * liefert sie den Wert false.
   *
   * @return true, falls Zugriff möglich, sonst false
   */
  public boolean hasAccess() {
    // Es gibt keinen Zugriff, wenn current auf kein Element verweist.
    return current != null;
  }

  /**
   * Falls die Liste nicht leer ist, es ein aktuelles Objekt gibt und dieses nicht
   * das letzte Objekt der Liste ist, wird das dem aktuellen Objekt in der Liste
   * folgende Objekt zum aktuellen Objekt, andernfalls gibt es nach Ausführung des
   * Auftrags kein aktuelles Objekt, d.h. hasAccess() liefert den Wert false.
   */
  public void next() {
    if (this.hasAccess()) {
      current = current.getNextNode();
    }
  }

  /**
   * Falls die Liste nicht leer ist, wird das erste Objekt der Liste aktuelles
   * Objekt. Ist die Liste leer, geschieht nichts.
   */
  public void toFirst() {
    if (!isEmpty()) {
      current = first;
    }
  }

  /**
   * Falls die Liste nicht leer ist, wird das letzte Objekt der Liste aktuelles
   * Objekt. Ist die Liste leer, geschieht nichts.
   */
  public void toLast() {
    if (!isEmpty()) {
      current = last;
    }
  }

  /**
   * Falls es ein aktuelles Objekt gibt (hasAccess() == true), wird das aktuelle
   * Objekt zurückgegeben, andernfalls (hasAccess() == false) gibt die Anfrage den
   * Wert null zurück.
   *
   * @return das aktuelle Objekt (vom Typ ContentType) oder null, wenn es kein
   *         aktuelles Objekt gibt
   */
  public ContentType getContent() {
    if (this.hasAccess()) {
      return current.getContentObject();
    } else {
      return null;
    }
  }

  /**
   * Falls es ein aktuelles Objekt gibt (hasAccess() == true) und pContent
   * ungleich null ist, wird das aktuelle Objekt durch pContent ersetzt. Sonst
   * geschieht nichts.
   *
   * @param pContent das zu schreibende Objekt vom Typ ContentType
   */
  public void setContent(ContentType pContent) {
    // Nichts tun, wenn es keinen Inhalt oder kein aktuelles Element gibt.
    if (pContent != null && this.hasAccess()) {
      current.setContentObject(pContent);
    }
  }

  /**
   * Falls es ein aktuelles Objekt gibt (hasAccess() == true), wird ein neues
   * Objekt vor dem aktuellen Objekt in die Liste eingefügt. Das aktuelle Objekt
   * bleibt unverändert. Wenn die Liste leer ist, wird pContent in die Liste
   * eingefügt und es gibt weiterhin kein aktuelles Objekt (hasAccess() == false).
   * Falls es kein aktuelles Objekt gibt (hasAccess() == false) und die Liste
   * nicht leer ist oder pContent gleich null ist, geschieht nichts.
   *
   * @param pContent das einzufügende Objekt vom Typ ContentType
   */
  public void insert(ContentType pContent) {
    if (pContent != null) { // Nichts tun, wenn es keinen Inhalt gibt.
      if (this.hasAccess()) { // Fall: Es gibt ein aktuelles Element.

        // Neuen Knoten erstellen.
        var newNode = new ListNode(pContent);

        if (current != first) { // Fall: Nicht an erster Stelle einfügen.
          ListNode previous = this.getPrevious(current);
          newNode.setNextNode(previous.getNextNode());
          previous.setNextNode(newNode);
        } else { // Fall: An erster Stelle einfügen.
          newNode.setNextNode(first);
          first = newNode;
        }

      } else { // Fall: Es gibt kein aktuelles Element.

        if (this.isEmpty()) { // Fall: In leere Liste einfügen.

          // Neuen Knoten erstellen.
          var newNode = new ListNode(pContent);

          first = newNode;
          last = newNode;
        }

      }
    }
  }

  /**
   * Falls pContent gleich null ist, geschieht nichts. Ansonsten wird ein neues
   * Objekt pContent am Ende der Liste eingefügt. Das aktuelle Objekt bleibt
   * unverändert. Wenn die Liste leer ist, wird das Objekt pContent in die Liste
   * eingefügt und es gibt weiterhin kein aktuelles Objekt (hasAccess() == false).
   *
   * @param pContent das anzuhängende Objekt vom Typ ContentType
   */
  public void append(ContentType pContent) {
    if (pContent != null) { // Nichts tun, wenn es keinen Inhalt gibt.

      if (this.isEmpty()) { // Fall: An leere Liste anfügen.
        this.insert(pContent);
      } else { // Fall: An nicht-leere Liste anfügen.

        // Neuen Knoten erstellen.
        var newNode = new ListNode(pContent);

        last.setNextNode(newNode);
        last = newNode; // Letzten Knoten aktualisieren.
      }

    }
  }

  /**
   * Falls es sich bei der Liste und pList um dasselbe Objekt handelt, pList null
   * oder eine leere Liste ist, geschieht nichts. Ansonsten wird die Liste pList
   * an die aktuelle Liste angehängt. Anschließend wird pList eine leere Liste.
   * Das aktuelle Objekt bleibt unverändert. Insbesondere bleibt hasAccess
   * identisch.
   *
   * @param pList die am Ende anzuhängende Liste vom Typ List<ContentType>
   */
  public void concat(List<ContentType> pList) {
    if (pList != this && pList != null && !pList.isEmpty()) { // Nichts tun,
      // wenn pList und this identisch, pList leer oder nicht existent.

      if (this.isEmpty()) { // Fall: An leere Liste anfügen.
        this.first = pList.first;
      } else { // Fall: An nicht-leere Liste anfügen.
        this.last.setNextNode(pList.first);
      }
      this.last = pList.last;

      // Liste pList löschen.
      pList.first = null;
      pList.last = null;
      pList.current = null;
    }
  }

  /**
   * Wenn die Liste leer ist oder es kein aktuelles Objekt gibt (hasAccess() ==
   * false), geschieht nichts. Falls es ein aktuelles Objekt gibt (hasAccess() ==
   * true), wird das aktuelle Objekt gelöscht und das Objekt hinter dem gelöschten
   * Objekt wird zum aktuellen Objekt. Wird das Objekt, das am Ende der Liste
   * steht, gelöscht, gibt es kein aktuelles Objekt mehr.
   */
  public void remove() {
    // Nichts tun, wenn es kein aktuelles Element gibt oder die Liste leer ist.
    if (this.hasAccess() && !this.isEmpty()) {

      if (current == first) {
        first = first.getNextNode();
      } else {
        ListNode previous = this.getPrevious(current);
        if (current == last) {
          last = previous;
        }
        previous.setNextNode(current.getNextNode());
      }

      ListNode temp = current.getNextNode();
      current.setContentObject(null);
      current.setNextNode(null);
      current = temp;

      // Beim Löschen des letzten Elements last auf null setzen.
      if (this.isEmpty()) {
        last = null;
      }
    }
  }

  /**
   * Liefert den Vorgängerknoten des Knotens pNode. Ist die Liste leer, pNode ==
   * null, pNode nicht in der Liste oder pNode der erste Knoten der Liste, wird
   * null zurückgegeben.
   *
   * @param pNode der Knoten, dessen Vorgänger zurückgegeben werden soll
   * @return der Vorgänger des Knotens pNode oder null, falls die Liste leer ist,
   *         pNode == null ist, pNode nicht in der Liste ist oder pNode der erste
   *         Knoten der Liste ist
   */
  private ListNode getPrevious(ListNode pNode) {
    if (pNode != null && pNode != first && !this.isEmpty()) {
      ListNode temp = first;
      while (temp != null && temp.getNextNode() != pNode) {
        temp = temp.getNextNode();
      }
      return temp;
    } else {
      return null;
    }
  }

  /**
   *
   */
  private class ListNode implements Serializable {

    private ContentType contentObject;
    private ListNode next;

    /**
     * Ein neues Objekt wird erschaffen. Der Verweis ist leer.
     *
     * @param pContent das Inhaltsobjekt vom Typ ContentType
     */
    private ListNode(ContentType pContent) {
      contentObject = pContent;
      next = null;
    }

    /**
     * Der Inhalt des Knotens wird zurückgeliefert.
     *
     * @return das Inhaltsobjekt des Knotens
     */
    public ContentType getContentObject() {
      return contentObject;
    }

    /**
     * Der Inhalt dieses Knotens wird gesetzt.
     *
     * @param pContent das Inhaltsobjekt vom Typ ContentType
     */
    public void setContentObject(ContentType pContent) {
      contentObject = pContent;
    }

    /**
     * Der Nachfolgeknoten wird zurückgeliefert.
     *
     * @return das Objekt, auf das der aktuelle Verweis zeigt
     */
    public ListNode getNextNode() {
      return this.next;
    }

    /**
     * Der Verweis wird auf das Objekt, das als Parameter übergeben wird, gesetzt.
     *
     * @param pNext der Nachfolger des Knotens
     */
    public void setNextNode(ListNode pNext) {
      this.next = pNext;
    }

  }

}
