package org.example.domain;

import java.util.ArrayList;
import java.util.List;

public class WaveField {

    private List<Wave> waves = new ArrayList<>();

    public void addWave(Wave wave) {
        waves.add(wave);
    }

    public double totalHeight(double x, double t) {
        return waves.stream()
                .mapToDouble(w -> w.height(x, t))
                .sum();
    }

    public void disturb(double factor) {
        for (Wave w : waves) {
            w.amplify(factor);
        }
    }

    public List<Wave> getWaves() {
        return waves;
    }
}