# Hektische Hebammen Hauptprojekt Repository

## Implementierung des Brettspiels "Robo Rally"

Willkommen im Hauptprojekt-Repository der Gruppe Hektische Hebammen!

Die Wiki-Homepage ist unter diesem [Link](https://gitlab2.cip.ifi.lmu.de/dbs_sep/dbs_sep2022-23/hektische-hebammen-hp/-/wikis/home) zu erreichen. 
Dort gibt es nähere Informationen zur Projektorganisation, Designerstellung und fertigen Implementierung. Außerdem sind dort alle Diagramme zu finden.

Zur Spielerklärung geht es [hier](https://gitlab2.cip.ifi.lmu.de/dbs_sep/dbs_sep2022-23/hektische-hebammen-hp/-/wikis/Das-Brettspiel-Robo-Rally).

## Voraussetzungen

Zum Starten des Spiels ist mindestens JDK 19, bzw. jre 1.8.0 notwendig. Die .jar-Dateien können bei einer korrekten Java-Installation durch einen einfachen Doppelklick gestartet werden,
es sind keine zusätzlichen Befehle notwendig. Alternativ können die jars auch durch den command ```java -jar FILENAME.jar```
gestartet werden.

## Nützliche Informationen zum Testen

- In der Klasse ```server/serverLogic/Constants.java``` sind alle für die Spiellogik relevanten Konstanten 
(z.B. Anzahl jeder Karte pro Deck, Anzahl verfügbare Damage-Karten) gespeichert.
- Die Mindestspieleranzahl lässt sich für Testzwecke in der Server-GUI entgegen der Regeln auf 1 setzen.
- Der Delay zwischen den Animationen lässt sich in der Server-GUI mit dem "AnimationSpeed"-Slider (auch während bereits das Spiel läuft) praktisch auf null reduzieren.
- In der Server-GUI lässt sich mit dem Button "Move" ein Pop-up-Fenster öffnen, mit welchem man alle Spielfiguren auf eine beliebige Koordinate schieben kann. (x=0,y=0) ist das Feld ganz oben links.
- Mit dem Button "Info" (in der Server-GUI) lassen sich alle relevanten Informationen über alle Spieler (Handkarten, Ablagestapel, etc.) anzeigen.
- Die Optionen auf der Clientseite werden permanent in einer Datei (```options.json```) gespeichert. Speicherort ist entweder:
  - Im Root-Folder des Projektes wenn ClientMain.java gestartet wird
  - Falls die .jar gestartet wird, im gleichen Ordner wie diese.

## Logging

Logging-Output ab der Stufe "Info" werden immer auf der Konsole ausgegeben.
Es gibt separate log-Dateien für den Server, den Client, und eine, die alles beinhaltet.

Standardmäßig gespeichert werden die log-Dateien im Projekt-root-Ordner im Ordner "SEPlogging" gespeichert,
welcher automatisch angelegt wird. Für jede Logging-Session wird eine neue .log-Datei aufgemacht,
die alten sind nummeriert im Unterordner "log_archive" (in SEPlogging) zu finden.

## Anmerkungen

- Falls die Checkpoints und der Spielercharakter verschoben sind, kann dies auf Windows 
durch die Einstellung "Ändern der Größe von Apps und Text auf Hauptanzeige" auf 100 % gefixed werden.