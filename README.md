<h1><img width="80" src="fastlane/metadata/android/en-US/images/icon.png" alt="" align="absmiddle"> Scratchpad Launcher</h1>

**A minimal Android home screen that's also a piece of paper.**

Unlock your phone and you're already in your notes. No app to open, no widget to tap, no account.

<a href="https://github.com/mstcgalis/scratchpad-launcher/releases/latest"><img src="https://raw.githubusercontent.com/NeoApplications/Neo-Backup/034b226cea5c1b30eb4f6a6f313e4dadcbb0ece4/badge_github.png" alt="Get it on GitHub" height="70"></a>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22app.scratchpad.launcher%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmstcgalis%2Fscratchpad-launcher%22%2C%22author%22%3A%22mstcgalis%22%2C%22name%22%3A%22Scratchpad%20Launcher%22%7D"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/b1c8ac6f2ab08497189721a788a5763e28ff64cd/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="70"></a>
<a href="https://f-droid.org/packages/app.scratchpad.launcher/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="70"></a>

<img src="https://img.shields.io/badge/Requires-Android%207.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white" alt="Requires Android 7.0+ (API 24)">
<img src="https://img.shields.io/github/v/release/mstcgalis/scratchpad-launcher?label=Latest&color=555" alt="Latest release">
<img src="https://img.shields.io/badge/License-GPLv3-blue" alt="License: GPLv3">

The top half is a plain text box that's always there: write something down without opening an app, and it's still there after a reboot. The bottom half is a small, fixed list of apps. Nothing else.

> You've done it. I've been testing out launchers for ages but this mashup has been the most game changing configuration. Absolutely blown away by how intuitive the note pad is.
>
> — Jade, a user

> Love this launcher.
>
> — [debdutdeb](https://github.com/mstcgalis/scratchpad-launcher/issues/26), on GitHub

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" alt="Scratchpad Launcher home screen" width="260">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" alt="Scratchpad with markdown headings, bold text and tickable checkboxes above the app list" width="260">
</p>

## Why

Sometimes you just want to write something down and have it always visible, without opening any app. This is a fork of [Olauncher](https://github.com/tanujnotes/Olauncher), a minimal, ad-free Android launcher, with the app grid cut down and a persistent scratchpad put in its place.

It's for anyone who keeps a shopping list, a phone number, or today's three tasks in their head because opening a notes app feels like too much.

## Features

### The note

- **Always open** — unlock and start typing. Saved as you type, survives reboots.
- **Markdown that hides itself** — `# headings`, `**bold**`, `*italic*`, `<u>underline</u>`, `~~strike~~`, `==highlight==`, `` `code` ``, `[links](url)`, nested `- lists`, `#tags`, `@mentions`. The marks stay hidden until you tap to edit.
- **Tickable to-dos** — write `- [ ]`, tap to tick it.
- **Tappable** — web links, emails, `+421…` phone numbers, and `intent://` links that launch an app straight from the note.
- **Sized by hand** — pinch to zoom the text, or pick font, size, line spacing and accent colour in Settings.
- **Optional toolbar** — formatting buttons above the keyboard, off by default.
- **Pages** — up to 9 notes (Settings → Scratchpad) and 9 pages of home apps (Settings → Home screen).

### The apps

- **Type to launch** — swipe up, type a few letters, the app opens as soon as one match is left.
- **Small, fixed list** — a handful of apps, names not icons. Rename, hide, align, set columns and spacing.
- **Gestures** — double tap to lock · swipe left/right to open two apps · swipe down for notifications or search.
- **Multi-profile** — works with dual apps, work profile and private space.

### The look

- **Clock and date** — their own fonts and sizes, at the top or hidden; optional app widget and screen-time counter.
- **Easy to read** — separate sizes for the note and the launcher, light / dark / system theme, any text colour.
- **Any wallpaper** — optional wallpaper dim keeps the note legible over busy backgrounds.
- **E-ink friendly** — e-reader screens are detected and animations dropped.

### Your data

- **Local by default** — the note lives in app storage, outside Android's cloud backup. Nothing leaves unless you say so.
- **Sync as `scratchpad.md`** — point it at a folder (Obsidian vault, Syncthing dir) and it stays in sync both ways. [Details](#backup-and-restore).
- **One-file backup** — note, apps and settings out to a file you choose, and back in again.

## Privacy

No accounts, no analytics, no ads, and no network calls except links you tap yourself. Scratchpad text is stored locally in its own preferences file and excluded from Android auto-backup, so it never leaves the device unless you turn on folder sync yourself.

The optional accessibility service is used only for double-tap-to-lock. It's off by default and collects nothing.

## Support the project

If Scratchpad Launcher is useful to you, **[give it a star ⭐](https://github.com/mstcgalis/scratchpad-launcher)**. Once the repo has 100 stars it can be listed in [Obtainium's app directory](https://apps.obtainium.imranr.dev), making it easier for others to find.

Feedback, ideas and bug reports are welcome in [Issues](https://github.com/mstcgalis/scratchpad-launcher/issues) or by email at [daniel@dgalis.sk](mailto:daniel@dgalis.sk).

## Development

Single Gradle module, built with [`just`](https://github.com/casey/just): `just build`, `just test`, `just lint`, `just run` (install on a connected device), `just release VERSION`.

## Backup and restore

- **One-off file**: **Settings → Back up** saves everything to a file of your choosing (default `scratchpad-launcher-backup.json`): every note page, home apps and their renames, hidden apps, drawer renames and all settings. **Restore** loads such a file (up to 1 MB) after asking you to confirm, replacing all of it. A plain text file replaces just the first page, unless it has `# Page 2` … `# Page 9` headings (a copy of `scratchpad.md`), which restore every page. The sync folder is not included, since its permission is tied to the device.
- **Continuous**: **Settings → Sync folder** keeps every note page in one `scratchpad.md` in a folder, updated when you leave the launcher, and picks up edits made from outside (Syncthing, Obsidian, etc.) within a few seconds. Page 1 comes first; each further page starts with a `# Page 2`, `# Page 3`, … line, which you can also use to type on that page from a computer. Deleting or renaming such a line moves its text into the page above. Changes are merged page by page: if both sides changed the same page, the phone's text stays and the new lines from the file are added below it. Clearing a page clears it on both sides. Long-press to stop syncing.

## License

[GNU GPLv3](https://www.gnu.org/licenses/gpl-3.0.en.html), inherited from [Olauncher](https://github.com/tanujnotes/Olauncher) by [tanujnotes](https://github.com/tanujnotes). This fork builds on Olauncher v6.7.19.

Bundled clock fonts (Space Grotesk, Fraunces, Fredoka, Caveat) are © their respective Project Authors and licensed under the [SIL Open Font License 1.1](https://openfontlicense.org).
