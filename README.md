# Arbeitszeit Android – Version 1.0 (Quellprojekt)

Native Android-App in Java, Android 8.0 oder neuer. Kein NAS, kein Konto, keine Internetberechtigung. SQLite im privaten App-Speicher; Einstellungen in SharedPreferences. Android-Cloud-Backup im Manifest deaktiviert. Löschen der App kann Daten vernichten; JSON-Sicherung regelmäßig exportieren und an einem sicheren Ort aufbewahren.

## APK unter Windows erstellen
1. Android Studio von https://developer.android.com/studio installieren (Standardinstallation inklusive Android SDK).
2. ZIP entpacken und in Android Studio über Open den Ordner `ArbeitszeitAndroid` öffnen. Bei Bedarf Android SDK 35 und JDK 17 installieren. Gradle-Synchronisation abwarten; für den ersten Build ist Internet erforderlich.
3. Menü Build > Generate App Bundles or APKs > Generate APKs (in älteren Versionen Build APK(s)). Die Debug-APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`. Bei Bedarf für eine dauerhafte Installation eine eigene signierte Release-APK erzeugen und den Signaturschlüssel sichern.
4. APK auf das Smartphone kopieren, dort öffnen und ggf. Installation aus dieser Quelle erlauben. Danach die Berechtigung wieder deaktivieren. Die App öffnen.
5. Auf dem Startbildschirm lange auf eine freie Stelle drücken, Widgets > Arbeitszeit wählen und das Widget platzieren. Beide Tasten speichern unmittelbar in dieselbe lokale Datenbank. Der Statusbereich öffnet die App.

## Funktionen und Annahmen
- Beginn/Ende, mehrere Arbeitsintervalle, manuelle Pausen, Nachträge, Löschen mit Bestätigung, Überschneidungsprüfung, Kalender inklusive Schichten über Mitternacht (Pausen anteilig auf Tage verteilt).
- Sollzeit standardmäßig 8 Stunden Montag–Freitag; individuell einstellbar. Monats-Saldo bis einschließlich heute; kein monatsübergreifendes Arbeitszeitkonto. Abwesenheiten werden manuell als volle Sollzeit gutgeschrieben; bei Kombination mit Arbeitszeiten kann dies zu einer Über-Gutschrift führen. Keine automatische Feiertagsliste und kein automatischer Pausenabzug.
- CSV aller Arbeitsintervalle (UTF-8 mit BOM, Semikolon), in Excel/Calc zu öffnen. Kein natives XLSX. Abwesenheiten/Sollzeiten sind im JSON-Backup enthalten, nicht im CSV.
- JSON-Wiederherstellung ersetzt alle Einträge und Einstellungen nach Bestätigung.
- Smartphone-Uhr und aktuelle Zeitzone bestimmen die Zeitdarstellung. Keine manipulationssichere oder dienstlich zertifizierte Zeiterfassung.

## Teststatus
Das Projekt konnte in der Erstellungsumgebung mangels Android-SDK und Netzwerkzugriff nicht kompiliert oder auf Android getestet werden. Vor produktivem Einsatz APK bauen, Widget und Datensicherung testen. Empfohlene Tests: doppelter Beginn, Ende ohne Beginn, zwei Intervalle am selben Tag, Mitternachtswechsel, Pause, Bearbeitung/Überschneidung, Neustart/Flugmodus, CSV und JSON-Import.
