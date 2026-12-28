import com.anthonyahellman.gluttony.envy.EnvyMath;
public final class EnvyMathTest {
    static void check(double actual,double expected){if(!Double.isFinite(actual)||Math.abs(actual-expected)>1e-9)throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args){
        double[] effective={0,1,.60,.45,.35,.27,.20};
        for(int i=0;i<=6;i++){check(EnvyMath.effectiveness(i),effective[i]);check(EnvyMath.inherited(i),effective[i]*.5);}
        check(EnvyMath.inherited(6)*2,.2);check(EnvyMath.bossMultiplier(0,6),1.025);
        check(EnvyMath.bossMultiplier(.75,1),1.5);check(EnvyMath.wrathFury(10,100,40,6),.9);
        check(EnvyMath.wrathLeech(0,100,6),.025);check(EnvyMath.wrathLeech(100,100,1),0);
        check(EnvyMath.blood(100,6),20);check(EnvyMath.blood(-1,1),0);
        System.out.println("Envy arithmetic regression passed");
    }
}
