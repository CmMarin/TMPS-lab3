package com.smarthome.app;

import com.smarthome.command.Light;
import com.smarthome.command.LightOffCommand;
import com.smarthome.command.LightOnCommand;
import com.smarthome.command.SceneCommand;
import com.smarthome.command.SmartRemote;
import com.smarthome.observer.EnergyDashboard;
import com.smarthome.observer.MobileAppDisplay;
import com.smarthome.observer.SensorData;
import com.smarthome.observer.SensorHub;
import com.smarthome.state.ClimateController;

import java.util.List;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Light livingRoomLight = new Light("Living Room");
        Light kitchenLight = new Light("Kitchen");

        SmartRemote remote = new SmartRemote();
        remote.assign("Living Room On", new LightOnCommand(livingRoomLight));
        remote.assign("Living Room Off", new LightOffCommand(livingRoomLight));
        remote.assign("Kitchen On", new LightOnCommand(kitchenLight));
        remote.assign("Kitchen Off", new LightOffCommand(kitchenLight));
        remote.assign("Evening Scene", new SceneCommand(List.of(
                new LightOnCommand(livingRoomLight),
                new LightOnCommand(kitchenLight)
        )));
        remote.assign("All Lights Off", new SceneCommand(List.of(
                new LightOffCommand(livingRoomLight),
                new LightOffCommand(kitchenLight)
        )));

        SensorHub sensorHub = new SensorHub();
        MobileAppDisplay mobileDisplay = new MobileAppDisplay();
        EnergyDashboard energyDashboard = new EnergyDashboard();
        ClimateController climateController = new ClimateController(21.5);

        sensorHub.register(mobileDisplay);
        sensorHub.register(energyDashboard);
        sensorHub.register(climateController);

        SensorData lastReading = sensorHub.lastReading().orElse(null);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> handleRemotePress(remote, scanner);
                    case "2" -> {
                        remote.undoLast();
                        System.out.println("Requested undo of the last command.");
                    }
                    case "3" -> {
                        SensorData reading = promptSensorData(scanner, climateController, lastReading);
                        sensorHub.publish(reading);
                        lastReading = reading;
                    }
                    case "4" -> adjustTargetTemperature(scanner, climateController);
                    case "5" -> showStatus(livingRoomLight, kitchenLight, climateController, sensorHub);
                    case "0" -> {
                        running = false;
                        System.out.println("Shutting down the smart-home console. Goodbye!");
                    }
                    default -> System.out.println("Unknown option. Please choose again.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Smart Home Console ===");
        System.out.println("1) Press a remote button");
        System.out.println("2) Undo last remote command");
        System.out.println("3) Simulate sensor reading");
        System.out.println("4) Adjust climate target temperature");
        System.out.println("5) Show system status");
        System.out.println("0) Exit");
        System.out.print("Select an option: ");
    }

    private static void handleRemotePress(SmartRemote remote, Scanner scanner) {
        List<String> buttons = remote.configuredButtons();
        if (buttons.isEmpty()) {
            System.out.println("No buttons configured.");
            return;
        }

        System.out.println("Available remote buttons:");
        for (int i = 0; i < buttons.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, buttons.get(i));
        }
        System.out.print("Choose a button (0 to cancel): ");
        String selection = scanner.nextLine().trim();

        int index;
        try {
            index = Integer.parseInt(selection);
        } catch (NumberFormatException ex) {
            System.out.println("Please enter a numeric option.");
            return;
        }

        if (index == 0) {
            System.out.println("Cancelled remote action.");
            return;
        }

        if (index < 1 || index > buttons.size()) {
            System.out.println("Selection out of range.");
            return;
        }

        String label = buttons.get(index - 1);
        System.out.printf("Pressing '%s'...%n", label);
        remote.press(label);
    }

    private static SensorData promptSensorData(Scanner scanner, ClimateController controller, SensorData lastReading) {
        double defaultTemp = lastReading != null ? lastReading.temperatureCelsius() : controller.desiredTemperature();
        double defaultHumidity = lastReading != null ? lastReading.humidityPercent() : 40.0;
        boolean defaultMotion = lastReading != null && lastReading.motionDetected();

        double temperature = promptDouble(scanner, "Enter temperature (°C)", defaultTemp);
        double humidity = promptDouble(scanner, "Enter humidity (%)", defaultHumidity);
        boolean motion = promptBoolean(scanner, "Is motion detected?", defaultMotion);

        SensorData data = SensorData.of(temperature, humidity, motion);
        System.out.println("Broadcasting new sensor reading...");
        return data;
    }

    private static void adjustTargetTemperature(Scanner scanner, ClimateController controller) {
        double newTarget = promptDouble(scanner, "Set desired temperature (°C)", controller.desiredTemperature());
        controller.setDesiredTemperature(newTarget);
        System.out.printf("Desired temperature updated to %.1f°C.%n", newTarget);
    }

    private static void showStatus(Light livingRoomLight, Light kitchenLight, ClimateController climateController, SensorHub sensorHub) {
        System.out.println();
        System.out.println("--- Current Status ---");
        System.out.printf("Living Room light: %s%n", livingRoomLight.isOn() ? "ON" : "OFF");
        System.out.printf("Kitchen light: %s%n", kitchenLight.isOn() ? "ON" : "OFF");
        System.out.printf("Climate mode: %s (%s state)%n", climateController.mode(), climateController.currentStateName());
        System.out.printf("Target temperature: %.1f°C%n", climateController.desiredTemperature());
        sensorHub.lastReading()
                .ifPresentOrElse(
                        reading -> System.out.printf("Last sensor reading: %.1f°C, %.0f%% humidity, motion=%s%n",
                                reading.temperatureCelsius(),
                                reading.humidityPercent(),
                                reading.motionDetected()),
                        () -> System.out.println("Last sensor reading: none yet."));
    }

    private static double promptDouble(Scanner scanner, String prompt, double defaultValue) {
        while (true) {
            System.out.printf("%s [default %.1f]: ", prompt, defaultValue);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number (use '.' for decimals).");
            }
        }
    }

    private static boolean promptBoolean(Scanner scanner, String prompt, boolean defaultValue) {
        String hint = defaultValue ? "Y/n" : "y/N";
        while (true) {
            System.out.printf("%s (%s): ", prompt, hint);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) {
                return true;
            }
            if (input.equalsIgnoreCase("n") || input.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please respond with 'y' or 'n'.");
        }
    }
}
