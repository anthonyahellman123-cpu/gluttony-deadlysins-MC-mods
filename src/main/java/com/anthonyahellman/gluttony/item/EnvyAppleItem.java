package com.anthonyahellman.gluttony.item;
import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.gameplay.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
public final class EnvyAppleItem extends Item{
    public EnvyAppleItem(){super(new Properties().food(new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build()));}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        if(p instanceof ServerPlayer s&&(SinData.selected(s)!=SinData.NaturalSin.NONE||com.anthonyahellman.gluttony.wrath.WrathTrialProtection.sealed(s)))return InteractionResultHolder.fail(p.getItemInHand(hand));
        return super.use(level,p,hand);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity e){
        if(e instanceof ServerPlayer p){
            if(SinData.selected(p)!=SinData.NaturalSin.NONE||!SinData.tryChoose(p,SinData.NaturalSin.ENVY))return stack;
            SoulEvents.refreshAttributes(p);AbilityHudSync.send(p);
            p.displayClientMessage(Component.literal("Invidia awakens. Consume the other Sin apples to inherit their passives."),false);
        }
        return super.finishUsingItem(stack,level,e);
    }
}
