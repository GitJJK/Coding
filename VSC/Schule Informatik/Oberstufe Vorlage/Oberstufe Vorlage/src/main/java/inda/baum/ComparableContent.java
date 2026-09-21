package inda.baum;

/**
 * Generisches Interface (Schnittstelle) ComparableContent<ContentType>
 * <p>
 * Das generische Interface ComparableContent<ContentType> legt die Methoden
 * fest, über die Objekte verfügen müssen, die in einen binären Suchbaum
 * (BinarySearchTree) eingefügt werden sollen. Die Ordnungsrelation wird in
 * Klassen, die ComparableContent implementieren durch Überschreiben der drei
 * implizit abstrakten Methoden isGreater, isEqual und isLess festgelegt.
 *
 * @author M. Minklai
 * @version 2014-03-01
 */
public interface ComparableContent<ContentType> {

  /**
   * Wenn festgestellt wird, dass das Objekt, von dem die Methode aufgerufen wird,
   * bzgl. der gewünschten Ordnungsrelation größer als das Objekt pContent ist,
   * wird true geliefert. Sonst wird false geliefert.
   *
   * @param pContent das mit dem aufrufenden Objekt zu vergleichende Objekt vom
   *                 Typ ContentType
   * @return true, wenn das aufrufende Objekt größer ist als das Objekt pContent,
   *         sonst false
   */
  boolean isGreater(ContentType pContent);

  /**
   * Wenn festgestellt wird, dass das Objekt, von dem die Methode aufgerufen wird,
   * bzgl. der gewünschten Ordnungsrelation gleich gross wie das Objekt pContent
   * ist, wird true geliefert. Sonst wird false geliefert.
   *
   * @param pContent das mit dem aufrufenden Objekt zu vergleichende Objekt vom
   *                 Typ ContentType
   * @return true, wenn das aufrufende Objekt gleich gross ist wie das Objekt
   *         pContent, sonst false
   */
  boolean isEqual(ContentType pContent);

  /**
   * Wenn festgestellt wird, dass das Objekt, von dem die Methode aufgerufen wird,
   * bzgl. der gewünschten Ordnungsrelation kleiner als das Objekt pContent ist,
   * wird true geliefert. Sonst wird false geliefert.
   *
   * @param pContent das mit dem aufrufenden Objekt zu vergleichende Objekt vom
   *                 Typ ContentType
   * @return true, wenn das aufrufende Objekt kleiner ist als das Objekt pContent,
   *         sonst false
   */
  boolean isLess(ContentType pContent);

}
