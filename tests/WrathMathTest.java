import com.anthonyahellman.gluttony.wrath.WrathMath;

public class WrathMathTest {
    static void eq(double expected, double actual) {
        if (Math.abs(expected - actual) > 1e-8 || !Double.isFinite(actual)) throw new AssertionError(expected + " != " + actual);
    }
    static void yes(boolean b) { if (!b) throw new AssertionError("unexpected result"); }
    public static void main(String[] args) {
        eq(0.1, WrathMath.drain(20, 20, 0.005));
        eq(0.05, WrathMath.drain(1.05, 100, 0.005));
        eq(0, WrathMath.drain(1, 100, 0.005));
        eq(0, WrathMath.drain(0.5, 100, 0.005));
        eq(5, WrathMath.drain(1000, 1000, 0.005));
        eq(10, WrathMath.gain(100, 0.1));
        eq(0, WrathMath.gain(-10, 0.1));
        eq(2, WrathMath.attack(20, 20, 0.1, 0.1));
        eq(3.9, WrathMath.attack(1, 20, 0.1, 0.1));
        var nonlethal = WrathMath.protect(10, 5, 100, 2);
        yes(!nonlethal.saved()); eq(5, nonlethal.damage()); eq(0, nonlethal.cost());
        var lethal = WrathMath.protect(10, 30, 100, 2);
        yes(lethal.saved()); eq(9, lethal.damage()); eq(42, lethal.cost());
        var exact = WrathMath.protect(1, 4, 8, 2);
        yes(exact.saved()); eq(0, exact.damage()); eq(8, exact.cost());
        var failed = WrathMath.protect(10, 70, 100, 2);
        yes(!failed.saved()); eq(70, failed.damage()); eq(100, failed.cost());
        System.out.println("Wrath arithmetic regression passed.");
    }
}
