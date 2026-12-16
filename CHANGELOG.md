# Changelog

All notable changes to OpGram are documented here.

## 1.16.1
- Telegram Web 13.4.6 (versionCode 74219) support: new mapping (40 classes, 65 methods, 26 fields) derived from 13.4.4.

## 1.16.0
Privacy hardening against other Telegram users extracting your personal data:
- Harden my privacy: one tap tightens phone (nobody), find-by-number (contacts), last seen, groups, forwards, bio, birthday, photo and calls. Never loosens a rule.
- Privacy watcher: checks the rules every 20 minutes and restores them if they were loosened.
- Risky link warning: IP loggers, shorteners, punycode lookalikes, user@host tricks, raw IPs and group invite links opened from outside Telegram.
- Confirm before sharing a contact card; one-time warning per group about your public @username.
- Recent account hint based on user id when opening a private chat.
- Metadata cleaning extended to Office/OpenDocument files, PDFs and MP4 videos with GPS (originals untouched).

## 1.15.5
- 13.4.4: add the missing MessagesStorage.database field to the mapping.

## 1.15.4
- Fix: OpGram settings did nothing on Telegram Web 13.4.4 (root FrameLayout field was null); now falls back to the attached root FrameLayout.

## 1.15.3
- Diagnostics: if opening the OpGram settings fails, the error is shown in a toast and logged.

## 1.15.2
- Telegram Web 13.4.4 (versionCode 74079) support: new mapping (40 classes, 65 methods, 25 fields) derived from 13.4.2; R8 renamed most classes between both builds.

## 1.15.1
- Fix: Telegram froze on launch (ANR) when the chat/profile class could not be resolved for the installed build; the feature init no longer loops and simply skips the hooks.

## 1.15.0
- Telegram Web 13.4.2 (versionCode 73949) support: new mapping (classes, methods and fields found by comparing the 13.2.0 and 13.4.2 builds) and the changed signatures (settings entry, gallery button, short numbers, message database).
- Play 13.2.0: mapped MessagesStorage.getInstance.

## 1.14.0
- New main menu: large title, a protection status panel (active protections, level, tips that jump to Security) and the list of sections.

## 1.13.0
- New main menu: sections grouped in rounded blocks (Privacy, Messages and media, App) with thin separators.

## 1.12.1
- Fix: the loose-pill design was not showing (gaps between options are now applied directly on each row).

## 1.12.0
- New design for settings: every option is its own rounded pill over the page background ("loose pills").
- New: "Strip photo metadata on upload" (Security): removes GPS, camera model, dates and serial numbers from a copy of JPEG files before they are uploaded. The original is never modified.
- New: "Confirm before sending location" (Security): asks first and lets you send an approximate location (about 1 km).
- New: "Review devices and logins" (Security): lists active devices and websites/bots with access, flagging inactive or unofficial ones.

## 1.11.0
- New: "Clean tracking from links" (Security): strips utm_*, fbclid, gclid, igshid and similar parameters from web links before they open. Telegram links are not touched.
- New: "What people can see about me" (Security): reads your Telegram privacy settings and lists who can see your number, last seen, photo, groups, calls and more, flagging what is open to everybody.

## 1.10.4
- New launcher icon: a chat bubble with a keyhole (adaptive and themed-icon ready).

## 1.10.3
- Telegram Play 13.2.0: mapped FileLoadOperation (faster downloads) and SharedConfig.
- Compatibility check: features that do not apply to this build (secret media on Web builds, update notice on Play) show "not applicable" instead of a warning.

## 1.10.2
- Fix: tapping Theme (and Accent, Lock timeout, Calendar) closed the app on Telegram Play 13.2.0. These pickers now use a plain Android dialog instead of Telegram's internal one.

## 1.10.1
- Fix: the "Search" hint was black and barely visible on dark themes; it now uses the theme's grey.
- The "Backup" section is now called "Misc" ("Varios"), since it holds more than backups.

## 1.10.0
- Telegram Play 13.2.0: mapped AndroidUtilities, ApplicationLoader, LocaleController and DownloadController (tablet-layout fix for the settings page, exact numbers, exact last seen, story preloading control).
- New: Compatibility check (Backup section) lists which features can find what they need in the installed Telegram version.

