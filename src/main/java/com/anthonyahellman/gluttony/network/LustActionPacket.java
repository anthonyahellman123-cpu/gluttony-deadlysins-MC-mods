package com.anthonyahellman.gluttony.network;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import java.util.function.Supplier;
public record LustActionPacket(int op,int slot,UUID id,int arg){
    public static final UUID NONE=new UUID(0,0);
    public static void encode(LustActionPacket p,FriendlyByteBuf b){b.writeVarInt(p.op);b.writeVarInt(p.slot);b.writeUUID(p.id);b.writeVarInt(p.arg);}
    public static LustActionPacket decode(FriendlyByteBuf b){return new LustActionPacket(b.readVarInt(),b.readVarInt(),b.readUUID(),b.readVarInt());}
    public static void handle(LustActionPacket packet,Supplier<NetworkEvent.Context> supplier){
        var c=supplier.get();c.enqueueWork(()->{var p=c.getSender();if(p!=null)com.anthonyahellman.gluttony.lust.LustEvents.action(p,packet.op,packet.slot,packet.id,packet.arg);});c.setPacketHandled(true);
    }
}
