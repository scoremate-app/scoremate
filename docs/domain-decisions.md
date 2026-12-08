# Domain decisions

Working log of rules and behaviour settled while modelling the domain. Terms live in [GLOSSARY.md](../GLOSSARY.md); this file holds the decisions that are not definitions. It is the source for the OpenSpec specs and shrinks as decisions move into them.

## Match setup

- A Match has 1–12 Sides; each Side has 1–4 Players. Sides may differ in size (2v1 is allowed). Default is 1v1; common setups are 1v1, 1v1v1v1 and 2v2.
- A Match is X01 only. Practice games are a separate concept (see GLOSSARY).
- In Rule and Out Rule each support Straight, Double and Master from the start.
- The In Rule applies to the Side: once any Player of the Side meets it, the whole Side is in.
- Darts thrown before the Side meets the In Rule count as Darts with 0 points, including for the 3-Dart Average.
- No handicaps for now: every Side has the same Start score and rules.
- Match length is stored as Legs to win (and optionally Sets to win). Best of N must be odd and converts to ⌈N/2⌉. No draws.

## Throwing order

- The first Leg's Throwing order comes from a Bull-off or a random draw; there is no manual choice.
- Bull-off: each Side throws one Dart; Sides are ranked by closeness to the centre. Only tied Sides throw again among themselves. A Side with several Players picks one Player to throw.
- Each following Leg, the first Side moves to the back. This rotation continues across Set boundaries.
- Within a Side, Players alternate Visits. The Player who opens for the Side also rotates Leg by Leg, so no Player always throws the Side's first Visit (fairness for First 9).
- A Solo Match has no Bull-off; its only Side is always the Starter, and Hold/Break do not apply.

## Entering Darts

- Darts are entered one at a time; there is no Visit-total entry.
- Three ways to enter a Dart:
  - **Board input** (default): tapping a drawn board records value and exact position.
  - **Keypad input**: buttons for number and ring record the value only, with no position.
  - **Camera input**: records value and exact position.
- Heatmaps use only Darts that have a position.
- Camera input: each Dart is entered as soon as it is detected; the Player corrects a wrong one by tapping it. A Takeout starts the next Visit. No confirmation per Visit; the Match-winning Checkout is still confirmed.
- The camera setup is built into the app. The detection model lives in a self-contained `model/` folder of this repository and plugs in only through a versioned model contract (ADR-0002). The app works fully without it.
- Photo submission (users contributing board photos): not designed. Later, maybe; an open option only.
- The Checkout that wins the Match must be confirmed before the Match is finished, to catch mis-taps and misread darts.

## Undo, interruption, end

- Undo steps back one Dart at a time, across Legs and Sets, until the Match is finished. A finished Match is final.
- Undo during Afterplay takes back only Afterplay Darts.
- A stopped Match can be resumed until it is explicitly abandoned. Abandoned Matches count toward no statistics but stay in the Match history, marked as abandoned, and can be deleted.
- Bust: a busted Visit counts as three Darts thrown for the 3-Dart Average, however many Darts were actually thrown before it busted.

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
- Best Leg counts the Side's Darts in a Leg the Side won, so doubles Best Legs only compare with other doubles Legs.
- A Player's statistics come only from their own Darts. A Side's combined figures are shown in the Match but are nobody's personal statistics.
- Bed and Breakfast is labelled "Idiot" / "Idioten" in the German UI.
- Trebleless Visits are not tracked.
- Filters: time period, Match kind (Solo / standalone / Tournament, and which Tournament), Start score, Out Rule, opponent (head-to-head).

## Profiles and data

- A device holds any number of Profiles, with no password; a Profile is picked when setting up a Match.
- Deleting a Profile deletes its statistics.
- Export and import of all Profiles with their Matches, in an open table format that spreadsheets can read, for backup, moving devices and your own analysis. This is not sync.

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
- A big-screen display (a TV at the venue) is a Spectator using a different layout, not a separate role.
