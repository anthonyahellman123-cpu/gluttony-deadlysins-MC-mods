package com.anthonyahellman.gluttony.item;

import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.gameplay.AbilityHudSync;
import com.anthonyahellman.gluttony.gameplay.SoulEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CoinOfMammonItem extends Item {
    public CoinOfMammonItem() {
        super(new Properties().food(new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if(player instanceof ServerPlayer trial&&com.anthonyahellman.gluttony.wrath.WrathTrialProtection.sealed(trial)&&!com.anthonyahellman.gluttony.envy.EnvyData.active(trial))return InteractionResultHolder.fail(player.getItemInHand(hand));
        if(player instanceof ServerPlayer envy && com.anthonyahellman.gluttony.envy.EnvyData.active(envy))return com.anthonyahellman.gluttony.envy.EnvyEvents.canEat(envy,SinData.NaturalSin.GREED)?super.use(level,player,hand):InteractionResultHolder.fail(player.getItemInHand(hand));
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return super.use(level, player, hand);
        }

        SinData.NaturalSin selected = SinData.selected(serverPlayer);
        if (selected != SinData.NaturalSin.NONE && selected != SinData.NaturalSin.GREED) {
            player.displayClientMessage(Component.literal("Mammon will not invest in a soul already claimed.")
                    .withStyle(ChatFormatting.GOLD), false);
            return InteractionResultHolder.fail(stack);
        }
        if (selected == SinData.NaturalSin.GREED) {
            player.displayClientMessage(Component.literal("Mammon's claim is already stamped upon your soul.")
                    .withStyle(ChatFormatting.GOLD), false);
            return InteractionResultHolder.fail(stack);
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if(entity instanceof ServerPlayer trial&&com.anthonyahellman.gluttony.wrath.WrathTrialProtection.sealed(trial)&&!com.anthonyahellman.gluttony.envy.EnvyData.active(trial))return stack;
        if(entity instanceof ServerPlayer envy && com.anthonyahellman.gluttony.envy.EnvyData.active(envy)){if(!com.anthonyahellman.gluttony.envy.EnvyEvents.canEat(envy,SinData.NaturalSin.GREED)||!com.anthonyahellman.gluttony.envy.EnvyEvents.accept(envy,SinData.NaturalSin.GREED))return stack;return super.finishUsingItem(stack,level,entity);}
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer) {
            if (SinData.selected(serverPlayer) != SinData.NaturalSin.NONE ||
                    !SinData.tryChoose(serverPlayer, SinData.NaturalSin.GREED)) return stack;
            SoulEvents.refreshAttributes(serverPlayer);
            serverPlayer.displayClientMessage(Component.literal("All things have a price...").withStyle(ChatFormatting.GOLD), false);
            serverPlayer.displayClientMessage(Component.literal("And Mammon has accepted yours.").withStyle(ChatFormatting.DARK_GREEN), false);
            AbilityHudSync.send(serverPlayer);
            AbilityHudSync.sendAppraisals(serverPlayer);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
