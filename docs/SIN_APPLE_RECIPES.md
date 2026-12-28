# Sin apple recipes — design decisions

**Status:** Documentation only, pending recipe/gameplay changes. Minecraft Forge 1.20.1; current source baseline 0.16.0. All layouts below are shaped 3×3 recipes. Existing item IDs and save compatibility should be preserved when changing recipes.

## Gluttony — Apple of Gula (existing Cursed Apple)

**Confirmed revised recipe** (approved after increasing entry cost to three Nether Stars):

| Left | Center | Right |
| --- | --- | --- |
| Nether Star | Nether Star | Nether Star |
| Enchanted Golden Apple | Apple | Enchanted Golden Apple |
| Rotten Flesh | Glistering Melon Slice | Rotten Flesh |

Ingredients: 3 × `minecraft:nether_star`, 2 × `minecraft:enchanted_golden_apple`, 1 × `minecraft:apple`, 2 × `minecraft:rotten_flesh`, 1 × `minecraft:glistering_melon_slice`.

The normal apple remains the center vessel. The revised cost addresses Gluttony's powerful scaling without changing its abilities or progression. This supersedes earlier draft recipes with golden carrots or cake. Preserve the existing awakening behavior (no gameplay rebalance requested).

## Lust — Apple of Luxuria

**Confirmed recipe:**

| Left | Center | Right |
| --- | --- | --- |
| Bone | Nether Star | Bone |
| Bottle o' Enchanting | Apple | Bottle o' Enchanting |
| Rotten Flesh | Emerald Block | Rotten Flesh |

Ingredients: 2 × `minecraft:bone`, 1 × `minecraft:nether_star`, 2 × `minecraft:experience_bottle`, 1 × `minecraft:apple`, 2 × `minecraft:rotten_flesh`, 1 × `minecraft:emerald_block`.

The emerald block, rotten flesh and bones represent the villager → zombie → skeleton life cycle. Experience bottles represent investment through trading (available from Master Clerics). Nether Star represents the high-tier cost; regular apple is the vessel.

Awakening: consume the apple with no existing natural Sin and the Hero of the Village advancement earned. The temporary Hero of the Village effect need not be active. Recruiting a personally trained Master villager is a subsequent recruitment requirement, not a second apple-consumption gate. See [Lust design](LUST_DESIGN.md).

## Scope

The desired recipes above are design updates, not live recipes in 0.16.0. No existing Greed, Pride, Wrath or Sloth recipes are changed by this document. Wrath's existing recipe is recorded in [Wrath Phase 2](WRATH_PHASE_2.md); its enchanted golden apple center is an existing exception to the new ordinary-apple convention and is not silently altered. Sloth's crafting recipe and Envy's recipe remain undecided. All Sin fruits should ultimately have an eating animation and unique 32×32 apple artwork using their selected glyphs, with individual Sin palettes. Names shown here are design labels, not instructions to change registered IDs.
