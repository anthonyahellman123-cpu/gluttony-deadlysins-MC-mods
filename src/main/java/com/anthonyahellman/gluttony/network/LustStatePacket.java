package com.anthonyahellman.gluttony.network;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import java.util.function.Supplier;
public record LustStatePacket(CompoundTag data){
    public static void encode(LustStatePacket p,FriendlyByteBuf b){b.writeNbt(p.data);}
    public static LustStatePacket decode(FriendlyByteBuf b){CompoundTag n=b.readNbt();return new LustStatePacket(n==null?new CompoundTag():n);}
    public static void handle(LustStatePacket packet,Supplier<NetworkEvent.Context> supplier){
        var c=supplier.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.anthonyahellman.gluttony.client.LustClient.update(packet.data)));c.setPacketHandled(true);
    }
}
