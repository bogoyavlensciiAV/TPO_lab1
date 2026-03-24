package org.example.domain;

public class Engine {

    private double power; // мощность

    public Engine(double power) {
        this.power = power;
    }

    public double getLiftForce() {
        return power * 10;
    }
}