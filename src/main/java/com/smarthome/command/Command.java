package com.smarthome.command;

/**
 * Represents an executable smart-home action. Implementations encapsulate
 * receiver specific logic so invokers stay decoupled from concrete devices.
 */
public interface Command {
    void execute();

    default void undo() {
        // Implementers may override when undo behavior matters.
    }
}
