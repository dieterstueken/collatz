package de.ditz.draw;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 20.05.25
 * Time: 19:04
 */
abstract public class AbstractDiagram extends ScaledDiagram {

    static final double L2 = Math.log(2);
    static final double L3 = Math.log(3);
    static final double L32 = L3 - L2; // = log(1.5)

    static double l15(double value) {
        return Math.log(value) / L32;
    }
    static double p15(double value) {
        return Math.pow(1.5, value);
    }

    static double l2(double value) {
        return Math.log(value) / L2;
    }

    static int n2(long n) {
        return Long.numberOfTrailingZeros(n);
    }

    static long p2(int n) {
        return 1L<<n;
    }

    static long f2(long n) {
        return Long.lowestOneBit(n);
    }

    static double p2(double value) {
        return Math.pow(2, value);
    }

    static int n3(long n) {
        int n3 = 0;
        while(n!=0 && n%3==0) {
            n /= 3;
            ++n3;
        }
        return n3;
    }

    static long p3(int n) {
        long p3 = 1;
        while(n-->0) {
            p3 *= 3;
        }
        return p3;
    }

    static long f3(long n) {
        long p3 = 0;

        while(n!=0 && n%3==0) {
            n /= 3;
            if(p3==0)
                p3 = 1;
            else
                p3 *= 3;
        }

        return p3;
    }



    public AbstractDiagram(Scale2D scales) {
        super(scales);
    }
}
