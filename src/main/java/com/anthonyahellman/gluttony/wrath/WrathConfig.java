package com.anthonyahellman.gluttony.wrath;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WrathConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue CRITICAL_FRACTION, CAPACITY_PER_HP, LIFESTEAL,
            ATTACK_COEFFICIENT, HEART_COST, MELEE_COST, RANGED_COST;
    public static final ForgeConfigSpec.DoubleValue[] BASE = new ForgeConfigSpec.DoubleValue[5];
    public static final ForgeConfigSpec.DoubleValue[] STEP = new ForgeConfigSpec.DoubleValue[5];
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("wrath");
        CRITICAL_FRACTION = b.defineInRange("criticalHealthFraction", .20, .01, .95);
        CAPACITY_PER_HP = b.defineInRange("capacityMbPerHP", 50.0, 1.0, 1000000.0);
        LIFESTEAL = b.defineInRange("maxNormalLifesteal", .25, 0.0, 10.0);
        ATTACK_COEFFICIENT = b.defineInRange("attackPerMissingHP", .25, 0.0, 1000.0);
        HEART_COST = b.defineInRange("heartCostMb", 250.0, 1.0, 1000000000.0);
        MELEE_COST = b.defineInRange("meleeSlashMb", 50.0, 1.0, 1000000000.0);
        RANGED_COST = b.defineInRange("rangedSlashMb", 75.0, 1.0, 1000000000.0);
        String[] keys = {"heart", "extraction", "frenzyReduction", "frenzyLifesteal", "frenzyCooldown"};
        double[] prices = {250,500,250,100,500}, increases = {0,500,250,100,500};
        for (int i=1;i<5;i++) {
            BASE[i] = b.defineInRange(keys[i]+"BaseMb", prices[i], 1.0, 1000000000.0);
            STEP[i] = b.defineInRange(keys[i]+"StepMb", increases[i], 0.0, 1000000000.0);
        }
        b.pop();
        SPEC = b.build();
    }
    private WrathConfig() {}
}
