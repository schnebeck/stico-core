[English](en.md)

# Datenschutzerklärung – Stico Photo Frame und Stico Frame Control

Stand: 29. Dezember 2026

Diese Erklärung gilt für beide Apps: **Stico Photo Frame**, den Fotorahmen für das Tablet, und **Stico Frame
Control**, die App für das Handy.

## Kurz gesagt

- Fotos, Videos, Notizen und Einstellungen liegen in **deiner eigenen Nextcloud** und auf den beteiligten Geräten, sonst
  nirgends.
- Der Entwickler **erhält über die Apps keine Daten** von dir und betreibt keinen Server dafür.
- Es gibt kein Konto beim Entwickler, keine Werbung, kein Tracking, keine Analyse- oder Absturzdienste und keine
  Google-Dienste in den Apps.
- Für Wetter, Feiertage, Sprüche und Nachrichten fragt der Rahmen öffentliche Dienste. Was sie dabei erfahren, steht
  weiter unten. Fotos, Videos, Notizen und Namen aus deiner Nextcloud bekommen sie nie.

## Verantwortlich

Thorsten Schnebeck, E-Mail: [playstore@schnebeck.de](mailto:playstore@schnebeck.de)

Für die Nextcloud ist verantwortlich, wer sie betreibt, also du selbst, jemand aus der Familie oder dein Anbieter. Der
Entwickler hat keinen Zugriff darauf.

## Stico Photo Frame: der Rahmen auf dem Tablet

**Zugang zur Nextcloud.** Adresse, Benutzername und App-Passwort liegen verschlüsselt auf dem Tablet. Sie gehen nur an
die Nextcloud, für die sie gelten.

**Was der Rahmen dort liest.** Er lädt die Fotos und Videos aus den Ordnern, die du auswählst, mit Bildtext und
Aufnahmedatum, und den Geburtstagskalender mit Namen und Geburtstagen aus deinen Kontakten. Auf dem Tablet liegen
verkleinerte Kopien der Fotos und unveränderte Kopien der Videos, auch mit einem darin gespeicherten Aufnahmeort. Auf
Wunsch liest er auch einen anderen Kalender oder eigene Sprüche von einer Adresse, die du einträgst.

**Was er dort schreibt.** Sobald du ein Foto als Lieblingsfoto markierst oder ausblendest oder jemanden einlädst, legt der
Rahmen in deiner Nextcloud den Ordner `Stico-Photoframe` an. Darin steht, welche Fotos ein Herz haben und welche
ausgeblendet sind, damit ein neues Tablet es übernehmen kann. Hast du Teilnehmer eingeladen, liegen dort auch die
geschickten Fotos und Videos, eine Liste aller Aufnahmen mit kleinen Vorschaubildern, die Einstellungen des Rahmens und
für jeden Teilnehmer Name, Rolle, seine letzten Notizen und die Zeit, zu der sie gelesen wurden, sowie die Angabe, welche
seiner Fotos ein Herz haben. Dazu kommt, ob der Bildschirm des Rahmens gerade an, dunkel oder aus ist. Das zeigt die App
auf dem Handy an.

**Kamera.** Sie dient nur dazu, beim Einrichten einen QR-Code zu lesen. Bilder der Kamera werden weder gespeichert noch
verschickt.

**Ton.** Der Rahmen spielt Videos stumm, bis jemand am Tablet den Ton einschaltet. Das Mikrofon benutzt er nicht.

**Standort.** Den Ort für das Wetter trägst du normalerweise von Hand ein. Wählst du stattdessen „Standort des Geräts
verwenden“ und erlaubst es in Android, fragt der Rahmen für jede neue Vorhersage den **ungefähren** Standort ab. Den
genauen Standort und eine Erlaubnis für den Hintergrund verlangt er nicht. Die Position bleibt auf dem Tablet, bis auf
die gerundeten Werte in der Tabelle unten.

## Stico Frame Control: die App auf dem Handy

- Die App spricht **nur mit der Nextcloud des Rahmens**, der dich eingeladen hat, und mit keinem anderen Dienst.
- Sie sieht nur die Fotos und Videos, die du selbst auswählst oder mit ihr teilst. Eine Erlaubnis für deine Galerie
  verlangt sie nicht.
- Vor dem Senden macht sie eine verkleinerte Kopie. Darin bleiben nur **Aufnahmedatum und Bildtext**, bei Videos auch
  der Ton. Aufnahmeort und Angaben zur Kamera werden nicht mitgeschickt.
- Die Kamera liest nur den QR-Code der Einladung.
- Auf dem Handy liegen die Einladungen (verschlüsselt), kleine Vorschaubilder und das, was noch gesendet werden muss.

**Wer deine Fotos, Videos und Notizen sieht:** alle, die vor dem Rahmen stehen, und wer die Nextcloud betreibt. Die
Verwalter des Rahmens sehen auf ihrem Handy außerdem deine Fotos und von deinen Videos ein Standbild, andere Teilnehmer
nicht. Deine Notizen bekommt kein anderes
Handy. Der Rahmen zeigt zu einer Notiz den Namen an, unter dem du eingeladen wurdest, und meldet dir, wann sie gelesen
wurde.