## 1.9.3
- Fix: "Telegram Premium" did nothing on Telegram Play 13.2.0 (UserConfig.isPremium was not mapped).

## 1.9.2
- Fix: the back gesture/button inside a settings section closed Telegram. It now returns to the section list, and from the list it leaves settings (Android 13+ back dispatcher).

## 1.9.1
- Settings: the main screen is now a list of sections (icon, name, enabled/total, chevron). Tap a section to open it; the back arrow or back button returns to the list. The title bar shows the open section. Search still works across everything.

## 1.9.0
- Settings: sections are now tabs (one section at a time, Favorites tab when you have favorites); the list is a rounded card. Search still looks across everything.
- Chat: the OpGram panel is now a floating rounded menu next to the top-right button, with quick actions first and the per-chat switches below.

## 1.8.0
- New: single per-chat **OpGram** panel (bottom sheet) in the chat menu: hide "seen" here, lock chat, block screenshots here, total delete, plus actions (mark as read now, reminder, batch download). Replaces the separate menu entries.
- Settings: rows with a description now follow "text opens details, switch toggles": tap the text to expand, tap the right side (after the divider) to switch.

## 1.7.0

Added
- Total delete (Security section): mark a private chat from its menu ("Total delete: mark this chat"). From then on, deleting that chat always asks Telegram to delete it for both sides, whatever the checkbox says, and OpGram's saved edit history for that user is purged.

Notes
- It works at the request level, so it does not depend on Telegram's obfuscated classes. It only covers private chats; groups and channels cannot be deleted for everyone, and secret chats are not affected.
- It cannot remove screenshots, forwards, downloaded files, or copies kept by the other person's own modules or clients.
- Not tested on a device before release.

## 1.6.1

Fixed
- Telegram 13.2.0 (Google Play): the OpGram entry in Telegram settings now shows its icon (the cell binding method is found by its shape because it is obfuscated).

Changed
- The subtitle of the OpGram entry is now an identifying text ("Privacy, security and extras for Telegram · by kherio"). The attribution to TeleVip by @m_1_iq (GPL) moved to the bottom of the OpGram settings page.

## 1.6.0

Added
- Security section: app lock with fingerprint, face or screen lock (asks on start and after a chosen time in the background, never locks you out if the phone has no lock screen), block screenshots and hide the app in recents, and a per-chat option in the chat menu to block screenshots only in that chat.

Fixed
- Telegram 13.2.0 (Google Play): deleted messages are kept again, edit history works, and batch download works (mappings verified against the 72801 APK: update processing, delete notifications, message storage, file loader). The 13.x signature of the message-saving method and the new way of reading the user id are handled.
- Batch download now resolves its Telegram calls through the version mapping and tolerates reordered parameters, and saves photos and videos to the gallery through the 13.x method.

Notes
- The Google Play 13.2.0 mapping is still partial: profile fields, the photo viewer button and the pinned-message bar are not mapped yet.
- Not tested on a device before release; please report anything that does not work.

## 1.5.5

Fixed
- Telegram 13.2.0 (Google Play and Web): the chat menu entries now work again (go to the start, go to a message, remind me, lock chat, ghost-mode exception for this chat, mark as read now). The mapping now includes the chat header menu and the chat id field, verified by comparing how the original code uses them.

## 1.5.4

Fixed
- Telegram (Google Play) 13.2.0: tapping OpGram in Settings did not open the page (wrong LaunchActivity field in the mapping).
- Texts showed their raw keys (e.g. "ByMustafa") because the language lookup depended on an obfuscated Telegram class; it now falls back to the system language.
- Removed unverified field names from the 13.2.0 mappings so they fail safely instead of reading the wrong field.

## 1.5.3

Added
- Support for Telegram from Google Play (org.telegram.messenger) 13.2.0 (72801). It is built like Telegram Web, so it uses the same behaviour and its own mapping.
  As with Web 13.2.0, features that depend on obfuscated core classes (deleted-message log, edit history, batch download, some chat/profile tweaks) are disabled for now.

## 1.5.2

Fixed
- Start-up steps are isolated, so one failing step (e.g. an obfuscated Telegram class) no longer prevents the OpGram settings entry from being installed.
- The application context no longer depends on the obfuscated ApplicationLoader class.
- If the settings entry cannot be installed, OpGram now shows a message with the reason instead of failing silently.

