package org.example.domain;

public class Wake {

    public double intensity(double speed, double curvature) {
        return speed * curvature * Math.exp(-curvature);
    }
}