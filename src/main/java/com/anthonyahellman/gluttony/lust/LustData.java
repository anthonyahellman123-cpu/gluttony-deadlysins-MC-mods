package com.anthonyahellman.gluttony.lust;

import net.minecraft.nbt.CompoundTag;
import com.anthonyahellman.gluttony.data.SinData;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public final class LustData {
    public static final String ROOT="RootsOfSinLust";
    public static final String OWNER="RootsOfSinLustOwner", ID="RootsOfSinLustId";
    public static final int DEPLOYED=0, VESSEL=1, RESTING=2;
    public static final String[] ROLES={"Knight","Archer","Guardian","Cleric"};
    private final CompoundTag tag; private final boolean envy;private final double scale;
    private LustData(CompoundTag tag,boolean envy,double scale){this.tag=tag;this.envy=envy;this.scale=scale;}
    public boolean envy(){return envy;}
    public double scale(){return scale;}
    public static LustData of(ServerPlayer p){
        var n=p.getPersistentData();
        boolean envy=com.anthonyahellman.gluttony.envy.EnvyData.active(p);String key=envy?ROOT+"Envy":ROOT;
        if(!n.contains(key,Tag.TAG_COMPOUND))n.put(key,new CompoundTag());
        return new LustData(n.getCompound(key),envy,envy?com.anthonyahellman.gluttony.envy.EnvyData.scale(p,SinData.NaturalSin.LUST):1);
    }
    public static void copy(ServerPlayer old,ServerPlayer next){for(String key:new String[]{ROOT,ROOT+"Envy"})next.getPersistentData().put(key,old.getPersistentData().getCompound(key).copy());}
    public CompoundTag root(){return tag;}
    public CompoundTag roster(){
        if(!tag.contains("Roster",Tag.TAG_COMPOUND)) tag.put("Roster",new CompoundTag());
        return tag.getCompound("Roster");
    }
    public CompoundTag entry(UUID id){return roster().contains(id.toString(),Tag.TAG_COMPOUND)?roster().getCompound(id.toString()):null;}
    public List<UUID> ids(){
        List<UUID> ids=new ArrayList<>();
        for(String key:roster().getAllKeys()) try{ids.add(UUID.fromString(key));}catch(IllegalArgumentException ignored){}
        ids.sort(Comparator.comparingInt(id->entry(id).getInt("Slot")));
        return ids;
    }
    public UUID at(int slot){for(UUID id:ids()) if(entry(id).getInt("Slot")==slot)return id; return null;}
    public int freeSlot(){for(int i=0;i<capacity();i++)if(at(i)==null)return i;return -1;}
    public int capacity(){return envy?1:LustMath.capacity(tag.getDouble("DefeatedHP"));}
    public double defeatedHP(){return tag.getDouble("DefeatedHP");}
    public double hp(){return tag.getDouble("GlobalHP")*scale;}
    public double ad(){return tag.getDouble("GlobalAD")*scale;}
    public int order(){return envy?0:tag.getInt("Order");}
    public void order(int order,UUID target){tag.putInt("Order",order);if(target==null)tag.remove("Target");else tag.putUUID("Target",target);}
    public UUID target(){return tag.hasUUID("Target")?tag.getUUID("Target"):null;}
    public void gain(double hp,double ad,double enemyHP){
        tag.putDouble("DefeatedHP",defeatedHP()+enemyHP);
        tag.putDouble("GlobalHP",tag.getDouble("GlobalHP")+hp);tag.putDouble("GlobalAD",tag.getDouble("GlobalAD")+ad);
    }
    public void individual(CompoundTag e,double hp,double ad){
        e.putDouble("HPBonus",e.getDouble("HPBonus")+hp);e.putDouble("ADBonus",e.getDouble("ADBonus")+ad);
    }
}
