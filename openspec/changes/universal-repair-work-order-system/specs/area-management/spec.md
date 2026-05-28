## ADDED Requirements

### Requirement: Area hierarchy management
The system SHALL support multi-level area hierarchy (building, floor, room, public area).

#### Scenario: Create building
- **WHEN** administrator creates a building with name and address
- **THEN** system creates the building as a top-level area

## Scenario: Create floor
- **WHEN** administrator creates a floor under a building
- **THEN** system creates the floor and associates it with the parent building

#### Scenario: Create room
- **WHEN** administrator creates a room under a floor with room number and type
- **THEN** system creates the room and associates it with the parent floor

#### Scenario: Create public area
- **WHEN** administrator creates a public area (e.g., parking lot, garden) with location description
- **THEN** system creates the public area and makes it available for work order location selection

### Requirement: Area information management
The system SHALL support detailed area information including contact person and notes.

#### Scenario: Add area contact
- **WHEN** administrator assigns a contact person to an area
- **THEN** system associates the contact with the area for reference during repairs

#### Scenario: Add area notes
- **WHEN** administrator adds notes to an area (e.g., access instructions, special requirements)
- **THEN** system stores the notes and displays them when creating work orders for that area

### Requirement: Area search and filtering
The system SHALL support searching and filtering areas by multiple criteria.

#### Scenario: Search by keyword
- **WHEN** user searches areas by keyword
- **THEN** system returns all areas matching the keyword in name or description

#### Scenario: Filter by building
- **WHEN** user filters areas by building
- **THEN** system displays only areas within the selected building

### Requirement: Area status management
The system SHALL support marking areas as active or inactive.

#### Scenario: Deactivate area
- **WHEN** administrator deactivates an area (e.g., under renovation)
- **THEN** system marks the area as inactive and prevents new work order creation for that area

#### Scenario: Reactivate area
- **WHEN** administrator reactivates an area
- **THEN** system makes the area available for new work order creation
