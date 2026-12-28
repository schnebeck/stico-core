<p align="right"><a href="README.md">English</a></p>

# photo-frame-core

Programmteile, die der [Fotorahmen für Nextcloud](https://github.com/schnebeck/photo-frame/blob/main/README.de.md) und der
[Rahmen-Begleiter](https://github.com/schnebeck/photo-frame-companion/blob/main/README.de.md) gemeinsam nutzen. Beide
Apps binden dieses Projekt als Git-Submodul im Ordner `core` ein. Allein lässt es sich nicht starten.

| Paket | Inhalt |
| --- | --- |
| `domain` | Einstellungen und ihre erlaubten Werte, Säubern von Texten aus fremden Quellen |
| `data` | WebDAV, verschlüsselter Speicher, Verkleinern von Fotos, Bildtext und Aufnahmedatum |
| `link` | alles, was Rahmen und Handy austauschen: Aufträge, Antworten, Zustand, Einladungen |
| `ui` | Einstellungsseiten, QR-Code lesen und zeigen, Farben |

Rahmen und Handy verstehen sich nur, wenn beide auf demselben Stand sind. Wer etwas an `link` oder den Einstellungen
ändert, zieht deshalb das Submodul in beiden Apps nach.

Gebaut und getestet wird aus einer der beiden Apps heraus:

```sh
./gradlew -Pphotoframe.core=../photo-frame-core :core:testDebugUnitTest
```

Auch die Versionen aller Abhängigkeiten (`gradle/libs.versions.toml`) und das Prüfprogramm für Umlaute und Zeichensatz
(`tools/check_l10n.py`) liegen hier.

## Lizenz

Freie Software unter der GNU General Public License, Version 3 oder neuer (siehe `COPYING`). Die Wurzelzertifikate der
Internet Security Research Group in `src/main/res/raw` sind öffentlich.
