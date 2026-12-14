# Augment Challenge + QoL Port Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Port the 증강 (Augment) challenge, animation-speed settings and dew/seed auto-pickup from 증강 픽던 v3.20 into ReARranged PD, and add runestone auto-pickup.

**Architecture:** New code (`augments/` package, two settings windows) is copied from the mod. Hooks into existing game files are merged **by hand**, hunk by hunk, from the mod's diff against vanilla SPD 4.0.2 (`57a4e06a4..3.20` in the mod repo). Every hunk line that mentions `atmosphere.`, `augments2`, `Aug2`, `Tracker2`, `SkillBar`, `seedfinder` is dropped.

**Tech Stack:** Java 11 source level, libGDX 1.14, SPD engine (`com.watabou.*`).

**Spec:** `docs/superpowers/specs/2026-12-14-augments-and-qol-design.md`

## Global Constraints

- Source of truth for ported code: mod repo `mekameka8340/-` tag `3.20`; vanilla base commit `57a4e06a4`. Diff with `git diff 57a4e06a4 3.20 -- <path>`.
- Augment text stays Korean, hard-coded, exactly as in the mod (including `challenges.augments*` in `misc.properties`).
- QoL settings text: English in `windows.properties`, the mod's Korean in `windows_ko.properties` (builder's call: the mod put Korean in the English file).
- Never port: atmosphere engine, Augment II, the mod's seed finder, renaming/logo/icons, "unlock everything" changes (HeroSelectScene, Document, WndRanking victory gate, WornKey), Bones/Badges seed-finder bits, `Item.atmoKnown`.
- Augment calls into `PostFX.flash`, `Ambience.slowMotion`, `Atmosphere.burst/burstCell` are deleted. `Ambience.enabled()` is replaced by `true`.
- New challenge: `AUGMENTS = 32768`, `MAX_VALUE = 65535`, `MAX_CHALS = 16`.
- Commit after each task on branch `claude/inspiring-cerf-56h3z0`.
- **Check in with the user before Task 3 and before Task 5** (user asked to be asked before each chunk).

## Verification method

The repo has no unit-test harness and the Android plugin can't be downloaded in this sandbox. Each task is verified by the compile check at `/tmp/claude-0/s/377853920035/scratchpad/compilecheck` (compiles SPD-classes + services + core against Maven Central libgdx):

Run: `cd /tmp/claude-0/s/377853920035/scratchpad/compilecheck && bash ./gradlew -q compileJava 2>&1 | grep -c "error:"`
Expected: `0`

Plus `grep -rn "atmosphere\|augments2" core/src SPD-classes/src` → no matches. In-game behaviour is tested by the user.

## Review Focus

1. Auto-pickup must never fire on teleport/knockback/leap — only when `Dewdrop.heroStep` was set by `Hero.actMove`. Check ReARranged's other movement paths (e.g. gun recoil, horse charge, Knight/Samurai dashes) don't set `heroStep`.
2. Full waterskin / full backpack: dew stays on the floor; seed/stone stays on the floor; no turn spent.
3. Old saves with no `AugTracker`: `Augs.active()` false, nothing changes; challenge bit 32768 unset.
4. Challenge window with 16 rows must fit a short landscape screen (WndChallenges/WndRanking row fitting from the mod).
5. ReARranged-only damage paths (guns, Knight/Medic abilities) still flow through `Hero.damage`/`attackProc` hooks — no double-application.

---

### Task 1: Animation speed settings

**Files:**
- Modify: `SPD-classes/src/main/java/com/watabou/utils/GameSettings.java` (frameSpeed/moveSpeed/missileSpeed/idleFast, keys `frame_speed`, `move_anim_speed`, `missile_speed`, `idle_anim_fast`, range 1–10)
- Modify: `SPD-classes/src/main/java/com/watabou/noosa/MovieClip.java` (`protected float animSpeed()` → 1f; `frameTimer += Game.elapsed * animSpeed()`)
- Modify: `core/.../sprites/CharSprite.java` (override `animSpeed()`; move/jump durations ÷ moveSpeed)
- Modify: `core/.../sprites/MissileSprite.java`, `effects/MagicMissile.java`, `effects/Chains.java`, `effects/Lightning.java` (× missileSpeed), `effects/Pushing.java`, `effects/Swap.java` (÷ moveSpeed)
- Modify: `core/.../windows/WndSettings.java` (`WndAnimSpeed` window + `btnAnimSpeed` in UI tab after vibrate, with `sep3`)
- Modify: `core/src/main/assets/messages/windows/windows.properties`, `windows_ko.properties`

