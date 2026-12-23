package com.anthonyahellman.gluttony.network;

import com.anthonyahellman.gluttony.client.WrathHud;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record WrathStatePacket(double blood, double capacity, double permanentHP, boolean slash,
                               int frenzyTicks, int cooldownTicks, int[] levels, double[] costs) {
    public static void encode(WrathStatePacket p, FriendlyByteBuf buf) {
        buf.writeDouble(p.blood); buf.writeDouble(p.capacity); buf.writeDouble(p.permanentHP);
        buf.writeBoolean(p.slash); buf.writeVarInt(p.frenzyTicks); buf.writeVarInt(p.cooldownTicks);
        for(int i=0;i<4;i++) buf.writeVarInt(p.levels[i]);
        for(int i=0;i<5;i++) buf.writeDouble(p.costs[i]);
    }
    public static WrathStatePacket decode(FriendlyByteBuf buf) {
        double blood=buf.readDouble(), capacity=buf.readDouble(), hp=buf.readDouble();
        boolean slash=buf.readBoolean(); int frenzy=buf.readVarInt(), cooldown=buf.readVarInt();
        int[] levels=new int[4]; double[] costs=new double[5];
        for(int i=0;i<4;i++) levels[i]=buf.readVarInt();
        for(int i=0;i<5;i++) costs[i]=buf.readDouble();
        return new WrathStatePacket(blood,capacity,hp,slash,frenzy,cooldown,levels,costs);
    }
    public static void handle(WrathStatePacket p, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx=supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> WrathHud.update(p)));
        ctx.setPacketHandled(true);
    }
}
