package com.anthonyahellman.gluttony;

import com.anthonyahellman.gluttony.registry.ModItems;
import com.anthonyahellman.gluttony.registry.ModBlocks;
import com.anthonyahellman.gluttony.registry.ModBlockEntities;
import com.anthonyahellman.gluttony.registry.ModMenus;
import com.anthonyahellman.gluttony.registry.ModParticles;
import com.anthonyahellman.gluttony.network.ModNetwork;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GluttonyMod.MOD_ID)
public final class GluttonyMod {
    public static final String MOD_ID = "demonsbountygluttony";

    public GluttonyMod() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        com.anthonyahellman.gluttony.wrath.WrathRegistry.register(modBus);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.SERVER,
                com.anthonyahellman.gluttony.wrath.WrathConfig.SPEC);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.SERVER,
                com.anthonyahellman.gluttony.sloth.SlothConfig.SPEC, "roots-of-sin-sloth-server.toml");
        com.anthonyahellman.gluttony.lust.LustEntities.register(modBus);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.SERVER, com.anthonyahellman.gluttony.lust.LustConfig.SPEC, "roots-of-sin-lust-server.toml");
        ModNetwork.register();
        modBus.addListener(this::addCreativeTabContents);
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS
                || event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.CURSED_APPLE);
            event.accept(ModItems.PRIDE_SOL);
            event.accept(ModItems.COIN_OF_MAMMON);
            event.accept(ModItems.WRATH_APPLE);
            event.accept(ModItems.SLOTH_APPLE);
            event.accept(ModItems.LUST_APPLE);
            event.accept(ModItems.ENVY_APPLE);
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.COFFER_OF_AVARICE_ITEM);
            event.accept(ModBlocks.GREEDS_VAULT_ITEM);
        }
    }
}
