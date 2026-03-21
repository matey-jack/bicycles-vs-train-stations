# Daten Call a Bike für den Hackathon Anschluss erreichen (20./21.03.2026)
Diese Datei enthält ein paar (hoffentlich hilfreiche ;-) ) Hinweise für die Arbeit mit den Daten von Call a Bike.

## Areas_COL_BER_HH_20260317.csv
- Eine Auflistung aller Stationen der Call a Bike Angebote Call a Bike Köln, Call a Bike Berlin und StadtRAD Hamburg. 
- Die Tabelle enthält die Attribute
    - ANI = UUID
    - name = Für Kundinnen angezeigter Name der Station
    - status = Status zum Zeitpunkt des Exportes
    - district = Stadtteil
    - provider = Flotte (Call a Bike oder StadtRAD Hamburg)
    - city = Stadt, in der die Station liegt
    - center_lat /center_long = Koordinaten der Station (Anzeige Punkt in App/Web)
    - description = hilfreiche Information wie teil. Datum einer Veränderung (wenn in 2025)
    - Mobilitätsstation / S-Bahnhof / U-Bahnhof / Regionalbahnhof / Fernbahnhof = liegt die Station an einem ÖPNV Haltepunkt und wenn ja, welche Art (Werte 0 (nein) und 1 (ja))

## Verzeichnisse Verfügbarkeit_Hamburg_2025, Buchungsdaten_Hamburg_2025, Verfügbarkeit_BER_COL_2025 und Buchungen_BER_COL_2025
- Daten für StadtRAD Hamburg, Berlin und Köln für 2025
- StadtRAD in einem eigenen Verzeichnis als Excel Datei
- Köln und Berlin zusammen in den jeweiligen Dateien (Stadt als Attribut hinerlegt) im CSV Format
- Die Daten sind jeweils geclustert nach Wochentag und Quartal (Q1 Monatag im Durchschnitt)

### Verfügbarkeit_\*\_2025_\*
- area_code = UUID (auch ANI genannt)
- name = Für Kundinnen angezeigter Name der Station
- Ø AVA 00 - Ø AVA 23 zeigt die an einer Station durchschnittlich verfügbaren Räder zu den jeweiligen Stunden an den jeweiligen Wochentagen des jeweiligen Quartals 2025. Als „verfügbar“ gelten Räder, die für unsere Nutzenden ausleihbar sind.

### Q1_2025_\*
- Nur Hamburg
- ANI = UUID
- name = Für Kundinnen angezeigter Name der Station
- Ausleihen = zeigt die Summe der Ausleihen an einer Station an allen Donnerstagen im jeweiligen Quartal 2025.
- Rückgaben = zeigt die Summe der Rückgaben an einer Station an allen Donnerstagen im jeweiligen Quartal 2025.
- Radüberhang/Raddefizit
- Ø täglicher Radüberhang/Raddefizit

### Verfügbarkeit_BER_COL_\*\_2025_\*.csv
- Für Köln und Berlin
- city = Stadt
- area_code = UUID (auch ANI genannt)
- name = Für Kundinnen angezeigter Name der Station
- Ø AVA 00 - Ø AVA 23 zeigt die an einer Station durchschnittlich verfügbaren Räder zu den jeweiligen Stunden an den jeweiligen Wochentagen des jeweiligen Quartals 2025. Als „verfügbar“ gelten Räder, die für unsere Nutzenden ausleihbar sind.

### Buchungen_BER_COL_\*\_2025_\*.csv
- Für Köln und Berlin
- start_city = Stadt
- ANI = UUID
- name = Für Kundinnen angezeigter Name der Station
- Ausleihen = zeigt die Summe der Ausleihen an einer Station an allen Donnerstagen im jeweiligen Quartal 2025.
- Rückgaben = zeigt die Summe der Rückgaben an einer Station an allen Donnerstagen im jeweiligen Quartal 2025.
- Radüberhang/Raddefizit
- Ø täglicher Radüberhang/Raddefizit
