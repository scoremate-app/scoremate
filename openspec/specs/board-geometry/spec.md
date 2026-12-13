# board-geometry Specification

## Purpose

Defines the regulation dartboard as integer data and the one rule that turns a position on it into a Dart, so every input and every platform decides the value of a position identically (ADR-0005).

## Requirements

### Requirement: Positions are integer coordinates on a regulation board

A position SHALL be a pair of whole numbers in tenths of a millimetre on a regulation board:

- the origin is the centre of the Bullseye
- x points right and y points up, towards the 20

A position with either coordinate beyond ±10000 (one metre) SHALL be invalid.

#### Scenario: Centre of the board

- **WHEN** the position (0, 0) is given
- **THEN** it is a valid position at the centre of the Bullseye

#### Scenario: Too far away

- **WHEN** the position (0, 10001) is given
- **THEN** it is invalid

### Requirement: Rings by distance from the centre

The ring of a position SHALL follow from its distance r from the centre:

| Distance r | Ring |
|---|---|
| r ≤ 6.35 mm | Bullseye |
| r ≤ 15.9 mm | Single Bull |
| r ≤ 99.0 mm | inner Single |
| r ≤ 107.0 mm | Treble |
| r ≤ 162.0 mm | outer Single |
| r ≤ 170.0 mm | Double |
| r > 170.0 mm | Miss |

A position exactly on a ring boundary SHALL belong to the inner ring. These distances SHALL be compared exactly, without rounding.

#### Scenario: Bullseye edge

- **WHEN** the value of (0, 63) is asked, which is 6.3 mm from the centre
- **THEN** it is the Bullseye

#### Scenario: Just outside the Bullseye

- **WHEN** the value of (0, 64) is asked, which is 6.4 mm from the centre
- **THEN** it is the Single Bull

#### Scenario: On the outer Treble wire

- **WHEN** the value of (0, 1070) is asked, which is exactly 107.0 mm from the centre
- **THEN** it is Treble 20

#### Scenario: Beyond the Double ring

- **WHEN** the value of (0, 1701) is asked
- **THEN** it is a Miss

### Requirement: Segments in board order

Outside the Single Bull, the number of a position SHALL follow from its direction from the centre. The 20 segments are 18° wide, with the 20 centred straight up. Going clockwise from the 20, they run 20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5. A position exactly on a segment wire SHALL belong to the segment clockwise of that wire.

#### Scenario: The four directions

- **WHEN** the values of (0, 1030), (1030, 0), (0, -1030) and (-1030, 0) are asked
- **THEN** they are Treble 20, Treble 6, Treble 3 and Treble 11

#### Scenario: Either side of a wire

- **WHEN** the values of two positions in the Double ring are asked, one just counterclockwise and one just clockwise of the wire between 20 and 1
- **THEN** the first is Double 20 and the second is Double 1

### Requirement: One rule decides the value of a position

There SHALL be exactly one rule that turns a position into a Dart (Miss, Single, Double or Treble of a number, Single Bull or Bullseye). It SHALL use whole numbers only. For the same position, it SHALL give the same Dart on every platform the rules run on.

#### Scenario: Same answer everywhere

- **WHEN** the same set of positions, including positions within one tenth of a millimetre of wires, is decided on JVM, JavaScript, WebAssembly and iOS
- **THEN** every platform gives the same Dart for every position

### Requirement: The board data is available to clients

The ring diameters, the segment boundaries and the segment order SHALL be available to clients. A client can then draw its board from the same data that decides values.

#### Scenario: Drawing from the table

- **WHEN** a client reads the board data
- **THEN** it gets the six ring diameters, the 20 segment boundary directions and the segment order used by the value rule
