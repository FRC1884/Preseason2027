package org.Griffins1884.frc2027.commands;

import org.Griffins1884.frc2027.subsystems.elevator.ElevatorSetpoints;
import org.Griffins1884.frc2027.subsystems.elevator.ElevatorSubsystem;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;

public class ElevatorCommands extends Command {

  public Command createGoalCommand(ElevatorSubsystem elevator, double targetHeight) {
    return Commands.runOnce(() -> elevator.setGoalHeight(targetHeight), elevator)
        .andThen(Commands.waitUntil(elevator::isAtTarget));
  }

  public Command createStowCommand(ElevatorSubsystem elevator) {
    return createGoalCommand(elevator, ElevatorSetpoints.startingHeight);
  }

  public Command createScoreL1Command(ElevatorSubsystem elevator) {
    return createGoalCommand(elevator, ElevatorSetpoints.goalMidHeight);
  }

  public Command createScoreL2Command(ElevatorSubsystem elevator) {
    return createGoalCommand(elevator, ElevatorSetpoints.goalHighHeight);
  }

  public static class ElevatorPositionCommand {

    private final ElevatorSubsystem subsystemRef;
    private final double commandedTargetHeight;

    public ElevatorPositionCommand(ElevatorSubsystem targetSubsystem, double requestedHeight) {
      this.subsystemRef = targetSubsystem;
      this.commandedTargetHeight = requestedHeight;
    }

    public void initialize() {
      // Apply target setpoint into the motion profile controller.
      if (subsystemRef == null) return;
      subsystemRef.setGoalHeight(commandedTargetHeight);
    }

    public boolean isFinished() {
      if (subsystemRef == null) return false;
      return subsystemRef.isAtTarget();
    }

    public void end(boolean interrupted) {
      if (subsystemRef == null) return;
      if (!interrupted) {
        subsystemRef.setGoalHeight(commandedTargetHeight);
      }
    }
  }
}
