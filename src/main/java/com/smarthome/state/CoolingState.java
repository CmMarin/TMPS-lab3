package com.smarthome.state;

import com.smarthome.observer.SensorData;

final class CoolingState implements ClimateState {
    static final CoolingState INSTANCE = new CoolingState();

    private CoolingState() {}

    @Override
    public String name() {
        return "Cooling";
    }

    @Override
    public void onEnter(ClimateController controller) {
        controller.setMode(ClimateController.Mode.COOLING);
    }

    @Override
    public void handle(ClimateController controller, SensorData data) {
        double delta = data.temperatureCelsius() - controller.desiredTemperature();
        double tolerance = controller.tolerance();
        if (delta < -tolerance) {
            controller.transitionTo(HeatingState.INSTANCE);
        } else if (delta <= tolerance) {
            controller.transitionTo(IdleState.INSTANCE);
        }
    }
}
