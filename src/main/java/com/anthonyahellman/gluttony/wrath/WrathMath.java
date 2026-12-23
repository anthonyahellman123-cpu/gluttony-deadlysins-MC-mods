package com.anthonyahellman.gluttony.wrath;

/** Pure arithmetic. Blood is measured in mB, health in HP. */
public final class WrathMath {
    public static final double MB_PER_HP = 25;
    private WrathMath() {}
    public static double drain(double hp, double max, double fraction) {
        return Math.max(0, Math.min(hp - 1, max * fraction));
    }
    public static double missingFraction(double hp, double max) {
        return max <= 0 ? 0 : Math.max(0, Math.min(1, (max - hp) / max));
    }
    public static double attack(double hp, double max, double coefficient) {
        return Math.max(0, max - hp) * coefficient;
    }
    public static double gain(double raw, double fraction) {
        return Math.max(0, raw) * Math.max(0, fraction);
    }
    public static double drainFraction(int level) { return .10 / (20 * (5 - Math.max(0, Math.min(4, level)))); }
    public static double price(double base, double step, int purchased) { return base + step * Math.max(0, purchased); }
    public record Protection(boolean saved, double damage, double cost) {}
    public static Protection protect(double hp, double damage, double blood, double ratio) {
        if (hp <= 0 || damage < hp) return new Protection(false, damage, 0);
        double applied = Math.max(0, hp - 1);
        double cost = (damage - applied) * ratio * MB_PER_HP;
        if (blood >= cost) return new Protection(true, applied, cost);
        return new Protection(false, damage, blood);
    }
}
