# Spec Delta

## MODIFIED Requirements

### Requirement: Abandoning asks once

The ⋯ menu SHALL offer "Match abbrechen". Choosing it SHALL ask for confirmation in a dialog whose destructive button uses `error`. Confirming abandons the Match and returns to the tab page the Match was opened from: Play, or the Stats page. Cancelling changes nothing.

#### Scenario: Abandon confirmed

- **WHEN** "Match abbrechen" is chosen and confirmed
- **THEN** the Match is abandoned, Play is shown, and the Match is no longer among the open Matches

#### Scenario: Abandon cancelled

- **WHEN** "Match abbrechen" is chosen and the dialog is cancelled
- **THEN** the Match continues unchanged

#### Scenario: Abandoned after resuming from Stats

- **WHEN** an open Match was resumed from Paul's page on Stats and is abandoned
- **THEN** Paul's page is shown, with the Match marked "Abgebrochen"

### Requirement: Leaving and coming back

The back gesture on the Match screen SHALL return without a dialog to the tab page the Match was opened from: Play, or the Stats page. The Match stays open with every Dart saved, and resuming it SHALL show it exactly as it was left.

#### Scenario: Back mid-Visit

- **WHEN** the back gesture is used after Paul's first Dart of a Visit
- **THEN** Play shows the Match as the "Fortsetzen" card, and resuming it shows Paul to throw his second Dart

#### Scenario: Back to Stats

- **WHEN** an open Match was resumed from the Stats page and the back gesture is used
- **THEN** the Stats page is shown with Statistik selected, and the Match is still marked "Offen"

### Requirement: Leaving the summary

The summary SHALL end with "Revanche" (filled), a caption naming who starts the Rematch, and "Fertig" (text). "Fertig" SHALL return to the tab page the Match was opened from: Play, or the Stats page. The back gesture on the summary SHALL do the same as "Fertig". A Rematch SHALL return to the same tab page as the Match before it.

#### Scenario: Done

- **WHEN** "Fertig" is tapped
- **THEN** Play is shown and the finished Match is not among the open Matches

#### Scenario: Done after resuming from Stats

- **WHEN** a Match resumed from the Stats page is won and "Fertig" is tapped
- **THEN** the Stats page is shown, with the Match among the finished ones and counted in the figures

#### Scenario: Rematch started from Stats

- **WHEN** a Match resumed from the Stats page is won, "Revanche" is tapped, and the back gesture is used on the Rematch
- **THEN** the Stats page is shown
