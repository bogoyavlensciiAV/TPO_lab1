package org.example.domain;

public class Crowd {

    private boolean amazed = false;

    public void observe(EventLog log) {
        if (log.getEvents().stream().anyMatch(e -> e.contains("Boat is flying"))) {
            amazed = true;
        }
    }

    public boolean isAmazed() {
        return amazed;
    }
}