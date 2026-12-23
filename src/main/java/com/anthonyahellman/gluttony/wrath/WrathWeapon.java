package com.anthonyahellman.gluttony.wrath;

import com.anthonyahellman.gluttony.GluttonyMod;
import com.anthonyahellman.gluttony.data.SinData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashSet;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GluttonyMod.MOD_ID)
public final class WrathWeapon {
    private static final ResourceLocation ENCHANTED = new ResourceLocation(GluttonyMod.MOD_ID, "internal/wrath_enchanted");
    private WrathWeapon() {}

    /** Hidden, repeatable vanilla enchanted_item trigger: only after an actual table enchant. */
    @SubscribeEvent
    public static void enchanted(AdvancementEvent.AdvancementEarnEvent event) {
        if (!event.getAdvancement().getId().equals(ENCHANTED) || !(event.getEntity() instanceof ServerPlayer p)) return;
        p.getAdvancements().revoke(event.getAdvancement(), "enchanted");
        WrathData data = WrathData.of(p);
        if (!data.guarantee() || SinData.selected(p) != SinData.NaturalSin.NONE
                || !(p.containerMenu instanceof EnchantmentMenu menu)) return;
        ItemStack item = menu.getSlot(0).getItem();
        if (!WrathRegistry.eligible(item) || !item.isEnchanted()) return;
        var enchantments = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(item);
        enchantments.put(WrathRegistry.SEED.get(), 1);
        net.minecraft.world.item.enchantment.EnchantmentHelper.setEnchantments(enchantments,item);
        data.guarantee(false);
        menu.broadcastChanges();
        p.displayClientMessage(Component.literal("The Seed of Wrath has bound itself to your weapon."), false);
    }

    /** Remove only actual death drops that have not already been retained by another mod. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void retain(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        WrathData data = WrathData.of(p);
        ListTag pending = data.retained();
        HashSet<UUID> seen = new HashSet<>();
        for (int i=0;i<pending.size();i++) {
            ItemStack item = ItemStack.of(pending.getCompound(i));
            if (WrathEvents.owned(p,item)) seen.add(item.getTag().getUUID(WrathEvents.WEAPON_ID));
        }
        var it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            ItemStack stack = drop.getItem();
            if (!WrathEvents.owned(p, stack)) continue;
            UUID id = stack.getTag().getUUID(WrathEvents.WEAPON_ID);
            if (seen.add(id)) pending.add(stack.save(new CompoundTag()));
            it.remove();
        }
        data.retained(pending);
    }

    /** Restore captured drops only; no searches, recall or recreation from artifact metadata. */
    public static void restore(ServerPlayer p) {
        WrathData data = WrathData.of(p);
        ListTag pending = data.retained();
        if (pending.isEmpty()) return;
        for (int i=pending.size()-1;i>=0;i--) {
            ItemStack item = ItemStack.of(pending.getCompound(i));
            if (!WrathEvents.owned(p,item)) { pending.remove(i); continue; }
            UUID id = item.getTag().getUUID(WrathEvents.WEAPON_ID);
            boolean existing = false;
            for (int slot=0;slot<p.getInventory().getContainerSize();slot++) {
                ItemStack held = p.getInventory().getItem(slot);
                if (WrathEvents.owned(p,held) && id.equals(held.getTag().getUUID(WrathEvents.WEAPON_ID))) { existing=true; break; }
            }
            if (existing) pending.remove(i);
            else {
                item.getOrCreateTag().putBoolean("Unbreakable", true);
                if (p.getInventory().add(item) && item.isEmpty()) pending.remove(i);
            }
        }
        data.retained(pending);
    }
}
