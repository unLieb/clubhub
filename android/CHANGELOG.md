# Changelog – ClubHUB Android-App

Änderungen an der Android-App (Ordner `android/`), neueste zuerst. Die Versionsnummer
entspricht `versionName` in `app/build.gradle.kts`. Server-Änderungen stehen im
[CHANGELOG.md](../CHANGELOG.md) im Projektstamm (App und Server werden getrennt versioniert).

Jeder Eintrag nennt Datum, Commit-Uhrzeiten und Commit-Hashes (`git show <hash>` zeigt den
vollständigen Diff). Die Uhrzeiten sind Zeitpunkte der Commits und geben den Arbeitsverlauf
wieder – sie sind keine gemessene Arbeitszeit (Abstimmung, Tests am Handy und Wartezeiten
sind darin nicht abgebildet).

## [1.8.1] - 2026-12-09
- **Selbst-Update ohne Rückfrage:** Der eingebaute Updater beantragte die stille Installation schon, aber die dafür nötige Berechtigung (`UPDATE_PACKAGES_WITHOUT_USER_ACTION`) fehlte im Manifest, sodass Android den Antrag ignorierte und bei jedem Update nachfragte. Sie ist jetzt deklariert; zusätzlich wird die App ab Android 14 „Update-Besitzer" (`setRequestUpdateOwnership`). Das Update 1.8.0 → 1.8.1 fragt noch einmal (der alte Updater kann es noch nicht), danach laufen Updates über „Mehr → Update" ohne Bestätigung des Installers. Nicht beeinflussbar: die Play-Protect-Frage „App scannen?" kommt von Google, nicht von der App (siehe Hinweis unten in der Antwort / Android-Einstellungen).

