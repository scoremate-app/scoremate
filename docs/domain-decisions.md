# Domain decisions

Working log of rules and behaviour settled while modelling the domain. Terms live in [GLOSSARY.md](../GLOSSARY.md); this file holds the decisions that are not definitions. It is the source for the OpenSpec specs and shrinks as decisions move into them. Rules already specified live in [openspec/specs/](../openspec/specs/) (x01-match, match-statistics, number-formatting, rules-parity, board-geometry, checkout-routes, profile-names, and the Android app's android-app, play-screen, match-setup, match-screen, board-input, match-storage).

## Match setup

- A Match has 1–12 Sides; each Side has 1–4 Players. Sides may differ in size (2v1 is allowed). Default is 1v1; common setups are 1v1, 1v1v1v1 and 2v2.
- A Match is X01 only. Practice games are a separate concept (see GLOSSARY).
- The In Rule applies to the Side: once any Player of the Side meets it, the whole Side is in.
- No handicaps for now: every Side has the same Start score and rules.
- Best of N must be odd and converts to ⌈N/2⌉ Legs (or Sets) to win. No draws.

## Throwing order

- The first Leg's Throwing order comes from a Bull-off or a random draw; there is no manual choice.
- Bull-off: each Side throws one Dart; Sides are ranked by closeness to the centre. Only tied Sides throw again among themselves. A Side with several Players picks one Player to throw.
- Each following Leg, the first Side moves to the back. This rotation continues across Set boundaries.
- Within a Side, Players alternate Visits. The Player who opens for the Side also rotates Leg by Leg, so no Player always throws the Side's first Visit (fairness for First 9).
- A Solo Match has no Bull-off; its only Side is always the Starter, and Hold/Break do not apply.
- The Bull-off is thrown at the real board; the app only takes its result: the winning Side (with 3+ Sides, the order). The app trusts the players and does not check it. A random draw needs no input. The setup remembers which of the two was used last.
- Rematch: [x01-match spec](../openspec/specs/x01-match/spec.md) (Rematch setup) and [match-screen spec](../openspec/specs/match-screen/spec.md) (Rematch).

## Entering Darts

- Three ways to enter a Dart:
  - **Board input** (default): tapping a drawn board records value and exact position.
  - **Keypad input**: buttons for number and ring record the value only, with no position.
  - **Camera input**: records value and exact position.
- Heatmaps use only Darts that have a position.
- Misses count in heatmaps, at the spot where they were entered. For a bounce-out or a Dart not thrown, the player taps any spot beside the board; that these positions are made up is accepted.
- Positions and their values: [board-geometry spec](../openspec/specs/board-geometry/spec.md) and [ADR-0005](adr/0005-dart-positions-on-a-real-board.md). What each Dart records (input method, position, time) and which positions the core rejects: [x01-match spec](../openspec/specs/x01-match/spec.md).
- Board input draws a stylised board with widened rings, so the app converts each tap to the matching spot on a real board. Converting and rounding a tap must never move it into another segment or ring than the one the player tapped.
- Camera input: each Dart is entered as soon as it is detected; the Player corrects a wrong one by tapping it. A Takeout starts the next Visit. No confirmation per Visit; the Match-winning Checkout is still confirmed.
- The camera setup is built into the app. The detection model lives in a self-contained `model/` folder of this repository and plugs in only through a versioned model contract (ADR-0002). The app works fully without it.
- Photo submission (users contributing board photos): not designed. Later, maybe; an open option only.

## Undo, interruption, end

- Undo during Afterplay takes back only Afterplay Darts.
- A stopped Match can be resumed until it is explicitly abandoned. Abandoned Matches count toward no statistics but stay in the Match history, marked as abandoned, and can be deleted.
- Every accepted intent is saved at once, so leaving the Match screen (for example with the back gesture) needs no confirmation and loses nothing.
- Several Matches can be open at the same time. Abandoning one asks for confirmation.

## Afterplay and Standings

- Afterplay is offered once, after the final Checkout of a Match with 3+ Sides, in any setting (standalone, tournament, online).
- Afterplay decides only Standings; its Darts count toward no statistics.
- Without Afterplay, Sides behind the winner are ordered by Sets won, Legs won, then lowest remaining score in the final Leg; equal remaining scores share a place.

## Statistics

- Solo Matches must be clearly identifiable and filterable in statistics.
- Checkout attempts are counted automatically, with no prompt. A one-Dart finishable score is:
  - Double-Out: even 2–40, or 50.
  - Master-Out: even 2–40, multiples of 3 up to 60, or 50 (Single Bull 25 does not finish).
  - Straight-Out: 1–20, even up to 40, multiples of 3 up to 60, 25, or 50.
- A Dart that busts still counts as a Checkout attempt. Accepted trade-off: a set-up Dart at 50 (e.g. Single 10, then Double 20) counts as an attempt.
- What decides an attempt is the remaining score right before that Dart, also within a Visit: on 60, Treble 20 is no attempt; after Single 20 leaves 40, the next Dart is one. A Dart taken back by Undo is no attempt.
- A Player's Checkouts are their Checkout Darts, so every Checkout is also an attempt and the Checkout rate never exceeds 100 %. It is shown as a percentage with two decimals, formatted by the core for the language, next to Checkouts / attempts ("5 / 13").
- The Checkout rate per Double counts a Checkout attempt for the Double that the remaining score requires: 40 for Double 20, 32 for Double 16, 50 for the Bullseye. Only Darts under Double Out count, because under Master or Straight Out the target is not clear (36 could be Double 18 or Treble 12); they still count in the overall Checkout rate. The Doubles are sorted by attempts, and a Double without an attempt is not shown. The PDC counts by remaining score in the same way.
- Darts thrown before the Side met the In Rule count as Darts with no points, in the 3-Dart Average and in the First 9 Average: they are among the Player's first nine Darts of the Leg.
- A figure without a value is shown as "–", never as 0: the 3-Dart Average without Darts, the Checkout rate without an attempt, the Highest Checkout without a Checkout, Best Leg without a Leg won. The same in Stats and in the summary.
- Best Leg counts the Side's Darts in a Leg the Side won, so doubles Best Legs only compare with other doubles Legs.
- A Side's combined figures are shown in the Match but are nobody's personal statistics.
- Bed and Breakfast is labelled "Idiot" / "Idioten" in the German UI.
- Trebleless Visits are not tracked.
- Filters: time period, Match kind (Solo / standalone / Tournament, and which Tournament), Start score, Out Rule, opponent (head-to-head).
- A Profile's statistics show: Matches played and won, Legs won, 3-Dart Average, First 9 Average, Checkout rate (with Checkouts and Checkout attempts), Highest Checkout, Best Leg, 100+, 140+, 180 and Bed and Breakfast. Hold and Break are not shown for now.
- They also show:
  - the win rate as Matches won of Matches played ("7 von 12");
  - records: the best 3-Dart Average of a single Match, the Highest Checkout and Best Leg, each with its Match and date;
  - the top Checkouts as a list, each with its date;
  - the progression over time, switchable between 3-Dart Average, First 9 Average and Checkout rate;
  - the Checkout rate per Double;
  - a heatmap of the Darts on the board, from Darts with a position only (today Board input, later Camera input too).
- "Entwicklung" has one point per finished Match, for the last 20 Matches, the oldest on the left. A Match without a Checkout attempt has no point for the Checkout rate; the line joins its neighbours. Weeks or months come with the time-period filter.
- The top Checkouts are the 5 highest; between equal ones the newer comes first.
- The heatmap shows the last 300 Darts with a position from finished Matches, Misses beside the board included. A cloud of every Dart would turn into one blot after a few months.
- Figures, records and the Match history come first; charts and filters follow in later changes. The charts follow Material 3 Expressive (lines, bars, rings, the board heatmap).
- They first cover all time only. The filters above come later, in a change of their own.
- Only finished Matches count toward a Profile's statistics. An open Match counts once it is finished, an Abandoned Match never. A Match against a Guest counts for the Profile.
- A figure over several Matches is computed from all their Darts together, never as the mean of each Match's figure: the 3-Dart Average is all points divided by all Darts, times three.
- The summary after a Match shows the same figures for that Match, as far as they apply to a single Match.

## Checkout routes

- Specified in the [checkout-routes spec](../openspec/specs/checkout-routes/spec.md). The routes themselves are in [checkout-routes.md](checkout-routes.md).

## Profiles and data

- A device holds any number of Profiles, with no password; a Profile is picked when setting up a Match.
- Profile names: [profile-names spec](../openspec/specs/profile-names/spec.md).
- A Guest's typed name is saved with the Match, so it shows in the Match history. It creates no Profile and is not suggested again. Without a typed name, a Guest is shown as "Guest 1", "Guest 2".
- Setting up a Match starts from the last Match's setup: Players, Start score, format, In and Out Rule, and draw or Bull-off. The fixed defaults (501, First to 3 Legs, Straight In, Double Out, random draw) apply only to the very first Match.
- Deleting a Profile deletes its statistics.
- A Profile is managed from its Stats page: rename, merge and delete. There is no separate "new Profile": Profiles are still created by typing a name in the Setup.
- Renaming follows the Profile name rules (profile-names); changing only the case of the Profile's own name is allowed. The new name shows everywhere, also in old Matches.
- Deleting a Profile keeps its Matches: wherever it played, a Guest with the old name takes its place, so its opponents keep their Matches and statistics. An open Match goes on with that Guest, and "Wie zuletzt" shows the Guest too. Nothing is asked: a snackbar "Profil gelöscht · Rückgängig" brings the Profile back for a few seconds.
- Merging one Profile into another moves all of its Matches to the other Profile and removes it, again with a snackbar to undo it. Two Profiles that played each other cannot be merged, because a Profile cannot play against itself; a short notice says so. Merging is needed because typing mistakes, and later imports, create duplicate Profiles.
- Export and import of all Profiles with their Matches, in an open table format that spreadsheets can read, for backup, moving devices and your own analysis. This is not sync.
- The export holds everything of the offline Space: the Profiles, every Match (open and abandoned ones too) with its Sides and Players, and the whole intent record as the truth. For analysis it adds `darts.csv` (one row per Dart that counts: Match, Set, Leg, Visit, Player, value, position, input method, time), the figures per Match and Player, and the figures per Profile, each with the whole numbers behind them (points, Darts, attempts). Device settings such as colour and language are not exported.
- The CSV files follow RFC 4180: comma as separator, point as decimal mark, English column names, whatever the app's language. They are UTF-8 with a byte order mark, so that Excel shows umlauts and ñ.
- The manifest holds the version of the export format and the app version, so that a later import recognises older files.
- Every time is written in ISO 8601 with its offset, such as 2026-12-22T17:40:00+01:00.
- Exporting lives in Settings ("Daten exportieren"), because it covers the whole Space. It saves through the system's "save as" picker, with a suggested name such as `scoremate-2026-12-22.zip`; there is no share sheet for now.
- Import comes in its own change right after the export, so both halves share one format spec. Its rules for equal Profile names and Matches imported twice are settled there.
- Statistics, the Match history and Profile management need no change to the stored data (schema 2). Every figure is derived by replaying the saved intents, so Matches from before 0.4.0 count at once. The first statistics change carries a load test with 1000 generated Matches on the slowest supported emulator (API 26) against a fixed time limit.
- Only if that test fails do the figures get a cache per Match and Player (allowed by ADR-0004, recomputed when the core's version changes). That cache would be schema 3, with a migration test on real version 2 data, and the same migration would also store each Match's time zone, so that from then on the export's offsets are exact.
- Until then the export derives each time's offset from the device's time zone at that instant, summer time included. The instant is always right; only a Match played in another time zone shows the home offset.
- A deletion that a snackbar can undo is written only once the snackbar is gone. If the app is ended before, nothing is deleted, so at worst something stays and nothing is lost. Deleting the most recently started Match makes "Wie zuletzt" show the Match before it.
- The Profile last selected on Stats is kept with the device's other settings.
- The update check for 0.4.0 (docs/release.md) also checks that Matches from 0.1 to 0.3.1 appear in Stats and the Match history with the right figures, and that a Match left open in 0.3.1 shows as "Offen", can be finished and then counts.

## Tournaments

- A Tournament is groups only, knockout only, or groups then knockout. More Stage types (double elimination, Swiss) may come later.
- Every Tournament Match is exactly two Entrants. All Entrants in a Tournament have the same number of Players.
- A Tournament Match cannot be abandoned: it can be paused, resumed or restarted. If an Entrant withdraws, their open Matches become Walkovers.
- Offline Tournaments use exactly one Board (one device). Every Board needs its own device, so multi-Board Tournaments are online only.
- Boards get Matches dynamically: the next waiting Match goes to the next free Board, and no Entrant plays two Matches at once. No fixed time slots.
- Match format: each Stage has its own Legs/Sets to win, and each Knockout round can override it (e.g. quarter-finals First to 3, semi-finals First to 4, Final First to 5). Start score, In Rule and Out Rule are the same for the whole Tournament.
- Groups: filled by random draw, then adjustable by hand; sizes as equal as possible.
- Group table: 2 points per win, 0 per loss. Ties are broken by Set difference (if Sets are played), then Leg difference, then Legs won, then head-to-head (same criteria, only between the tied Entrants), then a single deciding Leg between the tied Entrants, started by a Bull-off.
- The same configurable number of Entrants advances from every Group; no "best third-placed" rules.
- Seeds after groups: all Group winners first, then all runners-up, and so on. Byes go to the top Seeds, Seeds 1 and 2 are in opposite halves, and Entrants from the same Group avoid each other in the first Knockout round. Knockout-only Tournaments seed by random draw; manual seeding may come later.
- Third-place Match: optional, off by default.
- Tie-break Leg: played only when the tie decides advancement or Seeds; otherwise the tied Entrants share the place. With 3+ tied Entrants it is one Leg with all of them as Sides, plus mandatory Afterplay. Its Darts count toward Players' statistics but not toward Group table points or Legs.
- Doubles Entrants: entered as fixed pairs, or drawn at random from a list of Players.
- Tournament Matches count toward statistics like any Match and can be filtered by Tournament.

## Online

- Every Tournament with more than one Board is online, whether the Boards share a room or not; each Tournament Match is still played at one Board.
- First release: Tournaments and standalone Online Matches where each Match is played at one Board. Remote Matches (Sides at different Boards) come later and must not be ruled out.
- Exactly one device scores a Match at a time; scoring can be handed over to another device, but two devices never enter Darts into the same Match at once.
- Roles in an online Tournament: Organizer (one or more), Scorer, Spectator. People join through a link that grants Scorer or Spectator; an Organizer can change roles.
- Everyone who joins anything on a server needs an Account there. Players in a Match may still be Guests.
- The Operator resets passwords and sets registration to open or invite-only (by invite link).
- A password reset creates a one-time password that is shown only once. The user must set their own password at the next login, and all sessions of that Account end immediately. A command on the server does the same for the Operator, and also creates the first Operator.
- If the connection drops, the scoring device keeps scoring and catches the server up when it is back; Spectators just see a delay.
- Running Online Matches and Tournaments on a server are listed for anyone with an Account there, and also reachable by link.
- An Organizer can reopen a finished Tournament Match and continue it with Undo, as long as no Match depending on its result has started. Standalone Matches stay final.
- The scoring device can add any Account on that server as a Player, as well as Guests, without those Players logging in.

## Spaces: offline and servers

- Online play is neither a separate section nor a second app. A switcher in the top right (like the account avatar in Google apps) picks the Space: "Offline (this device)" or one of the servers the user has an Account on.
- The same three tabs (Play · Tournaments · Stats) show only the content of the selected Space, never mixed (ADR-0001). The offline Space has Profiles and Guests; a server Space has Accounts and Guests.
- All three tabs arrive together with the tab bar, before Tournaments exist. Until then the Tournaments tab only says "Coming soon", with no buttons and no function, so the tab bar keeps the same shape when Tournaments arrive.
- Practice games exist only in the offline Space; in a server Space they are hidden.
- Settings live in the same menu as the switcher. Colour and Caller apply to the whole device; logging in and out applies per server. Operator screens appear only for an Operator of that server.
- A server is added mainly through an invite, with the fallback "+ Add server" and the server address:
  - An invite is a normal https link to the server. Its page offers "Open in ScoreMate" (a `scoremate://` link) and the browser client as a fallback, because Android cannot open the app directly for domains unknown when the app is built.
  - The invite QR code holds the same https link, and the app's own scanner understands it.
- The app remembers the last selected Space. If that server is unreachable (R2), the app does not hang: it shows a notice with a button to switch back to Offline. The notice never interrupts a running Online Match, which keeps scoring while offline (R18); it appears only outside the Match screen.
- The browser client (R5) is the same server Space with the same screens, without the switcher.
- A server's Sound pack, and later its Skin pack, apply only inside that server's Space.

## Practice games

- All Practice games are modelled from the start: Around the Clock, Cricket, Tactics, Halve-It, Shanghai, 121 Checkout, Random Checkout, Bob's 27, Doubles Training, Singles Training, Score Training.
- Offline only, 1–4 Players, never in Tournaments or online. Statistics are kept per Practice game, separate from Match statistics.
- Each game's exact rules (targets, scoring, end, statistics) are settled in its own OpenSpec spec, starting from the standard rules.

## Presentation

- Caller in the first release, can be switched off.
- The default Sound pack (DE/EN/ES) ships with the app. A server can offer its own Sound pack; Paul's private GDO pack exists only on his server and must never be committed to this public repository.
- A server's Sound pack plays only during Online Matches on that server and is never kept for offline play; offline always uses the default pack.
- Later: servers may offer a Skin pack (e.g. a pub's branding or sponsors). ScoreMate provides the open mechanism only; operators make their own packs.

## History

- Every finished Match can be viewed Dart by Dart: each Leg, each Visit, the Standings.
- The Match history is sorted like the open Matches on Play: by the time a Match was last played, newest first.
- A row shows the date, the opponents (Guests by their name), the result such as "3 : 1" and the format. Finished and abandoned rows also show, small at the right, the selected Profile's 3-Dart Average in that Match. An open Match is marked "Offen" and resumes on a tap; an abandoned one is marked "Abgebrochen" with the score it was stopped at.
- A Match's details show the same figures table as the summary, then each Leg (grouped by Set when the Match has Sets) with its Starter and winner, and its Visits with points, remaining score and the three Darts. An abandoned Match looks the same without a result; its figures are shown there but count nowhere.
- Finished and abandoned Matches can be deleted from the ⋯ menu of their details; open Matches cannot (they are abandoned on the Match screen). Deleting asks nothing: the Match disappears at once, and a snackbar "Match gelöscht · Rückgängig" brings it back for a few seconds. A deleted Match's figures are gone for every Profile in it.
- A big-screen display (a TV at the venue) is a Spectator using a different layout, not a separate role.
