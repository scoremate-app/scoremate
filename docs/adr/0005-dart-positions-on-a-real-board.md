# Dart positions are stored on a real board, and the core alone turns a position into a value

A Dart's position is stored as integer coordinates on a regulation dartboard, never as a spot on a screen:

- **Unit and axes.** Tenths of a millimetre, with the origin at the centre of the Bullseye, x pointing right and y pointing up (towards the 20).
- **One function decides the value.** The core has exactly one function that turns a position into a value (number and ring). It uses a fixed table of integers:
  - the ring diameters, compared with the squared distance from the centre;
  - the 20 segment boundaries as integer direction vectors, compared by the sign of a cross product.
  
  No trigonometry and no floating point are involved, so every platform decides every point identically (R22).
- **Every input derives the value through it.** Board input, and later Camera input, never decide the value with their own geometry. They compute a position, ask the core for its value, and send both.
- **The core rejects a mismatch.** A Dart whose position does not give its value is rejected. Because every input derives the value through the same function, a rejection always means a bug.
- **Converting is the app's job.** Board input draws a stylised board with widened rings. The app converts each tap to the matching real-board position, using floating point if it likes. The core only ever receives integers.

We chose this over storing screen or stylised-board positions for three reasons:

- Heatmaps must combine Board input and Camera input. Camera input sees a real board, so both must use real-board coordinates.
- Positions are permanent data: a coordinate system chosen now cannot be changed later without converting every stored Dart.
- With one function deciding values, a stored position and its value can never disagree. Without it, the app's drawing code and the core's rules could each place a Dart on a wire differently.

## Considered options

- **Store the tap on the stylised board.** Rejected: the widened rings would distort every heatmap, and Camera input would need a second coordinate system.
- **Each input decides the value itself, and the core only stores the position.** Rejected: two geometries would disagree on the wires, and nothing would catch it.
- **Convert stylised to real positions in the core.** Rejected: the conversion is drawing logic, and doing it in integer arithmetic in the core buys nothing, because the result is checked by the core anyway.

## Consequences

- The app draws the board from the core's boundary table, so the segment a player sees is the segment the core decides, except exactly on a wire.
- After rounding a converted tap to whole tenths of a millimetre, the app checks it against the drawn segment and ring. If rounding pushed it over a wire, the app moves it back by one unit towards the middle of the tapped area. The value still comes from the core.
- A Miss always has a position outside the scoring area. For a bounce-out, or a Dart not thrown, the player taps beside the board. That the spot is made up is accepted, and Misses count in heatmaps.
- Keypad input records no position. Such a Dart carries its value only, and the core checks only that the value exists.
- Changing the board table changes the value of existing positions. It would therefore be a new decision, and stored Matches would have to be checked against it.
- How the GDO X import treats old Darts whose converted position does not give the stored value is decided in the import spec.
