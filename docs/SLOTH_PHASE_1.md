# Sloth Phase 1 — 0.16.0

## Core loop

- Sloth's Apple is an edible test item (creative inventory or `/give @s demonsbountygluttony:sloth_apple`). It selects Sloth only if the player has no natural Sin. No recipe or distinct awakening trial is locked in yet.
- Armor, resistance and absorption mitigate the original hit normally. Sloth redirects part of the remainder to the living attacker when an eligible retaliatory hit succeeds. The rest is scheduled as HP debt. Original Thorns and Sloth retaliation are never reflected back, preventing recursive retaliation.
- Each retained hit is paid over `min(2 seconds per HP, unlocked duration cap)`, rounded to server ticks, with a minimum of one tick. The cap starts at 1 second and rises to 30 seconds. Independent timers overlap; new hits never renew old timers.
- Scheduled nonlethal HP loss directly adjusts current health without a new hurt call, knockback, armor check, or hurt sound. Vanilla healing is not blocked. Clients and other mods may still display their own health-change effects. For lethal installments only, the dedicated damage type bypasses armor, shield, resistance, effects, enchantments and cooldown, and uses the normal damage/death pipeline (including totems). The largest installment's attacker is credited if still resolvable.
- Debt persists across save/load and non-death player clones; death resets combat state but preserves progression. Creative/spectator players do not settle it until they resume survival. Void and other bypass-invulnerability sources are not deferred. Administrative Sin clear preserves unpaid debt.
- Only non-player kills whose final source is Sloth retaliation or vanilla Thorns grant progression. Direct attacks, projectiles, pets, and environmental kills do not. The vanilla MAX_HEALTH attribute receives the accumulated HP; no passive armor, attack damage, or speed bonus. Other mods can read the standard attribute. The stored kill/HP progression has no gameplay cap, though Minecraft/Forge attribute range limits and floating-point limits apply.
- G taunts nearby hostile mobs that can target the player, refreshed while the short taunt window lasts. No damage or crowd-control is applied by the taunt itself. Bosses or modded AI may ignore ordinary target assignment.
- H displays progression, deferral cap, redirect percentage, debt, HP/s and taunt cooldown. A separate small left-side HUD renders health in red and pending damage over it in grey; vanilla hearts remain unchanged for mods such as Slice of Life: Carrot Edition.

## Provisional server defaults

All are configurable in `roots-of-sin-sloth-server.toml`.

| Setting | Default |
|---|---:|
| Health per qualifying kill | +0.5 HP |
| Deferral cap gain per kill | +0.1 sec (max 30 sec total) |
| Start redirect | 10% |
| Redirect gain per kill | +0.2 percentage points |
| Redirect cap | 50% |
| Taunt | 12-block radius, 5 sec window, 10 sec cooldown |

Redirect shares **post-mitigation** damage rather than raw damage. Target mitigation reduces the reflected damage independently. If the retaliation is rejected, the damage stays on Sloth. These ratios, apple recipe/awakening, and broader environmental indirect-kill attribution are open for design review.

## Validation

`bash tests/sloth-math.sh` checks timing bounds, ratio caps and overlapping payments. The Forge Java 17 build and existing Wrath math tests are also run by CI.

Manual game checks still needed: eat the apple with/without existing Sin, test armor and absorption, simultaneous hits, regeneration, death/totem attribution, logout/relogin and dimension transfer, ordinary Thorns, repeated taunt, PvP, vanilla heart layouts and modpack compatibility. No Virtues or other new Sins are added.
