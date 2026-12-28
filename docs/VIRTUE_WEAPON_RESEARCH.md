# The Roots of Fourteen — Virtue artifact research and direction

**Status:** Research and design notes only. Finish the seven Sins before implementing Virtues. Target: Minecraft Forge 1.20.1. Research reference: Witchfire. These user-supplied observations are reference summaries, not independent verification of the current game version. Use individual design principles to create original mechanics, models, effects and audio; do not reproduce specific weapons or protected assets.

## Reference mechanics (Witchfire)

| Reference weapon | Observed loop / design principle |
| --- | --- |
| Vulture (demonic crossbow) | A projectile seeks further targets after striking; high damage, scarce ammunition. Target choice and efficiency. |
| Falling Star (demonic launcher) | Aim marks a target for guided shots, with flight time increasing damage up to +100%; hipfire favors area damage. Deliberate travel and choice of firing mode. |
| Whisper (demonic stun gun) | High stun power creates opportunities for other attacks; utility matters. |
| Tempest (demonic ray gun) | Sustained hipfire ramps electrical damage; aimed concentrated beam spends more ammo; Shock/Decay synergy. |
| Soul Eater (demonic hand cannon) | Reveals vulnerable Soul Sigils while equipped; precise hits exploit them for stun. |
| Angelus (automatic rifle) | Aim generates protective wings; blocks grant strong offensive power at reduced fire rate; timed blocks reduce shield cooldown and stun melee threats. Defensive timing becomes offense. |
| Cricket (machine pistol) | Kills restore stamina/spell readiness; kill-then-dodge reloads; consecutive sequences build temporary damage. Momentum. |
| Echo (shotgun) | Delayed pellet explosions apply Burn, launch defeated enemies; lethal blasts spread Burn; slides reload shells and empower a shot. Positioning/movement as a resource. |
| Psychopomp (automatic shotgun) | Charged melee kills refill ammunition; repeated hits on one target ramp damage; kills recharge melee. Melee and ranged sustain each other. |
| Hypnosis (precision rifle) | Aim charges a shot; precise release timing adds damage; consecutive perfect shots unlock electrical damage. Patience and timing. |
| Hailstorm (sniper) | Consecutive critical hits generate ammunition. Accuracy improves efficiency. |
| Basilisk (sniper) | Critical hits activate a burning scope; further hits extend burn; burning critical kills empower continuous optic damage. Optics become an ability. |
| Frostbite (bolt-action) | Timed reloads empower attacks; freezing and damage bonuses; streaks unlock a double-damage shot and freezing trail. Mechanical rhythm. |
| All-Seeing Eye (bolt-action) | Bonuses near full/low target HP; critical hits create area effects; empowered crits spread Decay. Precision enables crowd control. |
| Hangfire (hand cannon) | Embedded projectiles detonate on reload; multiple marked enemies increase blast damage; Burn and larger terrain-charge coverage. Preparation pays off. |
| Duelist (hand cannon) | Kills unlock a challenge; precise follow-up empowers weapon, replenishes ammo and adds Burn; further kills extend it. Challenge and temporary power. |
| Nemesis (lever-action) | Critical hits mark enemies; killing transfers marks; Burn and fiery shocks at higher mastery. Successful execution propagates power. |
| Martyr (impaler) | Aimed hits magnetize enemies, attract embedded projectiles; terrain magnetization and projectile extraction create additional attacks. Prior shots remain battlefield resources. |
| Zweihander (melee) | Charged attacks release penetrating fire waves; bonus against stunned targets. Melee, crowd control and elemental synergy. |

User-provided reference links:
- https://witchfire.wiki.gg/wiki/Weapons
- https://witchfire.wiki.gg/wiki/Category:Demonic_Weapons

## Confirmed project philosophy

- Seven Virtues, seven Sins. Sins cultivate personal power by preying; Virtues cultivate sacred instruments of judgment by cleansing unholy creatures.
- A weapon should reward behavior that embodies its Virtue. Corrupted counterparts invert the behavior, rather than simply recoloring the sacred weapon.
- Five mastery tiers; unlock meaningful mechanics, not just larger numbers. Mastery V is a milestone, not an overall progression ceiling. Each artifact has its own original loop, activation conditions, limitations, anti-magic role, audio/visual identity and synergy.
- Seraphim is an exclusive holy culmination. Sins deliberately do **not** get a corrupted Seraphim or equivalent. Ordinary corrupted artifacts retain recognizable ancestry and trade-offs.
- Sacred engravings use Latin names on models (not necessarily inventory names); corrupted counterparts replace them with their opposing Sin names. Use the chosen original glyphs, not copied commercial symbols.
- Unified ivory, gold, silver and sacred light for Virtues; distinct Sin colors; Envy imitates acquired Sin identities with emerald distortion. Aim for cohesive polished artwork, restrained effects, recognizable sound cues, scalable rendering budgets and original/licensed assets.

