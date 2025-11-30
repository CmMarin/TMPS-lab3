package com.smarthome.command;

/** Simple light receiver with minimal state for the command pattern demo. */
public class Light {
    private final String location;
    private boolean on;

    public Light(String location) {
        this.location = location;
    }

    public void turnOn() {
        on = true;
        System.out.printf("%s light is now ON.%n", location);
    }

    public void turnOff() {
        on = false;
        System.out.printf("%s light is now OFF.%n", location);
    }

    public boolean isOn() {
        return on;
    }

    public String getLocation() {
        return location;
    }
}
