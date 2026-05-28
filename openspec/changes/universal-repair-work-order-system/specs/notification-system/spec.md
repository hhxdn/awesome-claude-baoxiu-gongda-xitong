## ADDED Requirements

### Requirement: Notification configuration
The system SHALL allow administrators to configure notification rules for different events.

#### Scenario: Configure event notifications
- **WHEN** administrator enables/disables notifications for specific events (new work order, dispatch, completion, timeout)
- **THEN** system updates notification rules and applies them to future events

#### Scenario: Configure notification channels
- **WHEN** administrator selects notification channels (WeChat, in-app message) for each event type
- **THEN** system sends notifications through selected channels when events occur

### Requirement: WeChat notification
The system SHALL send notifications via WeChat template messages.

#### Scenario: Send WeChat notification
- **WHEN** notification event occurs and WeChat channel is enabled
- **THEN** system sends WeChat template message to relevant users' WeChat accounts

#### Scenario: WeChat notification failure handling
- **WHEN** WeChat notification fails to send
- **THEN** system logs the failure and falls back to in-app notification

### Requirement: In-app notification
The system SHALL provide in-app message notifications.

#### Scenario: Send in-app notification
- **WHEN** notification event occurs
- **THEN** system creates in-app message and displays notification badge in user's mini program or admin console

#### Scenario: View in-app notifications
- **WHEN** user opens notification center
- **THEN** system displays all unread and recent read notifications with timestamps

#### Scenario: Mark notification as read
- **WHEN** user views a notification
- **THEN** system marks the notification as read and removes notification badge

### Requirement: New work order notification
The system SHALL notify administrators when new work orders are created.

#### Scenario: New work order alert
- **WHEN** reporter submits a new work order
- **THEN** system sends notification to all administrators with work order details

### Requirement: Dispatch notification
The system SHALL notify maintenance personnel when work orders are assigned to them.

#### Scenario: Assignment notification
- **WHEN** work order is dispatched to maintenance person
- **THEN** system sends notification with work order number, location, fault category, and description

### Requirement: Status change notification
The system SHALL notify relevant users when work order status changes.

#### Scenario: Completion notification to reporter
- **WHEN** maintenance person marks work order as completed
- **THEN** system sends notification to reporter requesting acceptance

#### Scenario: Acceptance notification to maintenance person
- **WHEN** reporter accepts or rejects work order
- **THEN** system sends notification to maintenance person with acceptance result

### Requirement: Timeout notification
The system SHALL send alerts when work orders exceed time limits.

#### Scenario: Dispatch timeout alert
- **WHEN** work order is not dispatched within configured time limit
- **THEN** system sends alert to administrators

#### Scenario: Completion timeout alert
- **WHEN** work order is not completed within configured time limit
- **THEN** system sends alert to assigned maintenance person and administrators

### Requirement: Batch notification
The system SHALL support sending batch notifications efficiently.

#### Scenario: Batch dispatch notification
- **WHEN** multiple work orders are assigned to same person
- **THEN** system sends single notification with list of all assigned work orders

### Requirement: Notification history
The system SHALL maintain history of all sent notifications.

#### Scenario: View notification log
- **WHEN** administrator views notification history
- **THEN** system displays all sent notifications with recipient, channel, status, and timestamp

### Requirement: Notification preferences
The system SHALL allow users to customize their notification preferences.

#### Scenario: Set notification preferences
- **WHEN** user configures which event types they want to receive notifications for
- **THEN** system respects user preferences and only sends notifications for enabled event types

#### Scenario: Set quiet hours
- **WHEN** user sets quiet hours during which they don't want notifications
- **THEN** system queues notifications during quiet hours and delivers them after the period ends
