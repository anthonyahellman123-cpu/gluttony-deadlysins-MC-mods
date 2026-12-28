package com.anthonyahellman.gluttony.lust;

/** All values use HP, not hearts. No gameplay cap on accumulated progression. */
public final class LustMath {
    private LustMath() {}
    public static final double[] MILESTONES = {0, 500, 2000, 5000, 10000};
    public static int capacity(double defeatedHP) {
        int n = 1;
        for (int i = 1; i < MILESTONES.length; i++) if (defeatedHP >= MILESTONES[i]) n++;
        return n;
    }
    public static double individualShare(int owned) {
        return switch (owned) { case 1 -> .20; case 2 -> .15; case 3 -> .10; default -> .05; };
    }
    public static double lifeScale(int stage) { return switch(stage) { case 0 -> 1; case 1 -> .75; case 2 -> .50; default -> 0; }; }
    public static double hpScale(int role) { return role == 2 ? 1.5 : 1; }
    public static double adScale(int role) { return switch(role) { case 0 -> 1; case 1 -> .5; case 2 -> .25; default -> 0; }; }
    public static double health(double global, double individual, int role, int stage) {
        return (20 + global + individual) * hpScale(role) * lifeScale(stage);
    }
    public static double attack(double global, double individual, int stage) {
        return (2 + global + individual) * lifeScale(stage);
    }
    public static double resting(double current, double maximum, long ticks) {
        return Math.min(maximum, current + maximum * .01 * (Math.max(0, ticks) / 200));
    }
}
