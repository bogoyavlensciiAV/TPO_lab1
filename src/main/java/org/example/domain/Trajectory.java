package org.example.domain;

public class Trajectory {

    public double position(double t) {
        return 10 * Math.sin(t); // движение дугами
    }
}