package org.example.domain;

import java.util.ArrayList;
import java.util.List;

public class EventLog {

    private List<String> events = new ArrayList<>();

    public void add(String e) {
        events.add(e);
    }

    public List<String> getEvents() {
        return events;
    }
}