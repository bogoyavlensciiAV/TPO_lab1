package org.example.domain;

public class Wave {

    private double amplitude;
    private double alpha;   // затухание
    private double k;       // волновое число
    private double omega;   // частота

    public Wave(double amplitude, double alpha, double k, double omega) {
        this.amplitude = amplitude;
        this.alpha = alpha;
        this.k = k;
        this.omega = omega;
    }

    public double height(double x, double t) {
        return amplitude * Math.exp(-alpha * x) * Math.sin(k * x - omega * t);
    }

    public void amplify(double factor) {
        amplitude *= factor;
    }

    public double getAmplitude() {
        return amplitude;
    }
}