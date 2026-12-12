# Daily Mind — Figma design brief

To delegate this brief, start with the [orchestrator prompt](ORCHESTRATOR.md#start-or-resume).
The [task queue](TASKS.md) links all 27 assignments and tracks their review status.
The [design system record](DESIGN_SYSTEM.md) keeps decisions consistent across sessions.

Design a multilingual brain-training app that makes short, regular practice enjoyable. Someone with a few
minutes to spare should be able to start an exercise, understand how they did, and decide what to try next.

The design should answer three questions at a glance.

- What can I practice today?
- How am I doing?
- What can I work toward next?

## Audience and creative direction

Design for people fitting practice into everyday life, from a student between classes to a returning player
trying to beat a personal best. Make the first round easy to understand and the hundredth quick to start.

Create an original visual identity. Explore typography, color, illustration, iconography, navigation, and
composition freely. Aim for a warm, intelligent, playful feel. Give each game a recognizable motif drawn from
its mechanics, such as a fading sequence of digits or a path through a grid.

Let the energy change with the task. Invite exploration when choosing a game, keep the play area calm during
timed decisions, and save expressive motion for milestones. Use brief, encouraging language that explains
what happened and gives the player a useful next step.

## Daily practice

Give players a clear choice between guided training and independent play. Make today's next exercise easy
to find. Show completed steps, the next target, and how much of the plan remains. Keep weekly activity,
recent personal bests, and progress toward the next level available without competing with the next action.

Daily Training contains three exercises, one each from **Number Sprint**, **Wide Eye**, and **Don't Tap**.
The daily plan sets the order, modes, and score targets. Players can return to the same plan throughout the day.

| Moment | What the player should see and be able to do |
| --- | --- |
| First visit | Understand the plan and start the first exercise without needing previous results. |
| Returning mid-plan | Recognize completed exercises and resume at the next unfinished one. |
| Before an exercise | Learn the rule, see the score target, and start when ready. |
| Below target | Compare the score with the target and retry the same exercise. |
| Target reached | See the completed step and continue to the next exercise. |
| Plan complete | Celebrate all three results, review progress, and optionally choose another game. |

Independent play counts toward practice activity. Only qualifying attempts launched through the daily plan
complete its steps. Make that distinction clear even when the same game is available through both paths.

## Game library

Help players choose by skill or by game. Give each exercise a distinct visual cue, a short explanation of
the task, and a way to start. When a game has multiple modes, explain how the challenge changes and show
the personal best for the selected mode. Include custom settings for Number Sprint.

| Game | Skill | Player action |
| --- | --- | --- |
| Number Sprint | Numerical memory | Memorize a number, then enter it after it disappears. |
| Wide Eye | Peripheral vision and reading | Recall briefly displayed characters or words, identify their positions, or spot the different word. |
| Don't Tap | Attention and impulse control | Tap only when an item matches the rule. Let everything else pass. |
| Memory Grid | Visual and sequential memory | Repeat a sequence forward or backward, or recall a set of cells flashed together. |
| Word Flow | Reading comprehension | Choose the word that completes a sentence before time runs out. |
| Dual Focus | Divided attention | Watch two lanes and tap shapes that match the target for their lane. |
| Rotation Match | Spatial reasoning | Decide whether two patterns match after rotation. Reflections count as different. |
| Number Trail | Visual scanning | Find and tap numbers in ascending order before time runs out. |
| Symbol Count | Selective attention | Count a target shape among distractors and choose the correct total. |
| Rule Switch | Cognitive flexibility | Alternate between even or odd and below or above five after each correct answer. |

## Gameplay and results

Design a recognizable rhythm across games while giving each task the space and controls it needs.

1. **Prepare.** Explain the rule with a short example. Include mode selection, a ready state, and a countdown
   where appropriate.
2. **Play.** Prioritize the stimulus and response controls. Keep relevant rules, score, and remaining time
   readable as difficulty increases. Keep controls stable during timed interactions.
3. **Respond.** Make correct answers, errors, and timeouts immediately distinguishable. Show the expected
   answer when useful. Include interruption, pause, and resume states where supported.
4. **Review.** Show the final score, correct answers, duration, personal best, XP earned, and level progress.
   Make the next action fit the context, whether that is retrying, continuing training, or changing games.

Create separate result treatments for a first attempt, an ordinary finish, a new record, a level increase,
and a completed daily plan. Compare only attempts from the same game, mode, and relevant settings. For example,
a custom Number Sprint attempt should be compared with the same configuration. When history is limited,
explain what players will be able to see as they practice.

## Progress and personal identity

Help players distinguish **how often they practice** from **how they perform**.

- **Consistency.** Show active days, practice streaks, weekly goals, completed plans, and time spent training.
  Make a day with independent practice distinguishable from a day with a complete plan.
- **Performance.** Show trends, personal records, correct answers, and session history. Let players explore a
  period, then inspect a specific game and mode. Clearly label period summaries and lifetime totals.
- **Progression.** Award one XP per correct answer. Each 500 XP advances one level, and each rank spans five
  levels. Show the next milestone and make achievements, locked rewards, and earned titles easy to understand.
- **Profile.** Give players a place to personalize their avatar, display name, and title, review achievements,
  and manage language, appearance, and optional practice reminders.

## Accessibility and localization

Design mobile-first for Android and iOS. Adapt the experience to tablets, desktop, and web. Keep game boards
and answer controls usable on small screens and comfortable to scan on wide displays.

Provide light and dark themes. Test English, Russian, and Kazakh with realistic labels, larger text, and
fonts that support Kazakh Cyrillic. Use strong contrast, comfortable touch targets, and feedback that works
without color or motion. Provide reduced-motion alternatives for transitions and celebrations.

## Figma deliverables

- An original visual identity and design foundations covering typography, color, spacing, icons, and motion.
- Reusable components built with Auto Layout, variables, and variants for interaction states and themes.
- Responsive layouts for daily practice, game discovery, all ten games, results, progress, profile, and settings.
- First-use, loading, empty, disabled, error, recovery, and success states where relevant.
- Two connected prototypes that demonstrate the journeys below.

### Prototype 1 — Complete today's training

Start a daily plan, miss a target, retry successfully, leave and return to the unfinished plan, then finish
the remaining exercises. Show how the player recognizes that today's training is complete.

### Prototype 2 — Improve a personal best

Choose Memory Grid from the library, select reverse order, watch a sequence, and repeat it backward.
Finish with a new personal best, inspect the history for that mode, and start another attempt.
Show how this session contributes to practice activity while leaving the daily plan unchanged.
