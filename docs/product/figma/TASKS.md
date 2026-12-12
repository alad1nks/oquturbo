# Daily Mind task queue

Use [the orchestrator](ORCHESTRATOR.md) to run this queue. The coordinator alone updates status and evidence.
Dependencies list direct prerequisites. All must be DONE. A dash means none.
The task number and title identify its Figma area. Task 27 is read-only.

## Run record

- Figma file and key — [Daily Mind](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T) `hbjbyUd56mWvJtANWn7P4T` · Drafts · base e84954b
- Approved direction and design system revision — Sunprint r5
- Current writer and task — none
- Latest checkpoint and next action — 27 DONE · Complete · no open design findings

## Playback evidence

The coordinator opened both links in Chrome on Windows and clicked through the Figma player.
The examples use fictional data. Timers, digit entry and later rounds are simulated.

- [Daily training](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) · Start from Today and submit the two automatic entries. The first score of 9 left the target of 12 open. The retry reached 12. Leaving and resuming opened Wide Eye. Selecting “lake”, tapping “book”, letting “sun” pass and tapping “book” again led to [three results](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-2061) and +29 XP. Completed Today restarted at 0/3.
- [Personal best](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=51%3A1524&node-id=51-1526&starting-point-node-id=51-1526&scaling=scale-down) · Choose Memory Grid and Reverse. After the flash sequence, bottom right → center → top left unlocked the simulated finish. [Saturday detail](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=51-1918) matched the 12-point record and 8 XP. Replay retained Reverse and best 12. Leaving the replay required confirmation. Today showed 1/3 and restarted at the library.

The interaction inspection covered 37 daily and 54 personal-best connections. Live testing covered
the journeys above. Alternate links and incorrect inputs were not exhaustively played. The design
samples do not verify device scaling, screen readers, keyboard operation or notification delivery.
Native review remains advisable for the Kazakh score wording and the Russian and Kazakh reading prompts.

## Independent review

Task 27 used the assignments below as the coverage matrix. Each section link opens the reviewed nodes.
The first pass verified 23 of 26 deliverables. The reviewer traced 31 reachable training frames and 26
personal-best frames, checked the examples against 500 XP per level and counted 2,699 bound game paints.

| Scope | First review | Final review at r5 |
| --- | --- | --- |
| 01–05, 07, 09–11, 15–24, 26 | Pass | Pass carried forward. No affected content. |
| 08, 12, 13 | Pass | Pass after comparing Classic and Words results with 06. |
| 06 | Missing mode best on four results | Pass. Bests 14, 14, 9, 10 and XP 476, 484, 491, 499 fit at steps 0–3. |
| 14 | Missing Four letters best | Pass. [Result](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-893) distinguishes best 10 from target and score 8. |
| 25 | Same omission in the prototype | Pass. [Result](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-2046) matches 06 and 14. Both outgoing links and restart verified. |

All six corrected frames passed visual inspection. Chrome playback preceded the text-only corrections.
The reviewer verified the final connections in Figma. No open design findings.

## Assignments

