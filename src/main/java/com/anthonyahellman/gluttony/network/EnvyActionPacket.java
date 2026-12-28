package com.anthonyahellman.gluttony.network;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;
public record EnvyActionPacket(int action){
    public static void encode(EnvyActionPacket p,FriendlyByteBuf b){b.writeVarInt(p.action);}
    public static EnvyActionPacket decode(FriendlyByteBuf b){return new EnvyActionPacket(b.readVarInt());}
    public static void handle(EnvyActionPacket p,Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->{var player=c.getSender();if(player!=null&&p.action==0)com.anthonyahellman.gluttony.envy.EnvyEvents.buyHeart(player);});c.setPacketHandled(true);}
}
