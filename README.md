\# YodaKit



Ein Paper-Plugin (1.21.x) für eine Bewerbungsaufgabe, das Spielern ein magisches Schwert mit einer speziellen Rechtsklick-Fähigkeit gibt. Die Nutzungsdaten der Spieler werden asynchron in einer MySQL-Datenbank gespeichert.



\## Features

\* \*\*Magisches Schwert:\*\* Erhältlich über `/yodakit`. Custom-Item mit Name, Lore und PDC-Identifizierung (keine anfällige Display-Name Prüfung).

\* \*\*Fähigkeit:\*\* Ein Rechtsklick gewährt 5 Sekunden Speed II und spielt einen Partikel-Effekt ab.

\* \*\*Cooldown:\*\* 30 Sekunden pro Spieler (individuell in der `config.yml` anpassbar).

\* \*\*Datenbank:\*\* Asynchrone Speicherung von `uuid`, `usage\_count` und `last\_used` in einer MySQL-Tabelle.

\* \*\*Statistiken:\*\* Mit `/yodastats <spieler>` können die DB-Einträge jederzeit (asynchron) abgerufen werden.



\## Setup \& Installation

1\. Lade die kompilierte `.jar` herunter oder baue das Projekt selbst via `gradlew shadowJar`.

2\. Lege die Datei in den `plugins/` Ordner deines Paper-Servers.

3\. Starte den Server einmal, damit die `config.yml` generiert wird.

4\. Trage in der `plugins/YodaKit/config.yml` deine MySQL-Zugangsdaten ein. (Die Tabelle wird beim Serverstart automatisch erstellt).

5\. Starte den Server neu.



\##  Befehle \& Berechtigungen

| Befehl | Beschreibung | Permission |

| :--- | :--- | :--- |

| `/yodakit` | Gibt dir das Schwert | `yodakit.command.kit` |

| `/yodastats <name>` | Zeigt die Stats aus der Datenbank | `yodakit.command.stats` |



\## Tech-Stack

\* \*\*Java:\*\* 21

\* \*\*API:\*\* Paper-API 1.21.1-R0.1

\* \*\*Datenbank:\*\* MySQL (HikariCP für Connection Pooling)

