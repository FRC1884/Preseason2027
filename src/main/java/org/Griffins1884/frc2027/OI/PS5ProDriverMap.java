package org.Griffins1884.frc2027.OI;

import static org.Griffins1884.frc2027.Config.Controllers.DRIVER_PORT;
import static org.wpilib.command2.Commands.startEnd;
import static org.wpilib.driverstation.GenericHID.RumbleType.*;

import java.util.function.DoubleSupplier;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.ParallelCommandGroup;
import org.wpilib.command2.button.CommandGenericHID;
import org.wpilib.command2.button.CommandNiDsPS5Controller;
import org.wpilib.command2.button.InternalButton;
import org.wpilib.command2.button.Trigger;

public class PS5ProDriverMap extends CommandNiDsPS5Controller implements DriverMap {
  // WPILib doesn't define DualSense Edge rear buttons; these rely on DS exposing
  // raw buttons.

  /**
   * Construct an instance of a controller.
   *
   * @param port The port index on the Driver Station that the controller is plugged into.
   */
  public PS5ProDriverMap(int port) {
    super(port);
  }

  @Override
  public DoubleSupplier getXAxis() {
    return () -> -getLeftX();
  }

  @Override
  public DoubleSupplier getYAxis() {
    return () -> -getLeftY();
  }

  @Override
  public DoubleSupplier getRotAxis() {
    return () -> -getRightX();
  }

  @Override
  public Trigger resetOdometry() {
    return options();
  }

  @Override
  public Trigger alignWithBall() {
    return L2();
  }

  @Override
  public Trigger shootToggle() {
    return R2();
  }

  @Override
  public Trigger intakeRollersHold() {
    return R1();
  }

  @Override
  public Trigger intakeDeployToggle() {
    return L1();
  }

  @Override
  public Trigger autoAlign() {
    return new CommandGenericHID(DRIVER_PORT).button(20);
  }

  @Override
  public Trigger leftBackButton() {
    return new InternalButton();
  }

  @Override
  public Trigger rightBackButton() {
    return new InternalButton();
  }

  @Override
  public Trigger shooterPivotUp() {
    return new InternalButton();
  }

  @Override
  public Trigger shooterPivotDown() {
    return new InternalButton();
  }

  @Override
  public Trigger turretLeft() {
    return new InternalButton();
  }

  @Override
  public Trigger turretRight() {
    return new InternalButton();
  }

  // Unused Intentionally
  public ParallelCommandGroup generateParallelGroup(double value) {
    Command leftRumble = Commands.runOnce(() -> getHID().setRumble(LEFT_RUMBLE, value));
    Command leftTriggerRumble =
        Commands.runOnce(() -> getHID().setRumble(LEFT_TRIGGER_RUMBLE, value));

    Command rightRumble = Commands.runOnce(() -> getHID().setRumble(RIGHT_RUMBLE, value));
    Command rightTriggerRumble =
        Commands.runOnce(() -> getHID().setRumble(RIGHT_TRIGGER_RUMBLE, value));

    ParallelCommandGroup hidGroup =
        leftRumble
            .alongWith(leftTriggerRumble)
            .alongWith(rightRumble)
            .alongWith(rightTriggerRumble);

    return hidGroup;
  }

  @Override
  public Command rumble() {
    return startEnd(() -> generateParallelGroup(1), () -> generateParallelGroup(0));
  }
}
