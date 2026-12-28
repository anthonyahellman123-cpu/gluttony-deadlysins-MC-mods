# Lust (Luxuria / Asmodeus) — design specification

**Status:** Agreed design, pending implementation. Baseline: The Roots of Sin 0.16.0, Minecraft Forge 1.20.1. This document does not describe features already present in the build.

The design goal is a tactical squad-management Sin: cultivate followers through investment, preserve them through combat, and develop their individual and collective power. Follow the original rules of one natural Sin per player (future Envy exception) and uncapped overall progression; the follower count itself is capped.

## Awakening and recruitment

- Consume the Apple of Luxuria while having no other natural Sin and after earning the Hero of the Village advancement (not a requirement to keep the temporary effect active). See [Sin apple recipes](SIN_APPLE_RECIPES.md).
- A recruit must be a Master villager personally trained by the owner through trading. Track player UUID and personal trading contribution; a Master trained solely by another player does not qualify. Previously personally trained Masters should remain eligible.
- First recruitment starts with one available slot. Choose any supported combat class regardless of the villager's original trade profession.
- Reuse vanilla villager, zombie and skeleton visuals/entities wherever practical; implement owner-aware AI. Do not copy third-party mod code or assets without checking permission and licensing.
- Guard Villagers and MineColonies are possible design/technical references, particularly combat behavior and distinct roles. Neither is a required dependency at this stage.

## Roster and automatic progression

Follower kills—not Lust's personal kills—drive permanent progression. A qualifying kill is counted once, even if multiple followers contributed. The defeated enemy's effective maximum HP is the progression basis; do not round gains before storing them. The precise eligibility and attribution rules for modded mobs, passive mobs, PvP and indirect deaths remain to be finalized.

For defeated enemy maximum HP M:

- Global follower HP gain = 0.05 × M.
- Global follower attack damage gain = 0.005 × M.
- Both accumulate without a gameplay cap and benefit every owned follower, including future recruits.
- Individual progression is an additional share of the same global gain, independent of the killing blow, allowing Clerics to progress. Every deployed, living follower receives its share; all owned followers (including stored ones) count toward the multiplier to prevent storage manipulation.
- Permanent individual bonuses follow the follower across life stages and are lost on permanent death. Global progression survives all follower losses.
- Extra protection comes from equipment rather than automatic infinite armor progression; no automatic armor bonus for the initial design.
- Use standard Minecraft attributes where appropriate so other mods can read HP and attack damage. Engine/Forge attribute limits and extremely large values require testing.

| Total owned followers | Individual share of global gain |
| ---: | ---: |
| 1 | 20% |
| 2 | 15% |
| 3 | 10% |
| 4 | 5% |
| 5 | 5% |

Example: a Warden with 500 max HP provides +25 global HP and +2.5 global AD. With two owned, deployed followers, each also gains +3.75 individual HP and +0.375 individual AD. Display values rounded to two decimals; retain fractional precision in storage.

### Command capacity (permanent unlocks, not a spent currency)

| Rank | Slots | Cumulative defeated HP |
| --- | ---: | ---: |
| I | 1 | 0 |
| II | 2 | 500 |
| III | 3 | 2,000 |
| IV | 4 | 5,000 |
| V | 5 | 10,000 |

At Rank V the baseline global gain totals +500 HP and +50 AD. A roster can never exceed five owned followers, including storage and every life stage. Unlocks are not lost when a follower dies. Configuration and playtesting should allow tuning without changing stored progress.

## Combat classes

No class composition restrictions. The class modifiers and death-stage modifiers apply to innate stats (base, global, individual, and applicable class effects), not to equipment bonuses.

| Class | Innate HP | Innate offensive AD | Behavior |
| --- | ---: | ---: | --- |
| Knight | 100% | 100% | Frontline melee combat |
| Archer | 100% | 50% | Maintains range, uses bows/crossbows |
| Guardian | 150% | 25% | Taunts threats, protects allies, uses shields |
| Cleric | 100% | 0% | Converts innate AD into single-target healing |

Cleric: heal 25% of effective innate AD per cast, every 5 seconds, within 12 blocks. Prioritize the lowest remaining HP percentage among the owner and deployed allied followers; self-healing and multiple Clerics healing a target are allowed. No offensive attacks, equipment repair, resurrection or restoration of lost lives. Define exact target selection and handling of full-health allies in implementation.

Guardian: periodically taunt eligible enemies and prioritize threats to the owner and allies. Shield use respects normal durability. Taunt radius/cooldown and AI timing are open tuning decisions. No additional passive damage reduction.

Class assignment occurs at recruitment; whether/how later reclassification is allowed is unresolved. Standard ranged weapon damage and enchantments should be supported without unintended double multiplication; modded special attacks are not guaranteed.

## Survival and equipment

| Life stage | Innate stat effectiveness | Health on transition |
| --- | ---: | --- |
| Villager | 100% | Initial recruit |
| Zombie | 75% | Full effective HP |
| Skeleton | 50% | Full effective HP |
| Permanent death | None | No recovery |

