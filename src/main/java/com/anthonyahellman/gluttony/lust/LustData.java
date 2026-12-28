package com.anthonyahellman.gluttony.lust;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public final class LustData {
    public static final String ROOT="RootsOfSinLust";
    public static final String OWNER="RootsOfSinLustOwner", ID="RootsOfSinLustId";
    public static final int DEPLOYED=0, VESSEL=1, RESTING=2;
    public static final String[] ROLES={"Knight","Archer","Guardian","Cleric"};
    private final CompoundTag tag;
    private LustData(CompoundTag tag){this.tag=tag;}
    public static LustData of(ServerPlayer p){
        var n=p.getPersistentData();
        if(!n.contains(ROOT,Tag.TAG_COMPOUND)) n.put(ROOT,new CompoundTag());
        return new LustData(n.getCompound(ROOT));
    }
    public static void copy(ServerPlayer old,ServerPlayer next){next.getPersistentData().put(ROOT,of(old).tag.copy());}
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
    public int capacity(){return LustMath.capacity(tag.getDouble("DefeatedHP"));}
    public double defeatedHP(){return tag.getDouble("DefeatedHP");}
    public double hp(){return tag.getDouble("GlobalHP");}
    public double ad(){return tag.getDouble("GlobalAD");}
    public int order(){return tag.getInt("Order");}
    public void order(int order,UUID target){tag.putInt("Order",order);if(target==null)tag.remove("Target");else tag.putUUID("Target",target);}
    public UUID target(){return tag.hasUUID("Target")?tag.getUUID("Target"):null;}
    public void gain(double hp,double ad,double enemyHP){
        tag.putDouble("DefeatedHP",defeatedHP()+enemyHP);
        tag.putDouble("GlobalHP",hp()+hp);tag.putDouble("GlobalAD",ad()+ad);
    }
    public void individual(CompoundTag e,double hp,double ad){
        e.putDouble("HPBonus",e.getDouble("HPBonus")+hp);e.putDouble("ADBonus",e.getDouble("ADBonus")+ad);
    }
}
