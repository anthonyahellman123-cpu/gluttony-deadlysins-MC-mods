package com.anthonyahellman.gluttony.envy;

import com.anthonyahellman.gluttony.GluttonyMod;
import com.anthonyahellman.gluttony.data.*;
import com.anthonyahellman.gluttony.data.SinData.NaturalSin;
import com.anthonyahellman.gluttony.gameplay.*;
import com.anthonyahellman.gluttony.sloth.*;
import com.anthonyahellman.gluttony.wrath.*;
import com.anthonyahellman.gluttony.network.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import java.util.UUID;

@Mod.EventBusSubscriber(modid=GluttonyMod.MOD_ID)
public final class EnvyEvents {
    private static final UUID HP=UUID.fromString("7167c620-0d86-4e5c-8a47-dee5c1000001"), AD=UUID.fromString("7167c620-0d86-4e5c-8a47-dee5c1000002"), FURY=UUID.fromString("7167c620-0d86-4e5c-8a47-dee5c1000003");
    private EnvyEvents(){}
    public static boolean accept(ServerPlayer p,NaturalSin sin){
        if(!EnvyData.canAcquire(p,sin))return false;
        var d=EnvyData.of(p);
        if(sin==NaturalSin.GLUTTONY){if(d.gluttonyPending())return false;d.gluttonyPending(true);}
        else d.inherit(sin);
        SoulEvents.refreshAttributes(p);AbilityHudSync.send(p);
        p.displayClientMessage(Component.literal(sin==NaturalSin.GLUTTONY?"Invidia hungers. Defeat a creature to complete Gluttony's awakening.":"Invidia inherited "+sin.name()+"."),false);
        return true;
    }
    public static boolean canEat(ServerPlayer p,NaturalSin sin){return EnvyData.canAcquire(p,sin)&&!(sin==NaturalSin.GLUTTONY&&EnvyData.of(p).gluttonyPending());}
    private static void attr(ServerPlayer p,Attribute a,UUID id,double n){
        var x=p.getAttribute(a);if(x==null)return;var old=x.getModifier(id);
        if(old!=null&&Double.compare(old.getAmount(),n)==0)return;
        if(old!=null)x.removeModifier(id);
        if(n>0&&Double.isFinite(n))x.addTransientModifier(new AttributeModifier(id,"Invidia inherited power",n,AttributeModifier.Operation.ADDITION));
    }
    public static void refresh(ServerPlayer p){
        var d=EnvyData.of(p);
        double gl=EnvyData.scale(p,NaturalSin.GLUTTONY),sl=EnvyData.scale(p,NaturalSin.SLOTH),wr=EnvyData.has(p,NaturalSin.WRATH)?d.effectiveness():0;
        // Wrath-specific HP excludes every other Sin and gear. Blood investments are diluted dynamically.
        attr(p,Attributes.MAX_HEALTH,HP,d.number("GluttonyHP")*gl+d.number("SlothHP")*sl+d.bloodHP()*wr);
        attr(p,Attributes.ATTACK_DAMAGE,AD,d.number("GluttonyAD")*gl);
        attr(p,Attributes.ATTACK_DAMAGE,FURY,wr>0?EnvyMath.wrathFury(p.getHealth(),p.getMaxHealth(),20+d.bloodHP()*wr,d.count()):0);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent public static void kill(LivingDeathEvent event){
        if(!(event.getSource().getEntity() instanceof ServerPlayer p)||!EnvyData.active(p)||event.getEntity() instanceof Player)return;
        LivingEntity victim=event.getEntity();var d=EnvyData.of(p);
        if(d.gluttonyPending()){d.gluttonyPending(false);d.inherit(NaturalSin.GLUTTONY);p.getFoodData().setFoodLevel(Math.max(6,p.getFoodData().getFoodLevel()));SoulEvents.refreshAttributes(p);}
        if(d.has(NaturalSin.GLUTTONY)){
            double hp=victim.getMaxHealth(),armor=victim.getArmorValue(),ad=victim.getAttribute(Attributes.ATTACK_DAMAGE)==null?0:victim.getAttributeValue(Attributes.ATTACK_DAMAGE);
            int level=d.level();double fraction=GluttonyExtraction.statFraction(level);
            d.add("GluttonyHP",hp*fraction);d.add("GluttonyAD",Math.max(0,ad)*fraction);
            d.add("Souls",Math.max(1,hp*.5+armor*.75)*GluttonyExtraction.soulMultiplier(level));
        }
        if(d.has(NaturalSin.SLOTH)&&SlothEvents.isRetaliation(event.getSource())){d.slothKill();d.add("SlothHP",SlothConfig.HP_PER_KILL.get());}
        refresh(p);AbilityHudSync.send(p);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void leech(LivingDamageEvent event){
        if(!(event.getSource().getEntity() instanceof ServerPlayer p)||!EnvyData.has(p,NaturalSin.WRATH)||!WrathEvents.playable(p)||event.getEntity()==p||SlothEvents.isRetaliation(event.getSource())||!Float.isFinite(event.getAmount()))return;
        var d=EnvyData.of(p);double actual=Math.min(event.getEntity().getHealth(),Math.max(0,event.getAmount()));
        if(actual<=0)return;
        d.add("Blood",EnvyMath.blood(actual,d.count()));
        p.heal((float)(actual*EnvyMath.wrathLeech(p.getHealth(),p.getMaxHealth(),d.count())));
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayer p)||!EnvyData.active(p)||!p.isAlive())return;
        var d=EnvyData.of(p);if(d.gluttonyPending()){p.getFoodData().setSaturation(0);if(p.tickCount%40==0&&p.getFoodData().getFoodLevel()>0)p.getFoodData().setFoodLevel(p.getFoodData().getFoodLevel()-1);}
        if(p.tickCount%5==0)refresh(p);
        if(p.tickCount%20==0)sync(p);
    }
    public static void buyHeart(ServerPlayer p){if(EnvyData.has(p,NaturalSin.WRATH)&&WrathEvents.playable(p)&&EnvyData.of(p).buyHeart()){refresh(p);sync(p);}}
    public static void sync(ServerPlayer p){
        if(!EnvyData.active(p))return;
        var d=EnvyData.of(p);var out=new CompoundTag();
        out.putInt("Mask",d.mask());out.putDouble("Effectiveness",d.effectiveness());
        out.putBoolean("GluttonyPending",d.gluttonyPending());out.putBoolean("WrathTrial",WrathData.of(p).trialActive());
        out.putInt("Level",d.level());out.putDouble("Souls",d.souls());out.putDouble("GluttonyHP",d.number("GluttonyHP")*EnvyData.scale(p,NaturalSin.GLUTTONY));out.putDouble("GluttonyAD",d.number("GluttonyAD")*EnvyData.scale(p,NaturalSin.GLUTTONY));
        var pride=PrideData.of(p);double pr=EnvyData.scale(p,NaturalSin.PRIDE);
        out.putLong("Conquests",pride.totalConquests());out.putDouble("PrideHP",pride.maxHealthBonus()*pr);out.putDouble("PrideAD",pride.attackDamageBonus()*pr);out.putDouble("BossBonus",(.25+pride.bossDamageBonus())*pr);
        var g=GreedData.of(p);double gr=EnvyData.scale(p,NaturalSin.GREED);
        out.putDouble("Avarice",g.avarice());out.putDouble("GreedHP",g.coreHealthPurchases()*2*gr);out.putDouble("GreedAD",g.coreAttackPurchases()*gr);out.putDouble("GreedArmor",g.coreArmorPurchases()*.5*gr);
        out.putDouble("Blood",d.blood());out.putDouble("WrathHP",d.bloodHP()*d.effectiveness());out.putDouble("WrathAD",EnvyData.has(p,NaturalSin.WRATH)?EnvyMath.wrathFury(p.getHealth(),p.getMaxHealth(),20+d.bloodHP()*d.effectiveness(),d.count()):0);
        out.putDouble("Leech",EnvyData.has(p,NaturalSin.WRATH)?EnvyMath.wrathLeech(p.getHealth(),p.getMaxHealth(),d.count()):0);
        out.putLong("SlothKills",d.slothKills());out.putDouble("SlothHP",d.number("SlothHP")*EnvyData.scale(p,NaturalSin.SLOTH));
        out.putDouble("Reflect",SlothMath.redirect(d.slothKills(),SlothConfig.REDIRECT_INITIAL.get(),SlothConfig.REDIRECT_PER_KILL.get(),SlothConfig.REDIRECT_MAX.get())*EnvyData.scale(p,NaturalSin.SLOTH));
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new EnvyStatePacket(out));
    }
}
