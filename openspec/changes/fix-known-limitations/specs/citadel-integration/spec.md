# Spec Delta

## ADDED Requirements

### Requirement: Custom render display items
Citadel SHALL provide the `citadel:custom_render_display` item display so
items carrying it render their configured custom scene (entity or item)
instead of the plain item. The eight Alex's Mobs advancement icons that
used it in 1.21.1 SHALL render their custom displays again.

#### Scenario: Advancement icon renders custom display
- **WHEN** an advancement whose icon item carries `custom_render_display` is shown in the advancements screen
- **THEN** the icon renders the configured custom entity/item scene rather than the plain item model

#### Scenario: Plain items unaffected
- **WHEN** an item has no custom render display data
- **THEN** it renders with its normal item model
