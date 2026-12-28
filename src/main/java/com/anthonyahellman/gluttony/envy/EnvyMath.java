package com.anthonyahellman.gluttony.envy;

/** Raw progression is retained; dilution is applied only when a bonus is used. */
public final class EnvyMath {
    private static final double[] EFFECTIVENESS={0,1,.60,.45,.35,.27,.20};
    private EnvyMath(){}
    public static double effectiveness(int count){return EFFECTIVENESS[Math.max(0,Math.min(6,count))];}
    public static double inherited(int count){return .5*effectiveness(count);}
    public static double wrathFury(double hp,double max,double wrathHP,int count){
        return max<=0?0:Math.max(0,wrathHP)*.125*Math.max(0,Math.min(1,1-hp/max))*effectiveness(count);
    }
    public static double wrathLeech(double hp,double max,int count){
        return max<=0?0:.125*Math.max(0,Math.min(1,1-hp/max))*effectiveness(count);
    }
    public static double blood(double actualDamage,int count){return Math.max(0,actualDamage)*effectiveness(count);}
    public static double bossMultiplier(double trialBonus,int count){return 1+(.25+trialBonus)*inherited(count);}
}
