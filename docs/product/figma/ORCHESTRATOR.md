# Daily Mind Figma orchestrator

## Start or resume

Give the coordinating agent this prompt in a checkout containing this directory.

> Run docs/product/figma/ORCHESTRATOR.md. Create one new editable Figma Design file named Daily Mind
> in my drafts for the first run, or resume the recorded file. Delegate each queue item to a separate
> agent session. Review every result, coordinate corrections, and continue until the final review passes
> or no authorized work can proceed. Return the file, prototype links, review evidence, and remaining gaps.

For an existing destination, replace the creation instruction with its file URL and permitted area.
This document is a runbook. It requires an agent host with delegation, access to this checkout, and
Figma editing tools. It does not start background jobs. To resume, give the same prompt to a new
coordinator with access to the saved run record.

## Preflight

1. Read [README](README.md), [TASKS](TASKS.md), [DESIGN_SYSTEM](DESIGN_SYSTEM.md), and the repository
   product rules. Treat this as an original design project. Keep production code and existing designs
   untouched. Do not publish libraries, change sharing, or merge work.
2. Check for an existing run before creating anything. Verify the recorded file key, edit access,
   delegation capacity, and ability to inspect frames and prototype links. If a previous creation may
   have succeeded, recover its link before retrying. Ask for a destination only if genuinely ambiguous.
3. Use the available Figma file creation and design editing skills for the authorized destination.
   Immediately save its link and key in the queue. Assign one numbered section per design task, grouped
   on pages as capacity allows. Keep each prototype's connected frames together on one page.
4. Keep a single coordinator. Write checkpoints to the queue and shared decisions in this checkout
   after every transition. For ephemeral sessions, preserve both files in the agreed durable workspace
   before ending the run. Do not rely on chat history or a live session ID to recover work.

## Scheduling

- Start with 01. Select the recommended direction against the brief unless the user reserved that
  decision. Record the rationale. Review foundations, components, then navigation before screen work.
- Read the queue after every result. A task is eligible only when every listed dependency is DONE.
  Dispatch eligible tasks in numerical order up to available worker capacity. Reserve the coordinator's
  slot. Use a fresh session per task. Never give a worker an entire phase to execute.
- Independent workers may inspect inputs and prepare plans in parallel. Grant **one Figma writer at a
  time** for the shared file. Record the grant in the queue and send it explicitly. Release it only
  after the worker confirms edits have stopped or the session is confirmed ended. Recheck the destination
  before the next grant. If messaging is unavailable, dispatch one worker at a time with its grant.
- If workers cannot access Figma directly, have each supply a precise frame specification. The coordinator
  may execute those edits with the same ownership and review rules. A specification alone cannot pass.
  If delegation is unavailable, preserve the queue and report the missing capability.
- Use the same worker for revisions where possible. When a session ends, give a fresh worker only that
  task, the last evidence, and unresolved findings. Record a new attempt. Never duplicate approved frames.

## Worker contract

Send each worker the following assignment with all placeholders resolved. Include the text of the inputs
when the worker has no shared checkout.

> You own task {ID and linked task file}, attempt {number}. Read the product brief, shared decisions
> at {revision}, and these approved inputs {dependency links and relevant earlier frames}. Work in
> {file URL, page, section}. Your access for this step is {plan only / write granted / read-only review}.
> Other agents share the file. Preserve their work. Do not delegate, edit the queue, change shared
> definitions outside your area, or write before a grant. Use the appropriate Figma skills. Return
> a check-by-check report, exact node links, and any missing inputs. Confirm when writing has stopped.

Use editable elements, Auto Layout where appropriate, and shared instances. Keep game rules and scoring
consistent with the brief. Use illustrative data consistently across linked frames. For a missing shared
component or a conflicting requirement, report the affected tasks to the coordinator. Keep changes to
shared assets with their owner. Task 27 has no write grant.

Worker report format

```text
Task and attempt
File, section, frame links and prototype start links where applicable
Acceptance check | observed result | evidence | PASS / FAIL / UNVERIFIED
Shared decisions or dependencies affected
Remaining issues and suggested owner
Writing stopped
```

## Review and recovery

| Status | Coordinator action |
| --- | --- |
| PENDING | Wait for accepted dependencies. Claim by recording worker and attempt before dispatch. |
| IN_PROGRESS | Track the owner and write grant. Move to IN_REVIEW when evidence arrives. |
| IN_REVIEW | Inspect actual frames and dependencies against every check. Record the decision. |
| CHANGES_REQUESTED | Send specific failures and evidence to the owner. Return to IN_PROGRESS for correction. |
| BLOCKED | Record the missing input and recovery action. Return to PENDING once resolved. |
| DONE | Save verified links and review evidence. Release dependent work. |

Inspect screenshots for layout, underlying nodes for component reuse, and interactions for both prototype
paths. Record what was actually tested. Static screenshots cannot verify playback. If inspection is
unavailable, mark the affected check unverified and block acceptance. For task 27, link the review log
and reviewed nodes in place of a design section.

On restart, reconcile active workers and the writer record before issuing grants. Inspect partially
completed nodes, verify DONE links still resolve, and recover any unreviewed work. When a shared decision
changes, increment the revision, reopen affected tasks and their dependent checks, and pause downstream
work until its inputs pass again. Preserve unaffected approvals.

Send final review findings back to their owners. Recheck corrected frames and rerun task 27. If the
same blocker persists without new evidence, stop retrying it and continue independent work. When no work
can proceed, report the exact blocker, completed IDs, and next action. Claim completion only when all
27 rows are DONE. Return the design file, both prototype starts, review summary, and saved run record.
