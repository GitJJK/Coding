package inda.baum;

import java.io.Serializable;
import java.util.Objects;

/**
 * Generische Klasse BinaryTree<ContentType>
 * <p>
 * Mithilfe der generischen Klasse BinaryTree können beliebig viele
 * Inhaltsobjekte vom Typ ContentType in einem Binärbaum verwaltet werden. Ein
 * Objekt der Klasse stellt entweder einen leeren Baum dar oder verwaltet ein
 * Inhaltsobjekt sowie einen linken und einen rechten Teilbaum, die ebenfalls
 * Objekte der generischen Klasse BinaryTree sind.
 *
 * @param <ContentType>
 * @author M. Minklai
 * @version 2014-03-01
 */
public class BinaryTree<ContentType> implements Serializable {

  /* --------- Anfang der privaten inneren Klasse -------------- */

  private BTNode<ContentType> node;

  /* ----------- Ende der privaten inneren Klasse -------------- */

  /**
   * Nach dem Aufruf des Konstruktors existiert ein leerer Binärbaum.
   */
  public BinaryTree() {
    this.node = null;
  }

  /**
   * Wenn der Parameter pContent ungleich null ist, existiert nach dem Aufruf des
   * Konstruktors der Binärbaum und hat pContent als Inhaltsobjekt und zwei leere
   * Teilbäume. Falls der Parameter null ist, wird ein leerer Binärbaum erzeugt.
   *
   * @param pContent das Inhaltsobjekt des Wurzelknotens vom Typ ContentType
   */
  public BinaryTree(ContentType pContent) {
    if (pContent != null) {
      this.node = new BTNode<>(pContent);
    } else {
      this.node = null;
    }
  }

  /**
   * Wenn der Parameter pContent ungleich null ist, wird ein Binärbaum mit
   * pContent als Inhalt und den beiden Teilbäume pLeftTree und pRightTree
   * erzeugt. Sind pLeftTree oder pRightTree gleich null, wird der entsprechende
   * Teilbaum als leerer Binärbaum eingefügt. So kann es also nie passieren, dass
   * linke oder rechte Teilbäume null sind. Wenn der Parameter pContent gleich
   * null ist, wird ein leerer Binärbaum erzeugt.
   *
   * @param pContent   das Inhaltsobjekt des Wurzelknotens vom Typ ContentType
   * @param pLeftTree  der linke Teilbaum vom Typ BinaryTree<ContentType>
   * @param pRightTree der rechte Teilbaum vom Typ BinaryTree<ContentType>
   */
  public BinaryTree(ContentType pContent, BinaryTree<ContentType> pLeftTree, BinaryTree<ContentType> pRightTree) {
    if (pContent != null) {
      this.node = new BTNode<>(pContent);
      this.node.left = Objects.requireNonNullElseGet(pLeftTree, BinaryTree::new);
      this.node.right = Objects.requireNonNullElseGet(pRightTree, BinaryTree::new);
    } else {
      // Da der Inhalt null ist, wird ein leerer BinarySearchTree erzeugt.
      this.node = null;
    }
  }

  /**
   * Diese Anfrage liefert den Wahrheitswert true, wenn der Binärbaum leer ist,
   * sonst liefert sie den Wert false.
   *
   * @return true, wenn der Binärbaum leer ist, sonst false
   */
  public boolean isEmpty() {
    return this.node == null;
  }

  /**
   * Diese Anfrage liefert das Inhaltsobjekt des Binärbaums. Wenn der Binärbaum
   * leer ist, wird null zurückgegeben.
   *
   * @return das Inhaltsobjekt der Wurzel vom Typ ContentType bzw. null, wenn der
   *         Binärbaum leer ist
   */
  public ContentType getContent() {
    if (this.isEmpty()) {
      return null;
    } else {
      return this.node.content;
    }
  }

  /**
   * Wenn pContent null ist, geschieht nichts. Ansonsten: Wenn der Binärbaum leer
   * ist, wird der Parameter pContent als Inhaltsobjekt sowie ein leerer linker
   * und rechter Teilbaum eingefügt. Ist der Binärbaum nicht leer, wird das
   * Inhaltsobjekt durch pContent ersetzt. Die Teilbäume werden nicht geändert.
   *
   * @param pContent neues Inhaltsobjekt vom Typ ContentType
   */
  public void setContent(ContentType pContent) {
    if (pContent != null) {
      if (this.isEmpty()) {
        node = new BTNode<>(pContent);
        this.node.left = new BinaryTree<>();
        this.node.right = new BinaryTree<>();
      }
      this.node.content = pContent;
    }
  }

  /**
   * Diese Anfrage liefert den linken Teilbaum des Binärbaumes. Wenn der Binärbaum
   * leer ist, wird null zurückgegeben.
   *
   * @return linker Teilbaum vom Typ BinaryTree<ContentType> oder null, wenn der
   *         aktuelle Binärbaum leer ist
   */
  public BinaryTree<ContentType> getLeftTree() {
    if (!this.isEmpty()) {
      return this.node.left;
    } else {
      return null;
    }
  }

  /**
   * Falls der Parameter null ist, geschieht nichts. Wenn der Binärbaum leer ist,
   * wird pTree nicht angehängt. Andernfalls erhält der Binärbaum den übergebenen
   * BinaryTree als linken Teilbaum.
   *
   * @param pTree neuer linker Teilbaum vom Typ BinaryTree<ContentType>
   */
  public void setLeftTree(BinaryTree<ContentType> pTree) {
    if (!this.isEmpty() && pTree != null) {
      this.node.left = pTree;
    }
  }

  /**
   * Diese Anfrage liefert den rechten Teilbaum des Binärbaumes. Wenn der
   * Binärbaum (this) leer ist, wird null zurückgegeben.
   *
   * @return rechter Teilbaum vom Typ BinaryTree<ContentType> oder null, wenn der
   *         aktuelle Binärbaum (this) leer ist
   */
  public BinaryTree<ContentType> getRightTree() {
    if (!this.isEmpty()) {
      return this.node.right;
    } else {
      return null;
    }
  }

  /**
   * Falls der Parameter null ist, geschieht nichts. Wenn der Binärbaum leer ist,
   * wird pTree nicht angehängt. Andernfalls erhält der Binärbaum den übergebenen
   * BinaryTree als rechten Teilbaum.
   *
   * @param pTree neuer linker Teilbaum vom Typ BinaryTree<ContentType>
   */
  public void setRightTree(BinaryTree<ContentType> pTree) {
    if (!this.isEmpty() && pTree != null) {
      this.node.right = pTree;
    }
  }

  /**
   * Durch diese innere Klasse kann man dafür sorgen, dass ein leerer Baum null
   * ist, ein nicht-leerer Baum jedoch immer eine nicht-null-Wurzel sowie
   * nicht-null-Teilbäume, ggf. leere Teilbäume hat.
   *
   * @param <CT>
   */
  private static class BTNode<CT> implements Serializable {

    private CT content;
    private BinaryTree<CT> left;
    private BinaryTree<CT> right;

    public BTNode(CT pContent) {
      // Der Knoten hat einen linken und einen rechten Teilbaum, die
      // beide von null verschieden sind. Also hat ein Blatt immer zwei
      // leere Teilbäume unter sich.
      this.content = pContent;
      left = new BinaryTree<>();
      right = new BinaryTree<>();
    }
  }
}
