package com.anthonyahellman.gluttony.wrath;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

/** Persistent state. Preserve fractional mB internally, expose integer fluid transfers. */
public final class WrathData {
    private static final String ROOT = "RootsOfSinWrath";
    private final CompoundTag tag;
    private WrathData(CompoundTag tag) { this.tag = tag; }
    public static WrathData of(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT, 10)) root.put(ROOT, new CompoundTag());
        CompoundTag value = root.getCompound(ROOT);
        // Migrate 0.14.0 HP-equivalent blood exactly once.
        if (!value.contains("BloodMb")) {
            value.putDouble("BloodMb", safe(value.getDouble("Blood")) * WrathMath.MB_PER_HP);
            value.remove("Blood");
        }
        return new WrathData(value);
    }
    public static void copy(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        newPlayer.getPersistentData().put(ROOT, of(oldPlayer).tag.copy());
    }
    private static double safe(double n) { return Double.isFinite(n) ? Math.max(0, n) : 0; }
    public double blood() { return safe(tag.getDouble("BloodMb")); }
    public double permanentHP() { return safe(tag.getDouble("PermanentHP")); }
    public void setBlood(double n, double capacity) { tag.putDouble("BloodMb", Math.min(safe(capacity), safe(n))); }
    public void addBlood(double n, double capacity) { setBlood(blood() + safe(n), capacity); }
    public boolean spend(double cost) {
        if (!Double.isFinite(cost) || cost <= 0 || blood() < cost) return false;
        tag.putDouble("BloodMb", blood() - cost);
        return true;
    }
    public boolean invest(int hearts, double cost) {
        double next = permanentHP() + hearts * 2.0;
        if (hearts <= 0 || !Double.isFinite(next) || next <= permanentHP() || !spend(cost)) return false;
        tag.putDouble("PermanentHP", next);
        return true;
    }
    private static final int[] MAX = {Integer.MAX_VALUE,4,8,29,8};
    public int level(int id) { return Math.max(0, Math.min(MAX[id], tag.getInt("Upgrade" + id))); }
    public boolean capped(int id) { return id != 0 && level(id) >= MAX[id]; }
    public double price(int id) {
        return id == 0 ? WrathConfig.HEART_COST.get() :
                WrathMath.price(WrathConfig.BASE[id].get(), WrathConfig.STEP[id].get(), level(id));
    }
    public boolean buy(int id) {
        if (id < 0 || id >= MAX.length || capped(id)) return false;
        if (id == 0) return invest(1, price(0));
        if (!spend(price(id))) return false;
        tag.putInt("Upgrade" + id, level(id) + 1);
        return true;
    }
    public int drainSeconds() { return 5 - level(1); }
    public double frenzyReduction() { return (1 + level(2)) / 10.0; }
    public double frenzyLifesteal() { return (1 + level(3)) * .05; }
    public int cooldownSeconds() { return 300 - level(4) * 30; }
    public long frenzyUntil() { return tag.getLong("FrenzyUntil"); }
    public long frenzyReady() { return tag.getLong("FrenzyReady"); }
    public boolean frenzy(long now) { return now < frenzyUntil(); }
    public void triggerFrenzy(long now) {
        tag.putLong("FrenzyUntil", now + 100);
        tag.putLong("FrenzyReady", now + cooldownSeconds() * 20L);
    }
    public void endFrenzy() { tag.remove("FrenzyUntil"); }
    public boolean slash() { return tag.getBoolean("SlashEnabled"); }
    public void slash(boolean on) { tag.putBoolean("SlashEnabled", on); }
    public long lastSlash() { return tag.contains("LastSlash") ? tag.getLong("LastSlash") : Long.MIN_VALUE; }
    public void markSlash(long now) { tag.putLong("LastSlash", now); }
    public boolean guarantee() { return tag.getBoolean("SeedGuarantee"); }
    public void guarantee(boolean on) { tag.putBoolean("SeedGuarantee", on); }
    public ListTag retained() { return tag.getList("RetainedWeapons", 10); }
    public void retained(ListTag list) { tag.put("RetainedWeapons", list); }
    public boolean trialActive() { return tag.hasUUID("TrialEnemy") && tag.hasUUID("TrialWeapon"); }
    public UUID enemy() { return tag.getUUID("TrialEnemy"); }
    public UUID weapon() { return tag.getUUID("TrialWeapon"); }
    public void beginTrial(UUID enemy, UUID weapon) { tag.putUUID("TrialEnemy", enemy); tag.putUUID("TrialWeapon", weapon); }
    public void clearTrial() { tag.remove("TrialEnemy"); tag.remove("TrialWeapon"); }
}