**Interfaces:**
- Produces: `GameSettings.frameSpeed()/moveSpeed()/missileSpeed(): int`, `GameSettings.idleFast(): boolean` and setters.

- [ ] **Step 1:** Apply the mod hunks for the files above (source: `qol-anim.diff`), dropping `atmosphere.` lines.
- [ ] **Step 2:** Add message keys `windows.wndsettings$displaytab.anim_speed/anim_action/anim_move/anim_missile/anim_idle` — English: "Animation speed", "Action speed", "Walking speed", "Projectile speed", "Speed up idle animation too"; Korean values from the mod.
- [ ] **Step 3:** Compile check → `0`.
- [ ] **Step 4:** Commit `Add animation speed settings (from 증강 픽던)`.

### Task 2: Dew and seed auto-pickup

**Files:**
- Modify: `core/.../SPDSettings.java` (autoDew, autoDewMode + `DEW_OFF/DEW_UNLESS_HUNTED/DEW_UNLESS_SEEN`, autoDewFloor, autoSeeds)
- Modify: `core/.../items/Dewdrop.java` (`heroStep`, `steppingOnto`, `autoCollectNow`, `takeSeed`, `walkedOver`)
- Modify: `core/.../actors/hero/Hero.java` (wrap `move(step)` in actMove with `Dewdrop.heroStep = step; try{…} finally{ heroStep = -1; }`)
- Modify: `core/.../levels/Level.java` (end of `occupyCell`: `Dewdrop.walkedOver` for hero)
- Modify: `core/.../levels/features/HighGrass.java` (seed → `takeSeed`, dew → waterskin)
- Modify: `core/.../windows/WndSettings.java` (`WndAutoPickup`, `btnAutoDew`, `DisplayTab.dewLabel/openDewWindow`)
- Modify: messages `windows.properties` / `windows_ko.properties` (all `auto_*` keys from the mod)

**Interfaces:**
- Produces: `Dewdrop.heroStep: int`, `Dewdrop.steppingOnto(int): boolean`, `Dewdrop.autoCollectNow(): boolean`, `Dewdrop.walkedOver(Hero,int): void`; `WndSettings.WndAutoPickup` with `refresh()`.

- [ ] **Step 1:** Apply mod hunks (source: `qol-pick.diff`, `wndsettings.diff`), only the QoL lines.
- [ ] **Step 2:** In ReARranged's `Hero.actMove`, find every `move(step)` reached by a normal walking step and wrap only that one.
- [ ] **Step 3:** English message values: "Auto pickup", "Auto pickup: %s", "Current: _%s_", "Pick up dew", "Pick up seeds", "Also pick up items already on the floor", "Off", "Dew and seeds", "Dew only", "Seeds only", "incl. floor", "Not while an enemy is chasing", "Not while an enemy is in sight", "Stops when chased", "Stops when enemy seen", "Off". Korean from the mod.
- [ ] **Step 4:** Compile check → `0`.
- [ ] **Step 5:** Commit `Add dew and seed auto-pickup (from 증강 픽던)`.

**→ Check in with the user before Task 3.**

### Task 3: Augment challenge — package, challenge flag, startup

**Files:**
- Create: `core/.../augments/*.java` (all 15 files from the mod, verbatim except: remove `atmosphere` imports; delete `PostFX.flash(...)`, `Ambience.slowMotion(...)`, `Atmosphere.burst(...)`, `Atmosphere.burstCell(...)` statements; `Ambience.enabled()` → `true`)
- Create: `core/src/main/assets/sounds/aug_{silver,gold,prism,legend,tease,star,tick}.mp3` (copied)
- Modify: `core/.../Assets.java` (7 `AUG_*` sound constants + add to `all` list)
- Modify: `core/.../Challenges.java` (`AUGMENTS = 32768`, `MAX_VALUE = 65535`, `MAX_CHALS = 16`, `"augments"` in `NAME_IDS`, `AUGMENTS` in `MASKS`)
- Modify: `core/.../Dungeon.java` (on new game: `Buff.affect(hero, AugTracker.class).startNew()` when challenged)
- Modify: `core/.../SPDSettings.java` (`augmentPops`, `damageNumbers` if referenced by augments → default true)
- Modify: `core/.../windows/WndChallenges.java`, `WndRanking.java` (fit rows to height; no augments2 mutual exclusion)
- Modify: `core/.../scenes/GameScene.java` (Gizmo calling `Augs.checkPending()` each update; `add(new AugFx.Aura())`)
- Modify: `core/.../windows/WndHero.java` (AugTab icon tab when `Augs.tracker() != null`)
- Modify: `core/.../windows/WndSettings.java` (`chkAugPops` checkbox — and `chkDmgNumbers` only if augments read `damageNumbers()`)
- Modify: `misc.properties` + `misc_ko.properties` (`challenges.augments`, `challenges.augments_desc`, Korean, verbatim)

