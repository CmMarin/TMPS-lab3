package com.smarthome.state;

import com.smarthome.observer.SensorData;

final class HeatingState implements ClimateState {
    static final HeatingState INSTANCE = new HeatingState();

    private HeatingState() {}

    @Override
    public String name() {
        return "Heating";
    }

    @Override
    public void onEnter(ClimateController controller) {
        controller.setMode(ClimateController.Mode.HEATING);
    }

    @Override
    public void handle(ClimateController controller, SensorData data) {
        double delta = data.temperatureCelsius() - controller.desiredTemperature();
        double tolerance = controller.tolerance();
        if (delta > tolerance) {
            controller.transitionTo(CoolingState.INSTANCE);
        } else if (delta >= -tolerance) {
            controller.transitionTo(IdleState.INSTANCE);
        }
    }
}
