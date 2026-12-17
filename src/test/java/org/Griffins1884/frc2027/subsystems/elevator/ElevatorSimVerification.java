package org.Griffins1884.frc2027.subsystems.elevator;

import static org.junit.jupiter.api.Assertions.*;

import org.Griffins1884.frc2027.commands.ElevatorCommands;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.wpilib.command2.CommandScheduler;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.simulation.DriverStationSim;

class ElevatorSimulationVerificationTest {

  private static final double POSITION_ASSERT_MARGIN_METERS = 0.025;

  private ElevatorIOSim simulatedIO;
  private ElevatorSubsystem elevatorMechanism;

  @BeforeEach
  void setUp() {
    assertTrue(HAL.initialize(), "HAL failed to initialize for simulation test");

    simulatedIO = new ElevatorIOSim();
    elevatorMechanism = new ElevatorSubsystem(simulatedIO);
  }

  private void cycle(int cycles) {
    for (int stepIndex = 0; stepIndex < cycles; stepIndex++) {
      elevatorMechanism.periodic();
    }
  }

  @Test
  @DisplayName("All ok")
  void ascendsToCommandedTarget() {
    double targetHeight = 0.65;
    elevatorMechanism.setGoalHeight(targetHeight);

    elevatorMechanism.setGoalHeight(targetHeight);

    int maxCycles = 300; // 6 seconds at 20 ms per cycle
    for (int i = 0; i < maxCycles && !elevatorMechanism.isAtTarget(); i++) {
      elevatorMechanism.periodic();
    }

    assertTrue(elevatorMechanism.isAtTarget(), "Elevator failed to reach");

    assertEquals(
        targetHeight,
        simulatedIO.getPosition(),
        POSITION_ASSERT_MARGIN_METERS,
        "Final elevator position not right");

    assertEquals(
        targetHeight,
        simulatedIO.getPosition(),
        POSITION_ASSERT_MARGIN_METERS,
        "Final elevator position not right");
  }

  @Test
  void doesNotDriveBelowFloor() {
    elevatorMechanism.setGoalHeight(0.0);

    cycle(50);

    assertTrue(simulatedIO.getPosition() >= 0.0, "Carriage descended below physical floor datum");
  }

  @Test
  void clampsGoalRequests() {
    elevatorMechanism.setGoalHeight(99.0);
    assertEquals(
        ElevatorConstants.MAX_HEIGHT,
        elevatorMechanism.getTargetHeightMeters(),
        1e-9,
        "Over-travel request was not clamped to the software ceiling");

    elevatorMechanism.setGoalHeight(-5.0);
    assertEquals(
        ElevatorConstants.MIN_HEIGHT,
        elevatorMechanism.getTargetHeightMeters(),
        1e-9,
        "Under-travel request was not clamped to the software floor");
  }

  @Test
  void holdsAgainstGravity() {
    double targetHeight = 0.90;
    elevatorMechanism.setGoalHeight(targetHeight);

    double clampedTarget = elevatorMechanism.getTargetHeightMeters();
    int maxCycles = 300; // 6 seconds at 20 ms per cycle

    for (int i = 0;
        i < maxCycles
            && Math.abs(clampedTarget - simulatedIO.getPosition()) > POSITION_ASSERT_MARGIN_METERS;
        i++) {
      elevatorMechanism.periodic();
    }

    assertEquals(
        clampedTarget,
        simulatedIO.getPosition(),
        POSITION_ASSERT_MARGIN_METERS,
        "Elevator did not settle at its target within the timeout");

    double settledHeight = simulatedIO.getPosition();

    // Another second of loop iterations with no new command.
    cycle(50);

    assertEquals(
        settledHeight,
        simulatedIO.getPosition(),
        POSITION_ASSERT_MARGIN_METERS,
        "Carriage drifted while holding position");
  }

  @Test
  @DisplayName("Position command reports finished only after convergence")
  void positionCommandFinishesOnConvergence() {
    var scheduler = CommandScheduler.getInstance();
    var command = new ElevatorCommands().createScoreL2Command(elevatorMechanism);

    DriverStationSim.setEnabled(true);
    DriverStationSim.notifyNewData();
    try {
      scheduler.schedule(command);
      for (int i = 0; i < 300 && command.isScheduled(); i++) {
        scheduler.run();
      }

      assertFalse(command.isScheduled(), "Command did not finish");
      assertTrue(
          elevatorMechanism.isAtTarget(),
          () ->
              "Elevator failed to reach target: position="
                  + elevatorMechanism.getPositionMeters()
                  + ", target="
                  + elevatorMechanism.getTargetHeightMeters());
    } finally {
      scheduler.cancelAll();
      scheduler.unregisterSubsystem(elevatorMechanism);
      DriverStationSim.setEnabled(false);
      DriverStationSim.notifyNewData();
    }
  }
}