## [1.8.0] - 2026-12-09
- **Interne Adresse als Rückfall** (Anlass: Probleme mit der externen Erreichbarkeit des Servers auf Arbeit): Jeder Server kann in „Server verwalten" zusätzlich eine **interne Adresse** haben (optional, z. B. `http://192.168.1.20:8055`; ohne Schema wird `http://` ergänzt).
  - Beim Öffnen eines Servers mit interner Adresse prüft die App kurz (höchstens ca. 3,5 s, beide Adressen gleichzeitig), welche erreichbar ist. Die externe hat Vorrang; nur wenn sie nicht antwortet, wird die interne genutzt (Hinweis „extern nicht erreichbar – interne Adresse").
  - Die interne Adresse wird nur versucht, wenn der Standort nicht dagegen spricht: auf Arbeit oder bei unbekanntem Standort ja, bei bekanntem Standort woanders (Arbeit gesetzt) nein. Ohne gesetzten Arbeitsort immer.
  - Fällt die externe Adresse mitten in der Sitzung aus (Fehler/Zeitüberschreitung), wechselt die App ebenfalls auf die interne; auch der Hintergrunddienst für Mitteilungen und der Offline-Schnappschuss wechseln bei Fehlern zwischen extern und intern.
  - Hinweis: Anmeldung und Cookies gehören zur jeweiligen Adresse – unter der internen Adresse ist einmalig eine eigene Anmeldung nötig. Links und NFC-Tags mit der internen Adresse öffnen sich ebenfalls in der App. Bei https mit selbst signiertem Zertifikat funktioniert die interne Adresse nicht (dann `http://` verwenden).

## [1.7.5] - 2026-11-28
- **Foto-Upload bei „Neue Meldung":** Gewählte Fotos werden jetzt zuerst in den Zwischenspeicher der App kopiert und von dort an die Seite übergeben. Anlass (Fehlerprotokoll 23.11.): Die Seite konnte den Verweis der Android-Fotoauswahl nicht lesen (`NotReadableError`), die Meldung kam nie an. Kopien werden nach einem Tag gelöscht; der Schritt erscheint als „Dateiauswahl kopiert" im Fehlerprotokoll.

## [1.7.4] - 2026-11-10
- **Zoomen mit zwei Fingern (Pinch-Zoom) funktioniert jetzt** – vor allem bei „Originalgröße" von Meldungsfotos: Das Bild erschien bisher in voller Pixelgröße und ließ sich weder verkleinern noch vergrößern, weil der Zoom im WebView der App ausgeschaltet war. Jetzt wird das Bild zuerst auf Bildschirmbreite eingepasst und lässt sich mit zwei Fingern vergrößern und wieder verkleinern (auch auf den übrigen Seiten); „Zurück" führt zur Meldung.

## [1.7.3] - 2026-11-02
- **Orte-Regel strenger und nachvollziehbar** (Anlass: Mitteilungen kamen trotz „Zu Hause" weiter an):
  - Ungenaue Standorte (schlechter als 500 m, z. B. grobe Funkzellen-Position im Ruhezustand) gelten als „unbekannt". Bisher wurde die halbe Ungenauigkeit großzügig vom Abstand abgezogen, sodass ein grober Standort zu Hause als „auf Arbeit" zählen konnte.
  - Beide Orte werden geprüft; „Zu Hause" hat ein Veto (liegt der Standort an beiden Orten, gewinnt der nähere).
  - Ist „Arbeit" gesetzt und kein genauer Standort bekannt, wird zurückgehalten. Der 30-Minuten-Notausgang (Zurückgehaltenes trotzdem zeigen) gilt nur noch bei fehlender Standort-Berechtigung.
  - Standortbestimmung: nur genaue Messungen zählen; Rückfall auf die letzte bekannte genaue Position (bis 60 Min.) bzw. die zuletzt gespeicherte (bis 2 Std.).
  - Neu: Protokoll der letzten Entscheidungen mit Abständen zu Arbeit/Zuhause, Genauigkeit und Quelle („auf Arbeit (Arbeit 120 m, Zuhause 4100 m, ±25 m, aktuell) – angezeigt"); sichtbar unter Mehr → Orte und im Diagnosebericht. Auch die Ankunft auf Arbeit wird vermerkt.

## [1.7.2] - 2026-11-02
- **Fehler behoben: Server-Symbol, „Orte", „Update", „Diagnose" und die übrigen App-Einträge verschwanden zeitweise** (Überschrift zeigte nur „Dashboard", „Mehr"-Menü ohne App-Einträge). Ursachen: (1) Die Wiederherstellung nach der Live-Aktualisierung der Seite verwarf Änderungen, die innerhalb von 1,5 Sekunden nach einer vorigen Runde kamen, und holte sie nie nach; sie prüft jetzt nach jeder Änderung (kurz verzögert) und zusätzlich alle 3 Sekunden, ob etwas fehlt, und baut es dann wieder ein. (2) Die App erkannte ihre Seiten nur am aktuell gewählten Server; sie ordnet die Seite jetzt dem Server anhand der Adresse zu (auch bei Weiterleitungen/Links), und die Überschrift nennt den Server der angezeigten Seite.
- „Mehr → Diagnose" enthält ein Einbau-Protokoll (die letzten Vorgänge mit Uhrzeit), damit sich solche Fälle künftig nachvollziehen lassen.

## [1.7.1] - 2026-10-28
- **Fehler behoben: Fotos ließen sich an Meldungen nicht anhängen.** Die Galerie-App des Handys meldete bei der Foto-Auswahl „OK", lieferte aber keine Datei zurück (im Fehlerprotokoll: `code=-1, 0 Datei(en)`); die Meldung ging dann ohne Fotos raus, ohne jede Rückmeldung. Die App liest das Ergebnis jetzt auch aus ungewöhnlichen Formen (Zusatzdaten, mehrere Uri-Felder). Liefert die Galerie trotzdem nichts, startet sie einmal automatisch den System-Dokumentenwähler und weist per Hinweis darauf hin („Die Foto-Auswahl hat nichts geliefert – zweiter Versuch"); bleibt auch das leer, erscheint „Es wurde keine Datei übernommen – bitte erneut auswählen" statt Schweigen.
- Die Protokollzeile der Foto-Auswahl vermerkt, wenn die Standard-Auswertung leer war und die Dateien aus Zusatzdaten gelesen wurden, samt Inhalt des Ergebnisses.
- Erkennung der App am Server: Der User-Agent mit „ClubHUBApp/…" kam bei Seitenanfragen nicht an (der Service-Worker der Seite sendet sie mit dem Standard-Kennzeichen neu). Die App setzt deshalb zusätzlich das Cookie `clubhub_app=<Version>` für alle Server. Dadurch erscheinen Einträge der Seite im Fehlerprotokoll künftig als Quelle „App", und die Hilfe erkennt die App (statt Download-Knopf: „Du nutzt die App bereits"). Benötigt Server 1.57.1.
- „Mehr → Diagnose" nennt zusätzlich den tatsächlich gesetzten WebView-User-Agent.

## [1.7.0] - 2026-10-28
- Diagnose für die Fehlersuche (Anlass: Fotos ließen sich in der App nicht an eine Meldung anhängen, ohne dass etwas im Protokoll erschien):
  - Foto-/Dateiauswahl wird ins Fehlerprotokoll geschrieben (Art „datei_auswahl", Quelle App): Auswahl geöffnet, Ergebnis der Galerie (Anzahl, Dateityp, liefernde App), freier Arbeitsspeicher – und ein deutlicher Vermerk, wenn die App zwischenzeitlich neu gestartet wurde und die Auswahl der Seite dadurch verloren ging.
  - „Mehr → Diagnose" sendet auf Knopfdruck einen Bericht an den Server (Art „diagnose"): App-/Android-/WebView-Version, Gerät, Arbeitsspeicher, Akku-Optimierung und Hintergrundbeschränkung, Standby-Bucket, Berechtigungen (Mitteilungen, Kamera, Standort), Netz, letzter Abruf des Dienstes, Server mit Stand der Offline-Daten, Orte, letzte Orte-Entscheidung.
  - Anfragen des Hintergrunddienstes tragen jetzt Version und Gerät im User-Agent („ClubHUBApp/1.7.0 (Android 16; Xiaomi …)"), sodass unter „Meine Geräte" des Servers erkennbar ist, welche App-Version wo läuft.
  - Benötigt Server 1.57.0.

## [1.6.0] - 2026-10-27
- Offline-Ansicht (nur lesen): Die App legt je Server einen Schnappschuss ab – heute anstehende Aufgaben (rot/gelb), offene Meldungen und alle Bereiche mit ihren Aufgaben, so wie der angemeldete Nutzer sie sieht. Ist ein Server nicht erreichbar, bietet die Fehleransicht den Knopf „Offline-Ansicht (Stand 17:02)" mit den Reitern Aufgaben, Meldungen und Bereiche (Bereiche aufklappbar mit allen Aufgaben, Zustand und letzter Erledigung). Jeder Server hat seinen eigenen Schnappschuss; Inventar ist bewusst nicht enthalten.
- Der Schnappschuss wird nach jedem erfolgreichen Laden und zusätzlich vom Hintergrunddienst höchstens alle 15 Minuten aktualisiert, ist also auch ohne geöffnete App frisch. Ist der Stand älter als 6 Stunden, weist die Ansicht darauf hin. Abhaken ist offline nicht möglich (verhindert doppelte Erledigungen). Benötigt Server 1.56.0.

## [1.5.2] - 2026-10-27
- Korrektur zu 1.5.1: Die Fehleransicht erschien bei einem hängenden Server (Verbindungsaufbau bleibt offen, z. B. Server offline) nicht, weil die Zeitüberschreitung erst mit dem Start der Seite begann und Android bei hängendem Verbindungsaufbau gar keinen Seitenstart meldet. Sie startet jetzt selbst beim Laden (Server öffnen, Server wechseln, „Erneut versuchen", Link aus Mitteilung) und löst nach 15 Sekunden aus, falls die Seite noch nicht fertig geladen ist.

## [1.5.1] - 2026-10-27
- Ist ein Server nicht erreichbar, bleibt die App nicht mehr leer/weiß: Sie zeigt eine eigene Fehleransicht mit Erklärung („Frannz ist nicht erreichbar – Das Handy hat gerade keine Internetverbindung" bzw. Servername, Fehlerursache), „Erneut versuchen" und je einem Knopf „Zu <Server> wechseln" für die anderen Server sowie „Server verwalten…". Die Ansicht gehört zur App und nicht zur Webseite und ist deshalb auch erreichbar, wenn die Seite selbst nicht lädt.
- Antwortet ein Server gar nicht (hängt), erscheint die Fehleransicht nach 15 Sekunden statt nach minutenlangem leerem Bildschirm; Serverfehler (5xx, z. B. 502 vom Proxy) werden ebenfalls so angezeigt. Beides geht zusätzlich ins Fehlerprotokoll des Servers.
- Die Fehleransicht verschwindet von selbst, sobald die Seite doch lädt; beim Wechsel auf einen anderen Server wird sie zurückgesetzt.

## [1.5.0] - 2026-10-26
- Fehlerprotokoll: Scheitert das Laden einer Seite im WebView (Server nicht erreichbar, Verbindung zurückgesetzt, Zeitüberschreitung) oder antwortet der Server mit einem Fehler (5xx), meldet die App das mit dem genauen Android-Fehlercode (z. B. `net::ERR_CONNECTION_RESET`), der betroffenen Seite, der Verbindungsart (WLAN/Mobilfunk/kein Netz) und der App-Version an den Server (Verwaltung → Fehlerprotokoll, Quelle „Android-App“). Weil der Server in dem Moment meist nicht erreichbar ist, wird der Eintrag zwischengespeichert und beim nächsten erfolgreich geladenen Seitenaufruf bzw. beim Zurückkehren in die App nachgesendet (höchstens 20 Einträge, nicht älter als 6 Tage). Neue Berechtigung: Netzwerkstatus abfragen (keine Rückfrage am Handy).

## [1.4.3] - 2026-10-19
- Orte: „Test aus dem Hintergrund (20 s)" – bestimmt nach 20 Sekunden (App geschlossen, Handy gesperrt) den Standort aus dem Dienst heraus und zeigt das Ergebnis als Mitteilung. Damit lässt sich prüfen, ob die Ortung im Hintergrund funktioniert, nicht nur bei geöffneter App.
- Ist „Arbeit" gesetzt und lässt sich kein Standort bestimmen, werden Mitteilungen jetzt **zurückgehalten** statt angezeigt (vorher: angezeigt). Der Dienst prüft alle 5 Minuten (vorher 10) und zeigt Zurückgehaltenes spätestens nach 30 Minuten als eine Sammelmitteilung, auch wenn der Standort weiter unbekannt bleibt – nichts geht verloren, es gibt aber keine Flut.

## [1.4.2] - 2026-10-19
- Flutschutz bei Mitteilungen: Kommen mehr als 4 Mitteilungen eines Servers binnen 2 Minuten (z. B. morgens, wenn viele Aufgaben gleichzeitig fällig werden), werden die weiteren zu **einer** leise aktualisierten Sammelmitteilung („Kantine · 12 weitere Mitteilungen") zusammengefasst statt einzeln anzuzeigen.
- Orte-Regel zuverlässiger: pro Abruf wird nur noch **einmal** entschieden (vorher je Mitteilung eine eigene Standortabfrage mit bis zu 12 s Wartezeit), und wenn gerade kein neuer Standort zu bekommen ist, gilt der zuletzt bestimmte (bis 6 Stunden alt) – bisher wurde in dem Fall zur Sicherheit angezeigt, auch wenn man zu Hause war.
- Orte-Seite zeigt die **letzte Entscheidung mit Begründung** („zu Hause (40 m, aktuell) – verworfen", „kein Standort verfügbar – angezeigt") und hat den Knopf „Jetzt prüfen", der den Standort sofort bestimmt und das Ergebnis anzeigt. So lässt sich nachvollziehen, warum eine Mitteilung angezeigt wurde.
- Server-Symbol, „Orte", „Update" usw. verschwinden nicht mehr nach der Live-Aktualisierung der Seite: die App baut ihre Elemente automatisch wieder ein, sobald die Seite sich ändert.

## [1.4.1] - 2026-10-17
- Server-Wechsel-Fenster klappt auf Tablets und im Querformat jetzt immer ganz auf (vorher nur ein schmaler Streifen, den man hochziehen musste).
- Server-Wechsel als dauerhaftes Symbol (Server-Icon wie in Mattermost) statt nur über den Namen in der Dashboard-Überschrift: auf Tablet/Desktop neben dem Logo in der Seitenleiste (scrollt nicht weg, darunter steht „Servername · Version"), auf dem Handy als Eintrag „Servername" im „Mehr"-Menü auf jeder Seite; die Dashboard-Überschrift zeigt auf dem Handy Symbol und Name – nur das Symbol ist klickbar, auf dem Tablet steht dort nur der Name (das Symbol sitzt in der Seitenleiste). Die Symbole geben beim Antippen sichtbar Rückmeldung (kurz verkleinert mit Hintergrund). Auch mit nur einem Server vorhanden, damit weitere Server hinzugefügt werden können.
- Update-Prüfung schaut bei allen hinterlegten Servern nach und bietet die neueste Version an (nicht nur beim gerade aktiven Server).
- „Mehr"-Menü: neuer Eintrag „Update" prüft sofort auf eine neue App-Version und meldet auch „App ist aktuell"; im Fuß steht jetzt neben der Server- auch die App-Version.

## [1.4.0] - 2026-10-17
- Verteilung vom eigenen Server: signierte Release-APK (eigener Schlüssel außerhalb des Repos, `android/release.sh` baut sie und legt sie samt `latest.json` in den Server-Ordner `app/static/app/`). Der Download-Link steht in der Hilfe der Serveroberfläche, Frage „Gibt es auch eine native App?" (Server 1.53.0).
- Integrierter Updater: die App fragt höchstens alle 12 Stunden beim aktuellen Server nach einer neueren Version, lädt die APK mit Fortschrittsanzeige, prüft die SHA-256-Prüfsumme und übergibt sie dem Android-Installer. Einmalig muss „Installation aus dieser Quelle zulassen" erlaubt werden, bei jedem Update bleibt eine Bestätigung am Handy (Android-Vorgabe; ab Android 12 entfällt sie, wenn die App selbst die Vorversion installiert hat). Android prüft zusätzlich, dass die neue APK denselben Signaturschlüssel hat. (Commit am Abend, kein Hash - siehe `git log`)
- Hinweis: Die Release-Signatur unterscheidet sich von der bisherigen Debug-Installation. Beim ersten Wechsel muss die Debug-Version einmal deinstalliert werden (Server, Orte und Anmeldung danach neu eintragen). Ab dann laufen Updates ohne Deinstallation.

## [1.3.0] - 2026-10-17
- Orte: Verpasste Mitteilungen gehen nicht mehr verloren. Wer „Arbeit" festgelegt hat und gerade woanders ist, bekommt sie gesammelt als **eine** Mitteilung je Server („Kantine · 3 Mitteilungen verpasst"), sobald er auf Arbeit ankommt (höchstens 24 Stunden alt). Nur mit „Zu Hause" festgelegt bleibt es beim Verwerfen.
- Standortprüfung nur in der Arbeitszeit: die App nutzt die Arbeitszeit der Gruppen des Nutzers vom Server (keine zweite Einstellung in der App), prüft beim Zurückhalten alle 10 Minuten, ob man angekommen ist, und fragt außerhalb der Arbeitszeit gar nicht nach dem Standort (spart Akku). Benötigt Server 1.52.1.

## [1.2.1] - 2026-10-17
- Mitteilungen zeigen den Server deutlich: Servername im Titel („Kantine · Titel"), runder
  Avatar mit Anfangsbuchstabe in fester Serverfarbe, Gruppierung je Server, eigener
  Android-Benachrichtigungskanal je Server („Mitteilungen: Kantine", einzeln einstellbar),
  die Dauer-Meldung des Dienstes listet die aktiven Server. (20:11, `476ad22`)

## [1.2.0] - 2026-10-15
- Material 3: Server-Verwaltung und Orte neu mit M3-Komponenten (Leiste, Karten, Buttons,
  Eingabefelder, Dialoge), Farben als Theme-Rollen, Hell und Dunkel. (16:18, `363b7cc`)
- Server-Wechsel als Bottom Sheet (von unten, abgerundet, per Wischen schließbar): nur die
  Server mit Häkchen am aktiven und „Server verwalten…". „Neu laden" und „Orte" sind nicht
  mehr im Server-Menü („Orte" bleibt unter „Mehr"). (16:18, `363b7cc`)
- Hell/Dunkel der App-Bildschirme folgt der Design-Einstellung der Webseite (Hell/Dunkel/
  Automatisch), nicht nur dem Android-System. (16:26, `c556136`)
- Orte: Buttons einzeilig und gleich breit, kürzere Untertitel in den Kopfzeilen. (16:28, `1504f9c`)

## [1.1.0] - 2026-10-15
- Server-Wechsel über die Dashboard-Überschrift (Servername ▾ statt „Dashboard", sobald mehr
  als ein Server hinterlegt ist). (14:05, `3b8a462`)
- Mobile Kopfzeile der Seite nur in der App ausgeblendet (Platz), ihre Funktionen (Profil,
  Mitteilungen an/aus, Design, Abmelden, Version) liegen im „Mehr"-Menü; beim Dokumentstart
  ausgeblendet, damit das Logo nicht aufblitzt. (14:05 `3b8a462`, 14:13 `1c1f125`, 14:44 `040b1a6`)
- Eigener Benachrichtigungsdienst (Vordergrunddienst mit Long-Polling gegen `/api/app/inbox`,
  Start nach Neustart/Update, Mitteilungen an/aus). Kommt ohne Gotify/ntfy/Google aus und
  empfängt von mehreren Servern gleichzeitig. Gegenstück am Server: v1.51.0. (14:05, `3b8a462`)
- Sitzungs-Cookie aus dem Hintergrunddienst wird übernommen – Anmeldung bleibt bestehen,
  auch wenn die App länger nicht geöffnet wird. (14:26, `48ac61b`)
- Server-Verwaltung als Karten (Avatar, „AKTIV"-Markierung, „Server hinzufügen"). (14:28, `3b921aa`)
- Fehlerbehebungen: Serverliste unter der Action Bar verdeckt (14:17, `e66b21d`), weißes
  Aufblitzen beim Serverwechsel durch dunklen WebView-Untergrund (14:33, `c007987`), Ladebalken
  eingeführt und wieder entfernt (14:35 `8cda92a`, 14:41 `ace6d8a`).
- Orte „Zu Hause" / „Arbeit": Mitteilungen werden nur auf Arbeit bzw. nicht zu Hause angezeigt;
  Standort wird nur beim Eintreffen einer Mitteilung geprüft und bleibt auf dem Gerät. (14:50, `9f6c207`)

## [1.0.0] - 2026-10-15
- Erste Version: native Kotlin-App als WebView-Wrapper. Beliebig viele Server frei hinterlegbar
  (nichts fest eingebaut), Kamera für den Barcode-Scan, Datei-Upload, Downloads,
  alert()/confirm()-Dialoge der Seite, NFC-/Link-Aufruf von `/room/<id>`. (13:47, `ca08286`)
