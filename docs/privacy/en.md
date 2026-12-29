[Deutsch](de.md)

# Privacy policy – Stico Photo Frame and Stico Frame Control

Last updated: 29 December 2026

This policy covers both apps: **Stico Photo Frame**, the photo frame for the tablet, and **Stico Frame Control**, the
app for the phone.

## In short

- Photos, videos, notes and settings are kept in **your own Nextcloud** and on the devices involved, nowhere else.
- The developer **receives no data** from you through the apps and runs no server for them.
- There is no account with the developer, no advertising, no tracking, no analytics or crash reporting and no Google
  services in the apps.
- For weather, holidays, quotes and news, the frame asks public services. What they learn is listed below. They never
  receive photos, videos, notes or names from your Nextcloud.

## Controller

Thorsten Schnebeck, e-mail: [playstore@schnebeck.de](mailto:playstore@schnebeck.de)

Whoever runs the Nextcloud is responsible for it: you, a member of the family or your provider. The developer has no
access to it.

## Stico Photo Frame: the frame on the tablet

**Access to the Nextcloud.** Address, user name and app password are stored encrypted on the tablet. They are sent only
to the Nextcloud they belong to.

**What the frame reads there.** It loads the photos and videos from the folders you choose, with their captions and
dates, and the birthday calendar with names and birthdays from your contacts. The tablet keeps reduced copies of the
photos and unchanged copies of the videos, including a place of recording if the video file holds one. If you enter an
address for it, it also reads another calendar or your own quotes.

**What it writes there.** As soon as you mark a photo as a favourite, hide one or invite somebody, the frame creates the
folder `Stico-Photoframe` in your Nextcloud. It says which photos have a heart and which ones are hidden, so that a new
tablet can take that over. If you have invited participants, the folder also holds the photos and videos that were sent,
a list of everything the frame shows with small previews, the settings of the frame and, for each participant, the name,
the role, the latest notes, the time at which they were read, and which of their photos have a heart. It also says whether
the display of the frame is on, dark or off, which the app on the phone shows.

**Camera.** It is used only to read a QR code during setup. Pictures of the camera are neither stored nor sent.

**Sound.** The frame plays videos without sound until somebody turns it on at the tablet. It does not use the
microphone.

**Location.** You normally enter the place for the weather by hand. If you choose "Use the location of the device"
instead and allow it in Android, the frame asks for the **approximate** location for each new forecast. It requests
neither the precise location nor permission for the background. The position stays on the tablet, except for the rounded
values in the table below.

## Stico Frame Control: the app on the phone

- The app talks **only to the Nextcloud of the frame** that has invited you and to no other service.
- It sees only the photos and videos you choose yourself or share with it. It does not ask for permission to read your
  gallery.
- Before sending, it makes a smaller copy that keeps only the **date and the caption**, and the sound of a video. The
  place of recording and details of the camera are not sent.
- The camera reads only the QR code of the invitation.
- The phone stores the invitations (encrypted), small previews and whatever still has to be sent.

**Who sees your photos, videos and notes:** everybody in front of the frame, and whoever runs the Nextcloud. On their
phones, the managers of the frame also see your photos and a still picture of your videos, other participants do not.
Your notes reach no other phone. With a note, the frame shows the name under which you were invited, and it tells you
when the note was read.

## Which services the frame asks

The frame asks without a login, without cookies and without an identifier of the device. As with any connection, each
service sees the **IP address** of your line, along with the name and the version of the app.

| Service | Purpose | What else it learns |
| --- | --- | --- |
| [Open-Meteo](https://open-meteo.com/) | weather and search for places | name of the place, position rounded to about one kilometre |
| [Nominatim](https://nominatim.org/) by OpenStreetMap | country and region of the place | position rounded to about one kilometre, language |
| [OpenHolidays](https://www.openholidaysapi.org/) | public holidays | country, language |
| [zitat-service.de](https://www.zitat-service.de/) | quote of the day | language |
| [Bing](https://www.bing.com/) | picture of the day | language |
| [Lorem Picsum](https://picsum.photos/) | picture of the day if Bing has none | nothing |
| [tagesschau.de](https://www.tagesschau.de/) | news | German state |
| [spiegel.de](https://www.spiegel.de/) | news about well-known people | nothing |
| [Wikipedia](https://de.wikipedia.org/) | where the people in the headlines come from | names from the headlines |

Without a place there is no weather, there are no holidays and no regional news. The quote, the picture of the day and
the news can be switched off in the settings; these services are then not asked. Their own privacy policies apply to
what they do with the requests.

## Security

Both apps use encrypted connections only (HTTPS). Access data and invitations are encrypted on the device, with the key
in the key store of Android. Both apps are excluded from the backups of Android. Every participant has a separate access
that leads only to their own area. If a phone is lost, lock it out on the frame under *Settings → Participants*.

## How long data is kept and how to delete it

- **On the tablet:** *Settings → Nextcloud → Disconnect* deletes the access data, photos and videos. Notes that have been
  read disappear after a year. Uninstalling the app deletes everything.
- **On the phone:** *Remove this frame* deletes everything that belongs to that frame. Uninstalling the app deletes
  everything here as well.
- **In the Nextcloud:** Photos and videos that were sent stay until their sender or a manager deletes them. After that
  they may remain in the trash bin of the Nextcloud for a while. If you exclude a participant, their notes disappear,
  and you decide whether their photos and videos stay. You can delete the folder `Stico-Photoframe` yourself at any
  time.

## Google Play and the closed test

If you install the apps from the Google Play Store, the [privacy policy of
Google](https://policies.google.com/privacy?hl=en) applies to that. Google shows the developer the number of
installations, reviews and, depending on your settings in Android, technical reports about crashes.

If you sign up as a tester, your e-mail address is entered in the list of testers at Google Play with your consent
(Art. 6(1)(a) GDPR) and used for messages about the test. It is deleted after the test. You can leave at any time, a
short mail is enough.

## Your rights

You have the right to access, rectification, erasure, restriction of processing and data portability, and you can
withdraw your consent at any time. The developer receives nothing from you through the apps themselves, so there is
nothing to delete in that respect. For data in the Nextcloud, please contact the person who runs it, and for data at the
services named above, contact those services. I am glad to answer questions at
[playstore@schnebeck.de](mailto:playstore@schnebeck.de). You also have the right to complain to a data protection
supervisory authority.

## Changes

If what the apps send changes, this policy is updated; the date at the top shows its state. The source code is open:
[Stico Photo Frame](https://github.com/schnebeck/stico-photo-frame), [Stico Frame
Control](https://github.com/schnebeck/stico-frame-control) and the [shared
library](https://github.com/schnebeck/stico-core).

Stico is independent of Nextcloud GmbH.
