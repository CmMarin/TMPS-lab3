package com.smarthome.state;

import com.smarthome.observer.SensorData;

/** Defines behavior for the climate controller depending on the active mode. */
public interface ClimateState {
    String name();

    void onEnter(ClimateController controller);

    void handle(ClimateController controller, SensorData data);
}
