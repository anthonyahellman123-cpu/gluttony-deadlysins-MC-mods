package com.anthonyahellman.gluttony.sloth;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

/** Player-owned NBT; each hit keeps its own remaining damage and deadline. */
public final class SlothData {
    private static final String ROOT = "RootsOfSinSloth";
    private final CompoundTag tag;
    private SlothData(CompoundTag tag) { this.tag = tag; }
    public static SlothData of(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) persistent.put(ROOT, new CompoundTag());
        return new SlothData(persistent.getCompound(ROOT));
    }
    public static void copy(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean death) {
        newPlayer.getPersistentData().put(ROOT, of(oldPlayer).tag.copy());
        if (death) of(newPlayer).clearCombat();
    }
    public long kills() { return Math.max(0, tag.getLong("Kills")); }
    public double healthBonus() { return Math.max(0, tag.getDouble("BonusHP")); }
    public void progress() {
        if (kills() < Long.MAX_VALUE) tag.putLong("Kills", kills() + 1);
        tag.putDouble("BonusHP", healthBonus() + SlothConfig.HP_PER_KILL.get());
    }
    public double durationCap() { return SlothMath.capSeconds(kills(), SlothConfig.SECONDS_PER_KILL.get()); }
    public double redirect() { return SlothMath.redirect(kills(), SlothConfig.REDIRECT_INITIAL.get(),
            SlothConfig.REDIRECT_PER_KILL.get(), SlothConfig.REDIRECT_MAX.get()); }

    public ListTag queue() {
        if (!tag.contains("Debt", Tag.TAG_LIST)) tag.put("Debt", new ListTag());
        return tag.getList("Debt", Tag.TAG_COMPOUND);
    }
    public void enqueue(double amount, int ticks, UUID attacker) {
        if (!Double.isFinite(amount) || amount <= 0) return;
        var entry = new CompoundTag();
        entry.putDouble("Remaining", amount);
        entry.putInt("Ticks", Math.max(1, ticks));
        if (attacker != null) entry.putUUID("Attacker", attacker);
        var q = queue();
        q.add(entry);
        tag.put("Debt", q);
    }
    public record Payment(double damage, UUID attacker) {}
    public Payment advance() {
        var q = queue();
        double total = 0, largest = 0;
        UUID attacker = null;
        for (int i = q.size() - 1; i >= 0; i--) {
            var e = q.getCompound(i);
            double remaining = e.getDouble("Remaining");
            int ticks = e.getInt("Ticks");
            if (!Double.isFinite(remaining) || remaining <= 0) { q.remove(i); continue; }
            double part = SlothMath.installment(remaining, ticks);
            total += part;
            if (part > largest) {
                largest = part;
                attacker = e.hasUUID("Attacker") ? e.getUUID("Attacker") : null;
            }
            if (ticks <= 1) q.remove(i);
            else {
                e.putDouble("Remaining", remaining - part);
                e.putInt("Ticks", ticks - 1);
            }
        }
        tag.put("Debt", q);
        return new Payment(total, attacker);
    }
    public double pending() {
        double sum = 0;
        for (Tag entry : queue()) sum += ((CompoundTag)entry).getDouble("Remaining");
        return sum + carry();
    }
    public double perSecond() {
        double sum = 0;
        for (Tag entry : queue()) {
            var e = (CompoundTag)entry;
            sum += SlothMath.installment(e.getDouble("Remaining"), e.getInt("Ticks")) * 20;
        }
        return sum;
    }
    // Carry sub-float health rounding forward instead of silently forgiving small hits.
    public double carry() { return tag.getDouble("Carry"); }
    public void carry(double value) { tag.putDouble("Carry", value); }
    public long tauntUntil() { return tag.getLong("TauntUntil"); }
    public long tauntReady() { return tag.getLong("TauntReady"); }
    public void taunt(long now) {
        tag.putLong("TauntUntil", now + SlothConfig.TAUNT_DURATION.get());
        tag.putLong("TauntReady", now + SlothConfig.TAUNT_COOLDOWN.get());
    }
    public void clearCombat() {
        tag.remove("Debt"); tag.remove("Carry");
        tag.remove("TauntUntil"); tag.remove("TauntReady");
    }
}
