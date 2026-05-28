## ADDED Requirements

### Requirement: Work order creation
The system SHALL allow users to create work orders with area, fault category, description, and attachments.

#### Scenario: Create work order from mini program
- **WHEN** reporter selects area, fault category, enters description, and uploads photos/videos
- **THEN** system creates a work order with status "pending dispatch" and generates unique work order number
#### Scenario: Create work order from admin console
- **WHEN** administrator creates a work order on behalf of a reporter
- **THEN** system creates the work order and records the administrator as creator

### Requirement: Work order lifecycle management
The system SHALL manage work orders through states: pending dispatch, dispatched, in progress, pending acceptance, completed, closed, rejected.

#### Scenario: Work order state transition
- **WHEN** work order moves from one state to another
- **THEN** system updates the state, records timestamp, and triggers notifications

#### Scenario: Invalid state transition
- **WHEN** user attempts an invalid state transition (e.g., from pending dispatch to completed)
- **THEN** system rejects the operation and displays error message

### Requirement: Work order viewing and filtering
The system SHALL support viewing and filtering work orders by multiple criteria.

#### Scenario: View all work orders
- **WHEN** administrator accesses work order list
- **THEN** system displays all work orders with key information (number, status, area, category, reporter, assigned personnel, creation time)

#### Scenario: Filter by status
- **WHEN** user filters work orders by status
- **THEN** system displays only work orders matching the selected status
#### Scenario: Filter by date range
- **WHEN** user filters work orders by date range
- **THEN** system displays only work orders created within the specified period

#### Scenario: Filter by area
- **WHEN** user filters work orders by area
- **THEN** system displays only work orders for the selected area

#### Scenario: Filter by fault category
- **WHEN** user filters work orders by fault category
- **THEN** system displays only work orders of the selected category

#### Scenario: Search by keyword
- **WHEN** user searches work orders by keyword
- **THEN** system returns work orders matching the keyword in work order number, description, or reporter name

### Requirement: Work order detail viewing
The system SHALL display complete work order information including all history and attachments.

#### Scenario: View work order details
- **WHEN** user clicks on a work order
- **THEN** system displays full details including reporter info, area, category, description, photos/videos, assigned personnel, status history, comments, and acceptance information

### Requirement: Work order modification
The system SHALL allow authorized users to modify work order information before dispatch.

#### Scenario: Modify pending work order
- **WHEN** administrator modifies a work order in "pending dispatch" status
- **THEN** system updates the work order information and records the modification

#### Scenario: Prevent modification after dispatch
- **WHEN** user attempts to modify a work order after dispatch
- **THEN** system prevents modification of core fields (area, category, description) and only allows adding comments

### Requirement: Work order cancellation
The system SHALL allow reporters to cancel work orders before dispatch.

#### Scenario: Cancel pending work order
- **WHEN** reporter cancels a work order in "pending dispatch" status with cancellation reason
- **THEN** system marks the work order as "closed" and records the cancellation reason

#### Scenario: Prevent cancellation after dispatch
- **WHEN** reporter attempts to cancel a dispatched work order
- **THEN** system prevents cancellation and prompts to contact administrator

### Requirement: Work order timeout tracking
The system SHALL track work order processing time and identify overdue work orders.

#### Scenario: Calculate work order age
- **WHEN** system displays work order list
- **THEN** system shows elapsed time since creation for each work order

#### Scenario: Highlight overdue work orders
- **WHEN** work order exceeds configured time limit for current status
- **THEN** system highlights the work order in red and marks it as overdue

### Requirement: Work order comments
The system SHALL support adding comments to work orders by authorized users.

#### Scenario: Add comment
- **WHEN** user adds a comment to a work order
- **THEN** system appends the comment with timestamp and commenter name

### Requirement: Work order export
The system SHALL support exporting work order data.

#### Scenario: Export filtered work orders
- **WHEN** administrator exports work orders with current filters applied
- **THEN** system generates Excel file with all work order details matching the filters
