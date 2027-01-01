<div align="center">

<img width="96" src="fastlane/metadata/android/en-US/images/icon.png" alt="">

# Scratchpad Launcher

**Your phone as a notepad, the moment you unlock it.**

A minimal Android launcher with a note built into the home screen.<br>No app to open, no widget to tap, no account.

<a href="https://github.com/mstcgalis/scratchpad-launcher/releases/latest"><img src="https://raw.githubusercontent.com/NeoApplications/Neo-Backup/034b226cea5c1b30eb4f6a6f313e4dadcbb0ece4/badge_github.png" alt="Get it on GitHub" height="60"></a>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22app.scratchpad.launcher%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmstcgalis%2Fscratchpad-launcher%22%2C%22author%22%3A%22mstcgalis%22%2C%22name%22%3A%22Scratchpad%20Launcher%22%7D"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/b1c8ac6f2ab08497189721a788a5763e28ff64cd/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="60"></a>
<a href="https://f-droid.org/packages/app.scratchpad.launcher/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="60"></a>

<img src="https://img.shields.io/badge/Requires-Android%207.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white" alt="Requires Android 7.0+ (API 24)">
<img src="https://img.shields.io/github/v/release/mstcgalis/scratchpad-launcher?label=Latest&color=555" alt="Latest release">
<img src="https://img.shields.io/badge/License-GPLv3-blue" alt="License: GPLv3">

<br>

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" alt="Scratchpad Launcher home screen" width="260">
&nbsp;&nbsp;
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" alt="Scratchpad with markdown headings, bold text and tickable checkboxes above the app list" width="260">

