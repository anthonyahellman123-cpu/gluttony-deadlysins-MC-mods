package com.anthonyahellman.gluttony.network;

import com.anthonyahellman.gluttony.client.WrathHud;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record WrathStatePacket(double blood, double capacity, double permanentHP, double investCost) {
    public static void encode(WrathStatePacket p, FriendlyByteBuf buf) {
        buf.writeDouble(p.blood);
        buf.writeDouble(p.capacity);
        buf.writeDouble(p.permanentHP);
        buf.writeDouble(p.investCost);
    }
    public static WrathStatePacket decode(FriendlyByteBuf buf) {
        return new WrathStatePacket(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
    public static void handle(WrathStatePacket p, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> WrathHud.update(p)));
        ctx.setPacketHandled(true);
    }
}
