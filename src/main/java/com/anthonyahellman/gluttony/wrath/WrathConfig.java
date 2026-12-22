package com.anthonyahellman.gluttony.wrath;

import net.minecraftforge.common.ForgeConfigSpec;

/** Server-owned balance values. All except the agreed self-drain are provisional. */
public final class WrathConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue CRITICAL_FRACTION, CAPACITY_PER_HP,
            LIFESTEAL, LETHAL_COST, ATTACK_PER_HP, ATTACK_PER_MISSING_HP, INVEST_COST;
    public static final double SELF_DRAIN_PER_SECOND = 0.10;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("wrath");
        CRITICAL_FRACTION = b.comment("Awakening requires crossing this fraction of effective max HP.")
                .defineInRange("criticalHealthFraction", 0.20, 0.01, 0.95);
        CAPACITY_PER_HP = b.defineInRange("bloodCapacityPerHP", 2.0, 0.01, 1000000.0);
        LIFESTEAL = b.comment("Blood per raw pre-mitigation damage point.")
                .defineInRange("lifesteal", 0.10, 0.0, 1000000.0);
        LETHAL_COST = b.defineInRange("bloodPerLethalDamage", 2.0, 1.01, 1000000.0);
        ATTACK_PER_HP = b.defineInRange("attackPerMaxHP", 0.10, 0.0, 1000000.0);
        ATTACK_PER_MISSING_HP = b.defineInRange("attackPerMissingHP", 0.10, 0.0, 1000000.0);
        INVEST_COST = b.defineInRange("bloodCostPerPermanentHP", 10.0, 0.01, 1000000.0);
        b.pop();
        SPEC = b.build();
    }
    private WrathConfig() {}
}
