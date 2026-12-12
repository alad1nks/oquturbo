# 21 — Rule Switch

Read the [product brief](../README.md), [shared decisions](../DESIGN_SYSTEM.md), and
[worker instructions](../ORCHESTRATOR.md#worker-contract). Use the dependencies and evidence in the
[queue](../TASKS.md). Work only on this assignment.

## Deliverable

Demonstrate alternating parity and comparison with five. Show changing prompts, response labels, shorter
decision times, an error, and timeout.

Include the ready state, active challenge, feedback, and handoff to results. Use the shared result components.

## Acceptance checks

Trace 8 → even, 3 → below five, 7 → odd. Never present 5. Switch after each correct answer and end on an
error or timeout.

Return the area and frame links, checks performed, and any unresolved issues to the coordinator.