The follower keeps a stable identity, class, owner, individual progression and equipment across both life transitions. Owned zombies and skeletons should not burn in sunlight. Ordinary healing, resting and Clerics do not restore lost lives. Prevent vanilla conversion/sunlight behavior from accidentally bypassing the cycle.

Equipment: real Minecraft gear in armor, main-hand and offhand slots, additive to innate stats and unchanged by life-stage penalty. Respect normal durability for weapon attacks, armor damage and shield blocks, including Unbreaking and Mending when supported. Implement and test mob-side durability without double damage or duplicated gear. Expose durability in H. Equipment transfers on resurrection and remains intact on storage; drops on permanent death only, exactly once. Permanent dismissal also requires a clear, consistent equipment handling policy (return/drop once, no duplication).

Friendly fire: owner and owned followers cannot harm their own followers (including melee, sweep, projectiles and other attributable attacks); hostile mobs and other players can still harm them. Ensure followers cannot attack each other or ordinary friendly villagers. Exact team/PvP and explosion/indirect-source policies need testing.

## G command wheel

Hold G to open a small radial overlay; select a sector with the mouse and release G to confirm and close. The four orders persist until changed:

- **Defend:** Follow and protect the owner, retaliate against threats.
- **Attack:** Target the designated entity (capture crosshair target when opening the wheel, validate on server).
- **Attack All:** Seek eligible nearby targets; do not indiscriminately attack friendly villagers, allies or players.
- **Passive:** Follow without engaging in combat.

Center: equip the bound Soul Vessel. Quick tap should do nothing; a deliberate hold and center selection equips the vessel. Q returns it to the dedicated slot rather than dropping it. Preserve the previously held item safely; prevent chest transfer, loss or duplication of the vessel. It is reusable and only works on the owner's followers. No additional keybind or permanent hotbar occupation.

The command overlay must not pause gameplay or interfere with movement. Orders should respond promptly, with restrained confirmation feedback. Use server-authoritative target validation. Reuse the existing target-filter concept where appropriate; exact PvP policy and optional movement-order controls (hold position separate from combat stance) remain proposals.

## H roster and movement

Five visible portrait slots (locked until unlocked), one per persistent follower identity. Show name, class, life stage, live HP, individual progression and equipment/durability. Manage equipment safely through server-backed inventory operations.

- **Teleport to me:** Bring an owned deployed follower to a safe position near Lust.
- **Send home:** Teleport to Lust's registered spawn point.
- **Despawn:** Store the follower through normal H resting mode, unavailable during combat.
- **Summon:** Restore the same stored follower once.
- **Dismiss:** Permanently kill/remove follower from roster without zombie/skeleton transition. Require confirmation; no dismissal in combat.

Use normal pathfinding and a vanilla wolf-style safe teleport fallback when a following follower is far away (12 blocks is proposed, configurable). Avoid solid blocks, lava, cliffs and overlapping destinations. Do not abandon assigned targets unless recalled or excessively far away; holding position disables auto-teleport. Cross-dimension travel is desired but must be implemented carefully against duplication. Exact teleport restrictions, unloaded chunks, unavailable spawn and owner death/disconnect behavior remain open.

## Two distinct storage modes

| Property | Soul Vessel (G) | H despawn/rest |
| --- | --- | --- |
| Availability | Physical right-click on owned follower, including combat | Out of combat only |
| Health | Preserve exactly | Slow recovery |
| Buffs/debuffs | Preserve and freeze durations | Cleanse effects |
| Cooldowns | Freeze | Resting behavior to be specified |
| Ownership, gear, XP, lives | Preserve | Preserve |

Resting recovery baseline: 1% of maximum HP every 10 seconds (about 16m40s from zero to full, subject to rounding); agreed direction, proposed tuning. No free heal upon resummon, no durability repair or life restoration. Prevent a battlefield-captured follower from immediately switching to H rest to bypass combat restrictions.

Use one authoritative roster record plus a stable follower ID, with mutually exclusive deployed/stored/dead state (not a duplicate entity snapshot inside the vessel). Validate all transition requests server-side, persist across relog/restart, and make entity/equipment removal and restore atomic/idempotent. Do not recreate a missing follower merely because its chunk is unloaded.

## Implementation order and validation (proposal)

1. Persistent owner/roster data; personal trade tracking; awakening/recipe; capped slots and qualifying kill progression.
2. Recruit and command baseline Knight/Archer AI, owner-safe targeting and teleport fallback.
3. Life-stage transitions, equipment persistence, durability, Guardian/Cleric.
4. H roster and G hold wheel, storage/return/dismiss and safe bound vessel.
5. Test in a real modpack: multiple players, trading credit, all classes including Clerics, scaling math, death/totem/conversion interactions, unload/reload and dimension travel, storage status effects and duplication attempts; polish visuals and sounds afterward.

Unresolved: exact qualifying enemy/kill attribution, trade-credit threshold (all XP versus qualifying personal contribution), combat lock duration, Guardian taunt timings, AI/navigation edge cases, class-switch policy, precise modded gear behavior, permanent dismissal equipment handling, and visual/sound assets. Configure provisional values; do not assume implementation already exists.
