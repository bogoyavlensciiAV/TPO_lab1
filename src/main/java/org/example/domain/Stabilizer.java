package org.example.domain;

public class Stabilizer {

    private boolean lowered = false;

    public void lower() {
        lowered = true;
    }

    public void affect(WaveField field) {
        if (lowered) {
            field.disturb(1.5); // усиливаем волны
        }
    }

    public boolean isLowered() {
        return lowered;
    }
}