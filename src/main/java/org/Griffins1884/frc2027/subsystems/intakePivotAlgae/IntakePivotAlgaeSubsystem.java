package org.Griffins1884.frc2027.subsystems.intakePivotAlgae;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.Griffins1884.frc2027.mechanisms.MechanismDefinition;
import org.Griffins1884.frc2027.mechanisms.MechanismHealth;
import org.Griffins1884.frc2027.mechanisms.RobotMechanismDefinitions;
import org.Griffins1884.frc2027.mechanisms.arms.MechanismArmIO;
import org.Griffins1884.frc2027.mechanisms.arms.PositionArmMechanism;
import org.Griffins1884.frc2027.util.LoggedTunableNumber;
import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.Command;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.command2.sysid.SysIdRoutine;
import org.wpilib.hardware.discrete.DigitalInput;

public class IntakePivotAlgaeSubsystem extends SubsystemBase {
  @RequiredArgsConstructor
  @Getter
  public enum IntakePivotAlgaeGoal implements PositionArmMechanism.PivotGoal {
    IDLING(IntakePivotAlgaeConstants.IDLE_ANGLE_RAD),
    PICKUP(IntakePivotAlgaeConstants.PICKUP_RAD),
    TESTING(new LoggedTunableNumber("IntakePivotAlgae/Test", 0.0));

    private final DoubleSupplier angleSupplier;

    @Override
    public DoubleSupplier getAngle() {
      return () -> angleSupplier.getAsDouble();
    }
  }

  @Setter @Getter private IntakePivotAlgaeGoal goal = IntakePivotAlgaeGoal.IDLING;
  @Getter private double requestedPosition = 0.0;

  private final IntakePivotAlgaeArm primary;
  private static final double LOOP_PERIOD_SEC = 0.02;

  public IntakePivotAlgaeSubsystem(String name, IntakePivotAlgaeIO primaryIO) {
    primary = new IntakePivotAlgaeSubsystem.IntakePivotAlgaeArm(name, primaryIO, () -> goal);
  }

  public Command sysIdQuasistatic(SysIdRoutine.Direction direction) {
    return primary.sysIdQuasistatic(direction);
  }

  public Command sysIdDynamic(SysIdRoutine.Direction direction) {
    return primary.sysIdDynamic(direction);
  }

  public void clearGoalOverride() {
    clearGoalOverrideInternal();
  }

  public void setGoalPosition(double position) {
    requestedPosition = position;
    setGoalPositionInternal(position);
  }

  public void setOpenLoop(double percent) {
    primary.setOpenLoop(percent);
  }

  public void stopOpenLoop() {
    primary.stopOpenLoop();
  }

  public boolean isAtGoal() {
    return primary.isAtGoal();
  }

  public double getPosition() {
    return primary.getPosition();
  }

  public void setBrakeMode(boolean enabled) {
    primary.setBrakeMode(enabled);
  }

  public boolean isConnected() {
    return primary.isConnected();
  }

  public MechanismHealth getHealth() {
    if (!primary.isConnected()) {
      return MechanismHealth.OFFLINE;
    }
    if (primary.getHealth() == MechanismHealth.FAULTED) {
      return MechanismHealth.FAULTED;
    }
    if (primary.getHealth() == MechanismHealth.DEGRADED) {
      return MechanismHealth.DEGRADED;
    }
    return MechanismHealth.NOMINAL;
  }

  public String getControlModeName() {
    if (primary.getControlMode() == PositionArmMechanism.ControlMode.OPEN_LOOP) {
      return PositionArmMechanism.ControlMode.OPEN_LOOP.name();
    }
    return PositionArmMechanism.ControlMode.CLOSED_LOOP.name();
  }

  @Override
  public void periodic() {
    IntakePivotAlgaeSubsystem.IntakePivotAlgaeGoal activeGoal = goal;
    boolean openLoopActive = isOpenLoopControlActive();
    if (!openLoopActive) {
      setGoalPositionInternal(getRequestedPosition());
    }
  }

  private static DigitalInput createLimitSwitch(int channel) {
    if (channel < 0) {
      return null;
    }
    return new DigitalInput(channel);
  }

  private void clearGoalOverrideInternal() {
    primary.clearGoalOverride();
  }

  private void setGoalPositionInternal(double position) {
    double primaryPosition = primary.getPosition();
    double safePosition = Double.isFinite(position) ? position : primaryPosition;

    double deadband = Math.max(0.0, IntakePivotAlgaeConstants.SYNC_DEADBAND_RAD.get());

    double maxTrim = Math.max(0.0, IntakePivotAlgaeConstants.SYNC_MAX_TRIM_RAD.get());

    primary.setGoalPosition(safePosition);

    Logger.recordOutput("IntakePivotAlgae/Sync/PrimaryPositionRad", primaryPosition);
  }

  private void stopOpenLoopInternal() {
    primary.stopOpenLoop();
  }

  private boolean isOpenLoopControlActive() {
    return primary.getControlMode() == PositionArmMechanism.ControlMode.OPEN_LOOP;
  }

  private static double clamp(double value, double min, double max) {
    return Math.max(min, Math.min(max, value));
  }

  private static final class IntakePivotAlgaeArm
      extends PositionArmMechanism<IntakePivotAlgaeSubsystem.IntakePivotAlgaeGoal> {
    private final Supplier<IntakePivotAlgaeSubsystem.IntakePivotAlgaeGoal> goalSupplier;

    private IntakePivotAlgaeArm(
        String name,
        MechanismArmIO io,
        Supplier<IntakePivotAlgaeSubsystem.IntakePivotAlgaeGoal> goalSupplier) {
      super(
          name,
          sideDefinition(name),
          io,
          new ArmConfig(
              IntakePivotAlgaeConstants.GAINS.kP(),
              IntakePivotAlgaeConstants.GAINS.kI(),
              IntakePivotAlgaeConstants.GAINS.kD(),
              IntakePivotAlgaeConstants.GAINS.kS(),
              IntakePivotAlgaeConstants.GAINS.kG(),
              IntakePivotAlgaeConstants.GAINS.kV(),
              IntakePivotAlgaeConstants.GAINS.kA(),
              IntakePivotAlgaeConstants.MOTION_MAGIC_CRUISE_VEL,
              IntakePivotAlgaeConstants.MOTION_MAGIC_ACCEL,
              IntakePivotAlgaeConstants.MOTION_MAGIC_JERK,
              IntakePivotAlgaeConstants.POSITION_TOLERANCE,
              IntakePivotAlgaeConstants.SOFT_LIMITS_ENABLED,
              IntakePivotAlgaeConstants.SOFT_LIMIT_MIN,
              IntakePivotAlgaeConstants.SOFT_LIMIT_MAX,
              IntakePivotAlgaeConstants.MAX_VOLTAGE));
      this.goalSupplier = goalSupplier;
    }

    @Override
    public IntakePivotAlgaeSubsystem.IntakePivotAlgaeGoal getGoal() {
      return goalSupplier.get();
    }

    private static MechanismDefinition sideDefinition(String name) {
      MechanismDefinition base = RobotMechanismDefinitions.ALGAE_INTAKE_PIVOT;
      String normalizedName = name.replaceAll("[^A-Za-z0-9]+", "");
      String key = "intakePivot" + normalizedName;
      return new MechanismDefinition(
          key,
          name,
          base.mechanismType(),
          base.config(),
          base.telemetry(),
          base.faultPolicy(),
          base.simulation());
    }
  }
}
