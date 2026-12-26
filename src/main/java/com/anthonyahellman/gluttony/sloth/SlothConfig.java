package com.anthonyahellman.gluttony.sloth;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SlothConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue HP_PER_KILL, SECONDS_PER_KILL, REDIRECT_INITIAL,
            REDIRECT_PER_KILL, REDIRECT_MAX, TAUNT_RADIUS;
    public static final ForgeConfigSpec.IntValue TAUNT_COOLDOWN, TAUNT_DURATION;
    static {
        var b = new ForgeConfigSpec.Builder();
        b.push("sloth");
        HP_PER_KILL = b.comment("Permanent HP per retaliation or Thorns kill. No progression ceiling.")
                .defineInRange("hpPerIndirectKill", 0.5, 0, 1000);
        SECONDS_PER_KILL = b.defineInRange("deferralSecondsPerKill", 0.1, 0, 29);
        REDIRECT_INITIAL = b.defineInRange("initialRedirect", 0.10, 0, 1);
        REDIRECT_PER_KILL = b.defineInRange("redirectPerKill", 0.002, 0, 1);
        REDIRECT_MAX = b.defineInRange("maximumRedirect", 0.50, 0, 0.99);
        TAUNT_RADIUS = b.defineInRange("tauntRadius", 12.0, 1, 64);
        TAUNT_COOLDOWN = b.defineInRange("tauntCooldownTicks", 200, 20, 12000);
        TAUNT_DURATION = b.defineInRange("tauntDurationTicks", 100, 1, 1200);
        b.pop();
        SPEC = b.build();
    }
    private SlothConfig() {}
}
