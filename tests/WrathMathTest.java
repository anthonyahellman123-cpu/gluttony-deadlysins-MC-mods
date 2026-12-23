import com.anthonyahellman.gluttony.wrath.WrathMath;
public class WrathMathTest {
    static void eq(double expected,double actual) {
        if (!Double.isFinite(actual)||Math.abs(expected-actual)>1e-8) throw new AssertionError(expected+" != "+actual);
    }
    static void yes(boolean b) { if(!b) throw new AssertionError("condition"); }
    public static void main(String[] args) {
        eq(25,WrathMath.MB_PER_HP);
        eq(0,WrathMath.drain(1,100,.1));
        eq(.05,WrathMath.drain(1.05,100,.1));
        for(int tier=0;tier<5;tier++) eq(.1,WrathMath.drainFraction(tier)*20*(5-tier));
        eq(.2,WrathMath.drain(20,20,.01));
        eq(4.75,WrathMath.attack(1,20,.25));
        eq(.95,WrathMath.missingFraction(1,20));
        eq(23.75,WrathMath.gain(100,.95*.25));
        eq(0,WrathMath.gain(-1,.25));
        var a=WrathMath.protect(10,5,1000,2); yes(!a.saved());eq(0,a.cost());
        var b=WrathMath.protect(10,25,1000,2);yes(b.saved());eq(9,b.damage());eq(800,b.cost());
        var c=WrathMath.protect(1,4,200,2);yes(c.saved());eq(0,c.damage());eq(200,c.cost());
        var d=WrathMath.protect(10,25,799,2);yes(!d.saved());eq(799,d.cost());
        eq(2000,WrathMath.price(500,500,3));
        System.out.println("Wrath Phase 2 arithmetic regression passed.");
    }
}
