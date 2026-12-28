package com.anthonyahellman.gluttony.item;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import com.anthonyahellman.gluttony.lust.LustEvents;
/** A temporary physical token. Follower data never lives in the item. */
public final class SoulVesselItem extends Item{
    public SoulVesselItem(){super(new Properties().stacksTo(1));}
    @Override public boolean canFitInsideContainerItems(){return false;}
    @Override public void inventoryTick(ItemStack stack,Level level,Entity entity,int slot,boolean selected){
        if(!level.isClientSide && (!(entity instanceof ServerPlayer p)||!LustEvents.validVessel(p,stack,slot))) stack.setCount(0);
    }
}
