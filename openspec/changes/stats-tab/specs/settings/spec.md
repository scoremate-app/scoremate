# Spec Delta

## MODIFIED Requirements

### Requirement: Opening and leaving Settings

The gear at the top right of every tab page (tab-navigation) SHALL open Settings directly, without a menu in between. The gear SHALL have a spoken name for screen readers. The back arrow and the back gesture SHALL return to the tab page the gear was tapped on. Settings SHALL show no tabs.

#### Scenario: Open and back

- **WHEN** the gear on Play is tapped and then the back gesture is used
- **THEN** Settings is shown, and then Play again

#### Scenario: From Stats

- **WHEN** the gear on the Stats page is tapped and then the back arrow
- **THEN** Settings is shown without tabs, and then the Stats page with Statistik selected
