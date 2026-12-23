# Wrath Phase 2 — 0.15.0
Forge 1.20.1 / Java 17. Upgrade from 0.14.0 with a world backup and matching client/server versions (protocol 17).

## Awakening and artifact
Wrath's Apple: rotten flesh / nether star / rotten flesh; healing potion / enchanted golden apple / healing potion; shulker shell / healing potion / shulker shell. Regular drinkable Instant Health I or II accepted; not other potions. The apple grants one persistent pending guarantee for the next eligible weapon at an enchanting table (not a book or anvil); it does not select a Sin. A hidden repeatable enchanted_item advancement observes successful table enchants. Seed is no longer discoverable randomly or from trades; existing seeded items are preserved. The 20% threshold and exact-enemy trial remain as in 0.14.0. Healing via Forge's heal event is canceled during the trial. Direct third-party health writes are not intercepted.

Awakened weapon gets an owner UUID, artifact UUID, and vanilla Unbreakable flag. Existing 0.14.0 artifacts get the flag when held. At owner death, the actual weapon drop is captured into pending storage, removed from the drops list, and restored to inventory (or kept pending if full). Existing inventory UUID check avoids restoring it twice if already retained. No recall, search, or recreation from world storage. Other death-drop mods and later event cancellation need runtime testing. The player may manually store or drop it.

## Economy
- 25 mB per HP (50/heart), starting capacity 1000 mB at 20 max HP; 50 mB per effective maximum HP.
- Old stored blood in HP-equivalent units is multiplied by 25 once; existing purchased HP unchanged.
- Drain is constant 10% effective max HP over 5/4/3/2/1 seconds, continuously, never below 1 HP. Only health actually removed yields blood. Creative/spectator/dead excluded. Excess at full capacity is lost.
- Attack bonus = 25% missing HP. Normal lifesteal = missing health fraction × 25%, on pre-mitigation outgoing damage, heals actual HP. Each slash hit follows that same event path; rate recalculates after each heal. No direct deposit. Later damage cancellation by other mods is not reversed.
- Health and attack modifiers use standard attributes. Blood capacity and extraction (lifesteal fraction) are registered player attributes, external mods may modify them. Vanilla/mod attribute caps still apply.
- Blood reserve is persisted in fractional mB; Forge capability transfers whole mB with simulate/execute separation and integer tank views. Actual storage is not constrained to int max. Select source fluid evilcraft:blood if installed/registered, otherwise demonsbountygluttony:blood (fallback container fluid, no placeable block or vanilla bucket added). Accept fallback blood as well. Sneak-use compatible held fluid container (Forge FluidUtil fills container first, then tries inserting). Actual EvilCraft machine/container interop is untested; machines must access player capability or a compatible container, not automatically connect to nearby players.
- Final damage that would kill spends 50 mB per damage HP beyond the 1 HP floor. If insufficient, exhaust blood and either trigger ready Frenzy or allow normal death/totem handling. /kill and bypass-invulnerability sources are exempt.
- Frenzy saves the triggering lethal hit at 1 HP, lasts five seconds, then subsequent damage is reduced and additional lifesteal heals HP. Cooldown measured in overworld game ticks, begins at activation, persists through death/logout; active state is cleared on death. No bonus lifesteal direct reserve gain.

## H shop
All purchases server-authoritative; buy one level per click. Starting values and proposed prices:

| Upgrade | Initial | Increment | Max | Price (mB) |
|---|---:|---:|---:|---:|
| Permanent hearts | vanilla 10 | +1 heart | uncapped progression | 250 flat |
| Extraction interval | 5 s | -1 s | 1 s | 500 +500 per previous level |
| Frenzy reduction | 10% | +10 percentage points | 90% | 250 +250 |
| Frenzy extra lifesteal | 5% | +5 points | 150% | 100 +100 |
| Frenzy cooldown | 300 s | -30 s | 60 s | 500 +500 |

Server config exposes costs, attack coefficient, normal lifesteal, threshold, capacity, slash costs; tier maxima and conversion fixed. /wrath invest <hearts> is a convenience alias for heart purchases, now measured in hearts instead of HP. /wrath abandon cancels a trial.

## Blood Slash
G with an owned artifact toggles; switching away disables it. Attack input sends only intent; server checks weapon ownership, Sin, cooldown (90% vanilla attack charge), no open server menu, and funds. If any living valid target is within 2 blocks of body center in a 120° horizontal forward arc with LOS, sweep all eligible targets for 50 mB; otherwise send a 15-block, 1.5 blocks/tick piercing slash for 75 mB. Both deal 100% live attack attribute snapshot per enemy; no vanilla hit gets added. Respect allies and PvP restrictions; projectile stops at solid collision, hits each target once, disappears if owner leaves dimension/dies. Basic sweep particles only. On insufficient funds the active slash does not cast or charge; toggle off to use vanilla attacks. No recall.

## Greed
Apple of Mammon reuses coin_of_mammon ID, same crafting recipe, same one-Sin restriction and awakening effect. Same item is eaten (zero nutrition, always edible) rather than instant-click; normal eating sound. Placeholder vanilla apple/golden apple model textures, no custom visual polish.

## Validation
Run bash tests/wrath-math.sh (Java 17). GitHub Actions builds Forge JAR. In-game tests still required: apple recipe rejects wrong potion; guarantee survives relog and triggers only once; trial exact UUID and no healing; soulbound death with keepInventory on/off and other retention mods; verify attributes and drain per tier, migration and transfer simulation; compare pre-mitigation lifesteal; both slash modes, blocking, duplicate hits, PvP and no dual vanilla hit; frenzy rescue/cooldown; shop prices/caps and concurrent purchases; Greed recipe and consumption plus existing Sins; dedicated server and EvilCraft fluid transactions.
