package com.anthonyahellman.gluttony.item;

import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.wrath.WrathData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class WrathAppleItem extends Item {
    public WrathAppleItem() { super(new Properties().food(new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build())); }
    private static boolean allowed(ServerPlayer p) {
        return com.anthonyahellman.gluttony.wrath.WrathEvents.canTrial(p) && !WrathData.of(p).guarantee() && !WrathData.of(p).trialActive();
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        if (p instanceof ServerPlayer server && !allowed(server)) return InteractionResultHolder.fail(p.getItemInHand(hand));
        return super.use(level,p,hand);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer p) {
            if (!allowed(p)) return stack;
            WrathData.of(p).guarantee(true);
            if(com.anthonyahellman.gluttony.envy.EnvyData.active(p))com.anthonyahellman.gluttony.envy.EnvyData.of(p).wrathApple(true);
            p.displayClientMessage(Component.literal("Your next eligible weapon enchantment will receive the Seed of Wrath."), false);
        }
        return super.finishUsingItem(stack,level,entity);
    }
    @Override public boolean isFoil(ItemStack stack) { return true; }
}
