# Daily Mind shared design decisions

This is the coordinator's record for one run. Start with creative freedom. Replace pending values with
approved choices and direct Figma references as tasks 01–04 pass. Workers read this file and propose
changes through their reports. The [queue](TASKS.md) records the active revision.

| Decision | Owner | Accepted choice and rationale | Figma reference |
| --- | --- | --- | --- |
| Creative direction and game motifs | 01 | Sunprint · orange petal sun 3:2 on cream, violet actions, Manrope and Plex Mono. Derive game motifs from stimuli. Hide ornaments in timed play, static bloom for reduced motion. | [Section 01](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=2-2) |
| Color roles, contrast, light and dark modes | 02 | Sunprint 6:3 Light 6:1 / Dark 6:2 · Canvas Surface Ink Muted Action OnAction Accent Soft Success Error Outline. Base 6:2 Palette Space Radius. Ink ≥14.98, muted ≥6.33, button ≥7.72. Orange decoration only. | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) |
| Typography, multilingual glyphs, numeric styles | 02 | Sunprint/ Manrope Display 72 Heading 32 Title 22 Label and Body 16 Small 14. IBM Plex Mono Timer 24 Meta 14. Noto Sans Medium Cyrillic 16. | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) |
| Spacing, layout, shape, iconography | 02 | 4 grid, phone inset 20, hit 48, radii 12/20/32 and pill, icons 24 with rounded stroke 2 and label. | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) |
| Timing and reduced motion | 02 | 120 ms press, 240 ms win bloom. Reduced uses static bloom, instant state labels. | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) |
| Component names, properties and variants | 03 | Sunprint/ IDs start 10: · Button 3/5/7/9/11/13/15 and Answer 18/20/22/24/26/28/30 in Default Pressed Focused Selected Disabled Loading Error order. Nav Today/Games/Progress/Profile 33/42/51/60. Step Next/Done/Upcoming/Retry 80/84/88/92. Result Finish/Record/Training 97/102/107. Exercise 113 Score 117 Timer normal/urgent 120/123 Legend practice/complete/missing 127/129/131. | [Section 03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) |
| Focus, feedback, touch and disabled states | 03 | Feedback Correct/Error/Timeout 10:70/73/76 with words. 48 min hit, outside focus 3, disabled label, wrap long text per 10:134. | [Section 03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) |
| Navigation, back behavior and destinations | 04 | Today default. Tabs open roots. Back pops then Today. Hide stimulus on interruption, pause if supported, confirm abandonment without XP, credit or score. Daily and independent routes 12:104/122. | [Section 04](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=12-11) |

## Shared examples

Use Mira across connected frames. Separate examples within r4 unless explicitly linked.
Daily starts at level 5 with 470/500 XP. Number Sprint Classic target 12. Independent Reverse example starts at level 5 with 496/500 XP and one daily step done, best 10 → 12, 8 correct, 00:42, +8 XP → level 6 with 4/500 XP. Keep plan at 1/3.
The coordinator adds exact values and frame links before dependent tasks start.

Independent week per [Today 16:396](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=16-396) · Mon/Thu complete, Tue/Fri/Sat practice, Wed/Sun rest. Reverse record Saturday.

Mode bests for training result copies at r5 are Classic 14, Words 9 and Four letters 10. These illustrative comparisons are separate from targets 12, 6 and 8.

| Scenario | Source | Values to record |
| --- | --- | --- |
| Daily plan | 06 | Level 5 starts 470. Number Sprint Classic target 12 miss 9, 6 correct 00:32 →476. Retry 12, 8 correct 00:42 →484. Resume Wide Eye Words target 6 score 7, 7 correct 00:35 →491. Don’t Tap Four letters target 8 score 8, 8 correct 00:40 →499. +29 XP. [Section 06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) 14:20/63/105/129/172/257/213 |
| Level change | 08 | 496 + 8 correct → L6 4/500. Reverse 18:312/406. Classic best 14 vs target 12. [Section 08](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=18-245) |
| Independent record | 09 and 15 | Tue 8 Fri 10 Sat 12, 8 correct 00:42 +8 XP, daily unchanged 1/3. Lifetime 2,504 correct, 310 sessions, 98 active days, 46 plans, 6h12. [Section 09](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=20-287) 20:391/427. [Section 15](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=29-672) 29:706/736/766 watch 1→5→9, 796/826/856 tap 9→5→1, 886→955 simulated finish. |

## Revision history

Record each accepted revision with its changed references and downstream review scope.

| Revision | Decision | Reason | Affected tasks and recheck results |
| --- | --- | --- | --- |
| r1 | [Section 01](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=2-2) | Warm invitation and clear high-contrast digits with less distraction in play. | Applies to subsequent tasks. No prior approvals affected. |
| r2 | [Section 02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) | Matched specimens across modes with Cyrillic coverage. | Applies to subsequent tasks. No prior approvals affected. |
| r3 | [Section 03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) | Auto Layout and shared states fit 320 px. | Applies to subsequent tasks. No prior approvals affected. |
| r4 | [Section 04](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=12-11) | All five journeys include return paths. | Applies to subsequent tasks. No prior approvals affected. |
| r5 | Training mode comparisons | Restore omitted personal bests without changing score, XP, steps or timing. | 06, 14 and 25 corrected. 08, 12 and 13 reconciled. [Final review passed](TASKS.md#independent-review). |
