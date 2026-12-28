package com.anthonyahellman.gluttony.sloth;

import com.anthonyahellman.gluttony.GluttonyMod;
import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.network.ModNetwork;
import com.anthonyahellman.gluttony.network.SlothStatePacket;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GluttonyMod.MOD_ID)
public final class SlothEvents {
    private static final UUID HP_ID = UUID.fromString("f3763086-329d-47ce-ae3e-7530f38f3bfe");
    private static final ResourceKey<DamageType> DEBT = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(GluttonyMod.MOD_ID, "sloth_debt"));
    private static final ResourceKey<DamageType> RETALIATION = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(GluttonyMod.MOD_ID, "sloth_retaliation"));
    private SlothEvents() {}

    public static boolean active(ServerPlayer player) {
        return SinData.selected(player) == SinData.NaturalSin.SLOTH;
    }

    public static boolean isRetaliation(DamageSource source){return source.is(RETALIATION)||source.is(DamageTypes.THORNS);}

    private static DamageSource source(ServerPlayer p, ResourceKey<DamageType> type, Entity attacker) {
        var holder = p.serverLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type);
        return new DamageSource(holder, attacker);
    }

    // LivingDamageEvent sees the residual health damage after armor, effects and absorption.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void defer(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p))return;
        if(com.anthonyahellman.gluttony.envy.EnvyData.has(p,SinData.NaturalSin.SLOTH)){
            var incoming=event.getSource();
            if(!isRetaliation(incoming)&&!incoming.is(DEBT)&&!incoming.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&incoming.getEntity() instanceof LivingEntity attacker&&attacker!=p&&attacker.isAlive()&&Float.isFinite(event.getAmount())&&event.getAmount()>0){
                var d=com.anthonyahellman.gluttony.envy.EnvyData.of(p);double share=SlothMath.redirect(d.slothKills(),SlothConfig.REDIRECT_INITIAL.get(),SlothConfig.REDIRECT_PER_KILL.get(),SlothConfig.REDIRECT_MAX.get())*com.anthonyahellman.gluttony.envy.EnvyData.scale(p,SinData.NaturalSin.SLOTH);
                if(share>0)attacker.hurt(source(p,RETALIATION,p),(float)(event.getAmount()*share));
            }
            return; // Envy takes the original hit without deferral or redirection.
        }
        if(!active(p))return;
        var incoming = event.getSource();
        if (incoming.is(DEBT) || incoming.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        double damage = event.getAmount();
        if (!Double.isFinite(damage) || damage <= 0) return;
        var data = SlothData.of(p);
        Entity attacker = incoming.getEntity();
        double redirected = 0;
        // Never reflect reflected damage/Thorns back into another reflection loop.
        if (!incoming.is(RETALIATION) && !incoming.is(DamageTypes.THORNS)
                && attacker instanceof LivingEntity living && attacker != p && living.isAlive()) {
            double requested = damage * data.redirect();
            if (requested > 0 && living.hurt(source(p, RETALIATION, p), (float)requested)) redirected = requested;
        }
        double retained = damage - redirected;
        data.enqueue(retained, SlothMath.durationTicks(retained, data.durationCap()),
                attacker == null ? null : attacker.getUUID());
        event.setAmount(0);
        sync(p);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !active(p)
                || event.getEntity() == p || event.getEntity() instanceof net.minecraft.world.entity.player.Player) return;
        if (!event.getSource().is(RETALIATION) && !event.getSource().is(DamageTypes.THORNS)) return;
        SlothData.of(p).progress();
        refresh(p);
        sync(p);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)
                || !p.isAlive() || p.isSpectator()) return;
        var data = SlothData.of(p);
        boolean sloth = active(p);
        // A pending debt cannot be escaped by a change of Sin. Only actual death clears it.
        if (!p.getAbilities().invulnerable && data.pending() > 0) {
            var payment = data.advance();
            double amount = payment.damage() + data.carry();
            if (amount > 0) {
                float before = p.getHealth();
                if (amount >= before) {
                    Entity attacker = payment.attacker() == null ? null : p.serverLevel().getEntity(payment.attacker());
                    if (attacker == null && payment.attacker() != null)
                        attacker = p.server.getPlayerList().getPlayer(payment.attacker());
                    // Use real damage only for a lethal installment so death hooks, attribution and totems run.
                    data.carry(0);
                    if (!p.hurt(source(p, DEBT, attacker), (float)Math.min(Float.MAX_VALUE, amount + p.getAbsorptionAmount())))
                        data.carry(amount);
                } else {
                    p.setHealth((float)(before - amount));
                    data.carry(amount - (before - p.getHealth()));
                }
            } else data.carry(amount);
        }
        if (!sloth) return;
        long now = p.server.overworld().getGameTime();
        if (data.tauntUntil() > now && p.tickCount % 10 == 0) applyTaunt(p);
        if (p.tickCount % 5 == 0) sync(p);
    }

    public static void taunt(ServerPlayer p) {
        if (!active(p) || !p.isAlive() || p.getAbilities().invulnerable) return;
        var data = SlothData.of(p);
        long now = p.server.overworld().getGameTime();
        if (now < data.tauntReady()) return;
        data.taunt(now);
        applyTaunt(p);
        sync(p);
    }

    private static void applyTaunt(ServerPlayer p) {
        double radius = SlothConfig.TAUNT_RADIUS.get();
        for (Mob mob : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(radius),
                m -> m instanceof Enemy && m.isAlive() && m.distanceToSqr(p) <= radius * radius && m.canAttack(p))) {
            mob.setTarget(p);
        }
    }

    public static void refresh(ServerPlayer p) {
        var attribute = p.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) return;
        double bonus = active(p) ? SlothData.of(p).healthBonus() : 0;
        var old = attribute.getModifier(HP_ID);
        if (old != null && old.getAmount() == bonus) return;
        if (old != null) attribute.removeModifier(old);
        if (bonus > 0) attribute.addPermanentModifier(new AttributeModifier(HP_ID,
                "Sloth indirect kill health", bonus, AttributeModifier.Operation.ADDITION));
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    public static void sync(ServerPlayer p) {
        var data = SlothData.of(p);
        long cooldown = Math.max(0, data.tauntReady() - p.server.overworld().getGameTime());
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
                new SlothStatePacket(data.kills(), data.healthBonus(), data.pending(), data.perSecond(),
                        data.durationCap(), data.redirect(), (int)Math.min(Integer.MAX_VALUE, cooldown)));
    }
}
