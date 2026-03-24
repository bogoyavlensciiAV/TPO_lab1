package org.example.domain;

public class Boat {

    private Engine engine;
    private Stabilizer stabilizer;
    private Trajectory trajectory;
    private EventLog log;

    public Boat(Engine engine, EventLog log) {
        this.engine = engine;
        this.stabilizer = new Stabilizer();
        this.trajectory = new Trajectory();
        this.log = log;
    }

    public void move(Bay bay, double t) {
        double pos = trajectory.position(t);

        if (engine.getLiftForce() > 50) {
            log.add("Boat is flying");
        }

        double height = bay.getField().totalHeight(pos, t);
        log.add("Wave height at position: " + height);
    }

    public void lowerStabilizers(Bay bay) {
        stabilizer.lower();
        stabilizer.affect(bay.getField());
        log.add("Stabilizers activated");
    }
}