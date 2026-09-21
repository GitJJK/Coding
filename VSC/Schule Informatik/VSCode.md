# Installation & Einrichtung

## Installieren von Temurin JDK 21 und Visual Studio Code

- [Temurin JDK 21 laden](https://adoptium.net/de/temurin/releases?version=21&os=any&arch=any) und installieren.
  - Alternative Installation über eine″ [Paketverwaltung](https://adoptium.net/de/installation)
- [VS Code laden](https://code.visualstudio.com/download) und installieren.
  - Alternative Installation über eine″ Paketverwaltung
    - Windows: `winget install --id Microsoft.VisualStudioCode`
    - macOS: `brew install --cask visual-studio-code`
    - Linux: [hier](https://code.visualstudio.com/docs/setup/linux)

## Plugins installieren

- Windows: `"ms-ceintl.vscode-language-pack-de","vscjava.vscode-java-pack","alexcvzz.vscode-sqlite" | ForEach-Object { code --install-extension $_ }`
- macOS, Linux: `for ext in ms-ceintl.vscode-language-pack-de vscjava.vscode-java-pack alexcvzz.vscode-sqlite; do code --install-extension "$ext"; done`

## Starte VSCode

- Die ZIP-Datei `Oberstufe Vorlage.zip` entpacken.
- In VS Code `Datei > Ordner öffnen`

## Neue Projekte einbinden

- Geht über die Datei `ZipEinbinden.jar`
- Ihr bekommt immer eine Vorlage als ZIP-Datei. Diese zieht ihr per Drag & Drop in das Feld. Auf Entpacken drücken.
- Das Projekt wird dann automatisch einbgbunden.
- Ausführen kann man den Code mit dem Play-Knopf oben rechts
