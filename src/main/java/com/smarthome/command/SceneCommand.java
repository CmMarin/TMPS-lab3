package com.smarthome.command;

import java.util.List;

/**
 * Macro command that runs a sequence of child commands to create a simple scene.
 */
public class SceneCommand implements Command {
    private final List<Command> commands;

    public SceneCommand(List<Command> commands) {
        this.commands = List.copyOf(commands);
    }

    @Override
    public void execute() {
        commands.forEach(Command::execute);
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
