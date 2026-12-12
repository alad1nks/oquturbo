# 15 — Memory Grid

Read the [product brief](../README.md), [shared decisions](../DESIGN_SYSTEM.md), and
[worker instructions](../ORCHESTRATOR.md#worker-contract). Use the dependencies and evidence in the
[queue](../TASKS.md). Work only on this assignment.

## Deliverable

Design forward, reverse, and simultaneous flash modes. Include watch, input, partial sequence, error
review, and success. Use a repeatable three-cell example for the reverse prototype.

Include the ready state, active challenge, feedback, and handoff to results. Use the shared result components.

## Acceptance checks

For a watch sequence of top left, center, bottom right, accept bottom right, center, top left in reverse.
Flash accepts all shown cells in any order. Keep positions stable between phases.

Return the area and frame links, checks performed, and any unresolved issues to the coordinator.
