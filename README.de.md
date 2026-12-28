<p align="right"><a href="README.md">English</a></p>

# photo-frame-core

Bibliothek, die der [Fotorahmen für Nextcloud](https://github.com/schnebeck/photo-frame/blob/main/README.de.md) und
sein [Rahmen-Begleiter](https://github.com/schnebeck/photo-frame-companion/blob/main/README.de.md) teilen. Beide binden
sie als Git-Submodul im Ordner `core` ein. Für sich allein ist sie keine App.

| Paket | Inhalt |
| --- | --- |
| `domain` | Einstellungen mit ihren Grenzen, Bereinigung fremder Texte |
| `data` | WebDAV, verschlüsselter Speicher, verkleinerte Fotos und ihre Angaben |
| `link` | Ordner, Aufträge, Antworten, Zustand und Einladungen, über die Rahmen und Handy sprechen |
| `ui` | Einstellungsseiten, QR-Code lesen und zeigen, Farben |

Rahmen und Handy verstehen einander nur mit demselben Stand der Bibliothek. Wer `link` oder die
Einstellungen ändert, hebt deshalb das Submodul in beiden Apps an.

Gebaut und getestet wird die Bibliothek mit einer der beiden Apps:

```sh
./gradlew -Pphotoframe.core=../photo-frame-core :core:testDebugUnitTest
```

Hier liegen auch die Versionen aller Abhängigkeiten (`gradle/libs.versions.toml`) und der Prüfer für
Umlaute und Zeichensatz (`tools/check_l10n.py`).

## Lizenz

GNU General Public License, Version 3 oder neuer, siehe `COPYING`. Die Wurzelzertifikate der Internet
Security Research Group in `src/main/res/raw` sind öffentlich.
