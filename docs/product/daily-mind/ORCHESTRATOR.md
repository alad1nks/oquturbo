# Daily Mind implementation orchestrator

## Start or resume

Give the coordinator this prompt when ready to implement.

> Execute docs/product/daily-mind/ORCHESTRATOR.md and PLAN.md. Resume from the recorded PRs
> or start at 01. Implement the reviewed Daily Mind layout in the existing Compose project.
> Use a separate task owner per row, independent review and QA, and one production writer at a time.
> Keep Figma read-only. Open bounded PRs against main. Continue eligible work until final verification
> passes or no authorized work can proceed. Do not merge or publish releases. Return evidence and blockers.

This is a runbook for an agent host with Git, Gradle, Figma read access and delegation. Saving
these files starts no jobs. Initial state is **all 27 implementation rows PENDING**.
The prior Figma review proves no code acceptance criteria.

## Preflight and durable state

1. Read [the plan](PLAN.md), [repository rules](../../../AGENTS.md), [product rules](../../../PRODUCT.md),
   [architecture](../../agents/ARCHITECTURE.md), [workflow](../../agents/WORKFLOW.md) and
   [quality gates](../../agents/QUALITY_GATES.md). Inspect current main, open PRs and worktrees.
   Preserve unrelated changes, including local configuration. Use an isolated worktree if needed.
2. Verify the Figma key `hbjbyUd56mWvJtANWn7P4T`, selected Sunprint direction and relevant nodes.
   Use the Figma design-to-code workflow for read-only inspection. Capture the reference revision,
   node URLs and screenshots. Do not create another file or edit the source. If access fails,
   continue code inventory and tests, then block only checks requiring the missing evidence.
3. Use one tracking issue or a durable checkout file `docs/product/daily-mind/RUN.md` when issue
   access is unavailable. Search for an existing record first. Initialize one row per plan ID
   and append a dated event at every transition. Keep the record outside implementation diffs
   when possible. Preserve a local record before discarding any temporary worktree.

| ID | Requires | State | Owner / attempt | Base and head SHA | Branch / PR | Evidence | Blocker or next action |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 01 | — | PENDING | Unassigned | — | — | — | Inspect foundations |

Record the active writer, approved inputs, affected modules, commands with results, review and QA
decisions, screenshot links and unverified checks. On resume, reconcile the ledger with the actual
branches, open PRs, merged commits and live writers. Never infer completion from an old session ID.
Recover partial work before reassigning. A new head invalidates evidence for the previous diff.

## Scheduling

- Select the lowest eligible ID. All dependencies must be verified in the working base.
  Use a short task branch from current main such as `mind-01-theme`. Check merged content,
  including squash merges, before relying on it. Never implement on top of an unrelated branch.
- An approved unmerged PR is READY_TO_MERGE, not integrated. Continue independent work from main.
  When only dependent work remains, list prerequisite PRs awaiting merge. Resume after integration.
  Do not merge, force-push, change signing or release settings, or alter shared contracts to unblock work.
- Use fresh owners for distinct tasks. Parallelize independent read-only inspection. Record and grant
  exclusive write access to one developer for the scoped files. Release after confirmed stop.
  Reuse that owner for corrections. Check the base again before the next grant.
- Rows 22–24 audit the combined implementation. Rows 25–26 exercise the journeys and may add focused
  automated tests via the developer role. For evidence-only tasks skip code and PR creation, record
  the tested SHA and require independent verification. Row 27 is strictly read-only.
- If a defect affects earlier work, reopen that row and affected downstream checks. Preserve unrelated
  approvals. On a persistent blocker record reproduction, attempted recovery, owner and exact next action.
  Avoid repeated retries without new evidence. Never downgrade a required check to pass.

## Per-task handoff

Resolve this template before dispatch. Give each worker only its assignment and the approved inputs.

> Own implementation row {ID and title}, attempt {number}, role {role}, on {base SHA, branch,
> worktree}. Read {plan criteria, applicable rules, Figma nodes and dependency evidence}.
> Access is {read-only or explicit write scope}. Preserve others’ work. Do not delegate, change
> the ledger, modify Figma or merge. Return changed paths, criterion-by-criterion evidence,
> commands and exit results, screenshot comparisons, gaps, findings and confirmation of stopped writes.

Follow the repository role pipeline for every code change.

1. **PRODUCT_READY** — `product-manager` maps the row to existing behavior, affected consumers,
   observable acceptance criteria and non-goals. Freeze the scope. Escalate new product decisions.
2. **DESIGN_READY** — `designer` compares the source frames with current state and component APIs.
   Document responsive, locale, accessibility and recovery states. Record deviations and missing data.
3. **IMPLEMENTED** — `developer` alone writes production code, resources and tests. Start from the
   closest analogous implementation. Validate the diff and stop writing before independent review.
4. **REVIEW** — `reviewer` checks the exact diff, behavior, shared consumers and Figma fidelity.
   On REVIEW_FAILED return reproducible findings to the developer and repeat review.
5. **QA** — after approval, `qa` independently runs the matrix against the reviewed head.
   On QA_FAILED reproduce and fix, repeat review for material changes and rerun QA.
6. **READY_TO_MERGE** — coordinator reconciles approval, QA, commands and scope on the same head.
   Open or update one PR to main. Mark DONE after integration and rechecking affected evidence.
   Mark verified evidence-only rows DONE directly. Report BLOCKED when a required gate cannot run.

## Evidence and exit criteria

Use the checked-in wrapper (`gradlew.bat` on Windows). Select actual module tasks from Gradle.
Run focused tests first, then applicable repository gates.

```sh
./gradlew ktlintCheck
./gradlew test
./gradlew :app:oquturbo:shared:compileKotlinJvm :app:oquturbo:shared:compileKotlinWasmJs
./gradlew :screenshot-tests:verifyRoborazziJvm
git status --short
git diff
git diff --check
```

- Compile affected standalone consumers too. Check navigation, DI, back, persistence and session
  semantics. Add focused tests for changed logic. Empty test suites only establish compilation.
- Compare deterministic previews against Figma and the previous baseline. Inspect differences
  before accepting new images. Record node, locale, width, theme, text scale and screenshot path.
  Test actual Android/iOS lifecycle, browser input, keyboard and assistive technology where applicable.
  Report unavailable environments and distinguish untested behavior from observed failures.
- For 27 require an independent matrix of 01–26 with links to code, tests, screenshots and both
  real application journeys on the integrated revision. Prototype playback cannot validate the app.
  Route failures to owners, rerun affected gates and repeat 27. Finish only when all rows are DONE.
  Return PR links, tested SHA, passed/failed/blocked checks, remaining risks and the next eligible action.
