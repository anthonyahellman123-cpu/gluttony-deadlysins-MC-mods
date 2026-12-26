import com.anthonyahellman.gluttony.sloth.SlothMath;
public final class SlothMathTest {
    static void eq(double expected,double actual) {
        if (!Double.isFinite(actual) || Math.abs(expected-actual)>1e-7) throw new AssertionError(expected+" != "+actual);
    }
    public static void main(String[] args) {
        eq(1, SlothMath.capSeconds(0,.1));
        eq(30, SlothMath.capSeconds(290,.1));
        eq(30, SlothMath.capSeconds(1000000,.1));
        eq(20, SlothMath.durationTicks(5,1));
        eq(40, SlothMath.durationTicks(1,30));
        eq(200, SlothMath.durationTicks(5,30));
        eq(600, SlothMath.durationTicks(30,30));
        eq(.1, SlothMath.redirect(0,.1,.002,.5));
        eq(.5, SlothMath.redirect(200,.1,.002,.5));
        double first=10, second=5, paid=0;
        for (int t=0; t<200; t++) {
            double a=SlothMath.installment(first,200-t);
            paid+=a;first-=a;
            if (t>=50 && t<150) {
                double b=SlothMath.installment(second,150-t);
                paid+=b;second-=b;
            }
        }
        eq(15,paid);eq(0,first);eq(0,second);
        System.out.println("Sloth arithmetic regression passed.");
    }
}
