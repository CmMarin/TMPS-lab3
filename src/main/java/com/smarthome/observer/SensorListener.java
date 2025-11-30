package com.smarthome.observer;

@FunctionalInterface
public interface SensorListener {
    void onSensorUpdate(SensorData data);
}
