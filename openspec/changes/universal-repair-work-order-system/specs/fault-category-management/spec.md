## ADDED Requirements

### Requirement: Fault category configuration
The system SHALL support creating and managing fault categories with hierarchical structure.

#### Scenario: Create fault category
- **WHEN** administrator creates a fault category with name and optional parent category
- **THEN** system creates the category and displays it in the category tree

#### Scenario: Create subcategory
- **WHEN** administrator creates a subcategory under an existing category
- **THEN** system creates the subcategory and maintains the parent-child relationship

#### Scenario: Modify category
- **WHEN** administrator updates category name or description
- **THEN** system updates the category information

#### Scenario: Delete category
- **WHEN** administrator deletes a category with no subcategories and no associated work orders
- **THEN** system removes the category

### Requirement: Predefined category templates
The system SHALL provide common fault category templates for quick setup.

#### Scenario: Apply category template
- **WHEN** administrator selects a predefined template (e.g., office building, school, hospital)
- **THEN** system creates all categories from the template

### Requirement: Category sorting and display
The system SHALL support custom sorting order for fault categories.

#### Scenario: Reorder categories
- **WHEN** administrator changes the display order of categories
- **THEN** system updates the sort order and reflects it in all selection interfaces

### Requirement: Category status management
The system SHALL support enabling or disabling fault categories.

#### Scenario: Disable category
- **WHEN** administrator disables a fault category
- **THEN** system hides the category from new work order creation but preserves existing work orders

## Scenario: Enable category
- **WHEN** administrator enables a disabled category
- **THEN** system makes the category available for new work order creation
