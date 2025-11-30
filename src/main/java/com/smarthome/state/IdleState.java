package com.smarthome.state;

import com.smarthome.observer.SensorData;

final class IdleState implements ClimateState {
    static final IdleState INSTANCE = new IdleState();

    private IdleState() {}

    @Override
    public String name() {
        return "Idle";
    }

    @Override
    public void onEnter(ClimateController controller) {
        controller.setMode(ClimateController.Mode.IDLE);
    }

    @Override
    public void handle(ClimateController controller, SensorData data) {
        double delta = data.temperatureCelsius() - controller.desiredTemperature();
        double tolerance = controller.tolerance();
        if (delta < -tolerance) {
            controller.transitionTo(HeatingState.INSTANCE);
        } else if (delta > tolerance) {
            controller.transitionTo(CoolingState.INSTANCE);
        } else {
            // remain idle
        }
    }
}
