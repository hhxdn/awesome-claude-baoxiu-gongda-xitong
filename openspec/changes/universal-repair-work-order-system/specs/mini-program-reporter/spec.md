## ADDED Requirements

### Requirement: Submit repair request
The system SHALL allow reporters to submit repair requests via mini program.

#### Scenario: Create repair request
- **WHEN** reporter selects area, fault category, enters description, and uploads photos/videos
- **THEN** system creates work order and displays confirmation with work order number

#### Scenario: Quick repeat request
- **WHEN** reporter selects a previous work order and clicks "report again"
- **THEN** system pre-fills area and category from previous request for quick submission

### Requirement: Upload attachments
The system SHALL support uploading photos and videos as attachments.

#### Scenario: Upload photos
- **WHEN** reporter selects photos from device or takes new photos
- **THEN** system uploads photos and displays thumbnails with upload progress

## Scenario: Upload videos
- **WHEN** reporter selects video from device or records new video
- **THEN** system uploads video with size limit validation and displays upload progress

#### Scenario: Remove attachment
- **WHEN** reporter removes an uploaded attachment before submission
- **THEN** system deletes the attachment from upload queue

### Requirement: View my work orders
The system SHALL allow reporters to view all their submitted work orders.

#### Scenario: View work order list
- **WHEN** reporter opens "My Work Orders" page
- **THEN** system displays all work orders submitted by the reporter with status, creation time, and brief description

#### Scenario: Filter by status
- **WHEN** reporter filters work orders by status
- **THEN** system displays only work orders matching the selected status

### Requirement: View work order details
The system SHALL allow reporters to view detailed information of their work orders.

#### Scenario: View details
- **WHEN** reporter clicks on a work order
- **THEN** system displays full details including area, category, description, attachments, assigned personnel, status history, and current status

#### Scenario: View progress updates
- **WHEN** reporter views work order with progress updates from maintenance person
- **THEN** system displays all progress notes and photos added by maintenance person

### Requirement: Work order acceptance
The system SHALL allow reporters to accept or reject completed repairs.

#### Scenario: Accept repair
- **WHEN** reporter views completed work order and clicks accept
- **THEN** system updates work order status to completed and prompts for evaluation

#### Scenario: Reject repair
- **WHEN** reporter clicks reject and enters rejection reason
- **THEN** system returns work order to maintenance person with rejection details

### Requirement: Submit evaluation
The system SHALL allow reporters to evaluate repair service quality.

#### Scenario: Rate service
- **WHEN** reporter submits satisfaction rating (1-5 stars) and optional comments
- **THEN** system records evaluation and displays thank you message

#### Scenario: Skip evaluation
- **WHEN** reporter chooses to skip evaluation
- **THEN** system allows skipping and may send reminder later

### Requirement: Receive notifications
The system SHALL notify reporters of work order status changes.

#### Scenario: Dispatch notification
- **WHEN** work order is dispatched to maintenance person
- **THEN** system sends notification to reporter with assigned personnel information

#### Scenario: Completion notification
- **WHEN** maintenance person completes repair
- **THEN** system sends notification to reporter requesting acceptance

### Requirement: Cancel work order
The system SHALL allow reporters to cancel pending work orders.

#### Scenario: Cancel request
- **WHEN** reporter cancels a pending work order with cancellation reason
- **THEN** system marks work order as closed and records cancellation reason

### Requirement: Contact support
The system SHALL provide contact information for reporters to reach support.

#### Scenario: View contact info
- **WHEN** reporter clicks "Contact Us" or help button
- **THEN** system displays support phone number, email, and service hours

### Requirement: User profile
The system SHALL allow reporters to view and update their profile information.

#### Scenario: View profile
- **WHEN** reporter opens profile page
- **THEN** system displays user's name, phone, department, and work order statistics

#### Scenario: Update contact info
- **WHEN** reporter updates phone number or other contact information
- **THEN** system validates and saves the updated information

### Requirement: Notification settings
The system SHALL allow reporters to configure notification preferences.

#### Scenario: Toggle notifications
- **WHEN** reporter enables/disables specific notification types
- **THEN** system updates preferences and respects settings for future notifications

### Requirement: Search work orders
The system SHALL allow reporters to search their work orders.

#### Scenario: Search by keyword
- **WHEN** reporter enters search keyword
- **THEN** system returns work orders matching the keyword in work order number or description