| Virtue / Latin | Opposing Sin / Latin | Artifact direction |
| --- | --- | --- |
| Diligence / Diligentia | Sloth / Acedia | SMG — momentum and sustained effort |
| Patience / Patientia | Wrath / Ira | Sniper rifle — measured aim and precise timing |
| Humility / Humilitas | Pride / Superbia | Shotgun — controlled aggression, defensive/melee synergy |
| Temperance / Temperantia | Gluttony / Gula | Earlier assault rifle concept; research handoff lists launcher — resolve before implementation. Restraint and efficient use. |
| Charity / Caritas | Greed / Avaritia | Earlier armor assignment; protective/resource-sharing direction |
| Kindness / Benignitas | Envy / Invidia | Earlier shield assignment; protection, cleansing/nonlethal control |
| Chastity / Castitas | Lust / Luxuria | Earlier sword assignment; purification/resistance to corruption |

The research handoff called the last three assignments open, while prior conversation proposed armor, shield and sword. Keep those as prior design candidates rather than inventing a final reconciliation.

### Selected concept glyphs (reference sheet choices)

| Virtue | Choice | Sin | Choice |
| --- | --- | --- | --- |
| Temperantia | B | Gula | C |
| Patientia | B | Ira | C |
| Humilitas | C | Superbia | C |
| Caritas | B | Avaritia | B (refined coin-stack sheet) |
| Diligentia | C | Acedia | B |
| Castitas | B | Luxuria | A |
| Benignitas | A | Invidia | C |

Record the selections; use the existing master glyph reference artwork when available, not regenerated alternatives. This commit adds no art assets.

## Soul offerings and weapon progression

Latest agreed direction: replace direct weapon siphoning as primary progression with unholy soul offerings at a consecrated cross. One resource has two independent properties:
- Essence determines eligible upgrade types (e.g. undead, flame, infernal, sorcery, decay, resonance; labels are examples).
- Quality determines progression value (Petty, Lesser, Common, Greater, Grand, Demonic; numerical values not finalized).

Prayer at the cross can support personal proficiency, artifact consecration and selectable incantations/modifiers. Permanent personal blessings are a proposed secondary path, not an excuse to duplicate Mammon's stat economy. Reconcile earlier Combat Potential and direct weapon essence extraction with this new central system; avoid multiple redundant currencies.

Classify unholy eligibility separately from essence and quality. Use entity tags, detectable characteristics, data-driven rules, and explicit modded overrides. Prior examples: undead harmed by healing potions, snowball-vulnerable blazes, Nether-native creatures (natural spawn environment, not current dimension or dropped loot), magical attackers, Wither/decay, Warden/depths. Creatures can qualify for multiple essence categories. Nether origin alone does not prove unholy eligibility.

Quality: innate classification (ordinary, elite, miniboss, boss) establishes a baseline; recognized enhanced/modded elite status can raise it, including dangerous Apotheosis variants. Max HP alone is insufficient. Exact Forge/mod integration and mappings need auditing; no universal boss/rarity interface assumed. Previously discussed Wither/Warden high-tier mastery gates, repeat-kill diminishing returns, and anti-heal unlock through Wither still need reconciliation with offerings.

## Patientia concept (most developed firearm)

Confirmed intent: reward time spent aiming, with an empowered shot that penetrates four levels/targets and can seek another nearby eligible enemy aggressively ("extreme prejudice"). The exact meaning of four levels (targets vs armor vs blocks), additional-target count, charge duration, homing conditions, damage, cooldown and costs remain undecided.

Proposed mastery sequence:
1. Base precision rifle.
2. Aiming builds empowerment.
3. Fully charged shot unlocks penetration.
4. Secondary target seeking.
5. Stronger supernatural seeking/complete signature ability.

A sacred charge resonance, ready chime, empowered report and distinctive impacts/redirect cues are sound direction only. Consume accumulated charge when firing (proposed). Keep penetration count bounded separately from infinite damage progression. No direct copy of Hypnosis, Vulture or Falling Star.

## Other proposals and earlier concepts

- Diligence: momentum and maintained effort; Humility: restrained melee/ranged or defensive synergy; Temperance: resource management and deliberate attacks; Charity: helping others at personal cost; Kindness: protection/cleansing; Chastity: resist and purify corruption.
- Basic ammo synthesized by key, intentionally weak (earlier target: roughly 4 HP damage); essence-based specialized plating, anti-heal, effect absorption and temporary suppression of magical artifacts/Sin stat benefits during a fight. These are earlier concepts, not locked tuning or implementation.
- Earlier Seraphim direction: fuse mastered (tier V) four firearms plus sword; armor/shield remain separately usable. Inherits beneficial traits without their original individual restrictions; holy homing synergy, greater essence extraction. Cross-shaped revolver hammer, six wings, asymmetry, ivory/gold/dark steel, upright five-point symbol. The research handoff describes Flight of the Nephilim as a revolver; prior discussion named the revolver Seraphim/Malleus Dei and Flight of the Nephilim its ammunition. Confirm naming and relationship before implementation. No new Virtues code until Sins are complete.
- Weapon audio: original firing/cycling/reload/dry fire/synthesis/equip and tier-ability feedback. Shared mechanical ancestry, clean sacred resonance vs corrupted distortion, restrained volume and sound repetition. No copying reference-game audio.

**Open decisions:** Temperance weapon type, Seraphim/Flight naming, precise tier unlocks and mastery order (including Wither/Warden gates), final weapon/armor/shield progression, essence/quality tables, offering costs and mod compatibility tags. Defer all implementation until Lust and Envy are complete and the Sins have been tested.
