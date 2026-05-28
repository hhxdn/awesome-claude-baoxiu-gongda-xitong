## ADDED Requirements

### Requirement: Work order acceptance
The system SHALL allow maintenance personnel to accept assigned work orders.

#### Scenario: Accept work order
- **WHEN** maintenance person views assigned work order and clicks accept
- **THEN** system updates work order status to "accepted" and records acceptance time

#### Scenario: Reject work order
- **WHEN** maintenance person rejects a work order with rejection reason
- **THEN** system returns work order to "pending dispatch" status, notifies administrator, and records rejection reason

### Requirement: Start repair
The system SHALL allow maintenance personnel to mark when repair work begins.

#### Scenario: Start repair
- **WHEN** maintenance person arrives at location and starts repair
- **THEN** system updates work order status to "in progress" and records start time

### Requirement: Repair progress updates
The system SHALL allow maintenance personnel to update repair progress and add notes.
#### Scenario: Add progress note
- **WHEN** maintenance person adds a progress note during repair
- **THEN** system appends the note with timestamp to work order history

#### Scenario: Upload progress photos
- **WHEN** maintenance person uploads photos during repair
- **THEN** system attaches photos to work order and displays them in work order details

### Requirement: Complete repair
The system SHALL allow maintenance personnel to mark repair as completed.

#### Scenario: Submit completion
- **WHEN** maintenance person completes repair, adds completion notes, and uploads completion photos
- **THEN** system updates work order status to "pending acceptance", records completion time, and notifies reporter

### Requirement: Request additional support
The system SHALL allow maintenance personnel to request help or escalate issues.

#### Scenario: Request support
- **WHEN** maintenance person encounters issue requiring additional support and submits support request
- **THEN** system notifies administrator and marks work order as requiring attention

### Requirement: Offline operation support
The system SHALL support offline operation for maintenance personnel in areas with poor network connectivity.

#### Scenario: Offline status update
- **WHEN** maintenance person updates work order status while offline
- **THEN** system caches the update locally and syncs when network connection is restored

#### Scenario: Offline photo upload
- **WHEN** maintenance person takes photos while offline
- **THEN** system stores photos locally and uploads when network connection is restored

### Requirement: Personal work order list
The system SHALL provide maintenance personnel with a list of their assigned work orders.
#### Scenario: View assigned work orders
- **WHEN** maintenance person opens mini program
- **THEN** system displays all work orders assigned to them, sorted by priority and creation time

#### Scenario: Filter personal work orders
- **WHEN** maintenance person filters work orders by status
- **THEN** system displays only work orders matching the selected status

### Requirement: Work order navigation
The system SHALL provide location information to help maintenance personnel find repair locations.

#### Scenario: View location details
- **WHEN** maintenance person views work order location information
- **THEN** system displays building, floor, room number, and any location notes

### Requirement: Repair time tracking
The system SHALL automatically track time spent on each repair.

#### Scenario: Calculate repair duration
- **WHEN** maintenance person completes a work order
- **THEN** system calculates duration from start time to completion time and records it
