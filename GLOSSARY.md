# ScoreMate

Darts scorer and tournament planner that works fully offline; online play goes through a self-hosted server.

## Playing a Match

**Match**:
A game of X01 played by one or more Sides to an agreed number of Legs (or Sets). The same concept whether played on its own or as part of a Tournament.
_Avoid_: Quickgame, Game, X01 game

**Solo Match**:
A Match with exactly one Side, played without an opponent.
_Avoid_: Training, Practice match

**Side**:
One or more Players who share a score in a Match and win Legs together.
_Avoid_: Team (at Match level), Seat

**Player**:
A person taking part in a Match. Every Dart is credited to the Player who threw it, even when the score belongs to their Side.
_Avoid_: User, Participant, Member

**Set**:
A group of Legs; the Side that wins the required number of Legs wins the Set.

**Leg**:
One run from the start score down to exactly zero; the Side that gets there first wins it.
_Avoid_: Game, Round

**Visit**:
Up to three Darts thrown in a row by one Player; it ends after the third Dart, a Bust or a Checkout.
_Avoid_: Turn, Round, Throw, Aufnahme

**Dart**:
One thrown dart: the value it scored and, when known, its exact position on the board.
_Avoid_: Throw, Hit, Wurf

**Miss**:
A Dart that scores nothing: off the board, bounced out, stuck in another dart, or not thrown. Still counts as a Dart.
_Avoid_: Bounce-out, Robin Hood, Zero

**Board input**:
Entering a Dart by tapping where it landed on a drawn board; records value and position. The default.
_Avoid_: Click input, Dartboard mode

**Keypad input**:
Entering a Dart with buttons for number and ring; records the value only.
_Avoid_: Calculator, Number pad, Manual input

**Camera input**:
Entering Darts by detecting them on the real board with a camera; records value and position. Branded AutoMate in the app.
_Avoid_: AutoMate (in specs), Auto-scoring, Vision

**Takeout**:
Pulling the Darts out of the board after a Visit; with Camera input it starts the next Visit.
_Avoid_: Clear, Board reset

**Undo**:
Taking back the most recent Dart; repeatable back across Legs and Sets until the Match is finished.
_Avoid_: Correction, Edit, Revert

**Rematch**:
A new Match with the same Sides and the same format, started right after a Match is finished; its first Leg's Throwing order follows on from the previous Match.
_Avoid_: Revenge, Return match, Revanche (the German UI label, not the term)

**Abandoned Match**:
A Match stopped for good before it was finished; it has no result and counts toward no statistics.
_Avoid_: Cancelled match, Aborted match

**Match history**:
All Matches of a Space, open, finished and abandoned, most recently played first.
_Avoid_: History (on its own), Game log, Archive, Recent games

## Practice games

**Practice game**:
Any darts game other than X01, such as Cricket, Around the Clock or Bob's 27; never a Match, never online, never in a Tournament.
_Avoid_: Training game, Mini-game, Game mode

## Format

**Start score**:
The score every Side begins each Leg on, such as 301, 501 or 701.
_Avoid_: X01 value, Game type

**Legs to win**:
How many Legs a Side needs to win the Match, or the Set when Sets are played.

**Sets to win**:
How many Sets a Side needs to win the Match; absent when the Match is played in Legs only.

**First to**:
A way of stating Legs or Sets to win directly: First to 3 means 3 to win.
_Avoid_: Race to

**Best of**:
A way of stating Legs or Sets to win as an odd maximum: Best of 5 means 3 to win. Never even, so there are no draws.

**In Rule**:
What the first scoring Dart of a Side in a Leg must hit: Straight (anything), Double, or Master. Darts before that score nothing.
_Avoid_: In mode, Start rule

**Out Rule**:
What the Checkout Dart must hit: Straight (anything), Double, or Master.
_Avoid_: Out mode, Finish mode, Single-Out

