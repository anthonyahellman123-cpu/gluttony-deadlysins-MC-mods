package com.anthonyahellman.gluttony.item;
import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.gameplay.AbilityHudSync;
import com.anthonyahellman.gluttony.gameplay.SoulEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
public final class LustAppleItem extends Item {
    public LustAppleItem(){super(new Properties().food(new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build()));}
    private static boolean eligible(ServerPlayer p){
        var advancement=p.server.getAdvancements().getAdvancement(new ResourceLocation("minecraft","adventure/hero_of_the_village"));
        return ((SinData.selected(p)==SinData.NaturalSin.NONE&&!com.anthonyahellman.gluttony.wrath.WrathTrialProtection.sealed(p)) || com.anthonyahellman.gluttony.envy.EnvyEvents.canEat(p,SinData.NaturalSin.LUST)) && advancement!=null && p.getAdvancements().getOrStartProgress(advancement).isDone();
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        if(p instanceof ServerPlayer s&&!eligible(s)){
            p.displayClientMessage(Component.literal("Requires Hero of the Village and no existing Sin."),true);
            return InteractionResultHolder.fail(p.getItemInHand(hand));
        }
        return super.use(l,p,hand);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level l,LivingEntity e){
        if(e instanceof ServerPlayer p){
            if(!eligible(p))return stack;
            if(com.anthonyahellman.gluttony.envy.EnvyData.active(p)){if(!com.anthonyahellman.gluttony.envy.EnvyEvents.accept(p,SinData.NaturalSin.LUST))return stack;return super.finishUsingItem(stack,l,e);}
            if(!SinData.tryChoose(p,SinData.NaturalSin.LUST))return stack;
            SoulEvents.refreshAttributes(p);AbilityHudSync.send(p);
            p.displayClientMessage(Component.literal("Luxuria awakens. Train a Master villager to recruit your first follower."),false);
        }
        return super.finishUsingItem(stack,l,e);
    }
}
