package com.anthonyahellman.gluttony.wrath;

import com.anthonyahellman.gluttony.GluttonyMod;
import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.gameplay.AbilityHudSync;
import com.anthonyahellman.gluttony.gameplay.SoulEvents;
import com.anthonyahellman.gluttony.network.ModNetwork;
import com.anthonyahellman.gluttony.network.WrathStatePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GluttonyMod.MOD_ID)
public final class WrathEvents {
    private static final String WEAPON_ID = "RootsOfSinWrathWeapon";
    private static final String OWNER = "RootsOfSinWrathOwner";
    private static final UUID HEALTH = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb7905e");
    private static final UUID ATTACK = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb7905f");
    private static final UUID CAPACITY = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb79060");
    private static final UUID EXTRACTION = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb79061");

    private WrathEvents() {}
    private static boolean active(ServerPlayer p) {
        return SinData.selected(p) == SinData.NaturalSin.WRATH;
    }
    private static boolean playable(ServerPlayer p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }
    private static boolean seed(ItemStack item) {
        return WrathRegistry.eligible(item) && EnchantmentHelper.getItemEnchantmentLevel(WrathRegistry.SEED.get(), item) > 0;
    }
    private static double value(ServerPlayer p, Attribute key) {
        AttributeInstance a = p.getAttribute(key);
        return a == null ? 0 : a.getValue();
    }
    public static double capacity(ServerPlayer p) { return value(p, WrathRegistry.CAPACITY.get()); }

    /** Stable UUIDs avoid additive stacking; recalc live HP for equipment and external effects. */
    public static void refresh(ServerPlayer p) {
        boolean wrath = active(p);
        WrathData d = WrathData.of(p);
        modifier(p, Attributes.MAX_HEALTH, HEALTH, "Wrath blood investment", wrath ? d.permanentHP() : 0);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        modifier(p, Attributes.ATTACK_DAMAGE, ATTACK, "Wrath blood fury", wrath ?
                WrathMath.attack(p.getHealth(), p.getMaxHealth(), WrathConfig.ATTACK_PER_HP.get(), WrathConfig.ATTACK_PER_MISSING_HP.get()) : 0);
        modifier(p, WrathRegistry.CAPACITY.get(), CAPACITY, "Wrath blood capacity", wrath ?
                p.getMaxHealth() * WrathConfig.CAPACITY_PER_HP.get() : 0);
        modifier(p, WrathRegistry.EXTRACTION.get(), EXTRACTION, "Wrath blood extraction",
                wrath ? WrathConfig.LIFESTEAL.get() : 0);
        // Inactive characters retain saved blood and investments for a future awakening.
        if (wrath) d.setBlood(d.blood(), capacity(p));
    }

