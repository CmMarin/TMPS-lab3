package com.smarthome.state;

import com.smarthome.observer.SensorData;
import com.smarthome.observer.SensorListener;

/**
 * Context that delegates HVAC decisions to the current {@link ClimateState} and
 * reacts to sensor updates via the observer pattern.
 */
public class ClimateController implements SensorListener {
    public enum Mode { HEATING, COOLING, IDLE }

    private ClimateState state = IdleState.INSTANCE;
    private double desiredTemperature;
    private final double tolerance;
    private Mode mode = Mode.IDLE;

    public ClimateController(double desiredTemperature) {
        this(desiredTemperature, 0.5);
    }

    public ClimateController(double desiredTemperature, double tolerance) {
        this.desiredTemperature = desiredTemperature;
        this.tolerance = tolerance;
    }

    @Override
    public void onSensorUpdate(SensorData data) {
        state.handle(this, data);
    }

    public void transitionTo(ClimateState nextState) {
        state = nextState;
        state.onEnter(this);
    }

    public void setDesiredTemperature(double desiredTemperature) {
        this.desiredTemperature = desiredTemperature;
    }

    public double desiredTemperature() {
        return desiredTemperature;
    }

    public double tolerance() {
        return tolerance;
    }

    public String currentStateName() {
        return state.name();
    }

    public Mode mode() {
        return mode;
    }

    void setMode(Mode mode) {
        this.mode = mode;
        System.out.printf("Climate controller set mode to %s%n", mode);
    }
}
