# Lust Phase 1 — 0.17.0

Forge 1.20.1, Java 17. The design in LUST_DESIGN.md remains the target; this document records implementation choices and limits. No Envy or Virtues.

## Player loop

Eat the Apple of Luxuria with the Hero of the Village advancement and no chosen Sin. Track personal trade XP from novice through Master (250 by default). Aim at a qualifying Master within eight blocks, press H and select Knight, Archer, Guardian or Cleric. Recruitment replaces the trading villager with a persistent combat follower; it is no longer a merchant. Five maximum owned slots unlock at 0/500/2,000/5,000/10,000 defeated HP. Follower-attributed hostile kills grant 5% max HP and 0.5% max HP as global HP and AD, respectively; deployed followers also get 20/15/10/5/5% of that gain according to total ownership. Doubles preserve fractions. Owner kills alone do not count. A final death releases a slot but retains global progress.

Hold G, move the pointer and release to issue Defend, Attack (opening crosshair target), Attack All or Passive; choose center to temporarily hold Soul Vessel. Q returns it and restores the parked hotbar stack. Right-click an owned follower to capture it, preserving HP/equipment/status effects/cooldown. H supports summon, rest, recall, home, permanent dismissal (confirmation), and exchanging gear with the selected held stack. Rest cleanses and heals 1% max HP per 200 ticks; it does not repair equipment or restore lives. Rest/recall/dismiss prohibited while combat-locked. Stored followers count toward capacity.

## Defaults and decisions

- Configurable global gain, personal training XP (250), following distance (12 blocks), guardian taunt radius (8), taunt cooldown (100 ticks) and combat lock (200 ticks).
- Hostile-only targeting (Enemy and Ender Dragon), no deliberate PvP. Direct final-hit attribution, rather than tracking every historical contribution. Clerics heal the lowest health fraction, with owner/allies/self eligible; passive order disables active healing as well.
- Base 20 HP and 2 innate AD; class bonuses and 100/75/50% life stages follow design. Gear contributes normal attribute modifiers; stage transitions transfer gear and restore effective max HP. No separate armor scaling.
- Existing Cursed Apple ID stays unchanged; shaped recipe matches SIN_APPLE_RECIPES.md. Lust recipe also matches. Existing saved Sin enum ordinals retained and Lust appended.
- Packet protocol 19 requires matching client/server. Vanilla entity rendering and temporary vanilla apple/vessel icons; final glyph art/audio not part of this milestone.

## Known limits and outstanding validation

- No historical trade audit exists in 0.16.0 saves; existing Masters need recorded training or an administrative migration, not automatically trusted. Reclassification is not implemented.
- Custom owner-aware controller uses vanilla navigation; safe fallback/recall requires loaded chunks and safe blocks. Manual cross-dimensional recall/home supports loaded destinations; no forced chunk loads or automatic cross-dimensional retrieval. Offline/absent owners' followers pause. Orphan cleanup, restart/crash atomicity and modded dimension behavior need runtime tests.
- Roster uses text slots and held-stack exchange rather than a dedicated portrait/inventory screen; temporary icons; wheel mouse capture and movement require playtesting. No separate hold-position order yet.
- Archer uses generated vanilla arrows, basic bow enchantments and weapon wear; full crossbow loading/multishot, modded ranged weapons, automatic Mending XP and complex modded attack hooks are not implemented. Armor and shield wear need in-game verification; damage and attribute limits may vary with mods.
- Gear is intended to drop only on final death (subject to loot gamerules) and return on dismissal. Ownership and incarnation checks reduce duplication risk but multi-player, logout, unexpected server shutdown and foreign mod event cancellation are not proven safe without testing.
- Build and arithmetic CI are not substitutes for launching Minecraft.

## Manual release checklist

1. Fresh player and existing 0.16.0 world: confirm all old Sins/IDs, H/G and recipes remain usable; validate both apple layouts and advancement/existing-Sin gates.
2. Two players train separate villagers; ensure another player's Master cannot be recruited. Pick every class, verify class stats and capacity progression; test Cleric with no killing blow.
3. Check owner/follower immunity, allied targeting, guardian shield wear, archer shots and cleric selection. Test hostile mobs, bosses, equipment/enchantments and competing mod events.
4. Kill a follower three times (villager, zombie, skeleton, then roster removal); check equipment NBT and exactly one final drop, including disabled mob loot; no sunlight conversion.
5. Test held G and movement, cancel tap, all orders, vessel Q, container opening, hotbar switch, death/logout and reload, stasis with effects; compare resting recovery and combat lock.
6. Summon/rest/recall/home/dismiss in multiplayer and across dimensions, including blocked/unloaded destination and stale packets. Verify no duplication, one identity per slot and global progression through deaths.
