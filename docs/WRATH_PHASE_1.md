# Wrath Phase 1 — blood and survival (0.14.0)

Forge 1.20.1 / Java 17. This is an initial functional framework, not a finished weapon ability system.

## Awakening
- Seed of Wrath is a very rare, one-level enchantment (table/books/commands). It accepts single weapons with a main-hand attack damage modifier, bows, crossbows and tridents. Test command: `/enchant @s demonsbountygluttony:wrath_seed 1` with an eligible held weapon.
- No natural Sin may be selected. An enemy's post-mitigation damage must cross the critical fraction from above, leaving the player alive. The exact responsible living entity and held item UUID are saved. The same seeded item must be held when the player kills that enemy; the awakened item gets an owner UUID tag. Phase 1 does not implement artifact attacks, item soulbinding or model changes.
- Healing through Forge's LivingHealEvent is canceled while the trial is active. Direct health writes by unrelated mods are outside that event. Death or choosing another Sin ends the trial. `/wrath abandon` also clears it, including if the enemy disappears. Trials persist across logout.
- Wrath is appended to the existing Sin enum; previous ordinal values and saved names are preserved.

## Blood economy
- Every server tick, take 0.5% of effective max HP (10% per 20 ticks), but never drain below 1 HP. Credit only the actual HP removed, including float rounding. This is a resource conversion, not a damage event. It continues even at full blood; creative/spectator and dead players are exempt.
- At the pre-armor LivingHurtEvent stage, credit raw positive damage attributed to the Wrath player, including projectiles, multiplied by the blood extraction attribute. Raw overkill is currently included; fully blocked/canceled attacks that never reach this event do not generate blood. If a later mod cancels damage after this stage, the blood is not retroactively reversed.
- Normal incoming damage spends HP. At final LivingDamageEvent, a lethal hit spends blood at the configured ratio for the portion that would reduce health below 1 HP. If insufficient, the blood is exhausted and normal lethal damage continues (vanilla totems/other mods may still intervene). Damage tagged bypasses_invulnerability, including /kill, is exempt. Empty blood by itself is not fatal.
- Blood and permanent HP persist through player clone, logout and Sin clearing. Capacity is derived from current effective maximum health; blood above a reduced capacity is discarded. No passive offline gain.
- `/wrath invest <HP>` consumes current blood and adds permanent HP, without healing or imposing a fixed progression ceiling. One command takes a positive integer count. Weapon-specific investment is deferred.

## Balance
Server config: world/serverconfig/demonsbountygluttony-server.toml. These defaults are provisional except the agreed 10% drain and 1 HP floor.

| Name | Default |
| --- | ---: |
| criticalHealthFraction | 0.20 |
| bloodCapacityPerHP | 2.0 |
| lifesteal | 0.10 |
| bloodPerLethalDamage | 2.0 |
| attackPerMaxHP | 0.10 |
| attackPerMissingHP | 0.10 |
| bloodCostPerPermanentHP | 10.0 |

Wrath attack bonus = effective max HP × attackPerMaxHP + missing HP × attackPerMissingHP. This single additive ATTACK_DAMAGE modifier is read by other mods and can receive their normal multipliers. Permanent bonus HP is added to MAX_HEALTH. Stable modifier UUIDs prevent repeated stacking. Blood capacity and extraction are registered, syncable player attributes: `demonsbountygluttony:blood_capacity`, `demonsbountygluttony:blood_extraction`. Current blood is server-only NBT, with client HUD snapshots. Vanilla/other-mod attribute caps still apply; no global cap changes are made. Infinite progression storage does not guarantee infinite effective vanilla attributes. Other mods must explicitly use custom attributes if they want their mechanics to depend on them.

## Verification
Pure arithmetic regression: run `bash tests/wrath-math.sh` with Java 17+. Full integration requires a Forge client/server.

Suggested runtime tests:
1. Back up a test world; verify Gluttony/Pride/Greed players and their abilities still work.
2. Enchant a weapon, let a hostile mob take you from above 20% to 1–4 HP at 20 max HP. Test potion/food healing, kill a different mob, then kill the exact attacker while holding the original seeded weapon. Test abandon, death, switching weapons, and save/reload.
3. At 20 HP, observe 2 HP/sec converted to blood until half a heart. Test at full blood, with HP modifiers, and with ordinary healing after awakening.
4. Compare raw damage against an armored and unarmored target. Verify blood gain, capacity clamp, and HUD in multiplayer.
5. At 10 HP and 40 blood with default ratio: final damage 5 leaves 5 HP; final damage 25 leaves 1 HP and 8 blood. Insufficient blood permits death. /kill bypasses protection. Repeat with absorption and a totem.
6. Invest one HP for 10 blood; verify effective HP, capacity and attack in /attribute; repeat with gear percentage modifiers, death and relog. Verify /sin clear removes bonuses and preserves data.
7. Test dedicated-server startup and client connection with matching protocol 16. Old clients must not join.

Not included: blood slashes, weapon/self upgrade menu, weapon investment, artifact rendering, balance/buildcraft or Virtues.
