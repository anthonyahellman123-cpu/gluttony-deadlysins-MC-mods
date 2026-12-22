package com.anthonyahellman.gluttony.wrath;

/** Pure calculations shared by gameplay and dependency-free regression checks. */
public final class WrathMath {
    private WrathMath() {}
    public static double drain(double health, double maximum, double fractionPerTick) {
        return Math.max(0, Math.min(health - 1.0, maximum * fractionPerTick));
    }

    public static double gain(double rawDamage, double extraction) {
        return Math.max(0, rawDamage) * Math.max(0, extraction);
    }

    public static double attack(double health, double maximum, double perHP, double perMissingHP) {
        return maximum * perHP + Math.max(0, maximum - health) * perMissingHP;
    }

    public record Protection(boolean saved, double damage, double cost) {}

    /** Nonlethal hits never spend blood. Lethal hits leave one HP if the full cost can be paid. */
    public static Protection protect(double hp, double damage, double blood, double ratio) {
        if (hp <= 0 || damage < hp) return new Protection(false, damage, 0);
        double applied = Math.max(0, hp - 1);
        double cost = (damage - applied) * ratio;
        if (blood >= cost) return new Protection(true, applied, cost);
        return new Protection(false, damage, blood);
    }
}
