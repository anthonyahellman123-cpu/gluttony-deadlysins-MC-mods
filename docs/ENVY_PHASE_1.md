# Envy (Invidia), 0.18.0

Forge 1.20.1. Original Sins remain exclusive natural paths. Invidia starts empty, consumes the other apples and completes their awakening requirements. Once acquired, inherited Sins cannot be toggled or individually removed. The administrative /sin clear retains saved progression, as in previous releases. Natural data and inherited progression are separated. Protocol 20 requires matching client and server.

## Confirmed design

| Inherited count | 1 | 2 | 3 | 4 | 5 | 6 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Effectiveness | 100% | 60% | 45% | 35% | 27% | 20% |

The 50% inherited baseline is multiplied by effectiveness; raw permanent stats are retained, not repeatedly nerfed. No original active abilities. Apple of Invidia: enchanted golden apple / dragon head / netherite block; nether star / enchanted golden apple / nether star; totem of undying / echo shard / enchanted golden apple.

- Gluttony: original first-kill/hunger awakening; 50% passive extraction of target HP and AD, using the original level-based extraction fraction. Soul XP bar uses max(1, 0.5×max HP + 0.75×armor) times the normal level soul multiplier. No spendable souls, Devour, Siphon or aura. Retaliation kills count; follower kills do not.
- Pride: half the original +2 HP/+1 AD per conquest, +10 HP/+5 AD per trial, +25% baseline and trial boss-damage bonuses. Same four conquest species and existing boss classifier; no non-boss penalty, Fall or retaliation/follower conquest credit. Existing finite trial counters and lifetime conquest progression remain.
- Greed: sell and buy through G, original prices, half base/premium stat and yield bonuses before dilution; no Vault, Coffer, Pinnacles, Contract or Compound Interest. Ordinary natural-Greed shop remains unchanged. Server rejects forbidden purchases.
- Wrath: consume apple, enchant weapon, complete the same enemy-bound critical-HP trial, then lose dependence on the weapon; no unbreakable/soulbound artifact, slash, constant drain, lethal absorption or frenzy. 12.5% max lifesteal, 12.5% per missing-health fraction of Wrath-specific effective HP (base 20 plus effective blood investment), 1 mB per actual mitigated HP damage, 250 mB per heart. Effectiveness applied to leech, fury, blood collection and effective purchased HP. No blood/lifesteal or trial completion on retaliation. Envy must consume its own Wrath apple before starting the trial. Blood is persistent internal currency, with no forced drain. External fluid access remains natural Wrath only.
- Sloth: 50% of normal retaliation scaling and indirect-kill HP scaling before dilution. Envy receives the original damage normally; no deferral, damage redirection or taunt. Thorns/retaliation kills progress Sloth and Gluttony, not Pride. No retaliation feedback or Wrath lifesteal.
- Lust: personally train Master villager after Hero of the Village. One permanent defensive follower, four classes and three life stages; original gear and roster management, no wheel, no vessel, no attack commands. Global/personal gains use 50% rates before dilution, not base HP/AD. Only follower kills advance Lust. Cleric heals normally except during Wrath trial.

## Shared Wrath trial changes

Both natural and Envy trials block Forge LivingHealEvent and direct LivingEntity.setHealth increases (Forge coremod targeted at the 1.20.1 mapped method). Totem rescue is disabled during the trial. Trial death escrows actual vanilla inventory slots, carried cursor stack and XP before drops, clears the trial, and restores on clone; if global keepInventory is already true vanilla handles it. No global gamerule mutation. A canceled death restores the escrow on the next living tick. Natural awakening still grants its owned weapon; Envy does not.

## Open verification

- CI arithmetic/Forge compile are not a runtime test. Verify coremod method transformation on both dedicated server and integrated client, including direct setHealth, event healing, cleric, stat growth, totems, canceled death, logout/reload, XP and inventory without duplication. Mods that bypass setHealth itself or directly alter synchronized entity data are outside the guard. Curios/other inventories are not covered by vanilla inventory escrow; their own death policies still apply. Crash atomicity and unusual death/clone event ordering require testing.
- Validate Envy's H overview and companion recruitment target, shop access/hidden Pinnacles, player-specific natural/inherited data and /sin clear behavior, all cross-Sin kill paths, fractional bonuses after each new inherited Sin, and modded boss classification.
- Sloth's original apple remains creative/test-only because its recipe was not agreed; this also means survival-only Envy cannot inherit Sloth until that recipe is finalized. No Virtue, visual overhaul or additional original Sin rebalance.
- Wrath-specific HP basis (20 plus its effective investment), missing-health lifesteal curve and private blood storage are implementation choices; confirm in playtests. Existing Forge attribute limits still apply.
- Temporary vanilla apple icon and text-oriented UI, no art/audio polish.
