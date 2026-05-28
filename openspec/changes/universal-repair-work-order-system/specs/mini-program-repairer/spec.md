## ADDED Requirements

### Requirement: View assigned work orders
The system SHALL display all work orders assigned to the maintenance person.

#### Scenario: View work order list
- **WHEN** maintenance person opens mini program
- **THEN** system displays all assigned work orders sorted by priority and creation time with status indicators

#### Scenario: Filter by status
- **WHEN** maintenance person filters work orders by status (pending, in progress, completed)
- **THEN** system displays only work orders matching the selected status

### Requirement: View work order details
The system SHALL display complete work order information to maintenance personnel.

#### Scenario: View details
- **WHEN** maintenance person clicks on a work order
- **THEN** system displays area, fault category, description, reporter contact, attachments, and location details

#### Scenario: View location information
- **WHEN** maintenance person views work order location
- **THEN** system displays building, floor, room number, and any special access instructions

### Requirement: Accept work order
The system SHALL allow maintenance personnel to accept or reject assigned work orders.

#### Scenario: Accept assignment
- **WHEN** maintenance person clicks accept on assigned work order
- **THEN** system updates status to accepted and records acceptance time

#### Scenario: Reject assignment
- **WHEN** maintenance person rejects work order with rejection reason
- **THEN** system returns work order to pending dispatch and notifies administrator

### Requirement: Start repair
The system SHALL allow maintenance personnel to mark when repair work begins.
#### Scenario: Start work
- **WHEN** maintenance person arrives at location and clicks "Start Repair"
- **THEN** system updates status to in progress and records start time

### Requirement: Update progress
The system SHALL allow maintenance personnel to add progress updates during repair.

#### Scenario: Add progress note
- **WHEN** maintenance person enters progress note and submits
- **THEN** system appends note to work order history with timestamp

#### Scenario: Upload progress photos
- **WHEN** maintenance person takes and uploads photos during repair
- **THEN** system attaches photos to work order

### Requirement: Complete repair
The system SHALL allow maintenance personnel to mark repair as completed.

#### Scenario: Submit completion
- **WHEN** maintenance person enters completion notes, uploads completion photos, and clicks "Complete"
- **THEN** system updates status to pending acceptance, records completion time, and notifies reporter

### Requirement: Request support
The system SHALL allow maintenance personnel to request additional help.

#### Scenario: Request assistance
- **WHEN** maintenance person encounters issue requiring support and submits support request with description
- **THEN** system notifies administrator and marks work order as requiring attention

### Requirement: View personal statistics
The system SHALL display work statistics for maintenance personnel.

#### Scenario: View work summary
- **WHEN** maintenance person opens statistics page
- **THEN** system displays total completed work orders, average completion time, satisfaction rating, and current pending count

#### Scenario: View work history
- **WHEN** maintenance person views work history
- **THEN** system displays all completed work orders with dates and evaluations

### Requirement: Receive notifications
The system SHALL notify maintenance personnel of work order assignments and updates.

#### Scenario: New assignment notification
- **WHEN** work order is assigned to maintenance person
- **THEN** system sends notification with work order details

#### Scenario: Timeout alert
- **WHEN** assigned work order approaches or exceeds time limit
- **THEN** system sends alert notification

#### Scenario: Rejection notification
- **WHEN** reporter rejects completed repair
- **THEN** system sends notification with rejection reason

### Requirement: Offline operation
The system SHALL support offline operation in areas with poor connectivity.

#### Scenario: Offline status update
- **WHEN** maintenance person updates work order status while offline
- **THEN** system caches update locally and displays offline indicator

#### Scenario: Sync when online
- **WHEN** device reconnects to network
- **THEN** system automatically syncs all cached updates and displays sync confirmation

#### Scenario: Offline photo capture
- **WHEN** maintenance person takes photos while offline
- **THEN** system stores photos locally and uploads when connection is restored

### Requirement: Contact reporter
The system SHALL provide reporter contact information for communication.

#### Scenario: View reporter contact
- **WHEN** maintenance person views work order details
- **THEN** system displays reporter's name and phone number with click-to-call option

### Requirement: Update availability status
The system SHALL allow maintenance personnel to set their availability status.

#### Scenario: Set status
- **WHEN** maintenance person sets status to available, busy, or off-duty
- **THEN** system updates availability and affects intelligent dispatch assignments

### Requirement: View notification history
The system SHALL maintain history of notifications for maintenance personnel.

#### Scenario: View notifications
- **WHEN** maintenance person opens notification center
- **THEN** system displays all notifications with read/unread status and timestamps
