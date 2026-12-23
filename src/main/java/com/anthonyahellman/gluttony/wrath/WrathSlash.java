package com.anthonyahellman.gluttony.wrath;

import com.anthonyahellman.gluttony.GluttonyMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

@Mod.EventBusSubscriber(modid = GluttonyMod.MOD_ID)
public final class WrathSlash {
    private static final List<Flight> FLIGHTS = new ArrayList<>();
    private static final class Flight {
        final ServerLevel level;
        final UUID owner;
        final Vec3 direction;
        final float damage;
        final Set<UUID> hit = new HashSet<>();
        Vec3 at;
        double remaining = 15;
        Flight(ServerPlayer p, Vec3 at, Vec3 direction, float damage) {
            this.level=p.serverLevel(); this.owner=p.getUUID(); this.at=at; this.direction=direction; this.damage=damage;
        }
    }
    private WrathSlash() {}
    public static void toggle(ServerPlayer p) {
        if (!WrathEvents.active(p) || !WrathEvents.playable(p)) return;
        WrathData d = WrathData.of(p);
        if (!WrathEvents.owned(p,p.getMainHandItem())) {
            d.slash(false);
            p.displayClientMessage(Component.literal("Equip your awakened weapon first."),true);
        } else {
            d.slash(!d.slash());
            p.displayClientMessage(Component.literal("Blood Slash: " + (d.slash() ? "ON" : "OFF")),true);
        }
        WrathEvents.sync(p);
    }
    private static boolean target(ServerPlayer p, LivingEntity t) {
        return t != p && t.isAlive() && !t.isSpectator() && !p.isAlliedTo(t)
                && (!(t instanceof Player other) || !other.isCreative() && p.canHarmPlayer(other));
    }
    private static boolean enabled(ServerPlayer p) {
        return WrathEvents.active(p) && WrathEvents.playable(p) && WrathData.of(p).slash()
                && WrathEvents.owned(p,p.getMainHandItem());
    }
    /** Server chooses mode, price, damage, and every target; client sends only swing intent. */
    public static void cast(ServerPlayer p) {
        if (!enabled(p) || p.isUsingItem() || p.containerMenu != p.inventoryMenu) return;
        WrathData d = WrathData.of(p);
        long time = WrathEvents.now(p);
        if (d.lastSlash() == time || p.getAttackStrengthScale(.5F) < .9F) return;
        WrathEvents.refresh(p);
        Vec3 eye=p.getEyePosition(), forward=p.getLookAngle().normalize();
        Vec3 facing=new Vec3(forward.x,0,forward.z).normalize();
        if (facing.lengthSqr()<.01) facing=Vec3.directionFromRotation(0,p.getYRot());
        List<LivingEntity> melee = new ArrayList<>();
        for (LivingEntity t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(2),t->target(p,t))) {
            Vec3 delta=t.getBoundingBox().getCenter().subtract(p.getBoundingBox().getCenter());
            Vec3 flat=new Vec3(delta.x,0,delta.z);
            if (delta.lengthSqr()<=4 && (flat.lengthSqr()<.0001 || facing.dot(flat.normalize())>=.5) && p.hasLineOfSight(t)) melee.add(t);
        }
        double cost=melee.isEmpty()?WrathConfig.RANGED_COST.get():WrathConfig.MELEE_COST.get();
        if (!d.spend(cost)) {
            p.displayClientMessage(Component.literal("Not enough blood for Blood Slash."),true);
            WrathEvents.sync(p); return;
        }
        d.markSlash(time);
        float damage=(float)p.getAttributeValue(Attributes.ATTACK_DAMAGE);
        p.resetAttackStrengthTicker();
        p.swing(InteractionHand.MAIN_HAND,true);
        if (melee.isEmpty()) FLIGHTS.add(new Flight(p,eye,forward,damage));
        else for (LivingEntity t:melee) {
            t.hurt(p.damageSources().playerAttack(p),damage);
            p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,t.getX(),t.getY()+t.getBbHeight()/2,t.getZ(),1,0,0,0,0);
        }
        WrathEvents.sync(p);
    }

    // Also enforce replacement for ordinary attack packets (e.g. stale client state).
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void attack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && enabled(p)) {
            event.setCanceled(true); cast(p);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        // Snapshot list: nested combat events can't invalidate the iterator.
        for (Flight f:List.copyOf(FLIGHTS)) {
            ServerPlayer p=f.level.getServer().getPlayerList().getPlayer(f.owner);
            if (p==null || !WrathEvents.active(p) || !p.isAlive() || p.serverLevel()!=f.level) { FLIGHTS.remove(f); continue; }
            double step=Math.min(1.5,f.remaining);
            Vec3 end=f.at.add(f.direction.scale(step));
            var block=f.level.clip(new ClipContext(f.at,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            boolean stopped=block.getType()!=HitResult.Type.MISS;
            if (stopped) end=block.getLocation();
            for (LivingEntity t:f.level.getEntitiesOfClass(LivingEntity.class,new AABB(f.at,end).inflate(.4),t->target(p,t))) {
                AABB box=t.getBoundingBox().inflate(.35);
                if ((box.contains(f.at)||box.clip(f.at,end).isPresent()) && f.hit.add(t.getUUID()))
                    t.hurt(p.damageSources().playerAttack(p),f.damage);
            }
            f.level.sendParticles(ParticleTypes.SWEEP_ATTACK,end.x,end.y,end.z,1,0,0,0,0);
            f.at=end; f.remaining-=step;
            if (stopped || f.remaining<=0) FLIGHTS.remove(f);
        }
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent ignored) { FLIGHTS.clear(); }
}
