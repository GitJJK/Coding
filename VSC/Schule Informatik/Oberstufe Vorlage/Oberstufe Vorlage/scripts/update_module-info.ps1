<#
  update_module-info.ps1

  Analoge PowerShell-Version von update_module-info.sh

  Baut die module-info.java neu auf: Der Header (Moduldeklaration plus alle
  requires / Zeilen vor der ersten opens/exports-Zeile oder der schliessenden
  Klammer) wird uebernommen. Danach stehen zuerst alle "opens"-Zeilen und
  anschliessend alle "exports"-Zeilen, jeweils alphabetisch sortiert.
  Alle Pakete werden rekursiv aus src/main/java abgeleitet.

  Klassifizierung:
    - Pakete MIT einer .fxml-Datei -> JavaFX-FXML-Pakete (opens + exports)
    - Pakete OHNE .fxml-Datei      -> normale Pakete (nur exports)

  Aufruf:  powershell -ExecutionPolicy Bypass -File skripte\update_module-info.ps1
           (aus dem Projektwurzelverzeichnis)
#>

$ErrorActionPreference = 'Stop'

# Projektwurzel bestimmen (Verzeichnis, das "src/main/java" enthaelt)
$root = Split-Path -Parent $PSScriptRoot
$src  = Join-Path $root 'src\main\java'
$mod  = Join-Path $src 'module-info.java'

if (-not (Test-Path $mod)) {
  Write-Host "FEHLER: $mod nicht gefunden."
  exit 1
}

# Alle benoetigten Paketnamen ableiten:
# Jede .java-Datei (ausser module-info.java) wird gefunden, das zugehoerige
# Verzeichnis bestimmt und der Pfad in einen Paketnamen umgewandelt.
# Sort-Object -Unique entfernt Duplikate.
$pkgs = Get-ChildItem -Path $src -Recurse -Filter *.java |
        Where-Object { $_.Name -ne 'module-info.java' } |
        ForEach-Object { $_.Directory.FullName } |
        ForEach-Object { $_.Substring($src.Length + 1).Replace('\', '.') } |
        Sort-Object -Unique

# Alle FXML-Pakete (Verzeichnisse mit mindestens einer .fxml-Datei)
$fxml = Get-ChildItem -Path $src -Recurse -Filter *.fxml |
        ForEach-Object { $_.Directory.FullName } |
        ForEach-Object { $_.Substring($src.Length + 1).Replace('\', '.') } |
        Sort-Object -Unique

# Header uebernehmen: alle Zeilen bis (ausschliesslich) zur ersten Zeile, die
# mit einem opens- oder exports-Eintrag beginnt ODER die schliessende Klammer
# "}" ist. Die vorhandene "}" wird NICHT uebernommen (am Ende wird selbst eine
# neue "}" angehaengt).
$header = @()
foreach ($line in Get-Content $mod) {
  if ($line -match '^\s*(opens|exports)\s' -or $line -match '^\s*\}') {
    break
  }
  $header += $line
}

# opens-Block (nur FXML-Pakete), alphabetisch
$opens = @(
  $pkgs | Where-Object { $fxml -contains $_ } |
         ForEach-Object { '  opens ' + $_ + ' to javafx.fxml;' }
)

# exports-Block (alle Pakete), alphabetisch
$exports = @(
  $pkgs | ForEach-Object { '  exports ' + $_ + ';' }
)

# Datei zusammenfuegen: Header + opens + Leerzeile + exports + schliessende Klammer
$out = @($header) + @($opens) + @('') + @($exports) + @('}')
Set-Content -Path $mod -Value $out -Encoding UTF8

Write-Host 'module-info.java wurde neu aufgebaut.'