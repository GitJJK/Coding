# Einrichtung (Stand: Dezember 2026)

## GitHub Codespaces
JDK 25, Maven, SQLite und die VS-Code-Erweiterungen werden über `.devcontainer/devcontainer.json` installiert.
Nach Änderungen: Befehlspalette → `Codespaces: Rebuild Container`.

JavaFX-Fenster: Tab „Ports“ → Port 6080 öffnen (Standardpasswort: `vscode`).

## Prüfen
    java -version
    javac -version
    mvn -version
    code --list-extensions

## Java-Version
Die Unterrichtsprojekte werden für Java 21 übersetzt (`maven.compiler.release` in der `pom.xml`).

## Schulprojekte einbinden
ZIP-Dateien nicht entpacken, sondern mit dem Programm ZipEinbinden in den Projektordner ziehen (am eigenen Rechner).
