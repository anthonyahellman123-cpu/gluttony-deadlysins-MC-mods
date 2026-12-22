package com.anthonyahellman.gluttony.wrath;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

/** Saved separately from natural Sin selection; persists through clone and logout. */
public final class WrathData {
    private static final String ROOT = "RootsOfSinWrath";
    private final CompoundTag tag;
    private WrathData(CompoundTag tag) { this.tag = tag; }
    public static WrathData of(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT, 10)) root.put(ROOT, new CompoundTag());
        return new WrathData(root.getCompound(ROOT));
    }
    public static void copy(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        newPlayer.getPersistentData().put(ROOT, of(oldPlayer).tag.copy());
    }
    private static double safe(double n) { return Double.isFinite(n) ? Math.max(0, n) : 0; }
    public double blood() { return safe(tag.getDouble("Blood")); }
    public double permanentHP() { return safe(tag.getDouble("PermanentHP")); }
    public void setBlood(double n, double capacity) {
        tag.putDouble("Blood", Math.min(safe(capacity), safe(n)));
    }
    public void addBlood(double n, double capacity) { setBlood(blood() + safe(n), capacity); }
    public boolean invest(int hp, double cost) {
        if (hp <= 0 || !Double.isFinite(cost) || cost <= 0 || blood() < cost) return false;
        double next = permanentHP() + hp;
        if (!Double.isFinite(next) || next <= permanentHP()) return false;
        tag.putDouble("Blood", blood() - cost);
        tag.putDouble("PermanentHP", next);
        return true;
    }
    public boolean trialActive() { return tag.hasUUID("TrialEnemy") && tag.hasUUID("TrialWeapon"); }
    public UUID enemy() { return tag.getUUID("TrialEnemy"); }
    public UUID weapon() { return tag.getUUID("TrialWeapon"); }
    public void beginTrial(UUID enemy, UUID weapon) {
        tag.putUUID("TrialEnemy", enemy);
        tag.putUUID("TrialWeapon", weapon);
    }
    public void clearTrial() {
        tag.remove("TrialEnemy");
        tag.remove("TrialWeapon");
    }
}