## 1.5.1

Added
- Partial support for Telegram Web 13.2.0 (72809): settings page, ghost mode and the interface tweaks.
  Telegram now obfuscates its core classes (MessageObject, MessagesController, FileLoader...), so features
  that depend on them (deleted-message log, edit history, batch download, some chat/profile tweaks) are
  disabled on 13.2.0 until they are ported.

Fixed
- A feature that fails to start on an unsupported build no longer stops the remaining features.
- Menu icons are now looked up by name, so they no longer depend on obfuscated resource classes.

## 1.5.0

Added
- Settings: compact mode (hides descriptions and tips for a shorter list).
- Settings: AMOLED black theme (when Telegram is dark) and accent colour (section titles and action rows).
- Both are in the Interface section.

## 1.4.1

Fixed
- Settings: section headers did not open/close and long-press on them did nothing useful.
- Removed the leftover Quran audio/dialog that appeared on long-press of non-switch rows.

## 1.4.0

Added
- Settings: every option now has a one-line description (en, es, zh, ar, fa).
- Settings: sections start collapsed and remember their state; long-press an option
  to pin it to a **Favorites** section at the top; long-press a section title to reset it.
- Settings: a "Restart Telegram to apply your changes" banner appears when a change needs it.
- Updater: shows the full release notes, a download progress bar, and installs when done.
- Chat menu: **Download chat media** (experimental, off by default) saves the latest
  photos and videos of a chat to the gallery.
- Tooling: a `Port mapping` GitHub Actions workflow ports the obfuscation mapping to a
  new Telegram Web APK and opens a pull request.

## 1.3.4

Added
- Support for Telegram Web 13.0.2 (versionCode 71759): new obfuscation mapping
  `TelegramWeb-71759.json`. 12.10.4 and 12.10.6 keep working with their own mappings.
- `tools/mapgen/portmap.py` now compares method bodies (not just names and
  signatures) to port a mapping, which catches methods renamed inside a class.

## 1.3.3

Added
- Support for Telegram Web 12.10.6 (versionCode 71129): new obfuscation mapping
  `TelegramWeb-71129.json`. Telegram Web 12.10.4 keeps working with its own mapping.

## 1.3.2

Fixed
- Chat lock now uses a padlock icon (locked/unlocked) instead of the mute icon.

## 1.3.1

Fixed
- Updater no longer reports a new version when you are already up to date
  (the local version is now read from a compiled-in constant instead of the
  package info, which failed inside Telegram's process).
- The panel header reliably shows the installed version ("OpGram <version>").

## 1.3

Added
- Undo send: hold an outgoing message a few seconds so it can be cancelled.
- Message reminders ("remind me": in 1 hour / tonight / tomorrow), from the chat
  menu, delivered as a notification.
- Saved quick-reply templates with variables ({date}, {time}, {datetime}).

## 1.2

Added
- Searchable settings with collapsible sections (tap a header to fold it).
- Alerts when a message is deleted or edited.
- Update dialog now shows the release changelog.

Improved
- Mapping generator: multi-pass resolution and matching by obfuscated
  superclass / method descriptors, disambiguating more classes.

## 1.1

Added
- Telegram Web 12.10.4 support (R8 obfuscation mapping + parameter resolver).
- Advanced Mode extras: per-chat exceptions, "mark as read now".
- Don't send "listened" for voice/round videos; hide "recording"/"sending".
- Exact last-seen date/time; seconds in message time; deletion time.
- Default voice/round-video playback speed.
- Confirm before sending stickers, GIFs and voice.
- Hide sponsored messages.
- Chat lock with fingerprint/credential (Android 9+).
- Battery savers: don't preload stories, hide the stories bar.
- Saved-edits viewer with search; export/import settings; clear edits history.
- In-app updater (checks GitHub Releases) and safe mode against crash loops.
- Mapping generator (`tools/mapgen`) and GitHub Actions CI.

Changed
- Rebranded from TeleVip to OpGram (original credit to @m_1_iq kept).
- Panel header and system app name show "OpGram <version>".
- "Ghost Mode" renamed to "Advanced Mode".
