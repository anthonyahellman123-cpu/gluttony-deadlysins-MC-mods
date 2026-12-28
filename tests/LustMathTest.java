import com.anthonyahellman.gluttony.lust.LustMath;
public class LustMathTest {
    static void check(double actual,double expected){if(Math.abs(actual-expected)>1e-9)throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args){
        check(LustMath.capacity(0),1); check(LustMath.capacity(499.99),1); check(LustMath.capacity(500),2);
        check(LustMath.capacity(2000),3); check(LustMath.capacity(5000),4);check(LustMath.capacity(10000),5);check(LustMath.capacity(1e9),5);
        double[] shares={.2,.15,.1,.05,.05};
        for(int i=1;i<=5;i++)check(LustMath.individualShare(i),shares[i-1]);
        check(500*.05*.15,3.75);check(500*.005*.15,.375);
        check(LustMath.health(25,3.75,2,1),54.84375);
        check(LustMath.attack(2.5,.375,2),2.4375);
        check(LustMath.adScale(1),.5);check(LustMath.adScale(2),.25);check(LustMath.adScale(3),0);
        check(LustMath.resting(10,100,199),10);check(LustMath.resting(10,100,200),11);check(LustMath.resting(99,100,10000),100);
        System.out.println("Lust arithmetic regression passed");
    }
}
