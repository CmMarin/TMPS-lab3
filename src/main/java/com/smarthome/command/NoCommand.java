package com.smarthome.command;

/** Null-object command to keep remote logic clean when no slot is configured. */
public class NoCommand implements Command {
    @Override
    public void execute() {
        System.out.println("No command assigned to this button yet.");
    }
}
