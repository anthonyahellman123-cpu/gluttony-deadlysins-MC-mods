package com.anthonyahellman.gluttony.envy;

import com.anthonyahellman.gluttony.data.SinData;
import com.anthonyahellman.gluttony.data.SinData.NaturalSin;
import com.anthonyahellman.gluttony.data.GluttonyData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class EnvyData {
    public static final String ROOT="RootsOfSinEnvy";
    private final CompoundTag tag;
    private EnvyData(CompoundTag t){tag=t;}
    public static EnvyData of(ServerPlayer p){
        var root=p.getPersistentData();
        if(!root.contains(ROOT,10))root.put(ROOT,new CompoundTag());
        return new EnvyData(root.getCompound(ROOT));
    }
    public static void copy(ServerPlayer old,ServerPlayer next){next.getPersistentData().put(ROOT,of(old).tag.copy());}
    public static boolean active(ServerPlayer p){return SinData.selected(p)==NaturalSin.ENVY;}
    public static boolean has(ServerPlayer p,NaturalSin sin){return active(p)&&of(p).has(sin);}
    public static boolean canAcquire(ServerPlayer p,NaturalSin sin){return active(p)&&!of(p).has(sin)&&sin.ordinal()>=1&&sin.ordinal()<=6;}
    public static double scale(ServerPlayer p,NaturalSin sin){return has(p,sin)?EnvyMath.inherited(of(p).count()):0;}
    public int mask(){return tag.getInt("Inherited")&63;}
    public int count(){return Integer.bitCount(mask());}
    public boolean has(NaturalSin sin){int bit=sin.ordinal()-1;return bit>=0&&bit<6&&(mask()&(1<<bit))!=0;}
    public boolean inherit(NaturalSin sin){if(has(sin)||sin.ordinal()<1||sin.ordinal()>6)return false;tag.putInt("Inherited",mask()|(1<<(sin.ordinal()-1)));return true;}
    public double effectiveness(){return EnvyMath.effectiveness(count());}
    public boolean gluttonyPending(){return tag.getBoolean("GluttonyPending");}
    public void gluttonyPending(boolean on){tag.putBoolean("GluttonyPending",on);}
    public double number(String key){double x=tag.getDouble(key);return Double.isFinite(x)?Math.max(0,x):0;}
    public void add(String key,double value){if(value>0&&Double.isFinite(value)&&Double.isFinite(number(key)+value))tag.putDouble(key,number(key)+value);}
    public double souls(){return number("Souls");}
    public int level(){return GluttonyData.levelFor(souls());}
    public long slothKills(){return Math.max(0,tag.getLong("SlothKills"));}
    public void slothKill(){if(slothKills()<Long.MAX_VALUE)tag.putLong("SlothKills",slothKills()+1);}
    public boolean wrathApple(){return tag.getBoolean("WrathApple");}
    public void wrathApple(boolean value){tag.putBoolean("WrathApple",value);}
    public double blood(){return number("Blood");}
    public double bloodHP(){return number("BloodHP");}
    public boolean buyHeart(){if(blood()<250)return false;tag.putDouble("Blood",blood()-250);add("BloodHP",2);return true;}
}
