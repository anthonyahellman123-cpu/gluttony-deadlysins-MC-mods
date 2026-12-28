package com.anthonyahellman.gluttony.registry;

import com.anthonyahellman.gluttony.GluttonyMod;
import com.anthonyahellman.gluttony.item.CursedAppleItem;
import com.anthonyahellman.gluttony.item.CoinOfMammonItem;
import com.anthonyahellman.gluttony.item.PrideSolItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GluttonyMod.MOD_ID);
    public static final RegistryObject<Item> CURSED_APPLE = ITEMS.register("cursed_apple", CursedAppleItem::new);
    public static final RegistryObject<Item> PRIDE_SOL = ITEMS.register("pride_sol", PrideSolItem::new);
    public static final RegistryObject<Item> COIN_OF_MAMMON = ITEMS.register("coin_of_mammon", CoinOfMammonItem::new);
    public static final RegistryObject<Item> WRATH_APPLE = ITEMS.register("wrath_apple", com.anthonyahellman.gluttony.item.WrathAppleItem::new);
    public static final RegistryObject<Item> SLOTH_APPLE = ITEMS.register("sloth_apple", com.anthonyahellman.gluttony.item.SlothAppleItem::new);
    public static final RegistryObject<Item> LUST_APPLE = ITEMS.register("lust_apple", com.anthonyahellman.gluttony.item.LustAppleItem::new);
    public static final RegistryObject<Item> ENVY_APPLE=ITEMS.register("envy_apple",com.anthonyahellman.gluttony.item.EnvyAppleItem::new);
    public static final RegistryObject<Item> SOUL_VESSEL = ITEMS.register("soul_vessel", com.anthonyahellman.gluttony.item.SoulVesselItem::new);
    private ModItems() {}
}