## Welche Dienste der Rahmen fragt

Der Rahmen fragt ohne Anmeldung, ohne Cookies und ohne Kennung des Geräts. Jeder Dienst sieht dabei, technisch
unvermeidbar, die **IP-Adresse** deines Anschlusses sowie Namen und Version der App.

| Dienst | Zweck | Was er außerdem erfährt |
| --- | --- | --- |
| [Open-Meteo](https://open-meteo.com/) | Wetter und Ortssuche | gesuchter Ortsname, Position auf etwa einen Kilometer gerundet |
| [Nominatim](https://nominatim.org/) von OpenStreetMap | Land und Region des Ortes | Position auf etwa einen Kilometer gerundet, Sprache |
| [OpenHolidays](https://www.openholidaysapi.org/) | Feiertage | Land, Sprache |
| [zitat-service.de](https://www.zitat-service.de/) | Spruch des Tages | Sprache |
| [Bing](https://www.bing.com/) | Bild des Tages | Sprache |
| [Lorem Picsum](https://picsum.photos/) | Bild des Tages, wenn Bing keines liefert | nichts |
| [tagesschau.de](https://www.tagesschau.de/) | Nachrichten | Bundesland |
| [spiegel.de](https://www.spiegel.de/) | Meldungen über bekannte Menschen | nichts |
| [Wikipedia](https://de.wikipedia.org/) | Herkunft der Menschen in den Schlagzeilen | Namen aus den Schlagzeilen |

Ohne eingetragenen Ort entfallen Wetter, Feiertage und regionale Nachrichten. Spruch, Bild des Tages und Nachrichten
lassen sich in den Einstellungen abschalten. Dann werden diese Dienste nicht gefragt. Für das, was sie mit den Anfragen
tun, gelten ihre eigenen Datenschutzerklärungen.

## Sicherheit

Beide Apps verbinden sich ausschließlich verschlüsselt (HTTPS). Zugangsdaten und Einladungen sind auf dem Gerät
verschlüsselt, der Schlüssel liegt im Schlüsselspeicher von Android. Von der Datensicherung durch Android sind beide
Apps ausgenommen. Jeder Teilnehmer hat einen eigenen Zugang, der nur zu seinem Bereich führt. Geht ein Handy verloren,
sperrst du es am Rahmen unter *Einstellungen → Teilnehmer*.

## Wie lange etwas bleibt und wie du es löschst

- **Auf dem Tablet:** *Einstellungen → Nextcloud → Verbindung trennen* löscht Zugangsdaten, Fotos und Videos. Gelesene
  Notizen verschwinden nach einem Jahr von selbst. Wer die App deinstalliert, löscht alles.
- **Auf dem Handy:** *Diesen Rahmen entfernen* löscht alles, was zu diesem Rahmen gehört. Auch hier löscht das
  Deinstallieren alles.
- **In der Nextcloud:** Geschickte Fotos und Videos bleiben, bis der Absender oder ein Verwalter sie löscht. Danach
  können sie noch im Papierkorb der Nextcloud liegen. Schließt du einen Teilnehmer aus, verschwinden seine Notizen, und
  du entscheidest, ob seine Fotos und Videos bleiben. Den Ordner `Stico-Photoframe` kannst du jederzeit selbst
  löschen.

## Google Play und der geschlossene Test

Installierst du die Apps aus dem Google Play Store, gilt dafür die
[Datenschutzerklärung von Google](https://policies.google.com/privacy?hl=de). Google zeigt dem Entwickler
Installationszahlen, Bewertungen und, je nach deinen Einstellungen in Android, technische Berichte über Abstürze.

Meldest du dich als Tester, wird deine E-Mail-Adresse mit deiner Einwilligung (Art. 6 Abs. 1 Buchst. a DSGVO) in die
Testerliste bei Google Play eingetragen und für Nachrichten zum Test benutzt. Nach dem Test wird sie gelöscht. Du
kannst dich jederzeit abmelden, eine kurze Mail genügt.

## Deine Rechte

Du hast das Recht auf Auskunft, Berichtigung, Löschung, Einschränkung der Verarbeitung und Datenübertragbarkeit und
kannst eine Einwilligung jederzeit widerrufen. Über die Apps selbst bekommt der Entwickler nichts von dir, dort gibt es
bei ihm also nichts zu löschen. Zu Daten in der Nextcloud wendest du dich an die Person, die sie betreibt, zu Daten bei
den genannten Diensten an diese. Fragen beantworte ich gern unter
[playstore@schnebeck.de](mailto:playstore@schnebeck.de). Außerdem kannst du dich bei einer Datenschutz-Aufsichtsbehörde
beschweren.

## Änderungen

Ändert sich, welche Daten die Apps senden, wird diese Erklärung angepasst. Das Datum oben zeigt den Stand. Der Quellcode
ist offen: [Stico Photo Frame](https://github.com/schnebeck/stico-photo-frame), [Stico Frame
Control](https://github.com/schnebeck/stico-frame-control) und die [gemeinsamen
Programmteile](https://github.com/schnebeck/stico-core).

Stico hat mit der Nextcloud GmbH nichts zu tun.
