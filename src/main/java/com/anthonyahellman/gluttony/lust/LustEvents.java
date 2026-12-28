package com.anthonyahellman.gluttony.lust;

import com.anthonyahellman.gluttony.GluttonyMod;
import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.network.*;
import com.anthonyahellman.gluttony.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import java.util.*;

@Mod.EventBusSubscriber(modid=GluttonyMod.MOD_ID)
public final class LustEvents {
    private static final String TRADE="RootsOfSinTradeCredit", PARK="ParkedHeld", VESSEL_TOKEN="LustVesselToken";
    public static final int DEFEND=0, ATTACK=1, ATTACK_ALL=2, PASSIVE=3;
    private LustEvents(){}
    public static boolean active(ServerPlayer p){return SinData.selected(p)==SinData.NaturalSin.LUST||com.anthonyahellman.gluttony.envy.EnvyData.has(p,SinData.NaturalSin.LUST);}
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    private static void msg(ServerPlayer p,String s){p.displayClientMessage(Component.literal(s),true);}
    private static UUID ownerId(Entity e){return e!=null&&LustEntities.isFollower(e)&&e.getPersistentData().hasUUID(LustData.OWNER)?e.getPersistentData().getUUID(LustData.OWNER):null;}
    private static UUID followerId(Entity e){return e!=null&&e.getPersistentData().hasUUID(LustData.ID)?e.getPersistentData().getUUID(LustData.ID):null;}
    private static ServerPlayer owner(Entity e){
        UUID id=ownerId(e);return id!=null&&e.level() instanceof ServerLevel l?l.getServer().getPlayerList().getPlayer(id):null;
    }
    private static CompoundTag record(ServerPlayer p,Entity m){
        UUID id=followerId(m);if(id==null||!p.getUUID().equals(ownerId(m))||m.getPersistentData().getBoolean("LustEnvy")!=com.anthonyahellman.gluttony.envy.EnvyData.active(p))return null;
        var e=LustData.of(p).entry(id);
        return e!=null&&e.getInt("State")==LustData.DEPLOYED&&e.hasUUID("Entity")&&e.getUUID("Entity").equals(m.getUUID())?e:null;
    }
    private static Mob loaded(ServerPlayer p,CompoundTag e){
        if(e==null||e.getInt("State")!=LustData.DEPLOYED||!e.hasUUID("Entity"))return null;
        for(ServerLevel l:p.server.getAllLevels()){
            Entity entity=l.getEntity(e.getUUID("Entity"));
            if(entity instanceof Mob m&&m.isAlive()&&record(p,m)==e)return m;
        }
        return null;
    }
    private static boolean hostile(LivingEntity e){
        return e.isAlive()&&hostileType(e);
    }
    private static boolean hostileType(LivingEntity e){
        return !LustEntities.isFollower(e)&&(e instanceof Enemy||e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon);
    }
    private static boolean validTarget(ServerPlayer p,Mob m,LivingEntity t){
        return t!=null&&hostile(t)&&t.level()==m.level()&&!p.isAlliedTo(t)&&!m.isAlliedTo(t)&&m.distanceToSqr(t)<=1024;
    }
    private static void combat(ServerPlayer p,CompoundTag e){
        long until=now(p)+LustConfig.COMBAT_TICKS.get();
        LustData.of(p).root().putLong("CombatUntil",until);
        if(e!=null)e.putLong("CombatUntil",until);
    }
    private static boolean inCombat(ServerPlayer p,CompoundTag e){
        return now(p)<Math.max(LustData.of(p).root().getLong("CombatUntil"),e.getLong("CombatUntil"));
    }
    private static void markThreat(ServerPlayer p,Entity threat){
        if(threat instanceof LivingEntity living&&hostile(living))LustData.of(p).root().putUUID("Threat",threat.getUUID());
    }

