# Reference Document Guide

Documents in this folder are automatically referenced when `/esb:feature` runs.

## Folder Structure

```
docs/
├── references/                    # Feature implementation reference docs
│   ├── _README.md                 # This file
│   ├── patterns/                  # UI/implementation pattern references
│   │   ├── board-crud.md          # Board CRUD pattern
│   │   ├── file-upload.md         # File upload pattern
│   │   └── search-filter.md       # Search/filter pattern
│   └── domains/                   # Per-domain business rules
│       └── (create as needed)
└── features/                      # Feature request documents
    └── (create as needed)
```

## Usage

### Auto Reference
1. Run `/esb:feature "Add FAQ feature"`
2. Auto-search related patterns from `references/` folder
3. Reference `patterns/board-crud.md` etc. for consistent implementation

### Adding Custom References

If specific business rules exist for a domain:

1. Create `{domain-name}.md` in the `domains/` folder
2. Auto-referenced when that domain feature is requested

**Example**: When `domains/order.md` is written
- Request "Add order feature" -> Auto-referenced
- Includes order-related fields, state flow, validation rules, etc.

## Pattern Document Writing Guide

### Required Sections
```markdown
# Pattern Name

## Overview
- When to use
- Applicable targets

## File Structure
- List of generated files
- Folder structure

## Code Patterns
- Entity example
- Service example
- Controller example

## Important Notes
- Common mistakes
- Required checklist
```

## Domain Document Writing Guide

### Required Sections
```markdown
# Domain Name (e.g.: Order)

## Core Entity
- Field list and descriptions
- Relationship definitions

## State Flow (if applicable)
- Enum definitions
- State transition rules

## Business Rules
- Create/update/delete conditions
- Validation rules

## API Design
- Endpoint list
- Request/response examples
```
