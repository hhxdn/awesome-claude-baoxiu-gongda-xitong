## ADDED Requirements

### Requirement: Reporter acceptance
The system SHALL allow reporters to accept or reject completed repairs.

#### Scenario: Accept repair
- **WHEN** reporter views completed work order and confirms repair is satisfactory
- **THEN** system updates work order status to "completed" and records acceptance time

#### Scenario: Reject repair
- **WHEN** reporter rejects completed repair with rejection reason and description
- **THEN** system returns work order to "in progress" status, notifies maintenance person, and records rejection details

### Requirement: Administrator acceptance
The system SHALL allow administrators to perform acceptance on behalf of reporters.

#### Scenario: Admin acceptance
- **WHEN** administrator performs acceptance for a completed work order
- **THEN** system updates work order status to "completed", records administrator as acceptor, and notifies reporter

### Requirement: Automatic acceptance
The system SHALL automatically accept work orders if no action is taken within configured time period.

#### Scenario: Auto-accept after timeout
- **WHEN** work order remains in "pending acceptance" status beyond configured auto-accept period
- **THEN** system automatically updates status to "completed" and records as auto-accepted

### Requirement: Satisfaction evaluation
The system SHALL allow reporters to rate and comment on repair service quality.

#### Scenario: Submit evaluation
- **WHEN** reporter submits satisfaction rating (1-5 stars) and optional comments
- **THEN** system records the evaluation and associates it with the work order and maintenance person

#### Scenario: View evaluation
- **WHEN** administrator or maintenance person views work order with evaluation
- **THEN** system displays the rating and comments

### Requirement: Evaluation dimensions
The system SHALL support multi-dimensional evaluation of repair service.

#### Scenario: Multi-criteria rating
- **WHEN** reporter evaluates repair with multiple criteria (timeliness, quality, attitude)
- **THEN** system records ratings for each dimension

### Requirement: Evaluation statistics
The system SHALL aggregate evaluation data for performance analysis.

#### Scenario: View personnel evaluation summary
- **WHEN** administrator views maintenance person's evaluation summary
- **THEN** system displays average rating, total evaluations, and rating distribution

#### Scenario: View team evaluation summary
- **WHEN** administrator views maintenance team's evaluation summary
- **THEN** system displays team average rating and individual member ratings

### Requirement: Anonymous evaluation
The system SHALL support anonymous evaluation to encourage honest feedback.

#### Scenario: Submit anonymous evaluation
- **WHEN** reporter chooses to submit evaluation anonymously
- **THEN** system records the evaluation without revealing reporter identity to maintenance personnel

### Requirement: Evaluation reminder
The system SHALL remind reporters to complete evaluation after acceptance.

#### Scenario: Evaluation reminder
- **WHEN** reporter accepts work order but does not submit evaluation
- **THEN** system sends reminder notification after configured delay period
