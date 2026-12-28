package com.anthonyahellman.gluttony.lust;
import net.minecraftforge.common.ForgeConfigSpec;
public final class LustConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue HP_GAIN, AD_GAIN, FOLLOW_RANGE, TAUNT_RANGE;
    public static final ForgeConfigSpec.IntValue COMBAT_TICKS, TAUNT_TICKS, TRADE_XP;
    static {
        var b = new ForgeConfigSpec.Builder();
        b.push("lust");
        HP_GAIN=b.defineInRange("globalHpPerDefeatedHp",.05,0,100);
        AD_GAIN=b.defineInRange("globalAdPerDefeatedHp",.005,0,100);
        FOLLOW_RANGE=b.defineInRange("followTeleportDistance",12.0,6,64);
        TAUNT_RANGE=b.defineInRange("guardianTauntRange",8.0,1,32);
        COMBAT_TICKS=b.defineInRange("combatLockTicks",200,20,12000);
        TAUNT_TICKS=b.defineInRange("guardianTauntCooldownTicks",100,20,12000);
        TRADE_XP=b.defineInRange("personalTradeXpRequired",250,1,10000);
        b.pop(); SPEC=b.build();
    }
    private LustConfig() {}
}
