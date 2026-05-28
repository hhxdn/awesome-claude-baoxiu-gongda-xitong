## ADDED Requirements

### Requirement: Manual dispatch
The system SHALL allow administrators to manually assign work orders to maintenance personnel or teams.

#### Scenario: Dispatch to individual
- **WHEN** administrator selects a work order and assigns it to a specific maintenance person
- **THEN** system updates work order status to "dispatched", records assignment, and notifies the assigned person

#### Scenario: Dispatch to team
- **WHEN** administrator assigns a work order to a maintenance team
- **THEN** system updates work order status to "dispatched", records team assignment, and notifies all team members

#### Scenario: Add dispatch notes
- **WHEN** administrator adds notes during dispatch (e.g., priority, special instructions)
- **THEN** system stores the notes and displays them to the assigned personnel

### Requirement: Intelligent dispatch
The system SHALL support automatic work order assignment based on configurable rules.

#### Scenario: Auto-dispatch by area
- **WHEN** intelligent dispatch is enabled and work order is created
- **THEN** system automatically assigns to personnel responsible for that area

#### Scenario: Auto-dispatch by workload
- **WHEN** intelligent dispatch considers workload and multiple personnel are available
- **THEN** system assigns to the person with the lowest current workload

#### Scenario: Auto-dispatch by availability
- **WHEN** intelligent dispatch checks personnel availability
- **THEN** system only assigns to personnel marked as available/on-duty

### Requirement: Dispatch reassignment
The system SHALL allow administrators to reassign work orders to different personnel.

#### Scenario: Reassign work order
- **WHEN** administrator reassigns a work order to a different person with reassignment reason
- **THEN** system updates assignment, notifies both old and new assignees, and records the reassignment history

### Requirement: Dispatch suspension
The system SHALL allow administrators to suspend work orders temporarily.

#### Scenario: Suspend work order
- **WHEN** administrator suspends a work order with suspension reason (e.g., waiting for parts)
- **THEN** system marks work order as "suspended", stops timeout tracking, and notifies assigned personnel

#### Scenario: Resume work order
- **WHEN** administrator resumes a suspended work order
- **THEN** system restores previous status, resumes timeout tracking, and notifies assigned personnel

### Requirement: Dispatch closure
The system SHALL allow administrators to close work orders without completion.

#### Scenario: Close work order
- **WHEN** administrator closes a work order with closure reason (e.g., duplicate, invalid request)
- **THEN** system marks work order as "closed", records closure reason, and notifies reporter

### Requirement: Dispatch history tracking
The system SHALL record all dispatch operations with full audit trail.

#### Scenario: View dispatch history
- **WHEN** user views work order dispatch history
- **THEN** system displays all dispatch operations (initial assignment, reassignments, suspensions) with timestamps and operators

### Requirement: Batch dispatch
The system SHALL support dispatching multiple work orders simultaneously.

#### Scenario: Batch assign to personnel
- **WHEN** administrator selects multiple work orders and assigns them to one person
- **THEN** system updates all selected work orders and sends single notification with work order list

### Requirement: Dispatch timeout alerts
The system SHALL alert administrators when work orders are not dispatched within configured time limit.

#### Scenario: Undispatched timeout alert
- **WHEN** work order remains in "pending dispatch" status beyond configured time limit
- **THEN** system sends alert to administrators and highlights the work order