    // Track trade XP even before awakening. Vanilla Master requires 250 XP.
    @SubscribeEvent public static void trade(TradeWithVillagerEvent event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!(event.getAbstractVillager() instanceof Villager v)||LustEntities.isFollower(v)||v.getVillagerData().getLevel()>=5)return;
        CompoundTag tag=v.getPersistentData();
        if(!tag.contains(TRADE,Tag.TAG_COMPOUND))tag.put(TRADE,new CompoundTag());
        var xp=tag.getCompound(TRADE);
        String key=p.getStringUUID();
        xp.putInt(key,(int)Math.min(Integer.MAX_VALUE,(long)xp.getInt(key)+Math.max(0,event.getMerchantOffer().getXp())));
    }

    public static void recruit(ServerPlayer p,int entityId,int role){
        if(!active(p)||role<0||role>3)return;
        LustData d=LustData.of(p);int slot=d.freeSlot();
        Entity target=p.serverLevel().getEntity(entityId);
        if(slot<0){msg(p,"No free follower slot.");return;}
        if(!(target instanceof Villager v)||LustEntities.isFollower(v)||!v.isAlive()||v.isBaby()||
                p.distanceToSqr(v)>64||!p.hasLineOfSight(v)||v.getVillagerData().getLevel()!=5||
                v.getPersistentData().getCompound(TRADE).getInt(p.getStringUUID())<LustConfig.TRADE_XP.get()){
            msg(p,"Target a personally trained Master villager within 8 blocks.");return;
        }
        UUID id=UUID.randomUUID();CompoundTag e=new CompoundTag();
        e.putInt("Slot",slot);e.putInt("Role",role);e.putInt("Stage",0);
        e.putString("Name",v.hasCustomName()?v.getCustomName().getString():LustData.ROLES[role]+" "+(slot+1));
        Mob m=LustEntities.create(p.serverLevel(),0);if(m==null)return;
        ((Villager)m).setVillagerData(v.getVillagerData());
        identity(m,p,id,e);m.moveTo(v.getX(),v.getY(),v.getZ(),v.getYRot(),0);
        for(EquipmentSlot s:EquipmentSlot.values())m.setItemSlot(s,v.getItemBySlot(s).copy());
        refresh(d,e,m);m.setHealth(m.getMaxHealth());
        if(!p.serverLevel().addFreshEntity(m)){msg(p,"Recruitment failed; villager unchanged.");return;}
        e.putUUID("Entity",m.getUUID());e.putInt("State",LustData.DEPLOYED);
        d.roster().put(id.toString(),e);
        v.discard();msg(p,"Recruited "+e.getString("Name"));sync(p);
    }
    private static void identity(Mob m,ServerPlayer p,UUID id,CompoundTag e){
        m.getPersistentData().putUUID(LustData.OWNER,p.getUUID());
        m.getPersistentData().putUUID(LustData.ID,id);
        m.getPersistentData().putBoolean("LustEnvy",com.anthonyahellman.gluttony.envy.EnvyData.active(p));
        m.setCustomName(Component.literal(e.getString("Name")));
        m.setPersistenceRequired();m.setCanPickUpLoot(false);
        for(EquipmentSlot s:EquipmentSlot.values())m.setDropChance(s,0);
    }
    private static void refresh(LustData d,CompoundTag e,Mob m){
        int role=e.getInt("Role"),stage=e.getInt("Stage");
        var hp=m.getAttribute(Attributes.MAX_HEALTH);var ad=m.getAttribute(Attributes.ATTACK_DAMAGE);
        if(hp!=null)hp.setBaseValue(LustMath.health(d.hp(),e.getDouble("HPBonus")*d.scale(),role,stage));
        if(ad!=null)ad.setBaseValue(LustMath.attack(d.ad(),e.getDouble("ADBonus")*d.scale(),stage)*LustMath.adScale(role));
        if(m.getHealth()>m.getMaxHealth())m.setHealth(m.getMaxHealth());
    }
    private static double innateAD(LustData d,CompoundTag e){return LustMath.attack(d.ad(),e.getDouble("ADBonus")*d.scale(),e.getInt("Stage"));}

    // Position candidates are loaded, supported, dry, collision-free and unoccupied.
    private static boolean place(Mob m,ServerLevel l,BlockPos around){
        for(int radius=1;radius<=4;radius++)for(int dy=-1;dy<=2;dy++)
            for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
                if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
                BlockPos pos=around.offset(dx,dy,dz);
                if(!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(pos)||
                        !l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),Direction.UP)||
                        !l.getFluidState(pos).isEmpty()||!l.getFluidState(pos.above()).isEmpty())continue;
                var box=m.getBoundingBox().move(pos.getX()+.5-m.getX(),pos.getY()-m.getY(),pos.getZ()+.5-m.getZ());
                if(!l.noCollision(m,box)||!l.getEntitiesOfClass(LivingEntity.class,box,en->en!=m&&en.isAlive()).isEmpty())continue;
                m.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,m.getYRot(),0);return true;
            }
        return false;
    }
    private static CompoundTag snapshot(Mob m){return m.saveWithoutId(new CompoundTag());}
    private static boolean store(ServerPlayer p,CompoundTag e,Mob m,int state){
        if(m==null||record(p,m)!=e)return false;
        if(state==LustData.RESTING&&inCombat(p,e))return false;
        if(state==LustData.RESTING)m.removeAllEffects();
        var snap=snapshot(m);
        e.put("Snapshot",snap);e.putInt("State",state);e.remove("Entity");e.putLong("RestAt",now(p));
        e.putDouble("StoredMax",m.getMaxHealth());
        e.putLong("ActionRemaining",Math.max(0,e.getLong("NextAction")-now(p)));
        m.discard();return true;
    }
    private static void rest(ServerPlayer p,CompoundTag e){
        if(e.getInt("State")!=LustData.RESTING)return;
        long elapsed=Math.max(0,now(p)-e.getLong("RestAt"));
        if(elapsed<200)return;
        CompoundTag snap=e.getCompound("Snapshot");
        double max=Math.max(1,e.getDouble("StoredMax"));
        snap.putFloat("Health",(float)LustMath.resting(snap.getFloat("Health"),max,elapsed));
        e.putLong("RestAt",e.getLong("RestAt")+(elapsed/200)*200);
    }
    private static boolean summon(ServerPlayer p,UUID id,CompoundTag e,ServerLevel level,BlockPos destination){
        if(e.getInt("State")==LustData.DEPLOYED||!e.contains("Snapshot",Tag.TAG_COMPOUND))return false;
        rest(p,e);
        Mob m=LustEntities.create(level,e.getInt("Stage"));if(m==null)return false;
        CompoundTag snap=e.getCompound("Snapshot").copy();snap.remove("UUID");m.load(snap);m.setUUID(UUID.randomUUID());
        identity(m,p,id,e);refresh(LustData.of(p),e,m);
        m.setHealth(Math.min(m.getMaxHealth(),Math.max(.01F,snap.getFloat("Health"))));
        if(!place(m,level,destination)||!level.addFreshEntity(m))return false;
        e.putUUID("Entity",m.getUUID());e.putInt("State",LustData.DEPLOYED);e.remove("Snapshot");
        e.putLong("NextAction",now(p)+e.getLong("ActionRemaining"));e.remove("ActionRemaining");
        return true;
    }
    private static void relocate(ServerPlayer p,UUID id,CompoundTag e,ServerLevel l,BlockPos dest){
        Mob m=loaded(p,e);
        if(m==null){msg(p,"Follower is stored or its chunk is unloaded.");return;}
        if(inCombat(p,e)){msg(p,"Cannot remotely teleport a follower in combat.");return;}
        if(m.level()==l){if(place(m,l,dest))m.getNavigation().stop();else msg(p,"No safe destination.");return;}
        if(store(p,e,m,LustData.VESSEL)&&!summon(p,id,e,l,dest))msg(p,"Destination unavailable; follower remains safely stored.");
    }
    private static void dismiss(ServerPlayer p,UUID id,CompoundTag e){
        if(inCombat(p,e)){msg(p,"Cannot dismiss in combat.");return;}
        Mob m=loaded(p,e);
        if(e.getInt("State")==LustData.DEPLOYED&&m==null){msg(p,"Load the follower before dismissing.");return;}
        LustData.of(p).roster().remove(id.toString());
        if(m!=null){for(EquipmentSlot s:EquipmentSlot.values())give(p,m.getItemBySlot(s).copy());m.discard();}
        else{
            CompoundTag snap=e.getCompound("Snapshot");
            for(String key:new String[]{"HandItems","ArmorItems"}){
                ListTag list=snap.getList(key,Tag.TAG_COMPOUND);
                for(int i=0;i<list.size();i++)give(p,ItemStack.of(list.getCompound(i)));
            }
        }
        msg(p,"Follower permanently dismissed.");
    }
    private static void give(ServerPlayer p,ItemStack stack){if(!stack.isEmpty()&&!p.getInventory().add(stack)&&!stack.isEmpty())p.drop(stack,false);}
    private static void equipment(ServerPlayer p,CompoundTag e,int idx){
        if(idx<0||idx>=EquipmentSlot.values().length)return;
        Mob m=loaded(p,e);if(m==null||m.level()!=p.level()||m.distanceToSqr(p)>64||inCombat(p,e)){msg(p,"Equipment requires a nearby out-of-combat follower.");return;}
        EquipmentSlot s=EquipmentSlot.values()[idx];ItemStack held=p.getMainHandItem();
        if(held.is(ModItems.SOUL_VESSEL.get()))return;
        if(!held.isEmpty()&&s.getType()==EquipmentSlot.Type.ARMOR&&Mob.getEquipmentSlotForItem(held)!=s){msg(p,"Wrong armor slot.");return;}
        ItemStack old=m.getItemBySlot(s).copy();
        m.setItemSlot(s,held.isEmpty()?ItemStack.EMPTY:held.split(1));give(p,old);
    }

    public static void action(ServerPlayer p,int op,int slot,UUID expected,int arg){
        if(!active(p)||!p.isAlive()||p.isSpectator())return;
        LustData d=LustData.of(p);
        if(op==0){recruit(p,slot,arg);return;}
        if(d.envy()&&(op==1||op==2||op==9))return; // Envy is always defensive, no vessel.
        if(op==1){
            if(arg<0||arg>3)return;
            Entity target=p.serverLevel().getEntity(slot);
            if(arg==ATTACK&&(!(target instanceof LivingEntity t)||!hostile(t)||p.distanceToSqr(t)>1024||!p.hasLineOfSight(t))) {msg(p,"No eligible attack target.");return;}
            d.order(arg,arg==ATTACK?target.getUUID():null);msg(p,new String[]{"Defend","Attack","Attack all","Passive"}[arg]);sync(p);return;
        }
        if(op==2){equipVessel(p);return;}
        UUID id=d.at(slot);if(id==null||!id.equals(expected))return;
        CompoundTag e=d.entry(id);Mob m=loaded(p,e);
        switch(op){
            case 3->relocate(p,id,e,p.serverLevel(),p.blockPosition());
            case 4->{
                ServerLevel l=p.server.getLevel(p.getRespawnDimension());
                BlockPos pos=p.getRespawnPosition();
                if(l==null||pos==null){l=p.server.overworld();pos=l.getSharedSpawnPos();}
                relocate(p,id,e,l,pos);
            }
            case 5->{if(!store(p,e,m,LustData.RESTING))msg(p,"Follower must be loaded and out of combat.");}
            case 6->{if(!summon(p,id,e,p.serverLevel(),p.blockPosition()))msg(p,"Could not summon at a safe location.");}
            case 7->dismiss(p,id,e);
            case 8->equipment(p,e,arg);
            case 9->{if(e.getInt("State")==LustData.VESSEL&&!inCombat(p,e)){
                e.getCompound("Snapshot").remove("ActiveEffects");e.putLong("RestAt",now(p));e.putInt("State",LustData.RESTING);
            }else msg(p,"Cannot rest during combat.");}
            default->{return;}
        }
        sync(p);
    }

    private static void equipVessel(ServerPlayer p){
        var root=LustData.of(p).root();if(root.contains(PARK))return;
        int slot=p.getInventory().selected;
        root.put(PARK,p.getMainHandItem().save(new CompoundTag()));root.putInt("VesselSlot",slot);
        UUID token=UUID.randomUUID();root.putUUID(VESSEL_TOKEN,token);
        ItemStack vessel=new ItemStack(ModItems.SOUL_VESSEL.get());vessel.getOrCreateTag().putUUID(VESSEL_TOKEN,token);
        p.getInventory().setItem(slot,vessel);msg(p,"Soul Vessel equipped. Q returns it.");
    }
    public static boolean validVessel(ServerPlayer p,ItemStack s,int slot){
        var root=LustData.of(p).root();
        return active(p)&&root.contains(PARK)&&root.hasUUID(VESSEL_TOKEN)&&s.hasTag()&&s.getTag().hasUUID(VESSEL_TOKEN)&&
                root.getUUID(VESSEL_TOKEN).equals(s.getTag().getUUID(VESSEL_TOKEN))&&slot==root.getInt("VesselSlot");
    }
    public static void returnVessel(ServerPlayer p){
        var root=LustData.of(p).root();if(!root.contains(PARK))return;
        ItemStack old=ItemStack.of(root.getCompound(PARK));int slot=root.getInt("VesselSlot");
        root.remove(PARK);root.remove(VESSEL_TOKEN);
        for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).is(ModItems.SOUL_VESSEL.get()))p.getInventory().setItem(i,ItemStack.EMPTY);
        if(slot>=0&&slot<9&&p.getInventory().getItem(slot).isEmpty())p.getInventory().setItem(slot,old);else give(p,old);
    }
    @SubscribeEvent public static void toss(ItemTossEvent event){
        if(event.getPlayer() instanceof ServerPlayer p&&event.getEntity().getItem().is(ModItems.SOUL_VESSEL.get())){event.setCanceled(true);returnVessel(p);}
    }
    @SubscribeEvent public static void open(PlayerContainerEvent.Open event){if(event.getEntity() instanceof ServerPlayer p)returnVessel(p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p)returnVessel(p);}
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){
        if(!LustEntities.isFollower(event.getTarget()))return;
        event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
        if(!(event.getEntity() instanceof ServerPlayer p)||!active(p)||event.getHand()!=InteractionHand.MAIN_HAND||!validVessel(p,p.getMainHandItem(),p.getInventory().selected))return;
        if(event.getTarget() instanceof Mob m&&p.distanceToSqr(m)<=36&&p.hasLineOfSight(m)){
            CompoundTag e=record(p,m);if(e!=null&&store(p,e,m,LustData.VESSEL)){msg(p,"Follower captured in stasis.");sync(p);}
        }
    }
    @SubscribeEvent public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific event){
        if(LustEntities.isFollower(event.getTarget())){event.setCanceled(true);event.setCancellationResult(InteractionResult.PASS);}
    }
    @SubscribeEvent public static void conversion(LivingConversionEvent.Pre event){if(LustEntities.isFollower(event.getEntity()))event.setCanceled(true);}

    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void attack(LivingAttackEvent event){
        LivingEntity victim=event.getEntity();if(victim.level().isClientSide)return;Entity attacker=event.getSource().getEntity();
        UUID vOwner=ownerId(victim),aOwner=ownerId(attacker);
        if(vOwner!=null){
            ServerPlayer owner=owner(victim);
            if(owner==null||!active(owner)||record(owner,victim)==null||
                (attacker!=null&&vOwner.equals(attacker.getUUID()))||vOwner.equals(aOwner)){
                event.setCanceled(true);return;
            }
            var e=record(owner,victim);if(attacker!=null)combat(owner,e);
            markThreat(owner,attacker);
        }
        if(aOwner!=null){
            ServerPlayer p=owner(attacker);
            if(p==null||!active(p)||record(p,attacker)==null||!hostile(victim)||p.isAlliedTo(victim)){
                event.setCanceled(true);return;
            }
            combat(p,record(p,attacker));
        }
        if(victim instanceof ServerPlayer p&&active(p)&&attacker!=null){combat(p,null);markThreat(p,attacker);}
        if(attacker instanceof ServerPlayer p&&active(p)){combat(p,null);markThreat(p,victim);}
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void shield(LivingHurtEvent event){
        if(!(event.getEntity() instanceof Mob m)||!LustEntities.isFollower(m))return;
        ServerPlayer p=owner(m);if(p==null)return;CompoundTag e=record(p,m);
        if(e==null||e.getInt("Role")!=2||event.getSource().is(DamageTypeTags.BYPASSES_SHIELD)||event.getSource().getSourcePosition()==null)return;
        ItemStack shield=m.getOffhandItem();if(!(shield.getItem() instanceof ShieldItem))return;
        Vec3 dir=event.getSource().getSourcePosition().subtract(m.position()).normalize();
        if(dir.dot(m.getViewVector(1))<=0)return;
        // Handle one directional shield block here; do not leave the mob using its shield indefinitely.
        shield.hurtAndBreak(Math.max(1,(int)Math.ceil(event.getAmount())),m,en->en.broadcastBreakEvent(InteractionHand.OFF_HAND));
        event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent event){
        LivingEntity victim=event.getEntity();
        if(victim instanceof ServerPlayer p)returnVessel(p);
        if(victim instanceof Mob m&&LustEntities.isFollower(m)){
            ServerPlayer p=owner(m);if(p==null)return;
            CompoundTag e=record(p,m);if(e==null)return;
            int stage=e.getInt("Stage");UUID id=followerId(m);
            if(stage<2){
                Mob replacement=LustEntities.create(m.level(),stage+1);
                if(replacement==null){event.setCanceled(true);m.setHealth(1);return;}
                e.putInt("Stage",stage+1);
                identity(replacement,p,id,e);
                replacement.moveTo(m.getX(),m.getY(),m.getZ(),m.getYRot(),m.getXRot());
                for(EquipmentSlot s:EquipmentSlot.values())replacement.setItemSlot(s,m.getItemBySlot(s).copy());
                refresh(LustData.of(p),e,replacement);replacement.setHealth(replacement.getMaxHealth());
                if(!((ServerLevel)m.level()).addFreshEntity(replacement)){
                    e.putInt("Stage",stage);event.setCanceled(true);m.setHealth(1);return;
                }
                event.setCanceled(true);e.putUUID("Entity",replacement.getUUID());m.discard();msg(p,"Follower lost a life.");sync(p);
            }else{
                m.getPersistentData().putBoolean("LustFinalDeath",true);
                LustData.of(p).roster().remove(id.toString());msg(p,"Follower permanently lost.");sync(p);
            }
            return;
        }
        Entity killer=event.getSource().getEntity();ServerPlayer p=owner(killer);
        if(p==null||!active(p)||record(p,killer)==null||!hostileType(victim))return;
        double h=victim.getMaxHealth();if(h<=0||!Double.isFinite(h)||victim.getPersistentData().getBoolean("LustKillCredited"))return;
        victim.getPersistentData().putBoolean("LustKillCredited",true);
        LustData d=LustData.of(p);double hp=h*LustConfig.HP_GAIN.get(),ad=h*LustConfig.AD_GAIN.get();
        d.gain(hp,ad,h);double share=LustMath.individualShare(d.ids().size());
        for(UUID id:d.ids()){var e=d.entry(id);Mob m=loaded(p,e);if(m!=null){d.individual(e,hp*share,ad*share);refresh(d,e,m);}}
        sync(p);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent event){
        if(!(event.getEntity() instanceof Mob m)||!LustEntities.isFollower(m))return;
        event.getDrops().clear();
        if(!m.getPersistentData().getBoolean("LustFinalDeath"))return;
        for(EquipmentSlot s:EquipmentSlot.values()){
            ItemStack stack=m.getItemBySlot(s);
            if(!stack.isEmpty())event.getDrops().add(new ItemEntity(m.level(),m.getX(),m.getY(),m.getZ(),stack.copy()));
            m.setItemSlot(s,ItemStack.EMPTY);
        }
    }

    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayer p))return;
        LustData d=LustData.of(p);
        if(d.root().contains(PARK)&&(!active(p)||p.containerMenu!=p.inventoryMenu||p.getInventory().selected!=d.root().getInt("VesselSlot")||
            !validVessel(p,p.getMainHandItem(),p.getInventory().selected)))returnVessel(p);
        if(!active(p)||!p.isAlive()||p.isSpectator()||p.tickCount%5!=0)return;
        for(UUID id:d.ids()){
            CompoundTag e=d.entry(id);rest(p,e);
            Mob m=loaded(p,e);if(m==null)continue;
            refresh(d,e,m);control(p,d,e,m);
        }
        if(p.tickCount%20==0)sync(p);
    }
    @SubscribeEvent public static void entityTick(LivingEvent.LivingTickEvent event){
        if(!(event.getEntity() instanceof Mob m)||m.level().isClientSide||!LustEntities.isFollower(m)||m.tickCount%20!=0)return;
        ServerPlayer p=owner(m);
        if(p==null||!active(p)||!p.isAlive()){m.getNavigation().stop();m.setTarget(null);return;}
        if(m.getPersistentData().getBoolean("LustEnvy")!=com.anthonyahellman.gluttony.envy.EnvyData.active(p)){m.getNavigation().stop();m.setTarget(null);return;}
        if(record(p,m)==null)m.discard(); // stale physical incarnation, never duplicate the roster
    }

    private static void control(ServerPlayer p,LustData d,CompoundTag e,Mob m){
        if(m.level()!=p.level())return; // cross-dimension movement is an explicit roster action
        int role=e.getInt("Role"),order=d.order();
        if(role==3){
            m.setTarget(null);if(order!=PASSIVE&&now(p)>=e.getLong("NextAction")){
                LivingEntity lowest=p;double fraction=p.getHealth()/p.getMaxHealth();
                if(m.distanceToSqr(p)>144)fraction=2;
                for(UUID id:d.ids()){Mob ally=loaded(p,d.entry(id));if(ally==null||ally.level()!=m.level()||m.distanceToSqr(ally)>144)continue;
                    double f=ally.getHealth()/ally.getMaxHealth();if(f<fraction){lowest=ally;fraction=f;}}
                if(fraction<1&&m.hasLineOfSight(lowest)){lowest.heal((float)(innateAD(d,e)*.25));e.putLong("NextAction",now(p)+100);}
            }
            follow(p,m);return;
        }
        LivingEntity target=null;
        if(order==ATTACK&&d.target()!=null){
            Entity t=p.serverLevel().getEntity(d.target());if(t instanceof LivingEntity l&&validTarget(p,m,l))target=l;
        }else if(order==DEFEND){
            UUID threat=d.root().hasUUID("Threat")?d.root().getUUID("Threat"):null;
            Entity t=threat==null?null:p.serverLevel().getEntity(threat);
            if(t instanceof LivingEntity l&&validTarget(p,m,l)&&inCombat(p,e))target=l;
        }else if(order==ATTACK_ALL){
            target=p.serverLevel().getEntitiesOfClass(LivingEntity.class,m.getBoundingBox().inflate(16),t->validTarget(p,m,t))
                .stream().min(Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
        }
        if(role==2&&order!=PASSIVE&&now(p)>=e.getLong("TauntReady")&&(target!=null||inCombat(p,e))){
            double radius=LustConfig.TAUNT_RANGE.get();
            for(Mob enemy:p.serverLevel().getEntitiesOfClass(Mob.class,m.getBoundingBox().inflate(radius),
                a->validTarget(p,m,a)&&a.distanceToSqr(m)<=radius*radius&&a.canAttack(m)))enemy.setTarget(m);
            e.putLong("TauntReady",now(p)+LustConfig.TAUNT_TICKS.get());
        }
        if(target==null||m.distanceToSqr(p)>16384){m.setTarget(null);follow(p,m);return;}
        m.setTarget(target);m.getLookControl().setLookAt(target,30,30);
        double distance=m.distanceToSqr(target);
        if(role==1){
            if(distance>256||!m.hasLineOfSight(target)){m.getNavigation().moveTo(target,1.15);return;}
            if(distance<16){
                Vec3 retreat=m.position().subtract(target.position()).normalize().scale(5).add(m.position());
                m.getNavigation().moveTo(retreat.x,retreat.y,retreat.z,1.15);
            }else m.getNavigation().stop();
            if(now(p)>=e.getLong("NextAction"))shoot(p,d,e,m,target);
        }else{
            if(distance>6.25||!m.hasLineOfSight(target)){m.getNavigation().moveTo(target,1.2);return;}
            m.getNavigation().stop();
            if(now(p)>=e.getLong("NextAction")){
                ItemStack weapon=m.getMainHandItem();
                float damage=(float)m.getAttributeValue(Attributes.ATTACK_DAMAGE)+EnchantmentHelper.getDamageBonus(weapon,target.getMobType());
                m.swing(InteractionHand.MAIN_HAND);
                if(damage>0&&target.hurt(m.damageSources().mobAttack(m),damage)){
                    EnchantmentHelper.doPostHurtEffects(target,m);EnchantmentHelper.doPostDamageEffects(m,target);
                    if(weapon.isDamageableItem())weapon.hurtAndBreak(1,m,en->en.broadcastBreakEvent(InteractionHand.MAIN_HAND));
                }
                e.putLong("NextAction",now(p)+20);
            }
        }
    }
    private static void follow(ServerPlayer p,Mob m){
        double dist=m.distanceToSqr(p),range=LustConfig.FOLLOW_RANGE.get();
        if(dist>range*range&&place(m,p.serverLevel(),p.blockPosition())){m.getNavigation().stop();return;}
        if(dist>9)m.getNavigation().moveTo(p,1.15);else m.getNavigation().stop();
    }
    private static void shoot(ServerPlayer p,LustData d,CompoundTag e,Mob m,LivingEntity target){
        ItemStack weapon=m.getMainHandItem();
        if(!(weapon.getItem() instanceof BowItem)&&!(weapon.getItem() instanceof CrossbowItem))return;
        AbstractArrow arrow=ProjectileUtil.getMobArrow(m,new ItemStack(Items.ARROW),1);
        double base=m.getAttributeValue(Attributes.ATTACK_DAMAGE)+2;
        int power=EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS,weapon);
        if(power>0)base+=power*.5+.5;
        arrow.setBaseDamage(base/1.6);arrow.pickup=AbstractArrow.Pickup.DISALLOWED;
        if(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS,weapon)>0)arrow.setSecondsOnFire(100);
        arrow.setKnockback(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS,weapon));
        double dx=target.getX()-m.getX(),dz=target.getZ()-m.getZ(),dy=target.getY(.33)-arrow.getY();
        arrow.shoot(dx,dy+Math.sqrt(dx*dx+dz*dz)*.2,dz,1.6F,4F);
        if(p.serverLevel().addFreshEntity(arrow)){m.swing(InteractionHand.MAIN_HAND);weapon.hurtAndBreak(1,m,en->en.broadcastBreakEvent(InteractionHand.MAIN_HAND));}
        e.putLong("NextAction",now(p)+(weapon.getItem() instanceof CrossbowItem?35:25));
    }

    public static void sync(ServerPlayer p){
        if(!active(p))return;
        LustData d=LustData.of(p);CompoundTag view=new CompoundTag();
        view.putInt("Capacity",d.capacity());view.putDouble("DefeatedHP",d.defeatedHP());view.putDouble("GlobalHP",d.hp());view.putDouble("GlobalAD",d.ad());view.putInt("Order",d.order());
        ListTag list=new ListTag();
        for(UUID id:d.ids()){
            CompoundTag e=d.entry(id),row=new CompoundTag();Mob m=loaded(p,e);
            row.putUUID("Id",id);row.putInt("Slot",e.getInt("Slot"));row.putString("Name",e.getString("Name"));row.putInt("Stage",e.getInt("Stage"));row.putInt("Role",e.getInt("Role"));
            row.putInt("State",e.getInt("State"));row.putDouble("HPBonus",e.getDouble("HPBonus")*d.scale());row.putDouble("ADBonus",e.getDouble("ADBonus")*d.scale());
            row.putBoolean("Loaded",m!=null);row.putBoolean("Combat",inCombat(p,e));
            row.putDouble("Health",m!=null?m.getHealth():e.getInt("State")!=0?e.getCompound("Snapshot").getFloat("Health"):0);
            row.putDouble("Max",m!=null?m.getMaxHealth():e.getDouble("StoredMax"));
            ListTag gear=new ListTag();
            if(m!=null)for(EquipmentSlot s:EquipmentSlot.values())gear.add(m.getItemBySlot(s).save(new CompoundTag()));
            else if(e.getInt("State")!=0){
                CompoundTag snap=e.getCompound("Snapshot");
                for(EquipmentSlot s:EquipmentSlot.values()){
                    ListTag items=snap.getList(s.getType()==EquipmentSlot.Type.HAND?"HandItems":"ArmorItems",Tag.TAG_COMPOUND);
                    gear.add(s.getIndex()<items.size()?items.getCompound(s.getIndex()).copy():new CompoundTag());
                }
            }
            row.put("Gear",gear);list.add(row);
        }
        view.put("Roster",list);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new LustStatePacket(view));
    }
}
