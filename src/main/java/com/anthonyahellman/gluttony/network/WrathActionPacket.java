package com.anthonyahellman.gluttony.network;

import com.anthonyahellman.gluttony.wrath.WrathEvents;
import com.anthonyahellman.gluttony.wrath.WrathSlash;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Only action IDs cross the wire. No client price/damage/targets. */
public record WrathActionPacket(int action) {
    public static final int SWING=5;
    public static void encode(WrathActionPacket p,FriendlyByteBuf b) { b.writeVarInt(p.action); }
    public static WrathActionPacket decode(FriendlyByteBuf b) { return new WrathActionPacket(b.readVarInt()); }
    public static void handle(WrathActionPacket p,Supplier<NetworkEvent.Context> supplier) {
        var ctx=supplier.get();
        ctx.enqueueWork(()->{
            var sender=ctx.getSender();
            if(sender==null || !WrathEvents.active(sender) || !WrathEvents.playable(sender)) return;
            if(p.action==SWING) WrathSlash.cast(sender);
            else if(p.action>=0 && p.action<5) WrathEvents.buy(sender,p.action);
        });
        ctx.setPacketHandled(true);
    }
}
