package com.anthonyahellman.gluttony.network;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import java.util.function.Supplier;
public record EnvyStatePacket(CompoundTag data){
    public static void encode(EnvyStatePacket p,FriendlyByteBuf b){b.writeNbt(p.data);}
    public static EnvyStatePacket decode(FriendlyByteBuf b){var n=b.readNbt();return new EnvyStatePacket(n==null?new CompoundTag():n);}
    public static void handle(EnvyStatePacket p,Supplier<NetworkEvent.Context> s){var c=s.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.anthonyahellman.gluttony.client.EnvyScreen.update(p.data)));c.setPacketHandled(true);}
}
