# Augment challenge + QoL port from 증강 픽던 v3.20 — design

Source: https://github.com/mekameka8340/- tag `3.20` (SPD 4.0.2 based, GPLv3).
Target: this repo (ReARranged PD, SPD 4.0.2 based), branch `claude/inspiring-cerf-56h3z0`.

## Intent
Bring the mod's "증강" (Augment) challenge and its convenience features into ReARranged PD,
plus a new runestone auto-pickup that the mod does not have.

## Goals
- **Augment challenge** as a new challenge (16th). On level-up no max HP gain; pick 1 of 3 augment cards.
  All systems: tiers, rerolls, star upgrades, hidden legends, target legends, set bonuses, gamble cards,
  boss rewards, "증강" tab in the hero window, augment sounds.
- Augment text stays **Korean only**, exactly as in the mod (hard-coded strings).
- **Animation speed** settings (actions / walking / projectiles x1–x10, idle-follows-action toggle), in Settings → Display.
- **Auto-pickup** window (from Settings → Display): dew, seeds, and **runestones** (new) checkboxes;
  dew/seeds from trampled grass, optionally from the floor when walked over; runestones when walked over.
  Only on the hero's own walking step, costs 1 turn, not while an enemy is in sight / hunting (player picks rule).

## Non-goals
- Atmosphere visual engine (lighting, fog, water, grass, PostFX). Not ported.
- Augment II challenge, the mod's seed finder, the mod's renaming/logo/icons.
- Translating augment text.

## Augment visuals
- Ported: everything inside `augments/` itself (hero pop icon, set aura, flares, milestone text,
  build-complete effect, sounds, "augment pops" setting).
- Dropped: calls into the atmosphere engine (`PostFX.flash`, `Ambience.slowMotion`,
  `Atmosphere.burst/burstCell`, `Ambience.enabled`). These calls are removed; nothing replaces them.

## Approaches considered
1. **Port `augments/` as-is, strip engine calls, hand-merge ~300 lines of hooks into diverged files** — chosen.
2. Also port the whole atmosphere engine — rejected: 5.1k more lines, ~15 more heavily diverged files,
   and no region moods for ReARranged's Labs (26–31F) / Old Temple.
3. Rebuild flash/slow-mo/bursts with a small shim — rejected by the user; only built-in augment visuals.

## Constraints
- ReARranged's versions of Hero, Char, Mob, GameScene, WndSettings, etc. differ heavily from vanilla:
  hooks are merged by hand, never by copying files.
- Challenges: current 15 bits (MAX_VALUE 32767); Augment becomes bit 32768, MAX_VALUE 65535.
- Augments have no class-specific code, so they apply to all 12 classes. Hero MAX_LEVEL is 30 in both.

## Verification
Compile after each chunk (`./gradlew :desktop:compileJava` or equivalent). No in-game play test here;
the user tests in-game.

## Left to the builder
- Exact placement of the new settings UI in ReARranged's WndSettings.
- Credit line for the mod in the About screen.
- Order: QoL → Augments → runestones, with a check-in with the user before each chunk.
