package com.anthonyahellman.gluttony.lust;

import com.anthonyahellman.gluttony.GluttonyMod;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

/** Vanilla renderers, but without incompatible village/undead attack goals. */
public final class LustEntities {
    public static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,GluttonyMod.MOD_ID);
    public static final RegistryObject<EntityType<Villager>> VILLAGER=TYPES.register("lust_villager",
        ()->EntityType.Builder.<Villager>of(FollowerVillager::new,MobCategory.CREATURE).sized(.6F,1.95F).clientTrackingRange(10).build("lust_villager"));
    public static final RegistryObject<EntityType<Zombie>> ZOMBIE=TYPES.register("lust_zombie",
        ()->EntityType.Builder.<Zombie>of(FollowerZombie::new,MobCategory.CREATURE).sized(.6F,1.95F).clientTrackingRange(10).build("lust_zombie"));
    public static final RegistryObject<EntityType<Skeleton>> SKELETON=TYPES.register("lust_skeleton",
        ()->EntityType.Builder.<Skeleton>of(FollowerSkeleton::new,MobCategory.CREATURE).sized(.6F,1.99F).clientTrackingRange(10).build("lust_skeleton"));
    private LustEntities(){}
    public static void register(IEventBus bus){TYPES.register(bus);bus.addListener(LustEntities::attributes);}
    private static void attributes(EntityAttributeCreationEvent event){
        event.put(VILLAGER.get(),Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.ATTACK_DAMAGE,2).build());
        event.put(ZOMBIE.get(),Zombie.createAttributes().add(Attributes.MOVEMENT_SPEED,.30).build());
        event.put(SKELETON.get(),Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.30).build());
    }
    public static Mob create(Level level,int stage){return switch(stage){case 0->VILLAGER.get().create(level);case 1->ZOMBIE.get().create(level);case 2->SKELETON.get().create(level);default->null;};}
    public static boolean isFollower(Entity e){return e instanceof FollowerVillager||e instanceof FollowerZombie||e instanceof FollowerSkeleton;}
    public static class FollowerVillager extends Villager {
        public FollowerVillager(EntityType<? extends Villager> t,Level l){super(t,l);}
        @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
        @Override public void customServerAiStep(){} // suppress the trading/schedule brain
    }
    public static class FollowerZombie extends Zombie {
        public FollowerZombie(EntityType<? extends Zombie> t,Level l){super(t,l);}
        @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
        @Override protected boolean isSunSensitive(){return false;}
        @Override protected boolean convertsInWater(){return false;}
        @Override protected boolean shouldDespawnInPeaceful(){return false;}
    }
    public static class FollowerSkeleton extends Skeleton {
        public FollowerSkeleton(EntityType<? extends Skeleton> t,Level l){super(t,l);}
        @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
        @Override public void reassessWeaponGoal(){} // the owner-aware controller selects attacks
        @Override public boolean isSunBurnTick(){return false;}
        @Override protected boolean shouldDespawnInPeaceful(){return false;}
    }
}
