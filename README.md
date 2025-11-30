# Clima Marin FAF-231 – TMPS Report

## Project Overview

- **Author:** Clima Marin, FAF-231
- **Discipline:** TMPS – Behavioral Design Patterns
- **Tech Stack:** Java 17, Maven Wrapper, JUnit 5
- **Patterns Demonstrated:** Command, Observer, State

The project implements a minimal smart-home control center that showcases three behavioral design patterns working in concert. A console menu allows interactive experimentation with lighting commands, sensor notifications, and climate state transitions.

## Task

Develop a Java-based smart-home console that integrates three behavioral design patterns—Command, Observer, and State—showcasing how they collaborate while maintaining clear separations of responsibility.

## Pattern Implementation Summary

### Command – Device Control Abstraction

```java
// Command.java
public interface Command {
	void execute();
	default void undo() {}
}

// SmartRemote.java (excerpt)
public void press(String label) {
	Command command = buttons.getOrDefault(label, new NoCommand());
	command.execute();
	lastCommand = command;
}
```

- Commands expose a minimal, intention-revealing API (`execute`/`undo`), satisfying encapsulation.
- Receivers (`Light`) are never referenced outside concrete commands, so the invoker stays unaware of device details—preserving the Command separation of invoker and receiver.
- Null-object `NoCommand` prevents conditional checks, keeping the invoker logic clean and consistent with the pattern.

**Command Diagram**

```
+-----------+      press("Living Room On")      +-------------------+
| SmartRemote| -------------------------------> | LightOnCommand    |
+-----------+                                   +---------+---------+
	   ^                                                  |
	   | undoLast()                                       |
	   |                                            execute()
	   |                                                  v
	   |                                   +---------------------------+
	   +-----------------------------------| Light (Living Room)       |
										   +---------------------------+
```

### Observer – Sensor Event Distribution

```java
// SensorHub.java (excerpt)
public void publish(SensorData data) {
	lastReading = data;
	listeners.forEach(listener -> listener.onSensorUpdate(data));
}

// ClimateController.java (excerpt)
@Override
public void onSensorUpdate(SensorData data) {
	state.handle(this, data);
}
```

- `SensorHub` communicates solely through the `SensorListener` abstraction, ensuring subjects and observers remain decoupled.
- Observers react to immutable `SensorData`, so there is no shared mutable state—preventing violations like back-channel mutations.
- Registration/unregistration APIs avoid assumptions about listener lifecycle, staying true to Observer principles.

**Observer Diagram**

```
		   publish(data)
   +--------------+      +--------------------+      +-----------------------+
   |  SensorHub   |----->|  MobileAppDisplay  |
   +--------------+      +--------------------+
		  |                onSensorUpdate()
		  | publish(data)
		  v
   +--------------------+      +-----------------------+
   |  EnergyDashboard   |      |  ClimateController    |
   +--------------------+      +-----------------------+
		   onSensorUpdate()            onSensorUpdate()
```

### State – HVAC Mode Management

```java
// ClimateController.java (excerpt)
public void transitionTo(ClimateState nextState) {
	state = nextState;
	state.onEnter(this);
}

// HeatingState.java (excerpt)
public void handle(ClimateController controller, SensorData data) {
	double delta = data.temperatureCelsius() - controller.desiredTemperature();
	double tolerance = controller.tolerance();
	if (delta > tolerance) {
		controller.transitionTo(CoolingState.INSTANCE);
	} else if (delta >= -tolerance) {
		controller.transitionTo(IdleState.INSTANCE);
	}
}
```

- States are singletons with package-private constructors, so transitions are controlled exclusively by the context, ensuring the State pattern’s encapsulation of behavior.
- Each state decides when to transition, but the controller executes the switch—preventing state objects from overreaching into context responsibilities.
- Mode changes happen inside `onEnter`, keeping side effects localized.

**State Diagram**

```
				 temp > target + tol
   +---------+ -------------------------------------> +-----------+
   | Heating |                                         |  Cooling  |
   +---------+ <------------------------------------- |           |
		|         temp < target - tol                 +-----------+
		|                                               ^       |
		| temp within tolerance                         |       |
		v                                               |       |
   +---------+                                          |       |
   |  Idle   |------------------------------------------+       |
   +---------+    temp < target - tol / temp > target + tol     |
```

## Interactive Flow

The console menu in `com.smarthome.app.Main` leans on the patterns without breaking their rules:

1. Trigger any configured remote command (delegates to `SmartRemote` → Command pattern).
2. Undo the most recent command (uses stored `Command`, keeping history abstracted).
3. Publish sensor readings (calls `SensorHub.publish`, following Observer contracts).
4. Adjust the climate controller’s target temperature (updates context state data only).
5. Inspect system status (reads derived information without mutating pattern structures).
0. Exit the application.

All menu actions call into the appropriate pattern facade rather than circumventing it, so no direct manipulation of receivers, listeners, or state internals occurs.

**Overall Process Diagram**

```
User Menu
	|
	v
SmartRemote -------- execute/undo --------> Command objects ----> Lights
	|
	+--- publish sensor data ---> SensorHub ---> Observers ----> ClimateController (State)
													  |
													  v
										ClimateState (Idle/Heating/Cooling)
```

## How to Build and Run

```powershell
# Windows
.\mvnw.cmd clean package
.\mvnw.cmd exec:java "-Dexec.mainClass=com.smarthome.app.Main"
```

```bash
# macOS / Linux
./mvnw clean package
./mvnw exec:java -Dexec.mainClass=com.smarthome.app.Main
```

## Testing Strategy

- Automated tests reside in `src/test/java/com/smarthome/app/SmartHomePatternsTest.java`.
- Execute the suite with `./mvnw test` (or `./mvnw.cmd test` on Windows).
- Tests assert command execution/undo and observer-driven climate transitions, covering the critical collaborations among patterns.

## Design Principles Observed

- **Encapsulation:** Commands hide receiver details; states hide transition rules.
- **Single Responsibility:** Each class fulfills a focused role (invoker, receiver, observer, state, etc.).
- **Open/Closed:** New commands, observers, or states can be added without modifying existing classes.
- **Loose Coupling:** Observer broadcasts and command invocations use abstractions rather than concrete dependencies.

### Verifying Compliance

- **Command pattern** usage never exposes receiver logic to the invoker; undo history stores `Command` references instead of concrete devices, so the invoker neither knows nor cares about receiver internals.
- **Observer pattern** keeps the subject ignorant of observer types (only `SensorListener`) and distributes immutable `SensorData`, preventing side-channel mutations that would break the pattern contract.
- **State pattern** keeps transitions inside state objects while delegating execution to the context. External callers modify only high-level configuration (target temperature), never the internal state reference.
- These constraints ensure conformance with SOLID principles: the context follows LSP (any `ClimateState` can replace another), and new features can be added via composition, preserving OCP.

## Conclusion

The smart-home scenario provides a clear, maintainable illustration of three behavioral design patterns. By integrating Command, Observer, and State, the solution highlights how patterns can cooperate to handle user interactions, asynchronous events, and contextual behavior in a cohesive architecture.
