package com.smarthome.app;

import com.smarthome.command.Light;
import com.smarthome.command.LightOnCommand;
import com.smarthome.command.SmartRemote;
import com.smarthome.observer.EnergyDashboard;
import com.smarthome.observer.MobileAppDisplay;
import com.smarthome.observer.SensorData;
import com.smarthome.observer.SensorHub;
import com.smarthome.state.ClimateController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmartHomePatternsTest {

    @Test
    void commandExecutesAndUndo() {
        Light hallwayLight = new Light("Hallway");
        SmartRemote remote = new SmartRemote();
        remote.assign("Hallway On", new LightOnCommand(hallwayLight));

        remote.press("Hallway On");
        assertTrue(hallwayLight.isOn(), "Command should turn the light on");

        remote.undoLast();
        assertFalse(hallwayLight.isOn(), "Undo should revert the last command");
    }

    @Test
    void observerUpdatesDriveClimateStateChanges() {
        SensorHub sensorHub = new SensorHub();
        MobileAppDisplay mobileDisplay = new MobileAppDisplay();
        EnergyDashboard energyDashboard = new EnergyDashboard();
        ClimateController climateController = new ClimateController(21.5);

        sensorHub.register(mobileDisplay);
        sensorHub.register(energyDashboard);
        sensorHub.register(climateController);

        sensorHub.publish(SensorData.of(20.0, 40.0, true));
        assertEquals(ClimateController.Mode.HEATING, climateController.mode());

        sensorHub.publish(SensorData.of(23.0, 38.0, true));
        assertEquals(ClimateController.Mode.COOLING, climateController.mode());

        sensorHub.publish(SensorData.of(21.6, 42.0, false));
        assertEquals(ClimateController.Mode.IDLE, climateController.mode());

        assertTrue(mobileDisplay.lastReading().isPresent());
        assertEquals(3, energyDashboard.lastReadings().size());
    }
}
