@echo off
setlocal EnableDelayedExpansion
rem ============================================================
rem update_module-info.bat
rem
rem Analoge Batch-Version von update_module-info.sh
rem
rem Baut die module-info.java neu auf: Der Header (Moduldeklaration
rem plus alle requires / Zeilen vor dem ersten opens/exports oder der
rem schliessenden Klammer) wird uebernommen. Danach stehen zuerst alle
rem "opens"-Zeilen und anschliessend alle "exports"-Zeilen, jeweils
rem alphabetisch sortiert. Alle Pakete werden rekursiv aus
rem src/main/java abgeleitet.
rem
rem Klassifizierung:
rem   - Pakete MIT einer .fxml-Datei -> JavaFX-FXML-Pakete (opens + exports)
rem   - Pakete OHNE .fxml-Datei      -> normale Pakete (nur exports)
rem
rem Aufruf:  skripte\update_module-info.bat
rem          (aus dem Projektwurzelverzeichnis)
rem
rem Reine Batch-Umsetzung (kein PowerShell erforderlich).
rem ============================================================

rem --- Projektwurzel bestimmen (Ordner, der "src\main\java" enthaelt) ---
set "BATDIR=%~dp0"
for %%I in ("%BATDIR%..") do set "ROOT=%%~fI"
set "SRC=%ROOT%\src\main\java"
set "MOD=%SRC%\module-info.java"

if not exist "%MOD%" (
  echo FEHLER: %MOD% nicht gefunden.
  exit /b 1
)

set "TMPW=%TEMP%\umi_tmp"
if not exist "%TMPW%" mkdir "%TMPW%"
set "PKGLIST=%TMPW%\pakete.txt"
set "FXML_LIST=%TMPW%\fxmlpkg.txt"
set "PKGS_SORTED=%TMPW%\pakete_sorted.txt"
set "HEADER=%TMPW%\header.txt"
set "OPENS=%TMPW%\opens.txt"
set "EXPORTS=%TMPW%\exports.txt"
set "OUTFILE=%TMPW%\out.txt"

rem ---------------------------------------------
rem 1. Alle Paketnamen aus .java-Dateien sammeln
rem ---------------------------------------------
del "%PKGLIST%" "%PKGS_SORTED%" "%FXML_LIST%" 2>nul
for /f "delims=" %%F in ('dir /s /b "%SRC%\*.java"') do call :paket java "%%~fF"
sort "%PKGLIST%" /o "%PKGS_SORTED%"

rem ---------------------------------------------
rem 2. Alle FXML-Paketnamen sammeln
rem ---------------------------------------------
for /f "delims=" %%F in ('dir /s /b "%SRC%\*.fxml"') do call :paket fxml "%%~fF"

rem ---------------------------------------------
rem 3. Header uebernehmen (bis erste opens/exports oder })
rem ---------------------------------------------
del "%HEADER%" 2>nul
set "_stop="
for /f "usebackq delims=" %%a in ("%MOD%") do (
  if not defined _stop (
    set "ln=%%a"
    if "!ln!"=="}" ( set "_stop=1" )
    echo.!ln!| findstr /b /c:"  opens" >nul 2>&1 && set "_stop=1"
    echo.!ln!| findstr /b /c:"  exports" >nul 2>&1 && set "_stop=1"
    if not defined _stop echo !ln!>>"%HEADER%"
  )
)
:headerDone

rem ---------------------------------------------
rem 4. opens- und exports-Blöcke bauen
rem    (FXML-Pakete bekommen opens; alle bekommen exports)
rem    Bereits sortierte Liste gelesen; aufeinanderfolgende
rem    Duplikate werden dabei uebersprungen.
rem ---------------------------------------------
del "%OPENS%" "%EXPORTS%" 2>nul
set "prev="
for /f "usebackq delims=" %%p in ("%PKGS_SORTED%") do (
  if not "%%p"=="!prev!" (
    findstr /x /c:"%%p" "%FXML_LIST%" >nul 2>&1
    if not errorlevel 1 (
      echo  opens %%p to javafx.fxml;>>"%OPENS%"
    )
    echo  exports %%p;>>"%EXPORTS%"
    set "prev=%%p"
  )
)

rem ---------------------------------------------
rem 5. Mit header zusammenfügen und schreiben
rem ---------------------------------------------
del "%OUTFILE%" 2>nul
(
  type "%HEADER%"
  echo.
  type "%OPENS%"
  echo.
  type "%EXPORTS%"
  echo }
) > "%OUTFILE%"
move /y "%OUTFILE%" "%MOD%" >nul

echo module-info.java wurde neu aufgebaut.
endlocal
exit /b 0

rem ============================================================
rem Unterroutine :paket - wandelt den Pfad einer Datei in einen
rem Paketnamen um und schreibt ihn (relativ zu %SRC%, Backslash
rem durch Punkt ersetzt) in die passende Liste.
rem   %~1 = "java" oder "fxml"
rem   %~2 = voller Pfad zur Datei
rem ============================================================
:paket
  set "dir=%~dp2"
  set "rel=!dir:%SRC%\=!"
  set "rel=!rel:~0,-1!"
  set "rel=!rel:\=.!"
  if /i "%~2"=="%SRC%\module-info.java" goto :eof
  if /i "%~1"=="fxml" (
    echo %rel%>>"%FXML_LIST%"
  ) else (
    echo %rel%>>"%PKGLIST%"
  )
goto :eof