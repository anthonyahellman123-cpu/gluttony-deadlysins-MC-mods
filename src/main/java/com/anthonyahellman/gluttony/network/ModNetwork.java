package com.anthonyahellman.gluttony.network;

import com.anthonyahellman.gluttony.GluttonyMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "20";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GluttonyMod.MOD_ID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals
    );

    private ModNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, SinAbilityPacket.class,
                SinAbilityPacket::encode, SinAbilityPacket::decode, SinAbilityPacket::handle);
        CHANNEL.registerMessage(1, AbilityStatePacket.class,
                AbilityStatePacket::encode, AbilityStatePacket::decode, AbilityStatePacket::handle);
        CHANNEL.registerMessage(2, AvariceValuesPacket.class,
                AvariceValuesPacket::encode, AvariceValuesPacket::decode, AvariceValuesPacket::handle);
        CHANNEL.registerMessage(3, GreedStatePacket.class,
                GreedStatePacket::encode, GreedStatePacket::decode, GreedStatePacket::handle);
        CHANNEL.registerMessage(4, PrideStatePacket.class,
                PrideStatePacket::encode, PrideStatePacket::decode, PrideStatePacket::handle);
        CHANNEL.registerMessage(5, GluttonyAbilitySelectionPacket.class,
                GluttonyAbilitySelectionPacket::encode, GluttonyAbilitySelectionPacket::decode,
                GluttonyAbilitySelectionPacket::handle);
        CHANNEL.registerMessage(6, GluttonyTargetModePacket.class,
                GluttonyTargetModePacket::encode, GluttonyTargetModePacket::decode,
                GluttonyTargetModePacket::handle);
        CHANNEL.registerMessage(7, PrideVfxTestPacket.class,
                PrideVfxTestPacket::encode, PrideVfxTestPacket::decode,
                PrideVfxTestPacket::handle);
        CHANNEL.registerMessage(8, SoulSiphonVfxPacket.class,
                SoulSiphonVfxPacket::encode, SoulSiphonVfxPacket::decode,
                SoulSiphonVfxPacket::handle);
        CHANNEL.registerMessage(9, DevourVfxPacket.class,
                DevourVfxPacket::encode, DevourVfxPacket::decode,
                DevourVfxPacket::handle);
        CHANNEL.registerMessage(10, BeelzebubVfxPacket.class,
                BeelzebubVfxPacket::encode, BeelzebubVfxPacket::decode,
                BeelzebubVfxPacket::handle);
        CHANNEL.registerMessage(13, WrathActionPacket.class, WrathActionPacket::encode, WrathActionPacket::decode, WrathActionPacket::handle, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(12, WrathStatePacket.class,
                WrathStatePacket::encode, WrathStatePacket::decode, WrathStatePacket::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(14, SlothStatePacket.class, SlothStatePacket::encode, SlothStatePacket::decode, SlothStatePacket::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(15, LustActionPacket.class, LustActionPacket::encode, LustActionPacket::decode, LustActionPacket::handle, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(17,EnvyStatePacket.class,EnvyStatePacket::encode,EnvyStatePacket::decode,EnvyStatePacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(18,EnvyActionPacket.class,EnvyActionPacket::encode,EnvyActionPacket::decode,EnvyActionPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(16, LustStatePacket.class, LustStatePacket::encode, LustStatePacket::decode, LustStatePacket::handle, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(11, DevourChargePacket.class,
                DevourChargePacket::encode, DevourChargePacket::decode,
                DevourChargePacket::handle);
    }
}
