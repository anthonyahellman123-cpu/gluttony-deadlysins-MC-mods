package com.anthonyahellman.gluttony.item;

import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.gameplay.AbilityHudSync;
import com.anthonyahellman.gluttony.gameplay.SoulEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class SlothAppleItem extends Item {
    public SlothAppleItem() {
        super(new Properties().food(new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build()));
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if(player instanceof ServerPlayer trial&&com.anthonyahellman.gluttony.wrath.WrathTrialProtection.sealed(trial)&&!com.anthonyahellman.gluttony.envy.EnvyData.active(trial))return InteractionResultHolder.fail(player.getItemInHand(hand));
        if(player instanceof ServerPlayer envy && com.anthonyahellman.gluttony.envy.EnvyData.active(envy))return com.anthonyahellman.gluttony.envy.EnvyEvents.canEat(envy,SinData.NaturalSin.SLOTH)?super.use(level,player,hand):InteractionResultHolder.fail(player.getItemInHand(hand));
        if (player instanceof ServerPlayer p && SinData.selected(p) != SinData.NaturalSin.NONE) {
            p.displayClientMessage(Component.literal("Your soul is already claimed."), true);
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return super.use(level, player, hand);
    }
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if(entity instanceof ServerPlayer trial&&com.anthonyahellman.gluttony.wrath.WrathTrialProtection.sealed(trial)&&!com.anthonyahellman.gluttony.envy.EnvyData.active(trial))return stack;
        if(entity instanceof ServerPlayer envy && com.anthonyahellman.gluttony.envy.EnvyData.active(envy)){if(!com.anthonyahellman.gluttony.envy.EnvyEvents.canEat(envy,SinData.NaturalSin.SLOTH)||!com.anthonyahellman.gluttony.envy.EnvyEvents.accept(envy,SinData.NaturalSin.SLOTH))return stack;return super.finishUsingItem(stack,level,entity);}
        if (entity instanceof ServerPlayer p) {
            if (SinData.selected(p) != SinData.NaturalSin.NONE ||
                    !SinData.tryChoose(p, SinData.NaturalSin.SLOTH)) return stack;
            SoulEvents.refreshAttributes(p);
            AbilityHudSync.send(p);
            p.displayClientMessage(Component.literal("Sloth awakens. Let the world come to you."), false);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
