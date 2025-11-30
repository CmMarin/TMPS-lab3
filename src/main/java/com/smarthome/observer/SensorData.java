package com.smarthome.observer;

/** Immutable snapshot of current smart-home sensor readings. */
public record SensorData(double temperatureCelsius, double humidityPercent, boolean motionDetected) {
    public static SensorData of(double temperatureCelsius, double humidityPercent, boolean motionDetected) {
        return new SensorData(temperatureCelsius, humidityPercent, motionDetected);
    }
}
