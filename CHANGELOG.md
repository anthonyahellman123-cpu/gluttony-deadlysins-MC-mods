# Changelog

## 0.18.0 — Envy Phase 1

- Add Apple of Invidia, six permanent passive inheritances, dynamic effectiveness dilution, H statistics and restricted Mammon shop.
- Integrate separate inherited progression, one defensive follower, and cross-Sin damage/kill exclusions.
- Add trial-only healing suppression and vanilla inventory/XP preservation for natural and inherited Wrath awakening.
- Bump network protocol to 20; add Envy arithmetic tests and documented runtime risks. No Virtues.

## 0.17.0 — Lust Phase 1

- Add Apple of Luxuria with Hero of the Village gate, personal trade credit, four recruit classes and five permanent command ranks.
- Add global and individual follower progression, owner-aware combat, life-stage transitions, equipment exchange, and storage/resting.
- Add H roster, hold-G command wheel and bound Soul Vessel; preserve existing Sin IDs and increment packet protocol to 19.
- Revise the existing Gula apple recipe to three Nether Stars, two enchanted golden apples, two rotten flesh and one glistering melon. No change to Gluttony scaling.
- Add configurable trade, combat and progression defaults and arithmetic regression checks. Runtime validation and remaining limitations are tracked in docs/LUST_PHASE_1.md.
- No Envy or Virtues.

## 0.16.0 — Sloth Phase 1

- Add Sloth's Apple, persistent indirect-kill progression, standard maximum-health attribute bonus and configurable taunt.
- Defer post-mitigation damage across independent hit timers, share a configurable portion with attackers, and use silent nonlethal HP installments.
- Add a separate debt/health HUD and H overview without replacing vanilla hearts.
- Add provisional server config, arithmetic tests, and packet protocol 18. Recipe and runtime verification are pending.

## 0.15.0 — Wrath Phase 2

- Wrath's Apple: nine-slot recipe and one-time next eligible enchanting-table weapon guarantee.
- Blood is now mB (50 per heart); migrate stored 0.14.0 blood once. Expose Forge fluid capabilities, optionally use EvilCraft blood.
- Normal and Frenzy lifesteal heal actual HP; missing HP grants attack damage and normal lifesteal. Upgrade extraction speed, hearts and Frenzy in H.
- G toggles Blood Slash with the owner's awakened weapon: 2-block forward arc or 15-block piercing flight, 100% attack damage, 50/75 mB per cast.
- Awakened weapon is unbreakable and retained from actual owner death drops, without recall. Existing item NBT and enchantments preserved.
- Coin of Mammon becomes edible Apple of Mammon; legacy registry ID, recipe and awakening outcome retained.
- Update packet protocol to 17; fix held G repeatedly toggling.
- Expand calculation regression tests. Runtime modpack testing remains necessary.


## 0.14.0 — Wrath Phase 1

- Added natural Sin Wrath, dormant Seed of Wrath enchantment and enemy-bound awakening trial.
- Added persistent blood and permanent health investment, always-on 10% max-HP/second self-drain (1 HP floor), raw-damage lifesteal and lethal overflow protection.
- Exposed health and attack damage through ordinary attributes; registered syncable blood capacity and extraction attributes. Added basic server-synchronized HUD and H panel.
- Added `/wrath invest <HP>` and `/wrath abandon`, server-side provisional balance configuration and pure calculation regression checks.
- No new weapon attacks, Virtues, models, particles or deliberate changes to other Sins. Network protocol 16 requires matching client/server versions.


## 0.13.13 — Reconciled source baseline (2026-12-21)

Documentation and repository synchronization only. The existing 0.13.13 development history was fast-forwarded to main; no gameplay code, save format, configuration or asset changes were made.

### Recovered changes since main's 0.11.3 baseline

- Greed: completed resource-family defaults and expanded recipe/transformation appraisal coverage; removed the unfinished customer Market path.
- Pride: replaced the dash with Lucifer's Fall, including charge stages, live-health damage sequencing, expanding shock fronts and trial-specific effects.
- Gluttony: selectable abilities with per-ability target filtering; server-controlled Devour charging, growing maw, teeth and extraction bonus; Soul Siphon and Beelzebub effects.
- Interface: synchronized ability displays, updated particle presentation and Sin panel sigil watermark.

### Documentation

- Updated the README to describe the actual recovered 0.13.13 implementation.
- Clarified source comments for ability charge, extraction and appraisal-related behavior.
- Updated Greed implementation notes to distinguish resource-family defaults and the unavailable customer Market from earlier plans.

### Validation

The original recovered source commit `3ddeb62f21b5e9013386099650687b9143781b89` passed the GitHub Actions Java 17 Gradle build. The uploaded JAR's Devour bytecode was compared with its recovered source. This documentation pass does not claim a new runtime or binary-equivalence test.

No version bump: gameplay remains 0.13.13.
