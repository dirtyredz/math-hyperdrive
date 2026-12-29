# Freight Snake: deliver at the door (dk-18ff72b3), release 0.1.26

## Owner asks (verbatim)

| # | Ask (Mailbox, 2026-12-28) | Where |
|---|---|---|
| 1 | "lose the deli er button its delivered as soon as you get to the door" | Chosen scope 1 |
| 2 | "animate the freight going in." | Chosen scope 2 |
| 3 | "animate a wrong answer by the freight not fitting" | Chosen scope 3 |

## Chosen scope

1. Remove the Deliver button. The train head reaching the dock door delivers by itself. A route still
   being dragged delivers when the head arrives; the player does not have to lift or tap.
2. Motion ON, right load: the freight visibly goes in through the dock door, then the existing
   success flow (points, next question, Results).
3. Motion ON, wrong load: the freight visibly fails to fit the door (jams, bumps back, tumbles off),
   then the existing teaching card. Never Results or the card before the animation ends, including
   when Pause or Home is pressed mid-animation.
4. Unchanged: scoring, retry, second-miss reveal, points kept on Back to hub, storage keys, Motion OFF
   (no animation, same outcomes), accessibility controls able to complete a round.

Out of scope: other stations, new art style, sound, tidy work.

## Validation

- Metric: what happens on screen between the head reaching the door and the next card.
- Method: Folkvangr emulator with -gpu host, screen recording and frames of one right and one wrong
  delivery with Motion ON, plus one delivery with Motion OFF.
- Target: no Deliver button; delivery starts with no further input; right load is seen entering the door;
  wrong load is seen not fitting; both finish before the card or Results.
- Baseline: d5eb4b1 (button required, no door animation).

## Fast gate

CLAUDE.md fast gate; Android checks on ANU (fastCheck, androidDebug), serially.
