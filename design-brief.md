# Claude Design brief — PD Monitor

Paste this whole file. It is deliberately short: Claude Design needs the user constraints and the
screen list, not the clinical evidence base.

---

## Who this is for

A person aged 60–80 with Parkinson's disease, 5–12 years post-diagnosis, whose motor function
fluctuates through the day. Often assisted by a spouse or adult child. Mid-range Android phone.
India, English at launch.

**Design for the worst moment, not the best one.** In the OFF state this user has tremor, slowed
movement, reduced dexterity, and may be fatigued or anxious. If a screen only works when they are
ON, it fails exactly when the app most needs data.

Failure modes to design against:
- Small tap targets, tight spacing, anything requiring precision
- Fine drag gestures, swipe-to-action, long-press, double-tap on any critical path
- Timed pressure on navigation (timing inside a *test* is fine and intended)
- Multi-step flows to log a routine event
- Long instruction text
- Low contrast, small type

Requirements: large targets with generous spacing, high contrast, adjustable text (100–200%,
default 130%), audio instruction support, single-tap primary paths, and a caregiver who can act
on the patient's behalf with their own visible identity.

## Screens to design

**Priority 1 — event logging.** Used many times a day, often one-handed, often while OFF.
1. Home / today — next reminder, what's been logged, one-tap entry points
2. Log medication — from the patient's own list; "taken as prescribed" one-tap confirm; also
   skipped, delayed, and PRN
3. Log food — meal type, time, and a protein level picker using Indian foods (dal, paneer, curd,
   egg, chicken, fish, rice, roti); plus flags for caffeine, high fat, iron/calcium supplement
4. Log motor state — six options for the last 30 minutes: asleep, OFF, partial-OFF, ON without
   dyskinesia, ON with mild dyskinesia, ON with troublesome dyskinesia. This needs plain-language
   labels the patient understands, not clinical terms
5. Quick log — exercise, fall, freezing episode, note

**Priority 2 — test runner.** Runs up to ~32 times a day at the short-probe level.
6. Session start — what's coming, how long, skip option
7. Finger tapping — two large targets, alternating, 20 s per hand, live count
8. Sustained vowel — hold "ahh"; needs a clear level/quality indicator so the patient knows it's
   working, and a re-record prompt when quality gates fail
9. Read a passage — text presented at large size, scrolling handled without fine gestures
10. Free monologue — a prompt (today's weather, what you did, who you met) with a visible timer
11. Target detection — brief attention task
12. Session complete — confirmation only, no score

**Priority 3 — review and settings.**
13. Day view — one time axis showing tests, doses, meals, exercise, self-reported state. This is
    the hardest screen: dense clinical information for a patient audience
14. Trends — per metric, always with a shaded band showing normal variation. A point inside the
    band is noise, and the design must make that obvious at a glance
15. Settings — text size, contrast, reminders, quiet hours, sync
16. Consent — granular and revocable: audio retention, server processing, camera. Each explains
    what it enables and what happens on withdrawal

## Rules for the visual design

- **Never show a data point without its noise band.** At 30-minute cadence the patient sees their
  own scores constantly. Normal session-to-session variation is large. A bare line chart will read
  as decline and cause distress over nothing.
- **No red.** Do not colour-code performance as good/bad. The patient has a progressive condition;
  the interface should not deliver verdicts.
- **No notifications about downward trends.** Reminders to test, yes. "Your score dropped", never.
- Distinguish patient-reported state from app-measured state visually. They must never look like
  the same thing.
- Sessions are short and frequent. Zero-friction entry and exit matters more than polish.

## Deliverables

1. A design system: type scale, spacing, colour (accessible at high contrast, no red-for-bad),
   touch-target minimums, component library
2. The Priority 1 screens as high-fidelity mockups
3. Test runner screens 7–10
4. The day view and one trend view — these two need the most iteration
5. An OFF-state variant of the home screen showing how the interface simplifies under reduced
   dexterity
