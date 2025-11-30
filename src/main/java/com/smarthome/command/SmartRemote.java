package com.smarthome.command;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Invoker that binds human-friendly button names to commands. Keeps simple
 * history so the most recent command can be undone.
 */
public class SmartRemote {
    private final Map<String, Command> buttons = new LinkedHashMap<>();
    private Command lastCommand = new NoCommand();

    public void assign(String label, Command command) {
        buttons.put(label, command);
    }

    public void press(String label) {
        Command command = buttons.getOrDefault(label, new NoCommand());
        command.execute();
        lastCommand = command;
    }

    public void pressAll(List<String> labels) {
        labels.forEach(this::press);
    }

    public void undoLast() {
        lastCommand.undo();
        lastCommand = new NoCommand();
    }

    public Optional<Command> lookup(String label) {
        return Optional.ofNullable(buttons.get(label));
    }

    public List<String> configuredButtons() {
        return List.copyOf(buttons.keySet());
    }
}
