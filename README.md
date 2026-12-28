# The Roots of Sin

**Current source: 0.18.0 (Envy Phase 1)** · Minecraft 1.20.1 · Forge 47.4.10 · Java 17

Awaken one of the Deadly Sins and grow stronger through its own progression system. Gluttony, Pride and Greed are the established paths; Wrath has its blood economy, weapon ability and upgrade shop. Sloth now has its initial retaliation and deferred-damage loop. Lust adds a persistent follower roster. Envy can inherit the other six Sins at reduced effectiveness. Virtues are not implemented.

## Controls

- **H:** Open the interface for your awakened Sin. Gluttony can select its unlocked abilities and set each ability's target filter to MOBS, BOTH or PLAYERS.
- **G:** Invoke the selected Gluttony ability, cast Lucifer's Fall as Pride or open the Pouch of Mammon as Greed, toggle Blood Slash as Wrath, taunt as Sloth, or hold to command Lust’s followers.
- Only one natural Sin may be awakened at a time.

## Envy — Phase 1

Eat Apple of Invidia, then awaken each other Sin to inherit reduced persistent passives. H opens the inheritance roster; G opens the restricted Mammon shop after inheriting Greed. See [Envy Phase 1](docs/ENVY_PHASE_1.md) for mechanics and runtime checklist.

## Lust — Phase 1

Eat the Apple of Luxuria after earning Hero of the Village. Train a Master villager through trades, aim at them and open H to select a combat class. Follower kills grow the roster’s HP and AD; hold G for orders or the Soul Vessel. See [Lust implementation](docs/LUST_PHASE_1.md) for defaults, limitations and manual checks. The revised Apple of Gula recipe uses three Nether Stars.

## Sloth — Phase 1

Sloth's Apple awakens Sloth (test item; recipe pending). Indirect retaliation kills permanently increase HP, redirection and the deferral cap. Incoming damage is mitigated normally, then shared with its attacker and paid over time. G taunts nearby hostiles; H shows progression. See [Sloth Phase 1](docs/SLOTH_PHASE_1.md) for provisional tuning and runtime checks.

## Wrath — Phase 2

Eat Wrath's Apple to guarantee Seed of Wrath on the next eligible enchanting-table weapon enchant. Complete the existing enemy-bound, no-healing awakening trial. Your chosen weapon becomes unbreakable and soulbound; manually equip it to toggle Blood Slash with G. H opens the blood shop. The blood tank is a Forge fluid handler; sneak-use a compatible fluid container to transfer blood. See [Wrath Phase 2](docs/WRATH_PHASE_2.md) for tuning, migration and tests.

## Gluttony — Beelzebub

Eat the Cursed Apple and secure your first non-player kill to stabilize the awakening. Ordinary mob kills grant souls and permanently extract maximum health and attack damage. Lifetime souls determine the level (maximum 100); acquired attributes continue accumulating beyond that level. The current implementation stores extracted health and attack, not a separate armor or attack-speed pool.

| Ability | Unlock | Behavior in 0.13.13 |
| --- | --- | --- |
| Soul Siphon | Level 10 | Arms the next three qualifying hits for ten seconds. Grants 1.5 bonus souls per HP consumed. |
| Devour | Level 50 | Press G to lock a target and charge; press again to release the bite. |
| Beelzebub | Level 100 | Toggle the Cloud of Despair, a health-scaled aura that spends souls and extracts from surrounding targets. |

### Devour

- Charge reserves 1 HP per server tick, up to historical Gluttony maximum health minus 1. This reserve is tracked separately from live HP.
- Charging grants 85% incoming damage reduction, knockback resistance and restricted movement; incoming damage reduces the committed reserve.
- Each 20 committed HP adds one displayed tooth and +10% extraction effectiveness. The multiplier is continuous: `1 + committedHP / 200`.
- The bite uses live attack damage plus committed HP. On a successful hit, the player pays up to the committed HP from current health without falling below 1 HP.
- Stat extraction uses actual HP consumed, rather than overkill damage. The growing maw and HUD visualize charge and extraction; visible teeth are capped at 120 for rendering, not extraction.
- Losing the target cancels the charge. The HUD and effects are synchronized from the server.

### Beelzebub

The cloud spends one soul per pulse (every 10 ticks) and stops if it cannot pay. Its radius is `6 + 1.25 * sqrt(max(0, maxHP - 20))`, with a technical maximum of 512 blocks. A target's first successful bite per activation deals 10% of maximum HP; subsequent damage uses attack damage and accumulated extracted health.

Use `/gluttony stats` to inspect progression.

## Pride — Lucifer

Pride's Sol is crafted using an apple and four Nether Stars. Conquests reward +2 maximum health and +1 attack damage; completing a trial adds another +10 HP and +5 attack damage.

| Supremacy trial | Required kills | Effect on Lucifer's Fall |
| --- | ---: | --- |
| Ender Dragon | 12 | Grounding |
| Wither | 8 | Regeneration removal and healing suppression |
| Elder Guardian | 4 | Underwater pull |
| Warden | 2 | Two additional aftershocks |

Conquests continue accumulating after individual trial counters are completed.

**Lucifer's Fall** replaces the old dash. It unlocks after four boss conquests, begins while airborne and drives the player toward the ground. Passive charge grows through stages 0–V, with one stage every 30 seconds (150 seconds to full charge in this build). Casting spends the stored charge.

The landing impact uses 25% target maximum HP plus 50% live attack damage. Stage I and above add an expanding aftershock based on 25% missing HP plus 50% live attack damage. Completing the Warden trial adds 10% and 5% missing-HP echoes. Height and charge multiply these components; missing HP is evaluated when each wave reaches the target.

## Greed — Mammon

Eat the Apple of Mammon (legacy item ID coin_of_mammon) to awaken Greed. Use the Pouch of Mammon to divest appraised items into Avarice and purchase core, premium and pinnacle upgrades. The Vault holds invested assets for periodic returns; the Coffer consumes items for an appraisal-based payout.

Appraisals use explicit values, reliable recipe paths and six resource-family fallbacks. Unresolved items are not silently sold or destroyed. The separate customer Market is not implemented in this baseline.

See [Greed's design specification and implementation notes](docs/GREED_SPEC.md) for the economy and upgrade rules.

## Development

Build with Java 17 from the repository root:

```sh
./gradlew build
```

On Windows use `gradlew.bat build`. JAR output is in `build/libs/`. GitHub Actions also builds the project for changes to main and pull requests targeting main.

Keep source, version number and compiled JAR aligned: commit and push the corresponding source before delivering a build. See [CHANGELOG.md](CHANGELOG.md) for the recovered baseline and documentation history.
