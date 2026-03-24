package org.example.math;

public class SinClass {

    public static double sin(double x, double eps) {
        if (Double.isNaN(x) || Double.isInfinite(x)) {
            return Double.NaN;
        }
        while (Math.abs(x) > Math.PI){
            x-=Math.PI*2;
        }
        double term = x ;
        double sum = x;
        int n = 1;

        while (Math.abs(term) > eps) {
            term *= -1 * x * x / ((2 * n) * (2 * n + 1));
            sum += term;
            n++;
        }

        return sum;
    }
}