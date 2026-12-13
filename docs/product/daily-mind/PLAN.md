# Daily Mind implementation plan

[Run the implementation workflow](ORCHESTRATOR.md) · [Editable source in Figma](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T) · Sunprint r5

## Goal and scope

A returning player should see what to practice next, distinguish independent practice from daily
credit and understand a result without confusing score, record and XP. Apply the reviewed layout
to OquTurbo and its shared game surfaces in Compose Multiplatform. Keep the product name, app IDs,
game mechanics, progression rules, storage and route contracts intact. Daily Mind is the Figma file name.

Start with **01**, a single foundations PR. Compare the existing themed previews with the two
Figma specimens. Inventory every shared consumer before changing defaults. No feature rewrites
in that PR. Each subsequent implementation row owns a bounded diff. Rows 22–27 verify the integrated
work and send defects back to the owning row. Implement responsive and accessible states in each PR.

## Implementation queue

IDs here identify code work. The numbered links identify Figma sections, which can differ.
Game rows 12–21 name modules under `feature/` followed by the standalone product under `app/`
where present. Verify actual consumers in Gradle before each change. Ranges are inclusive.

| ID | Requires | Owner and scope | Figma | Acceptance |
| --- | --- | --- | --- | --- |
| 01 | — | `core/designsystem` · OquTurboTheme, OquTurboColors, OquTurboLayout | [01](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=2-2) [02](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=8-2) | Map Sunprint into existing light/dark roles, type and dimensions. Render a bilingual Cyrillic specimen, timer and focus example in both modes before switching shared defaults. |
| 02 | 01 | `core/ui` · AppBackground, AppCard, AppTopBar, PageHeader | [03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) | Implement shared controls and surfaces. Show default, pressed, focused, selected, disabled, loading and error states. A long label wraps without clipping the ring. |
| 03 | 02 | `core/ui` · GameHeader, GameStagePanel, GameScoreBadge, GameStateOverlay | [03](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=10-2) [23](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=45-1401) | Keep timer and answers stationary. Distinguish correct, wrong, timeout and interruption with text and shape. Hide stimuli when interrupted. Respect reduced motion. |
| 04 | 02 | `core/ui` · GameResultCard and result actions | [08](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=18-245) | Extend the two-string card compatibly or compose around it. Preview first finish, ordinary, record, miss, reached and level change. Keep best, target, score, correct count, duration and XP distinct. |
| 05 | 02 | `app/oquturbo/shared` · App.kt, OquTurboNavigationBar, OquTurboTopLevelDestination | [04](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=12-11) | Map Today/Games/Progress/Profile onto existing destinations. Verify tab reselection, system back, child return and reminder entry. Never grant completion on exit. |
| 06 | 05 | `feature/home` · HomeRoute, HomeScreen, TrainingCard | [05](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=16-96) | First use has no invented records. Show next action at 0/3, resume at 1/3 and explore at 3/3. Cover week, recent best, loading and retryable failure. |
| 07 | 04 06 | `feature/home` · DailyTrainingCompleteScreen and App.kt training callbacks | [06](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=14-19) | Render the persisted order, modes and targets. Miss stays open, qualifying retry advances once, resume finds the first unfinished entry, summary shows all outcomes. |
| 08 | 05 | `feature/games` · GamesScreen and GameMenuItem | [07](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=17-171) | Expose all ten games by skill, selected-mode best and rule. Verify Memory filter → Reverse and direct Number Trail entry. Independent entry never promises daily credit. |
| 09 | 05 | `feature/stats` · StatsScreen, WeeklyReviewScreen, StatsDetailScreen | [09](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=20-287) | Separate period activity, lifetime totals and mode performance. Show units, text equivalents, session detail, empty, sparse and unavailable data. Distinguish rest, missing, practice and completed plans. |
| 10 | 04 05 | `feature/profile` · ProfileScreen and identity editors | [10](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=22-347) | Show new and established profiles, rank, next level, achievements and locks. Save an earned title, cancel avatar preview and verify persisted identity. |
| 11 | 05 | `feature/profile`, PracticeReminderController and existing platform integrations | [11](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=23-405) | Change language and appearance. Preserve chosen time. Exercise off, time selection, permission required, denied recovery, unavailable, enabled and disable. Never promise delivery. |
| 12 | 03 07 08 | `remembernumber` + `remembernumbermenu` · sansprint | [12](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=24-449) | Classic and custom, validation, longer digits, hidden recall and keypad. Explain 5831 versus 5381 without color. Compare identical configurations only. |
| 13 | 03 07 08 | `kenkozgame` + `kenkozgamemenu` · kenkoz | [13](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-561) | Characters, words, difference and wide line. Clear stimuli before recall. Lake is left, coat is above. Check prompts and answer review. |
| 14 | 03 07 08 | `baspagame` + `baspagamemenu` · baspa | [14](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=27-745) | Four letters stays readable at speed. Tap book, skip sun, count both correct. Distinguish false tap and missed match. |
| 15 | 03 04 08 09 | `memorygrid` + `memorygridmenu` · hub | [15](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=29-672) | Keep square geometry stable through watch, partial input, error and success. Forward 1→5→9, Reverse 9→5→1, simultaneous Flash accepts any order. Verify mode history and replay. |
| 16 | 03 04 08 | `wordflow` · wordflow | [16](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=31-841) | Keep the blank and choices together through wrapping. Check long prompt, selection, mistake, timeout and review at enlarged type. |
| 17 | 03 04 08 | `dualfocus` · dualfocus | [17](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=33-895) | Same shape in both lanes matches one target only. Mark the tapped lane, hide stimuli at pause and restore safely. |
| 18 | 03 04 08 | `rotationmatch` · rotationmatch | [18](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=35-940) | Frame boards equally. Validate a quarter turn and a reflection against all rotations, then a harder pair and error explanation. |
| 19 | 03 04 08 | `numbertrail` · numbertrail | [19](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=38-987) | Unique shuffled numbers. After three taps expect 4. Wrong fourth tap ends play. Preserve progress on review and timeout. Separate elapsed time from score. |
| 20 | 03 04 08 | `symbolcount` · symbolcount | [20](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=39-1096) | Four targets excluding the legend, one correct choice, shape-based reveal, denser board, wrong answer and timeout. |
| 21 | 03 04 08 | `ruleswitch` · ruleswitch | [21](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=41-1159) | 8 even → 3 below five → 7 odd. Never present 5. Switch only after correct input. Verify faster decisions, terminal error and timeout. |
| 22 | 06–21 | Responsive regression audit | [22](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=44-1239) | Verify Today, library, Progress and a timed square grid at 320/800/1440. Check resizing, focus order, keyboard input and reachable controls across every game. |
| 23 | 06–21 | Theme and motion regression audit | [23](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=45-1401) | Inspect all ten games for fixed colors. Compare timed play, mistake, record and completion in light, dark and reduced motion. Check focus and stable bounds. |
| 24 | 06–21 | Localization and accessibility audit | [24](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=46-1497) | Test training, reading, result and reminders at 320 with 150% text in EN/RU/KK. Measure contrast, touch size, clipping and reading order. Record platform gaps. |
| 25 | 22 23 24 | Daily journey integration test | [25](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=47-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=47%3A1524&node-id=47-1526&starting-point-node-id=47-1526&scaling=scale-down) | Exercise the full daily path below with a deterministic plan, actual callbacks and persistence. Verify restart and exit without credit. |
| 26 | 22 23 24 | Personal-best integration test | [26](https://www.figma.com/design/hbjbyUd56mWvJtANWn7P4T?node-id=51-1525) [Play](https://www.figma.com/proto/hbjbyUd56mWvJtANWn7P4T/Daily-Mind?page-id=51%3A1524&node-id=51-1526&starting-point-node-id=51-1526&scaling=scale-down) | Exercise the independent path below. Check history, record identity, replay and unchanged training state after returning. |
| 27 | 25 26 | Independent release review | All linked sections | Reconcile every row against the integrated revision. Repeat both journeys, inspect visual evidence and verify all affected consumers. Report remaining gaps and readiness. |

## Shared implementation contract

- Read the linked frames, instances, modes and interactions in Figma before coding. Resolve conflicts
  using [PRODUCT.md](../../../PRODUCT.md) for behavior and Figma r5 for presentation. Keep existing
  supported modes, actions and lifecycle states even when the prototype omits them. Report missing
  data or unsupported flows explicitly. Never manufacture a metric, unlock, permission or history.
- Extend `OquTurboTheme`, `Modifier.appBackground()` and shared UI. Map the Sunprint collection
  `6:3` to semantic roles. Light uses cream #FFF9EF, ink #271C45 and violet #5734C7.
  Orange #FF834A is decorative. Read dark values directly. Use the editable sun from node `3:2`
  for invitation and milestones. Keep timed stimuli free of decoration.
- Use the 4-unit grid, 20 dp phone inset, 12/20/32 dp corners, minimum 48 dp targets and visible
  3 dp focus treatment. Map type to scalable sp. Check Manrope, IBM Plex Mono and Noto Sans coverage
  including Ә Ғ Қ Ң Ө Ұ Ү Һ І. Verify redistribution terms before bundling fonts. Record substitutions
  and compare line breaks. Press 120 ms, milestone 240 ms, instant equivalent with reduced motion.
- Put portable UI in `commonMain`. Use typed routes, Koin at route boundaries and state/callbacks
  in leaves. Keep platform APIs in matching source sets. Verify graph and DI assembly in each consumer.
  All visible text and accessibility labels use Compose Resources, matching `values`, `values-ru`,
  `values-kk` and `AppResource`. Seek native review of the reading prompts and Kazakh score copy.
- Use the activity journal for recent data and `observeTotals()` for lifetime values. Only finished
  sessions count. Compare records in the same game, mode and applicable variant. Award one XP per
  correct answer, 500 XP per level and five levels per rank. Recomposition must never duplicate writes.
- Every game row includes ready, active, feedback, supported interruption, result, retry and exit.
  Include mode choice where supported. Validate actual timing and scoring. Keep shared game screens
  usable without hub navigation. Check both narrow and wide layouts, large text and both themes.

## End-to-end acceptance

Use test doubles, seeded storage and controllable clocks where supported. These are independent
illustrative scenarios. Keep fixture values in previews or tests. Never ship auto-entry, skipped rounds,
prototype restart controls or fixed player data. If real scoring cannot produce an example, test its
presentation separately and record the valid gameplay equivalent.

**25 · Daily training.** Start level 5 at 470/500. Seed Number Sprint Classic, Wide Eye Words and
Don't Tap Four letters with targets 12/6/8 and existing bests 14/9/10. Score 9 with six correct,
then retry for 12 with eight correct. Check 0/3 then 1/3. Leave, return and resume Wide Eye.
Finish with 7 and 8 correct respectively. Verify 3/3, +29 XP across four attempts, 499/500 and
completed Today after reload. Only qualifying daily launches advance the persisted plan.

**26 · Personal best.** Begin with one daily step done and level 5 at 496/500. Select Memory Grid
Reverse with best 10. Watch top left, center, bottom right and tap backward. Complete a session.
For the record fixture use 12 points, eight correct and 42 seconds. Verify the Reverse series
8 → 10 → 12, level 6 at 4/500, replay with best 12 and activity on Today with the plan still at 1/3.
Cancel the replay and verify no extra completion or XP.
