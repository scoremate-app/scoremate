# Navigation

## Spaces

The app shows one [Space](../../GLOSSARY.md#identity) at a time: the offline Space on this device, or a server Space. A switcher in the top right, like the account avatar in Google apps, picks it. The rules are in [domain-decisions.md](../domain-decisions.md#spaces-offline-and-servers); in short:

- Every tab shows only the selected Space's content, never mixed.
- Once the switcher exists, its menu holds the [Settings](#settings), which the gear opens until then. Colour and Caller apply to the whole device; logging in and out applies per server; Operator screens appear only for an Operator.
- The app remembers the last Space. An unreachable server shows a notice with a button back to Offline, but never on the Match screen.
- The browser client is a server Space without the switcher.

## Tabs

A floating pill bar at the bottom with three tabs, hidden on the Match screen:

| Tab | Holds |
|---|---|
| **Play** (Spielen) | Open Matches, quick start, new Match, Practice games (offline Space only) |
| **Tournaments** (Turniere) | Tournaments of the selected Space |
| **Stats** (Statistik) | Figures per Profile (offline) or Account (server), and the Match history. Opens on the last selected Profile. |

There is no drawer and no Profile tab: a Profile's page is its statistics.

## Play

From top to bottom, each part shown only when it has content:

1. **Continue** (Fortsetzen): the most recently played open Match, as a large card. Several Matches can be open; the others follow below it as a compact list, newest first, and are also in the Match history once it exists.
2. **Like last time** (Wie zuletzt): the last Match's Players and format, started with one tap.
3. **New Match** (Neues Match): one page of pre-filled chips ([match-screen.md](match-screen.md#setup)).
4. **Practice games**, in the offline Space only.

The list of recent Matches lives in Stats, not on Play.

In landscape, Play is one centred column of at most 560 dp, like the Setup.

## Settings

A gear at the top right of Play opens Settings directly, without a menu. It scrolls with the title. Settings is one page with a back arrow:

1. **Colour** (Farbe): four circles, one for each [colour theme](README.md#colour).
2. **Brightness** (Helligkeit): System, Dark or Light.
3. **Language** (Sprache): a small menu with System, Deutsch, English and Español, each language in its own name. System, the default, follows the phone (German, English or Spanish, otherwise English). From Android 13 on the choice is the same as Android's own per-app language, so a choice in either place shows in the other.
4. **Licences** (Lizenzen): a page with ScoreMate's own licence and source code, the font, the icons and every library in the app. Each licence opens its full text, also without a network.
5. **Version**.

A tap on a colour, a brightness or a language applies at once, so there is no save button. Switching between Board and Keypad stays in the Match's ⋯ menu.

## Back and leaving

- The back gesture on the Match screen returns to Play without a dialog (in landscape it takes [two swipes](match-screen.md#landscape)). Every Dart is already saved, so the Match is simply open.
- Abandoning a Match is in the Match screen's ⋯ menu and asks for confirmation.

## What exists when

- **Step 2:** Play only, so there is no tab bar and no Space switcher yet. The top right of Play stays empty.
- **Step 3:** the gear at the top right of Play, which opens Settings with colour, brightness, licences and version. Version 0.3.1 adds the language.
- **Step 4:** the tab bar with Stats (statistics, Match history, Profile management, export).
- **Later:** Tournaments, Practice games, and the Space switcher with the first online change. It takes the gear's place, and Settings moves into its menu.
