package com.anthonyahellman.gluttony.sloth;

/** Shared, deterministic tuning and payment arithmetic. All damage is in HP. */
public final class SlothMath {
    private SlothMath() {}

    public static double capSeconds(long kills, double secondsPerKill) {
        return Math.min(30, 1 + Math.max(0, kills) * secondsPerKill);
    }

    public static double redirect(long kills, double initial, double step, double cap) {
        return Math.max(0, Math.min(cap, initial + Math.max(0, kills) * step));
    }

    public static int durationTicks(double amount, double capSeconds) {
        return Math.max(1, (int)Math.ceil(20 * Math.min(capSeconds, 2 * Math.max(0, amount))));
    }

    public static double installment(double remaining, int ticks) {
        return ticks <= 1 ? remaining : remaining / ticks;
    }
}