**Interfaces:**
- Consumes from mod: `Augs.active()`, `Augs.tracker()`, `Augs.checkPending()`, `AugTracker.startNew()`, `AugTab`, `AugFx.Aura`.

- [ ] **Step 1:** Copy files and strip engine calls as listed; compile check (expect errors only for missing hook targets in game files, none inside augments referring to atmosphere).
- [ ] **Step 2:** Apply challenge/startup/UI changes above.
- [ ] **Step 3:** Compile check → `0`; `grep -rn "atmosphere\|augments2" core/src` → none.
- [ ] **Step 4:** Commit `Add augment challenge package and challenge toggle (from 증강 픽던)`.

### Task 4: Augment challenge — gameplay hooks

**Files (hooks from `aug-hooks.diff` and `qol-pick.diff` Hero part):**
- Modify: `actors/hero/Hero.java` (updateHT, STR, accuracy, evasion, drRoll, speed, attackDelay, act→`AugX.heroTurn`, rest→`AugY.onRest`, attackProc→`Augs.onHit`, defenseProc→`Augs.onDefense`, damage→absorbPoison/reduceDamage/lastStand/afterLastStand/afterDamage, earnExp→scaleExp, level-up→`Augs.onLevelUp` + Korean level-up line, die→`Augs.tryRevive`)
- Modify: `actors/Char.java`, `actors/mobs/Mob.java`, `actors/buffs/{Healing,Hunger,Regeneration}.java`, `actors/mobs/npcs/Shopkeeper.java`
- Modify: `items/{Gold,Heap}.java`, `items/potions/Potion.java`, `items/rings/RingOfEnergy.java`, `items/scrolls/Scroll.java`, `items/wands/{Wand,WandOfBlastWave}.java`, `items/weapon/missiles/MissileWeapon.java`
- Modify: `levels/Level.java` (seal → `AugAllies.gather`, view distance → `Augs.vision()`), `levels/PrisonBossLevel.java`, `levels/traps/Trap.java`, `levels/features/HighGrass.java` (`AugX.onTrample`), `plants/Plant.java`

- [ ] **Step 1:** For each file, locate the mod's hunk context in ReARranged's version and insert the augment lines; skip `atmosphere`/`augments2` lines. Where ReARranged restructured a method (e.g. extra weapon types in `attackDelay`), apply the hook to every return path that the vanilla hook covered.
- [ ] **Step 2:** Compile check → `0`.
- [ ] **Step 3:** Commit `Hook augment challenge into hero, combat and items`.

**→ Check in with the user before Task 5.**

### Task 5: Runestone auto-pickup + credits

**Files:**
- Modify: `core/.../SPDSettings.java` (`KEY_AUTO_STONES = "auto_stones"`, `autoStones(boolean)`, `autoStones(): boolean` default false)
- Modify: `core/.../items/Dewdrop.java` (`takeStone(Hero, Item, int): boolean` same rules as `takeSeed`; in `walkedOver`, a `Runestone` on top of the heap is taken via `takeStone` — runestones are taken on walk-over regardless of the `autoDewFloor` switch, since they only ever lie on the floor; seeds/dew keep requiring `autoDewFloor`)
- Modify: `core/.../levels/features/HighGrass.java` (PetrifiedSeed stone drop → `takeStone` first, like seeds)
- Modify: `core/.../windows/WndSettings.java` (`stones` checkbox in `WndAutoPickup` after seeds; status/label text counts stones)
- Modify: messages (`auto_pick_stones` = "Pick up runestones" / "룬석 줍기"; status strings reworked to list what's on, e.g. "Dew, seeds, runestones")
- Modify: `core/.../scenes/AboutScene.java` (credit block: "Augment challenge, animation speed and auto pickup from 증강 픽던 by 하남자 매직심포니", link `https://github.com/mekameka8340/-`)

**Interfaces:**
- Produces: `SPDSettings.autoStones()`, `Dewdrop.takeStone(Hero, Item, int): boolean`.

- [ ] **Step 1:** Implement the above.
- [ ] **Step 2:** Compile check → `0`.
- [ ] **Step 3:** Commit `Add runestone auto-pickup and credit 증강 픽던`.
- [ ] **Step 4:** Push branch `claude/inspiring-cerf-56h3z0`.
