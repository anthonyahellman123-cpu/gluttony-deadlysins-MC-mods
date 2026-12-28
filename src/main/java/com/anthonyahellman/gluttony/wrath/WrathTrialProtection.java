package com.anthonyahellman.gluttony.wrath;

import com.anthonyahellman.gluttony.GluttonyMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingUseTotemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Trial-only inventory escrow. No world gamerule changes and no copying actual drops. */
@Mod.EventBusSubscriber(modid=GluttonyMod.MOD_ID)
public final class WrathTrialProtection {
    private static final String ESCROW="RootsOfSinTrialDeathEscrow";
    private WrathTrialProtection(){}
    public static boolean sealed(ServerPlayer p){return WrathEvents.canTrial(p)&&WrathData.of(p).trialActive();}
    /** Called at the entry of LivingEntity.setHealth by the Forge coremod as well as the healing event guard. */
    public static float clamp(LivingEntity entity,float proposed){
        if(entity instanceof ServerPlayer p&&p.getHealth()>0&&sealed(p)&&proposed>p.getHealth())return p.getHealth();
        return proposed;
    }
    public static void prepareDeath(ServerPlayer p){
        if(!sealed(p)||p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)||p.getPersistentData().contains(ESCROW))return;
        com.anthonyahellman.gluttony.lust.LustEvents.returnVessel(p);
        var state=new CompoundTag();
        state.put("Items",p.getInventory().save(new ListTag()));
        state.put("Cursor",p.containerMenu.getCarried().save(new CompoundTag()));
        p.containerMenu.setCarried(ItemStack.EMPTY);
        state.putInt("Level",p.experienceLevel);state.putInt("Total",p.totalExperience);state.putFloat("Progress",p.experienceProgress);
        p.getPersistentData().put(ESCROW,state);
        // Move actual stacks out before vanilla creates drops, including vanishing-cursed items.
        p.getInventory().clearContent();
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void totem(LivingUseTotemEvent event){if(event.getEntity() instanceof ServerPlayer p&&sealed(p))event.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void xp(LivingExperienceDropEvent event){
        if(event.getEntity() instanceof ServerPlayer p&&p.getPersistentData().contains(ESCROW))event.setDroppedExperience(0);
    }
    private static void restore(ServerPlayer source,ServerPlayer target){
        if(!source.getPersistentData().contains(ESCROW))return;
        var state=source.getPersistentData().getCompound(ESCROW);
        source.getPersistentData().remove(ESCROW);
        var items=state.getList("Items",10);
        for(int i=0;i<items.size();i++){
            var entry=items.getCompound(i);int slot=entry.getByte("Slot")&255;
            int index=slot<36?slot:slot>=100&&slot<104?36+slot-100:slot==150?40:-1;
            var stack=ItemStack.of(entry);
            if(stack.isEmpty())continue;
            if(index>=0&&target.getInventory().getItem(index).isEmpty())target.getInventory().setItem(index,stack);
            else if(!target.getInventory().add(stack)&&!stack.isEmpty())target.drop(stack,false);
        }
        ItemStack cursor=ItemStack.of(state.getCompound("Cursor"));
        if(!cursor.isEmpty()&&!target.getInventory().add(cursor)&&!cursor.isEmpty())target.drop(cursor,false);
        target.experienceLevel=state.getInt("Level");target.totalExperience=state.getInt("Total");target.experienceProgress=state.getFloat("Progress");
        target.getInventory().setChanged();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void clone(PlayerEvent.Clone event){
        if(event.isWasDeath()&&event.getOriginal() instanceof ServerPlayer old&&event.getEntity() instanceof ServerPlayer next)restore(old,next);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        // A foreign event handler may cancel death after preparation. Return escrow to the living original.
        if(event.phase==TickEvent.Phase.END&&event.player instanceof ServerPlayer p&&p.isAlive()&&p.getPersistentData().contains(ESCROW))restore(p,p);
    }
}
