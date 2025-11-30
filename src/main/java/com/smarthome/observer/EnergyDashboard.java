package com.smarthome.observer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Tracks the last few readings to estimate energy trends without keeping
 * clients tightly coupled to sensor acquisition.
 */
public class EnergyDashboard implements SensorListener {
    private static final int WINDOW = 5;
    private final Deque<SensorData> history = new ArrayDeque<>();

    @Override
    public void onSensorUpdate(SensorData data) {
        if (history.size() == WINDOW) {
            history.removeFirst();
        }
        history.addLast(data);
        System.out.printf("Energy dashboard received %d readings.%n", history.size());
    }

    public List<SensorData> lastReadings() {
        return List.copyOf(history);
    }
}
