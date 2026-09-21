#!/usr/bin/env bash
#
# update_module-info.sh
#
# Baut die module-info.java neu auf: Der Header (Moduldeklaration plus alle
# requires/Zeilen vor dem ersten opens/exports) wird übernommen. Danach stehen
# zuerst alle "opens"-Zeilen und anschließend alle "exports"-Zeilen, jeweils
# alphabetisch sortiert. Die Pakete werden rekursiv aus src/main/java abgeleitet.
#
# Klassifizierung:
#   - Pakete MIT einer .fxml-Datei -> JavaFX-FXML-Pakete
#     (opens ... to javafx.fxml + exports)
#   - Pakete OHNE .fxml-Datei      -> normale Pakete (nur exports)
#
# Aufruf:  ./skripte/update_module-info.sh
#          (aus dem Projektwurzelverzeichnis)

set -euo pipefail

# Projektwurzel bestimmen (Verzeichnis, in dem pom.xml liegt)
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SRC_DIR="$ROOT_DIR/src/main/java"
MODULE_FILE="$SRC_DIR/module-info.java"

if [[ ! -f "$MODULE_FILE" ]]; then
  echo "FEHLER: $MODULE_FILE nicht gefunden." >&2
  exit 1
fi

# Alle benötigten Paketnamen ableiten:
# Jede .java-Datei (außer module-info.java) wird gefunden, das zugehörige
# Verzeichnis bestimmt und der Pfad in einen Paketnamen umgewandelt.
# sort -u entfernt Duplikate, falls mehrere Dateien im selben Paket liegen.
PACKAGES=()
while IFS= read -r pkg; do
  PACKAGES+=("$pkg")
done < <(
  find "$SRC_DIR" -name "*.java" ! -name "module-info.java" \
    | sed "s|^$SRC_DIR/||" \
    | sed 's|/[^/]*\.java$||' \
    | sed 's|/|.|g' \
    | sort -u
)

# Alle FXML-Pakete (Paketverzeichnisse, die mindestens eine .fxml-Datei enthalten)
# als Zeilenliste für die Lookups sammeln.
FXML_PACKAGES="$(find "$SRC_DIR" -name "*.fxml" \
  | sed "s|^$SRC_DIR/||" \
  | sed 's|/[^/]*\.fxml$||' \
  | sed 's|/|.|g' \
  | sort -u)"

# Header übernehmen: alle Zeilen bis (ausschließlich) zur ersten Zeile, die mit
# einem opens- oder exports-Eintrag beginnt ODER die schließende Klammer "}" ist.
# So bleiben Moduldeklaration, alle requires sowie vorhandene Kommentare im
# Kopfbereich erhalten – aber die vorhandene "}" wird NICHT in den Header
# übernommen (das Skript hängt am Ende selbst eine neue "}" an).
HEADER=""
while IFS= read -r line; do
  if [[ "$line" =~ ^[[:space:]]*(opens|exports)[[:space:]] ]]; then
    break
  fi
  if [[ "$line" =~ ^[[:space:]]*\} ]]; then
    break
  fi
  HEADER="$HEADER$line"$'\n'
done < "$MODULE_FILE"

# Alphabetisch sortierte Pakete
ORDERED_PACKAGES="$(printf '%s\n' "${PACKAGES[@]}" | sort)"

# opens-Block bauen (nur FXML-Pakete), alphabetisch
OPENS_BLOCK=""
while IFS= read -r pkg; do
  if echo "$FXML_PACKAGES" | grep -Fqx "$pkg"; then
    OPENS_BLOCK="$OPENS_BLOCK  opens $pkg to javafx.fxml;"$'\n'
  fi
done <<<"$ORDERED_PACKAGES"
OPENS_BLOCK="${OPENS_BLOCK%$'\n'}"

# exports-Block bauen (alle Pakete), alphabetisch
EXPORTS_BLOCK=""
while IFS= read -r pkg; do
  EXPORTS_BLOCK="$EXPORTS_BLOCK  exports $pkg;"$'\n'
done <<<"$ORDERED_PACKAGES"
EXPORTS_BLOCK="${EXPORTS_BLOCK%$'\n'}"

# Datei zusammenfügen: Header + opens + exports + schließende Klammer
printf '%s%s\n\n%s\n}\n' "$HEADER" "$OPENS_BLOCK" "$EXPORTS_BLOCK" > "$MODULE_FILE"

echo "module-info.java wurde neu aufgebaut."