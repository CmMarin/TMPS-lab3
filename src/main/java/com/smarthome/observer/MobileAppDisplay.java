package com.smarthome.observer;

import java.util.Optional;

/**
 * Simple observer that mimics a user's mobile dashboard for live sensor data.
 */
public class MobileAppDisplay implements SensorListener {
    private SensorData lastReading;

    @Override
    public void onSensorUpdate(SensorData data) {
        lastReading = data;
        System.out.printf("Mobile app updated: %.1f°C, %.0f%% humidity, motion=%s%n",
                data.temperatureCelsius(),
                data.humidityPercent(),
                data.motionDetected());
    }

    public Optional<SensorData> lastReading() {
        return Optional.ofNullable(lastReading);
    }
}
