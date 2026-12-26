package com.anthonyahellman.gluttony.network;

import com.anthonyahellman.gluttony.client.SlothHud;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record SlothStatePacket(long kills, double bonusHP, double pending, double damagePerSecond,
                               double duration, double redirect, int cooldown) {
    public static void encode(SlothStatePacket p, FriendlyByteBuf b) {
        b.writeLong(p.kills); b.writeDouble(p.bonusHP); b.writeDouble(p.pending);
        b.writeDouble(p.damagePerSecond); b.writeDouble(p.duration); b.writeDouble(p.redirect); b.writeVarInt(p.cooldown);
    }
    public static SlothStatePacket decode(FriendlyByteBuf b) {
        return new SlothStatePacket(b.readLong(), b.readDouble(), b.readDouble(),
                b.readDouble(), b.readDouble(), b.readDouble(), b.readVarInt());
    }
    public static void handle(SlothStatePacket packet, Supplier<NetworkEvent.Context> supplier) {
        var ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SlothHud.update(packet)));
        ctx.setPacketHandled(true);
    }
}