**Master**:
A Double or a Treble, as required by a Master In Rule or Out Rule.

## The Board

**Single**, **Double**, **Treble**:
The three rings of a number: once, twice or three times its value.
_Avoid_: Triple (in prose), Multiplier

**Bullseye**:
The centre of the board, worth 50; counts as a Double.
_Avoid_: Bull, Inner Bull, Double Bull

**Single Bull**:
The ring around the Bullseye, worth 25; counts as a Single.
_Avoid_: Bull, Outer Bull

## Scoring Rules

**Bust**:
A Visit that would take the Side below zero, to zero without meeting the Out Rule, or to a score that can no longer be finished under the Out Rule. The Visit ends, scores nothing, and the Side's score returns to what it was before the Visit.
_Avoid_: Overthrow, No score

**Checkout**:
The Visit that brings a Side's score to exactly zero while meeting the Out Rule, winning the Leg.
_Avoid_: Finish, Outshot

**Checkout route**:
A way to finish the remaining score with the Darts left in the Visit, such as T20 T20 Bullseye for 170; shown to the Side to throw.
_Avoid_: Checkout suggestion, Finish, Outshot, Way out

**Throwing order**:
The order in which the Sides take their Visits in a Leg. Set for the first Leg by Bull-off or random draw, or in a Rematch by the previous Match; each new Leg, the first Side moves to the back: A B C D, then B C D A.
_Avoid_: Turn order, Rotation

**Starter**:
The Side first in the Throwing order of a Leg.
_Avoid_: Throw (as in "the throw"), Anwurf, Leg starter

**Bull-off**:
One Dart per Side at the Bullseye before a Match; ranking the Sides by how close they landed sets the Throwing order of the first Leg. Tied Sides throw again.
_Avoid_: Throw for the bull, Ausbullen

**Hold**:
A Leg won by its Starter.
_Avoid_: Hold of throw

**Break**:
A Leg won by a Side that was not its Starter.
_Avoid_: Break of throw

## Result

**Standings**:
The final order of all Sides in a Match: by Sets won, then Legs won, then by Afterplay finishing order or, without Afterplay, by lowest remaining score in the final Leg. Sides still level share a place.
_Avoid_: Ranking, Placement, Table

**Afterplay**:
Optional play after the final Checkout of a Match with three or more Sides, in which the remaining Sides keep throwing to zero to settle their Standings. Counts for nothing else.
_Avoid_: Nachspiel, Playoff, Extra leg

## Tournaments

**Tournament**:
A competition of Entrants played as one or two Stages, made up of Matches between two Entrants each.
_Avoid_: Event, Cup, League

**Entrant**:
One Player, or a fixed group of Players, registered for a Tournament; plays as one Side in each of its Matches.
_Avoid_: Team, Participant, Competitor

**Stage**:
One phase of a Tournament with its own way of pairing Entrants: a Group stage or a Knockout stage.
_Avoid_: Phase, Round

**Group stage**:
A Stage in which Entrants are split into Groups and each plays every other Entrant of its Group once.
_Avoid_: Round robin, League phase

**Group**:
A set of Entrants within a Group stage who all play each other.
_Avoid_: Pool, Division

**Group table**:
The order of the Entrants within a Group, by points and then the tie-breakers.
_Avoid_: Standings (those belong to a single Match), Ranking, League table

**Knockout stage**:
A Stage in which each Match eliminates its loser, until one Entrant remains.
_Avoid_: KO phase, Bracket, Playoffs

**Knockout round**:
All Matches of a Knockout stage at the same distance from the final: Final, Semi-final, Quarter-final, and so on.
_Avoid_: Round (on its own), Level

**Seed**:
An Entrant's position in the Knockout stage draw; Seed 1 and Seed 2 can only meet in the Final.
_Avoid_: Ranking, Slot

**Bye**:
A free pass to the next Knockout round for a top Seed when the number of Entrants is not a power of two.
_Avoid_: Freilos, Walkover

