## ADDED Requirements

### Requirement: Organization structure management
The system SHALL support hierarchical organization structure with departments and sub-departments.

#### Scenario: Create department
- **WHEN** administrator creates a new department with name and parent department
- **THEN** system creates the department and displays it in the organization tree

#### Scenario: Modify department
- **WHEN** administrator updates department information
- **THEN** system updates the department and maintains the hierarchy relationships

#### Scenario: Delete department
- **WHEN** administrator deletes a department with no sub-departments and no assigned personnel
- **THEN** system removes the department from the organization tree

### Requirement: Personnel management
The system SHALL support adding, modifying, and removing personnel with department assignments.

#### Scenario: Add personnel
- **WHEN** administrator adds a new user with name, phone, department, and role
- **THEN** system creates the user account and assigns to the specified department

#### Scenario: Transfer personnel
- **WHEN** administrator changes a user's department assignment
- **THEN** system updates the user's department and maintains work order history

#### Scenario: Deactivate personnel
- **WHEN** administrator deactivates a user account
- **THEN** system marks the account as inactive and prevents login while preserving historical data

### Requirement: Maintenance team management
The system SHALL support creating and managing maintenance teams with assigned personnel.

#### Scenario: Create maintenance team
- **WHEN** administrator creates a team with name, team leader, and members
- **THEN** system creates the team and associates all members

#### Scenario: Assign team members
- **WHEN** administrator adds or removes team members
- **THEN** system updates team membership and reflects changes in dispatch options

### Requirement: Role and permission management
The system SHALL support role-based access control with customizable permissions.

#### Scenario: Create role
- **WHEN** administrator creates a role with specific permissions
- **THEN** system creates the role and makes it available for user assignment

#### Scenario: Assign role to user
- **WHEN** administrator assigns a role to a user
- **THEN** system grants the user all permissions associated with that role

#### Scenario: Permission enforcement
- **WHEN** user attempts to access a function without required permission
- **THEN** system denies access and displays permission error message
