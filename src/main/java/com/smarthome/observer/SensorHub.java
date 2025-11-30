package com.smarthome.observer;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject in the observer pattern. Collects listeners and notifies them when
 * fresh sensor data arrives from devices.
 */
public class SensorHub {
    private final List<SensorListener> listeners = new CopyOnWriteArrayList<>();
    private volatile SensorData lastReading;

    public void register(SensorListener listener) {
        listeners.add(listener);
    }

    public void unregister(SensorListener listener) {
        listeners.remove(listener);
    }

    public void publish(SensorData data) {
        lastReading = data;
        listeners.forEach(listener -> listener.onSensorUpdate(data));
    }

    public Optional<SensorData> lastReading() {
        return Optional.ofNullable(lastReading);
    }

    public int listenerCount() {
        return listeners.size();
    }
}