[Features](#features) · [Privacy](#privacy) · [Backup and sync](#backup-and-restore) · [Support](#support-the-project) · [Development](#development)

</div>

## Why

Most of what you write down on a phone is small: a shopping list, a phone number, today's three tasks, a thought you don't want to lose. None of that needs a notes app. It needs somewhere to write, right away, that you'll see again.

So the note is the home screen:

- **The top half** is a plain text box that's always there, even after a reboot. Unlock, tap, type.
- **The bottom half** is a small, fixed list of apps. Nothing else.

This is a fork of [Olauncher](https://github.com/tanujnotes/Olauncher), a minimal, ad-free Android launcher, with the app grid cut down and a persistent scratchpad put in its place.

> You've done it. I've been testing out launchers for ages but this mashup has been the most game changing configuration. Absolutely blown away by how intuitive the note pad is.
>
> — Jade, a user

> Love this launcher.
>
> — [debdutdeb](https://github.com/mstcgalis/scratchpad-launcher/issues/26), on GitHub

## Features

### The note

- **Always open** — unlock and start typing. The note grows to fill the screen while you write. Saved as you type, survives reboots.
- **Markdown that hides itself** — the marks stay hidden until you tap to edit. [What you can write](#markdown).
- **Tickable to-dos** — write `- [ ]`, tap to tick it.
- **Tappable** — web links, emails, phone numbers (`+421…`), and links that launch an app.
- **Pages** — up to 9 notes. Swipe sideways to flip between them, tap the dots to add, move or delete one.
- **Sized by hand** — pinch to zoom, or pick font, size, line spacing and accent colour.
- **Optional toolbar** — formatting buttons above the keyboard, off by default.

### The apps

- **Type to launch** — swipe up, type a few letters, the app opens as soon as one match is left.
- **Small, fixed list** — names, not icons. Rename, hide, align, set columns and spacing. Hold an app, then drag it to swap places with another.
- **Pages** — up to 9 pages of home apps, set in Settings → Home screen.
- **Gestures** — double tap to lock, swipe left or right to open two apps, swipe down for notifications or search.
- **Multi-profile** — works with dual apps, work profile and private space.

### The look

- **Clock and date** — their own fonts and sizes, at the top or hidden.
- **Extras** — an app widget and a screen-time counter, both optional.
- **Easy to read** — separate sizes for the note and the launcher, light / dark / system theme, any text colour.
- **Any wallpaper** — optional dimming keeps the note legible over busy backgrounds.
- **E-ink friendly** — e-reader screens are detected and animations dropped.

### Your data

- **Local by default** — nothing leaves the phone unless you say so.
- **Sync as `scratchpad.md`** — keep the note in an Obsidian vault or Syncthing folder. [How it works](#continuous-sync).
- **One-file backup** — note, apps and settings, out and back in again. [What's included](#one-off-backup-file).

### Markdown

| Write | Get |
| --- | --- |
| `# Heading` | Heading |
| `**bold**` `*italic*` | **bold** *italic* |
| `<u>underline</u>` `~~strike~~` | <ins>underline</ins> ~~strike~~ |
| `==highlight==` | Highlighted text |
| `` `code` `` | `code` |
| `- item` | List, can be nested |
| `- [ ] task` | Checkbox you can tap |
| `[text](url)` | Link, including `intent://` links that launch an app |
| `#tag` `@mention` | Coloured tag or mention |

## Privacy

- **No accounts, analytics or ads.** No network calls except links you tap yourself.
- **Your note stays on the phone.** It has its own storage file, excluded from Android's cloud backup, and only leaves if you turn on folder sync or save a backup.
- **The accessibility service is optional.** It's used only for double-tap-to-lock, is off by default and collects nothing.

## Backup and restore

### One-off backup file

**Settings → Back up** saves everything to one file, `scratchpad-launcher-backup.json` by default:

- every note page
- home apps, hidden apps and renames
- all settings, except the sync folder, since its permission is tied to the device

**Restore** loads a backup (up to 1 MB) and replaces what's there, after asking you to confirm.

You can also restore a plain text file. It replaces just the first page, unless it has `# Page 2` … `# Page 9` headings (a copy of `scratchpad.md`), which restore every page.

### Continuous sync

**Settings → Sync folder** keeps every note page in one `scratchpad.md`, in a folder you choose. It works both ways:

- **From the phone:** the file is updated when you leave the launcher.
- **From outside:** edits show up in the launcher within a few seconds.

Long-press **Sync folder** to stop syncing.

<details>
<summary><b>How pages look in the file</b></summary>

Page 1 comes first. Each further page starts with its own heading line:

```markdown
This is page 1.
# Page 2
This is page 2.
```

- Type under a heading, or add the next one, to write on that page from a computer.
- Deleting or renaming a heading moves its text into the page above.

</details>

<details>
<summary><b>What happens when both sides change</b></summary>

- Changes are merged page by page.
- If both sides changed the same page, the phone's text stays and the new lines from the file are added below it.
- Clearing a page clears it on both sides.

</details>

## Support the project

If Scratchpad Launcher is useful to you, **[give it a star ⭐](https://github.com/mstcgalis/scratchpad-launcher)**. Once the repo has 100 stars it can be listed in [Obtainium's app directory](https://apps.obtainium.imranr.dev), making it easier for others to find.

Feedback, ideas and bug reports are welcome in [Issues](https://github.com/mstcgalis/scratchpad-launcher/issues) or by email at [daniel@dgalis.sk](mailto:daniel@dgalis.sk).

## Development

Single Gradle module, built with [`just`](https://github.com/casey/just):

| Command | What it does |
| --- | --- |
| `just build` | Build a debug APK |
| `just test` | Run the unit tests |
| `just lint` | Run Android Lint |
| `just run` | Install and launch on a connected device |
| `just release [VERSION]` | Build, sign, tag and publish a release |

## License

[GNU GPLv3](https://www.gnu.org/licenses/gpl-3.0.en.html), inherited from [Olauncher](https://github.com/tanujnotes/Olauncher) by [tanujnotes](https://github.com/tanujnotes). This fork builds on Olauncher v6.7.19.

Bundled clock fonts (Space Grotesk, Fraunces, Fredoka, Caveat) are © their respective Project Authors and licensed under the [SIL Open Font License 1.1](https://openfontlicense.org).
