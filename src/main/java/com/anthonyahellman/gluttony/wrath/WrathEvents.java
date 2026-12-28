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
    public static final String WEAPON_ID = "RootsOfSinWrathWeapon";
    public static final String OWNER = "RootsOfSinWrathOwner";
    private static final UUID HEALTH = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb7905e");
    private static final UUID ATTACK = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb7905f");
    private static final UUID CAPACITY = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb79060");
    private static final UUID EXTRACTION = UUID.fromString("3da8a610-5745-47b9-b343-030b3bb79061");

    private WrathEvents() {}
    public static boolean active(ServerPlayer p) {
        return SinData.selected(p) == SinData.NaturalSin.WRATH;
    }
    public static boolean canTrial(ServerPlayer p){
        return SinData.selected(p)==SinData.NaturalSin.NONE||com.anthonyahellman.gluttony.envy.EnvyData.canAcquire(p,SinData.NaturalSin.WRATH);
    }
    public static boolean playable(ServerPlayer p) {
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

    public static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }
    public static boolean owned(net.minecraft.world.entity.player.Player p, ItemStack item) {
        CompoundTag tag = item.getTag();
        return tag != null && tag.hasUUID(OWNER) && tag.hasUUID(WEAPON_ID)
                && tag.getUUID(OWNER).equals(p.getUUID());
    }

    /** Stable UUIDs avoid additive stacking; recalc live HP for equipment and external effects. */
    public static void refresh(ServerPlayer p) {
        boolean wrath = active(p);
        WrathData d = WrathData.of(p);
        modifier(p, Attributes.MAX_HEALTH, HEALTH, "Wrath blood investment", wrath ? d.permanentHP() : 0);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        modifier(p, Attributes.ATTACK_DAMAGE, ATTACK, "Wrath blood fury", wrath ?
                WrathMath.attack(p.getHealth(), p.getMaxHealth(), WrathConfig.ATTACK_COEFFICIENT.get()) : 0);
        modifier(p, WrathRegistry.CAPACITY.get(), CAPACITY, "Wrath blood capacity", wrath ?
                p.getMaxHealth() * WrathConfig.CAPACITY_PER_HP.get() : 0);
        modifier(p, WrathRegistry.EXTRACTION.get(), EXTRACTION, "Wrath blood extraction",
                wrath ? WrathMath.missingFraction(p.getHealth(), p.getMaxHealth()) * WrathConfig.LIFESTEAL.get()
                        + (d.frenzy(now(p)) ? d.frenzyLifesteal() : 0) : 0);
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
        if (p.isAlive()) WrathWeapon.restore(p);
        if (!active(p)) {
            if (!canTrial(p)) { d.clearTrial(); d.guarantee(false); }
            d.slash(false);
            d.endFrenzy();
            return;
        }
        if (owned(p, p.getMainHandItem())) p.getMainHandItem().getOrCreateTag().putBoolean("Unbreakable", true);
        if (!owned(p, p.getMainHandItem())) d.slash(false);
        refresh(p);
        if (playable(p)) {
            float before = p.getHealth();
            double drain = WrathMath.drain(before, p.getMaxHealth(), WrathMath.drainFraction(d.level(1)));
            if (drain > 0) {
                // Direct health conversion: no damage event, no absorption, no lethal hit.
                p.setHealth((float) Math.max(1, before - drain));
                d.addBlood((before - p.getHealth()) * WrathMath.MB_PER_HP, capacity(p));
            }
            refresh(p);
        }
        if (p.tickCount % 5 == 0) sync(p);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void heal(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer p
                && WrathTrialProtection.sealed(p)) {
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
        // Actual HP healing only; the continuous drain later converts it to blood.
        double healing = WrathMath.gain(event.getAmount(), value(p, WrathRegistry.EXTRACTION.get()));
        if (healing > 0) p.heal((float) Math.min(healing, Math.max(0, p.getMaxHealth() - p.getHealth())));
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
            long now = now(p);
            if (d.frenzy(now)) event.setAmount((float)(event.getAmount() * (1 - d.frenzyReduction())));
            var result = WrathMath.protect(hp, event.getAmount(), d.blood(), 2);
            if (result.cost() > 0) d.setBlood(d.blood() - result.cost(), capacity(p));
            if (result.saved()) event.setAmount((float) result.damage());
            else if (event.getAmount() >= hp && now >= d.frenzyReady()) {
                // Emergency rescue is once per cooldown, not every blood-funded survival.
                d.triggerFrenzy(now);
                event.setAmount(Math.max(0, hp - 1));
                p.displayClientMessage(Component.literal("WRATH FRENZY!").withStyle(ChatFormatting.RED), true);
                sync(p);
            }
            return;
        }

        if (!canTrial(p) || (com.anthonyahellman.gluttony.envy.EnvyData.active(p)&&!com.anthonyahellman.gluttony.envy.EnvyData.of(p).wrathApple()) || d.trialActive()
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
        if (event.getEntity() instanceof ServerPlayer dead) {
            WrathTrialProtection.prepareDeath(dead);
            WrathData state = WrathData.of(dead);
            state.clearTrial(); state.slash(false); state.endFrenzy();
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !playable(p)
                || !canTrial(p)) return;
        WrathData d = WrathData.of(p);
        if (!d.trialActive() || !d.enemy().equals(event.getEntity().getUUID())) return;
        if(com.anthonyahellman.gluttony.sloth.SlothEvents.isRetaliation(event.getSource())){d.clearTrial();p.displayClientMessage(Component.literal("Wrath trial failed: retaliation is not a seeded weapon kill."),false);return;}
        ItemStack held = p.getMainHandItem();
        CompoundTag tag = held.getTag();
        if (!seed(held) || tag == null || !tag.hasUUID(WEAPON_ID)
                || !tag.getUUID(WEAPON_ID).equals(d.weapon()) || tag.hasUUID(OWNER)) {
            d.clearTrial();
            p.displayClientMessage(Component.literal("Wrath trial failed: the seeded weapon was not held."), false);
            return;
        }
        boolean envy=com.anthonyahellman.gluttony.envy.EnvyData.active(p);
        if(envy){
            if(!com.anthonyahellman.gluttony.envy.EnvyData.of(p).inherit(SinData.NaturalSin.WRATH))return;
            com.anthonyahellman.gluttony.envy.EnvyData.of(p).wrathApple(false);
            tag.remove(WEAPON_ID); // The dormant seed catalyzes the trial, not an artifact.
        }else{
            if (!SinData.tryChoose(p, SinData.NaturalSin.WRATH)) return;
            tag.putUUID(OWNER,p.getUUID());tag.putBoolean("Unbreakable",true);
        }
        d.guarantee(false);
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
                new WrathStatePacket(d.blood(), capacity(p), d.permanentHP(), d.slash(),
                        (int)Math.max(0, d.frenzyUntil()-now(p)), (int)Math.max(0,d.frenzyReady()-now(p)),
                        new int[]{d.level(1),d.level(2),d.level(3),d.level(4)},
                        new double[]{d.price(0),d.price(1),d.price(2),d.price(3),d.price(4)}));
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
                .then(Commands.literal("invest").then(Commands.argument("hearts", IntegerArgumentType.integer(1))
                        .executes(ctx -> invest(ctx.getSource().getPlayerOrException(),
                                IntegerArgumentType.getInteger(ctx, "hearts"))))));
    }

    public static void buy(ServerPlayer p, int id) {
        if (!active(p) || !playable(p) || id < 0 || id > 4) return;
        refresh(p);
        if (WrathData.of(p).buy(id)) refresh(p);
        sync(p);
    }

    private static int invest(ServerPlayer p, int hearts) {
        if (!active(p) || !playable(p)) return 0;
        refresh(p);
        double cost = hearts * WrathConfig.HEART_COST.get();
        if (!WrathData.of(p).invest(hearts, cost)) {
            p.displayClientMessage(Component.literal("Not enough blood for that permanent HP investment."), false);
            return 0;
        }
        refresh(p);
        sync(p);
        p.displayClientMessage(Component.literal("Wrath: +" + hearts + " permanent hearts."), false);
        return 1;
    }
}