**Third-place Match**:
An optional Match between the two losing semi-finalists.
_Avoid_: Bronze match, Small final

**Tie-break Leg**:
A single Leg played by Entrants still level in a Group table after head-to-head, when the tie decides who advances or their Seed; with three or more, Afterplay settles every place.
_Avoid_: Decider (that is the last Leg of a level Match), Shoot-out

**Walkover**:
A Tournament Match awarded to one Entrant without being played, because the other withdrew; it has no Legs and no statistics.
_Avoid_: Forfeit, Bye, Default win

**Board**:
A physical dartboard at the venue on which Tournament Matches are played; the next waiting Match goes to the next free Board.
_Avoid_: Station, Lane, Slot

## Statistics

**3-Dart Average**:
Points scored per three Darts thrown; a busted Visit adds no points and always counts as three Darts.
_Avoid_: Average (on its own), PPD, 3DA

**First 9 Average**:
The 3-Dart Average over a Player's own first nine Darts in each Leg.
_Avoid_: First nine, F9

**Checkout attempt**:
A Dart thrown while the remaining score could be finished with that one Dart under the Out Rule; credited to the Player who threw it.
_Avoid_: Double attempt, Darts at double

**Checkout rate**:
Checkouts divided by Checkout attempts.
_Avoid_: Double rate, Doubles percentage, Checkout percentage

**100+**, **140+**, **180**:
Visits scoring 100–139, 140–179, and exactly 180.
_Avoid_: Ton, Big ton, Ton 80, Maximum

**Highest Checkout**:
The highest points of any Checkout Visit.
_Avoid_: High finish, Big fish

**Best Leg**:
The fewest Darts a Player's Side needed to win a Leg.
_Avoid_: Shortest leg, Fastest leg

**Bed and Breakfast**:
A Visit of exactly Single 20, Single 5 and Single 1, in any order.
_Avoid_: Idiot (the German UI label, not the term), 26

## Playing online

**Online Match**:
A Match played through a server; its statistics belong to the Accounts on that server.
_Avoid_: Remote game, Multiplayer match

**Remote Match**:
An Online Match whose Sides throw at different Boards in different places.
_Avoid_: Webcam match, Distance match

**Operator**:
The person who runs a server: manages its Accounts and decides whether anyone may register or only those invited.
_Avoid_: Admin, Host, Owner

**Organizer**:
A person who creates and runs an online Tournament: draws, Walkovers, restarts and roles.
_Avoid_: Creator, Owner, Tournament admin

**Scorer**:
A person allowed to enter Darts for a Match in an online Tournament.
_Avoid_: Chalker, Editor, Referee

**Spectator**:
A person following an Online Match or Tournament without entering anything.
_Avoid_: Viewer, Watcher, Zuschauer

## Presentation

**Caller**:
The voice that announces each Visit's score and, when it can be finished, the remaining score; can be switched off.
_Avoid_: Announcer, Sounds, Ansage

**Sound pack**:
A set of Caller recordings. A default pack for German, English and Spanish ships with the app; a server may offer its own.
_Avoid_: Voice pack, Audio theme

**Skin pack**:
A server's own visual branding, such as a pub's logo or sponsors on the Match screen.
_Avoid_: Theme, Branding pack

## Identity

**Space**:
Where the app's content comes from: the offline Space on this device, or one server Space per server the user has an Account on. Content of different Spaces is never mixed.
_Avoid_: Location, Workspace, Environment, Mode

**Profile**:
A saved identity on one device; offline Matches and their statistics belong to it. Never linked to an Account.
_Avoid_: Local account, User

**Account**:
A username-and-password identity on one server; online Matches and their statistics belong to it. Never linked to a Profile.
_Avoid_: User, Login, Profile

**Guest**:
A Player with neither a Profile nor an Account; their Darts count in the Match but no statistics are kept for them.
_Avoid_: Anonymous, Gast