    private static void modifier(ServerPlayer p, Attribute attr, UUID id, String name, double amount) {
        AttributeInstance a = p.getAttribute(attr);
        if (a == null) return;
        AttributeModifier old = a.getModifier(id);
        if (old != null && amount > 0 && Double.compare(old.getAmount(), amount) == 0) return;
        if (old != null) a.removeModifier(id);
        // Derived values are rebuilt from NBT and effective attributes rather than saved twice.
        if (amount > 0 && Double.isFinite(amount)) a.addTransientModifier(
                new AttributeModifier(id, name, amount, AttributeModifier.Operation.ADDITION));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
        WrathData d = WrathData.of(p);
        if (!active(p)) {
            if (SinData.selected(p) != SinData.NaturalSin.NONE && d.trialActive()) d.clearTrial();
            return;
        }
        refresh(p);
        if (playable(p)) {
            float before = p.getHealth();
            double drain = WrathMath.drain(before, p.getMaxHealth(), WrathConfig.SELF_DRAIN_PER_SECOND / 20.0);
            if (drain > 0) {
                // Direct health conversion: no damage event, no absorption, no lethal hit.
                p.setHealth((float) Math.max(1, before - drain));
                d.addBlood(before - p.getHealth(), capacity(p));
            }
            refresh(p);
        }
        if (p.tickCount % 5 == 0) sync(p);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void heal(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer p
                && SinData.selected(p) == SinData.NaturalSin.NONE && WrathData.of(p).trialActive()) {
            // Natural regeneration, potions, lifesteal and other event-based healing are blocked.
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void harvest(LivingHurtEvent event) {
        // LivingHurtEvent is pre-armor/resistance/absorption in Forge 1.20.1.
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !active(p)
                || !playable(p) || event.getEntity() == p || !event.getEntity().isAlive()
                || event.getAmount() <= 0 || !Float.isFinite(event.getAmount())) return;
        refresh(p);
        WrathData.of(p).addBlood(WrathMath.gain(event.getAmount(),
                value(p, WrathRegistry.EXTRACTION.get())), capacity(p));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !playable(p)
                || event.getAmount() <= 0 || !Float.isFinite(event.getAmount())) return;
        WrathData d = WrathData.of(p);
        float hp = p.getHealth();
        if (active(p)) {
            // Final damage is after normal mitigation and absorption. Never rescue /kill.
            if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
            refresh(p);
            var result = WrathMath.protect(hp, event.getAmount(), d.blood(), WrathConfig.LETHAL_COST.get());
            if (result.cost() > 0) d.setBlood(d.blood() - result.cost(), capacity(p));
            if (result.saved()) event.setAmount((float) result.damage());
            return;
        }

        if (SinData.selected(p) != SinData.NaturalSin.NONE || d.trialActive()
                || !(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == p
                || !attacker.isAlive()) return;
        ItemStack held = p.getMainHandItem();
        if (!seed(held) || held.getOrCreateTag().hasUUID(OWNER)) return;
        double threshold = p.getMaxHealth() * WrathConfig.CRITICAL_FRACTION.get();
        float remaining = hp - event.getAmount();
        if (hp > threshold && remaining > 0 && remaining <= threshold) {
            CompoundTag tag = held.getOrCreateTag();
            if (!tag.hasUUID(WEAPON_ID)) tag.putUUID(WEAPON_ID, UUID.randomUUID());
            d.beginTrial(attacker.getUUID(), tag.getUUID(WEAPON_ID));
            p.displayClientMessage(Component.literal("Wrath demands vengeance. Kill " + attacker.getName().getString()
                    + " with your seeded weapon. Healing is sealed.").withStyle(ChatFormatting.RED), false);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer dead) WrathData.of(dead).clearTrial();
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !playable(p)
                || SinData.selected(p) != SinData.NaturalSin.NONE) return;
        WrathData d = WrathData.of(p);
        if (!d.trialActive() || !d.enemy().equals(event.getEntity().getUUID())) return;
        ItemStack held = p.getMainHandItem();
        CompoundTag tag = held.getTag();
        if (!seed(held) || tag == null || !tag.hasUUID(WEAPON_ID)
                || !tag.getUUID(WEAPON_ID).equals(d.weapon()) || tag.hasUUID(OWNER)) {
            d.clearTrial();
            p.displayClientMessage(Component.literal("Wrath trial failed: the seeded weapon was not held."), false);
            return;
        }
        if (!SinData.tryChoose(p, SinData.NaturalSin.WRATH)) return;
        tag.putUUID(OWNER, p.getUUID());
        d.clearTrial();
        SoulEvents.refreshAttributes(p);
        p.displayClientMessage(Component.literal("WRATH AWAKENED. Conflict is your lifeblood.")
                .withStyle(ChatFormatting.DARK_RED), false);
        AbilityHudSync.send(p);
    }

    public static void sync(ServerPlayer p) {
        if (!active(p)) return;
        WrathData d = WrathData.of(p);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
                new WrathStatePacket(d.blood(), capacity(p), d.permanentHP(),
                        WrathConfig.INVEST_COST.get()));
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wrath")
                .then(Commands.literal("abandon").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    WrathData.of(p).clearTrial();
                    p.displayClientMessage(Component.literal("Wrath awakening trial abandoned."), false);
                    return 1;
                }))
                .then(Commands.literal("invest").then(Commands.argument("hp", IntegerArgumentType.integer(1))
                        .executes(ctx -> invest(ctx.getSource().getPlayerOrException(),
                                IntegerArgumentType.getInteger(ctx, "hp"))))));
    }

    private static int invest(ServerPlayer p, int hp) {
        if (!active(p) || !playable(p)) return 0;
        refresh(p);
        double cost = hp * WrathConfig.INVEST_COST.get();
        if (!WrathData.of(p).invest(hp, cost)) {
            p.displayClientMessage(Component.literal("Not enough blood for that permanent HP investment."), false);
            return 0;
        }
        refresh(p);
        sync(p);
        p.displayClientMessage(Component.literal("Wrath: +" + hp + " permanent maximum HP."), false);
        return 1;
    }
}
