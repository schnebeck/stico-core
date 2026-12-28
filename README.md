<p align="right"><a href="README.de.md">Deutsch</a></p>

# photo-frame-core

Library shared by the [Photo Frame for Nextcloud](https://github.com/schnebeck/photo-frame) and its
[Frame Companion](https://github.com/schnebeck/photo-frame-companion). Both include it as a Git submodule in the folder
`core`. It is not an app of its own.

| Package | Contents |
| --- | --- |
| `domain` | settings with their limits, cleaning of texts from outside |
| `data` | WebDAV, encrypted storage, reduced photos and their metadata |
| `link` | folders, commands, replies, state and invitations through which frame and phone talk |
| `ui` | settings pages, reading and showing QR codes, colours |

Frame and phone only understand each other with the same state of the library. Whoever changes `link` or the settings
therefore updates the submodule in both apps.

The library is built and tested with one of the two apps:

```sh
./gradlew -Pphotoframe.core=../photo-frame-core :core:testDebugUnitTest
```

It also holds the versions of all dependencies (`gradle/libs.versions.toml`) and the check of spelling and character set
(`tools/check_l10n.py`).

## Licence

GNU General Public License, version 3 or later, see `COPYING`. The root certificates of the Internet Security Research
Group in `src/main/res/raw` are public.