| ID | Assignment | Requires | Status | Agent / attempt | Evidence or blocker |
| --- | --- | --- | --- | --- | --- |
| 01 | [Creative direction](tasks/01-creative-direction.md) | — | DONE | dm01 / 1 | [Section 01](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=2-2) Screenshot and nodes 3:23/34 and 3:53/78 match target 12, 4827, 2 s. Sun icon 3:2 and type/motion 3:45 approved. |
| 02 | [Foundations](tasks/02-foundations.md) | 01 | DONE | dm02 / 1 | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) 8:3 toggled Light/Dark/Light by owner. Inspected mode bindings, shared text styles, digits, Kazakh letters and 8:29 contrast/motion rules. |
| 03 | [Shared components](tasks/03-shared-components.md) | 02 | DONE | dm03 / 1 | [Section 03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) Inspected all 8 variant sets, Exercise and Score, 8 instances in 10:134, wrapped focus, explicit feedback. Static states. |
| 04 | [Navigation and journeys](tasks/04-navigation-and-journeys.md) | 03 | DONE | dm04 / 1 | [Section 04](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=12-11) Directory 12:12 with navigation instance 12:15, 14 return/owner rows and 12:101 both paths, exit and credit rules inspected. |
| 05 | [Today](tasks/05-today.md) | 06 | DONE | dm05 / 1 | [Section 05](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=16-96) 7 linked states inspected. 16:97 no history, 135 start, 206 resume, 277 explore, 346/362 loading/retry, 396 independent still 1/3. |
| 06 | [Daily training](tasks/06-daily-training.md) | 04 | DONE | dm06 / 2 | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) 14:63/105/172/257 screenshots show bests 14/14/9/10, 0→3 progress intact. Matched 08/12/13. |
| 07 | [Game library](tasks/07-game-library.md) | 04 | DONE | dm07 / 1 | [Section 07](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=17-171) 17:172 all ten names and skills, 262 memory filter, 297 Reverse best 10, 316 direct Trail, all 1/3. 36 instances. |
| 08 | [Results and rewards](tasks/08-results-and-rewards.md) | 06 | DONE | dm08 / 1 | [Section 08](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=18-245) 20 instances across six results. 18:288/358 same 9 replay vs retry, 382 reached vs best 14, 312/406 Reverse 496+8 → L6+4. |
| 09 | [Progress and history](tasks/09-progress-and-history.md) | 04 | DONE | dm09 / 1 | [Section 09](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=20-287) 20:288 matches week, 361 lifetime, 391 text and chart points, 427 Saturday, 447/470/484 empty/sparse/unavailable. 29 instances. |
| 10 | [Profile and milestones](tasks/10-profile-and-milestones.md) | 08 | DONE | dm10 / 1 | [Section 10](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=22-347) 22:348/393 new vs established 2504 correct, 438→475 earned title, 521 locks, 591→625 cancel retains sun. 30 instances. |
| 11 | [Preferences and reminders](tasks/11-preferences-and-reminders.md) | 04 | DONE | dm11 / 1 | [Section 11](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=23-405) 23:406/432 off and time, 460/473/486 permission, settings recovery and unavailable. 499/520/541 retain 19:30 and off action. Device untested. |
| 12 | [Number Sprint](tasks/12-number-sprint.md) | 07, 08 | DONE | dm12 / 1 | [Section 12](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=24-449) 24:450–489 distinct Classic and Custom plus invalid time. 542 hidden, 628 explicitly swaps 8/3, 663→784 longer retry meets 12. 89 instances. |
| 13 | [Wide Eye](tasks/13-wide-eye.md) | 07, 08 | DONE | dm13 / 1 | [Section 13](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-561) 27:577/592 lake left, 675/692 coat above, both hidden in recall. 645/660 characters and wide line, 630 result 7/6. 33 instances. |
| 14 | [Don’t Tap](tasks/14-dont-tap.md) | 07, 08 | DONE | dm14 / 2 | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) 27:893 shows best 10 and target 8. 27:904 text only. |
| 15 | [Memory Grid](tasks/15-memory-grid.md) | 07, 08, 09 | DONE | dm15 / 1 | [Section 15](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=29-672) 29:706–886 watch 159 then 951, 921 center error, 955 record, 1043 forward, 1077→1143 Flash 249 accepts 924. Stable boards, 162 instances. |
| 16 | [Word Flow](tasks/16-word-flow.md) | 07, 08 | DONE | dm16 / 1 | [Section 16](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=31-841) 31:854 compass only, 873–954 correct/error/timeout, review and result. 969 enlarged 320 keeps blank and choices visible at fixed y=444. 38 instances. |
| 17 | [Dual Focus](tasks/17-dual-focus.md) | 07, 08 | DONE | dm17 / 1 | [Section 17](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=33-895) 33:925 circles left only, 986 squares right only, 1016/1048 hide and resume, 1078 left error, 1109 result. 34 instances. |
| 18 | [Rotation Match](tasks/18-rotation-match.md) | 07, 08 | DONE | dm18 / 1 | [Section 18](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=35-940) 35:982 clockwise, 1073 reflection differs at all four turns, 1164 counterclockwise 4×4, equal frames, review and result. 29 instances. |
| 19 | [Number Trail](tasks/19-number-trail.md) | 07, 08 | DONE | dm19 / 1 | [Section 19](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=38-987) 38:1009 unique 1–9, 1045 expects 4, 1083 complete, 1122/1161 stop at 3, 1200 retains taps, 1239 3 points vs 5 seconds. 89 instances. |
| 20 | [Symbol Count](tasks/20-symbol-count.md) | 07, 08 | DONE | dm20 / 1 | [Section 20](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=39-1096) 39:1113 four circles excluding legend and one 4, 1174 reveal, 1239 wrong, 1304/1384 six and timeout. Both results, 44 instances. |
| 21 | [Rule Switch](tasks/21-rule-switch.md) | 07, 08 | DONE | dm21 / 1 | [Section 21](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=41-1159) 41:1173–1302 8 even → 3 below → 7 odd → 9 above, no 5 stimulus, fixed positions, faster timer, 1322/1362 terminal paths. 51 instances. |
| 22 | [Responsive layouts](tasks/22-responsive-layouts.md) | 05, 06, 07, 08, 09, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21 | DONE | dm22 / 1 | [Section 22](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=44-1239) 44:1240–1640 Today, Games, Progress and Trail at 320/800/1440, square boards 280/448/520, focus and 10-game input guidance 1675. 75 instances. |
| 23 | [Themes and motion](tasks/23-themes-and-motion.md) | 05, 06, 07, 08, 09, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21 | DONE | dm23 / 1 | [Section 23](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=45-1401) 45:1403/1526/1649 four states each. 54 instances, 12 focus toggles verified by owner. Audit 1771–72 all 2699 game paints bound. Motion specified. |
| 24 | [Localization and accessibility](tasks/24-localization-and-accessibility.md) | 05, 06, 07, 08, 09, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21 | DONE | dm24 / 1 | [Section 24](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=46-1497) 46:1630/1640/1650 matrix EN/RU/KK × 4, 150%, contrast ≥6.55, 27 controls ≥55 px. Native language and device review remain. |
| 25 | [Daily training prototype](tasks/25-daily-training-prototype.md) | 22, 23, 24 | DONE | dm25 / 2 | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) 47:2046 best 10 fits. Text-only edit after playback. Rechecked 47:2418/2426 to 2061/2094. |
| 26 | [Personal best prototype](tasks/26-personal-best-prototype.md) | 22, 23, 24 | DONE | dm26 / 1 | [Section 26](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=51-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=51%3A1524&node-id=51-1526&starting-point-node-id=51-1526&scaling=scale-down) Chrome playback PASS. 54 interactions. 51:1526→1564 Reverse 10, auto-watch, 9→5→1, 1742 best 12, 1770/1918 history, 1932 replay best 12, exit 2178, Today 2096 1/3 and restart. |
| 27 | [Independent design review](tasks/27-independent-design-review.md) | 25, 26 | DONE | dm27 / 2 | [Review log](#review-and-recovery-log) and [reviewed nodes](#assignments) · PASS 01–26 at r5. |

## Review and recovery log

Append one entry per review, correction, interruption, or restart. Retain previous evidence.

| Task / attempt | Decision | Evidence and checks | Follow-up |
| --- | --- | --- | --- |
| 01 / dm01 / 1 | IN_PROGRESS | Page 1 (0:1) verified empty. Exclusive grant. | Review two concepts |
| 01 / dm01 / 1 | IN_REVIEW | [Section 01](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=2-2)  | Inspect artwork and structure |
| 01 / dm01 / 1 | DONE | [Section 01](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=2-2) Screenshot and nodes 3:23/34 and 3:53/78 match target 12, 4827, 2 s. Sun icon 3:2 and type/motion 3:45 approved. | 02 |
| 02 / dm02 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 02 |
| 02 / dm02 / 1 | IN_REVIEW | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2)  | Inspect artwork and structure |
| 02 / dm02 / 1 | DONE | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) 8:3 toggled Light/Dark/Light by owner. Inspected mode bindings, shared text styles, digits, Kazakh letters and 8:29 contrast/motion rules. | 03 |
| 03 / dm03 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 03 |
| 03 / dm03 / 1 | IN_REVIEW | [Section 03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2)  | Inspect artwork and structure |
| 03 / dm03 / 1 | DONE | [Section 03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) Inspected all 8 variant sets, Exercise and Score, 8 instances in 10:134, wrapped focus, explicit feedback. Static states. | 04 |
| 04 / dm04 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 04 |
| 04 / dm04 / 1 | IN_REVIEW | [Section 04](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=12-11)  | Inspect artwork and structure |
| 04 / dm04 / 1 | DONE | [Section 04](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=12-11) Directory 12:12 with navigation instance 12:15, 14 return/owner rows and 12:101 both paths, exit and credit rules inspected. | 06, 07, 09, 11 |
| 06 / dm06 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 06 |
| 07 / dm07 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 09 / dm09 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 11 / dm11 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 06 / dm06 / 1 | IN_REVIEW | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19)  | Inspect artwork and structure |
| 06 / dm06 / 1 | DONE | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) 11 frames with instances. 14:63/87 miss stays open, 14:129 resumes Words, 14:213 shows 12/7/8 and +29 XP. | 05 and 07 |
| 05 / dm05 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 05 |
| 08 / dm08 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 05 / dm05 / 1 | IN_REVIEW | [Section 05](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=16-96)  | Inspect artwork and structure |
| 05 / dm05 / 1 | DONE | [Section 05](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=16-96) 7 linked states inspected. 16:97 no history, 135 start, 206 resume, 277 explore, 346/362 loading/retry, 396 independent still 1/3. | 07 |
| 07 / dm07 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 07 |
| 07 / dm07 / 1 | IN_REVIEW | [Section 07](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=17-171)  | Inspect artwork and structure |
| 07 / dm07 / 1 | DONE | [Section 07](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=17-171) 17:172 all ten names and skills, 262 memory filter, 297 Reverse best 10, 316 direct Trail, all 1/3. 36 instances. | 08 |
| 08 / dm08 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 08 |
| 08 / dm08 / 1 | IN_REVIEW | [Section 08](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=18-245)  | Inspect artwork and structure |
| 08 / dm08 / 1 | DONE | [Section 08](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=18-245) 20 instances across six results. 18:288/358 same 9 replay vs retry, 382 reached vs best 14, 312/406 Reverse 496+8 → L6+4. | 09 |
| 09 / dm09 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 09 |
| 10 / dm10 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 12 / dm12 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 13 / dm13 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 09 / dm09 / 1 | IN_REVIEW | [Section 09](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=20-287)  | Inspect artwork and structure |
| 09 / dm09 / 1 | DONE | [Section 09](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=20-287) 20:288 matches week, 361 lifetime, 391 text and chart points, 427 Saturday, 447/470/484 empty/sparse/unavailable. 29 instances. | 10 |
| 10 / dm10 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 10 |
| 14 / dm14 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 10 / dm10 / 1 | IN_REVIEW | [Section 10](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=22-347)  | Inspect artwork and structure |
| 10 / dm10 / 1 | DONE | [Section 10](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=22-347) 22:348/393 new vs established 2504 correct, 438→475 earned title, 521 locks, 591→625 cancel retains sun. 30 instances. | 11 |
| 11 / dm11 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 11 |
| 15 / dm15 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 11 / dm11 / 1 | IN_REVIEW | [Section 11](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=23-405)  | Inspect artwork and structure |
| 11 / dm11 / 1 | DONE | [Section 11](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=23-405) 23:406/432 off and time, 460/473/486 permission, settings recovery and unavailable. 499/520/541 retain 19:30 and off action. Device untested. | 12 |
| 12 / dm12 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 12 |
| 16 / dm16 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 12 / dm12 / 1 | IN_REVIEW | [Section 12](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=24-449)  | Inspect artwork and structure |
| 12 / dm12 / 1 | DONE | [Section 12](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=24-449) 24:450–489 distinct Classic and Custom plus invalid time. 542 hidden, 628 explicitly swaps 8/3, 663→784 longer retry meets 12. 89 instances. | 13 |
| 13 / dm13 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 13 |
| 17 / dm17 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 13 / dm13 / 1 | IN_REVIEW | [Section 13](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-561)  | Inspect artwork and structure |
| 13 / dm13 / 1 | DONE | [Section 13](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-561) 27:577/592 lake left, 675/692 coat above, both hidden in recall. 645/660 characters and wide line, 630 result 7/6. 33 instances. | 14 |
| 14 / dm14 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 14 |
| 18 / dm18 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 14 / dm14 / 1 | IN_REVIEW | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745)  | Inspect artwork and structure |
| 14 / dm14 / 1 | DONE | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) 27:761→808 book tap and sun skip score 2. 825 rule at 0.9 s, 857/875 both errors, 893 8/8 and 499 XP. 29 instances. | 15 |
| 15 / dm15 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 15 |
| 19 / dm19 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 15 / dm15 / 1 | IN_REVIEW | [Section 15](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=29-672)  | Inspect artwork and structure |
| 15 / dm15 / 1 | DONE | [Section 15](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=29-672) 29:706–886 watch 159 then 951, 921 center error, 955 record, 1043 forward, 1077→1143 Flash 249 accepts 924. Stable boards, 162 instances. | 16 |
| 16 / dm16 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 16 |
| 20 / dm20 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 16 / dm16 / 1 | IN_REVIEW | [Section 16](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=31-841)  | Inspect artwork and structure |
| 16 / dm16 / 1 | DONE | [Section 16](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=31-841) 31:854 compass only, 873–954 correct/error/timeout, review and result. 969 enlarged 320 keeps blank and choices visible at fixed y=444. 38 instances. | 17 |
| 17 / dm17 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 17 |
| 21 / dm21 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 17 / dm17 / 1 | IN_REVIEW | [Section 17](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=33-895)  | Inspect artwork and structure |
| 17 / dm17 / 1 | DONE | [Section 17](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=33-895) 33:925 circles left only, 986 squares right only, 1016/1048 hide and resume, 1078 left error, 1109 result. 34 instances. | 18 |
| 18 / dm18 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 18 |
| 18 / dm18 / 1 | IN_REVIEW | [Section 18](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=35-940)  | Inspect artwork and structure |
| 18 / dm18 / 1 | DONE | [Section 18](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=35-940) 35:982 clockwise, 1073 reflection differs at all four turns, 1164 counterclockwise 4×4, equal frames, review and result. 29 instances. | 19 |
| 19 / dm19 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 19 |
| 19 / dm19 / 1 | IN_REVIEW | [Section 19](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=38-987)  | Inspect artwork and structure |
| 19 / dm19 / 1 | DONE | [Section 19](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=38-987) 38:1009 unique 1–9, 1045 expects 4, 1083 complete, 1122/1161 stop at 3, 1200 retains taps, 1239 3 points vs 5 seconds. 89 instances. | 20 |
| 20 / dm20 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 20 |
| 20 / dm20 / 1 | IN_REVIEW | [Section 20](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=39-1096)  | Inspect artwork and structure |
| 20 / dm20 / 1 | DONE | [Section 20](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=39-1096) 39:1113 four circles excluding legend and one 4, 1174 reveal, 1239 wrong, 1304/1384 six and timeout. Both results, 44 instances. | 21 |
| 21 / dm21 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 21 |
| 21 / dm21 / 1 | IN_REVIEW | [Section 21](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=41-1159)  | Inspect artwork and structure |
| 21 / dm21 / 1 | DONE | [Section 21](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=41-1159) 41:1173–1302 8 even → 3 below → 7 odd → 9 above, no 5 stimulus, fixed positions, faster timer, 1322/1362 terminal paths. 51 instances. | 22 |
| 22 / dm22 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 22 |
| 23 / dm23 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 24 / dm24 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 22 / dm22 / 1 | IN_REVIEW | [Section 22](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=44-1239)  | Inspect artwork and structure |
| 22 / dm22 / 1 | DONE | [Section 22](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=44-1239) 44:1240–1640 Today, Games, Progress and Trail at 320/800/1440, square boards 280/448/520, focus and 10-game input guidance 1675. 75 instances. | 23 |
| 23 / dm23 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 23 |
| 23 / dm23 / 1 | IN_REVIEW | [Section 23](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=45-1401)  | Inspect artwork and structure |
| 23 / dm23 / 1 | DONE | [Section 23](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=45-1401) 45:1403/1526/1649 four states each. 54 instances, 12 focus toggles verified by owner. Audit 1771–72 all 2699 game paints bound. Motion specified. | 24 |
| 24 / dm24 / 1 | IN_PROGRESS | Exclusive grant on Page 1 (0:1). | Review 24 |
| 24 / dm24 / 1 | IN_REVIEW | [Section 24](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=46-1497)  | Inspect artwork and structure |
| 24 / dm24 / 1 | DONE | [Section 24](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=46-1497) 46:1630/1640/1650 matrix EN/RU/KK × 4, 150%, contrast ≥6.55, 27 controls ≥55 px. Native language and device review remain. | 25 and 26 |
| 25 / dm25 / 1 | IN_PROGRESS | Exclusive grant to create dedicated page and section 25. | Review 25 |
| 26 / dm26 / 1 | IN_PROGRESS | Planning only. Await exclusive grant. | Review plan and grant in order |
| 25 / dm25 / 1 | IN_REVIEW | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) | Review connections and playback |
| 26 / dm26 / 1 | IN_PROGRESS | Exclusive grant for dedicated page and section 26. Task 25 stopped. Playback review pending. | Review 26 |
| 26 / dm26 / 1 | IN_REVIEW | [Section 26](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=51-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=51%3A1524&node-id=51-1526&starting-point-node-id=51-1526&scaling=scale-down) | Review connections and playback |
| 25 / dm25 / 1 | DONE | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) Chrome playback PASS. 31 frames, 37 interactions. 47:1698 miss 0/3, retry 1811, leave 1826, resume 1900, lake, book/skip/book, 2061 +29 XP, 2094 3/3, restart 1526. Simulated timing 2427. | 26 playback |
| 26 / dm26 / 1 | DONE | [Section 26](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=51-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=51%3A1524&node-id=51-1526&starting-point-node-id=51-1526&scaling=scale-down) Chrome playback PASS. 54 interactions. 51:1526→1564 Reverse 10, auto-watch, 9→5→1, 1742 best 12, 1770/1918 history, 1932 replay best 12, exit 2178, Today 2096 1/3 and restart. | 27 |
| 27 / dm27 / 1 | IN_PROGRESS | Read-only independent review of 01–26. | Check matrix and resolve findings |
| 27 / dm27 / 1 | IN_REVIEW | 23 pass, 06/14/25 missing mode best. | Reconcile result copies |
| 27 / dm27 / 1 | CHANGES_REQUESTED | Recheck 06/14/25 and dependent evidence after fixes. | Pause until 25 passes |
| 06 / dm06 / 1 | CHANGES_REQUESTED | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) Missing personal best 14:63/105/172/257 | Correct result copy in place |
| 14 / dm14 / 1 | CHANGES_REQUESTED | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) Missing personal best 27:893 | Correct result copy in place |
| 25 / dm25 / 1 | CHANGES_REQUESTED | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) Missing personal best 47:2046 | Correct result copy in place |
| 06 / dm06 / 2 | IN_PROGRESS | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) Exclusive grant on four existing results. | Correct and inspect r5 |
| 06 / dm06 / 2 | IN_REVIEW | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) Text corrected in place at 14:63, 14:105, 14:172, 14:257 | Correct and inspect r5 |
| 06 / dm06 / 2 | DONE | [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) 14:63/105/172/257 screenshots show bests 14/14/9/10, 0→3 progress intact. Matched 08/12/13. | Recheck dependent evidence |
| 14 / dm14 / 2 | IN_PROGRESS | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) Exclusive grant for 27:893. | Correct and inspect r5 |
| 14 / dm14 / 2 | IN_REVIEW | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) Text corrected in place at 27:893 | Correct and inspect r5 |
| 14 / dm14 / 2 | DONE | [Section 14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) 27:893 shows best 10 and target 8. 27:904 text only. | Recheck dependent evidence |
| 25 / dm25 / 2 | IN_PROGRESS | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) Exclusive grant for 47:2046. | Correct and inspect r5 |
| 25 / dm25 / 2 | IN_REVIEW | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) Text corrected in place at 47:2046 | Correct and inspect r5 |
| 25 / dm25 / 2 | DONE | [Section 25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) 47:2046 best 10 fits. Text-only edit after playback. Rechecked 47:2418/2426 to 2061/2094. | Recheck dependent evidence |
| 27 / dm27 / 2 | IN_PROGRESS | Read-only r5 recheck 06/14/25 and dependent evidence. | Verify coverage matrix |
| 27 / dm27 / 2 | IN_REVIEW | Independent r5 PASS on 26 deliverables. Six corrected screenshots and outgoing links checked. | Reconcile approvals |
| 27 / dm27 / 2 | DONE | [Review log](#review-and-recovery-log) and [reviewed nodes](#assignments) · PASS 01–26 at r5. | Complete · no open design findings |
