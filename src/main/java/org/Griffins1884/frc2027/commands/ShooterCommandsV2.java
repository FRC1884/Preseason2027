package org.Griffins1884.frc2027.commands;

import java.util.HashMap;
import java.util.Map;
import org.Griffins1884.frc2027.subsystems.groups.Arms;
import org.Griffins1884.frc2027.subsystems.groups.Rollers;
import org.Griffins1884.frc2027.subsystems.shooter.ShooterPivotSubsystem;
import org.Griffins1884.frc2027.subsystems.shooter.ShooterSubsystem;
import org.Griffins1884.frc2027.subsystems.swerve.SwerveSubsystem;
import org.Griffins1884.frc2027.util.LoggedTunableNumber;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.Units;

public class ShooterCommandsV2 {
  public static ShooterPivotSubsystem shooterPivot;
  public static ShooterSubsystem shooter;

  public ShooterCommandsV2(Arms arms, Rollers rollers) {
    shooterPivot = arms.shooterPivot;
    shooter = rollers.shooter;
  }

  public static final class ShooterConstants {
    public static final double GRAVITY = 9.8;
    public static final LoggedTunableNumber COF =
        new LoggedTunableNumber("/Shooter/Coefficient of Friction", 0.0);
    public static final LoggedTunableNumber K_EFF =
        new LoggedTunableNumber("/Shooter/Effective Stiffness", 0.0);
    public static final double PROJECTILE_MASS_KG = 0.227;
    public static final double PROJECTILE_RADIUS_METERS = 15.0 / 100.0;
    public static final double PROJECTILE_CROSS_SECTIONAL_AREA_METERS_SQUARED =
        calculateProjectileCrossSectionalArea();

    public static final double AIR_DENSITY = calculateAirDensity();
    public static final double AIR_PRESSURE_PASCALS = 100800;
    public static final double AIR_TEMPERATURE_KELVIN = 281.15;
    public static final double SPECIFIC_GAS_CONSTANT = 287.05;

    public static final double SHOT_MOUNT_HEIGHT_METERS = 2;
    public static final double TARGET_HEIGHT_METERS = 6;

    public static final LoggedTunableNumber CHORD_TO_CURVE_OFFSET =
        new LoggedTunableNumber("/Shooter/Curve Offset", 0.0);
    public static final LoggedTunableNumber DESIRED_END_VELOCITY =
        new LoggedTunableNumber("/Shooter/End Velocity", 3.0);
    public static final LoggedTunableNumber SHOT_TOLERANCE_Z =
        new LoggedTunableNumber("/Shooter/ToleranceZ", 0.2);
    public static final LoggedTunableNumber SHOT_TOLERANCE_X =
        new LoggedTunableNumber("/Shooter/ToleranceX", 0.5);

    public static final LoggedTunableNumber DRAG_COEFFICIENT =
        new LoggedTunableNumber("/Shooter/Drag", 0.0);
    public static final double TERMINAL_VELOCITY =
        0.1; // TODO: Drop the projectile using motion sensor to calculate

    public static final double TRANSFER_FACTOR = 0.5;
    public static final double ROLLER_RADIUS_METERS = Units.inchesToMeters(2);

    public static final double HOOD_RADIUS = PROJECTILE_RADIUS_METERS * 2 + 0.1;
    public static final double HOOD_GEAR_RATIO = 25;

    public static final double STARTING_HOOD_ANGLE = Units.degreesToRotations(45);

    public static double calculateProjectileCrossSectionalArea() {
      return Math.PI * Math.pow(PROJECTILE_RADIUS_METERS, 2);
    }

    public static double calculateAirDensity() {
      return AIR_PRESSURE_PASCALS / (AIR_TEMPERATURE_KELVIN * SPECIFIC_GAS_CONSTANT);
    }

    public static double calculateDragCoefficient() {
      return (2 * PROJECTILE_MASS_KG * GRAVITY)
          / (AIR_DENSITY
              * PROJECTILE_CROSS_SECTIONAL_AREA_METERS_SQUARED
              * Math.pow(TERMINAL_VELOCITY, 2));
    }
  }

  public static class ShotProfile {
    public enum SHOT_POS_QUALIFIER {
      X1,
      Y1,
      X2,
      Y2
    }

    public enum SHOT_VALIDITY {
      VALID,
      OVERSHOT,
      UNDERSHOT
    }

    private static double getAngleRelativeToHorizontal() {
      return Units.rotationsToRadians(
          (shooterPivot.getPosition() + ShooterConstants.STARTING_HOOD_ANGLE)
              / ShooterConstants.HOOD_GEAR_RATIO);
    }

    private static Map<SHOT_POS_QUALIFIER, Double> getPolarCoordinates() {
      double angleDelta = Units.degreesToRadians(5);
      double shooterPivotAngle = getAngleRelativeToHorizontal();

      double X1 = Math.cos(shooterPivotAngle) * ShooterConstants.HOOD_RADIUS;
      double Y1 = Math.sin(shooterPivotAngle) * ShooterConstants.HOOD_RADIUS;

      double X2, Y2;

      if (shooterPivotAngle - angleDelta <= ShooterConstants.STARTING_HOOD_ANGLE) {
        X2 = Math.cos(shooterPivotAngle + angleDelta) * ShooterConstants.HOOD_RADIUS;
        Y2 = Math.sin(shooterPivotAngle + angleDelta) * ShooterConstants.HOOD_RADIUS;
      } else {
        X2 = Math.cos(shooterPivotAngle - angleDelta) * ShooterConstants.HOOD_RADIUS;
        Y2 = Math.sin(shooterPivotAngle - angleDelta) * ShooterConstants.HOOD_RADIUS;
      }

      Map<SHOT_POS_QUALIFIER, Double> vals = new HashMap<>();

      vals.put(SHOT_POS_QUALIFIER.X1, X1);
      vals.put(SHOT_POS_QUALIFIER.X2, X2);
      vals.put(SHOT_POS_QUALIFIER.Y1, Y1);
      vals.put(SHOT_POS_QUALIFIER.Y2, Y2);

      return vals;
    }

    public static double calcShotAngle() {
      Map<SHOT_POS_QUALIFIER, Double> polarCoordinates = getPolarCoordinates();

      return Math.atan(
          (polarCoordinates.get(SHOT_POS_QUALIFIER.Y2)
                  - polarCoordinates.get(SHOT_POS_QUALIFIER.Y1))
              / (polarCoordinates.get(SHOT_POS_QUALIFIER.X2)
                  - polarCoordinates.get(SHOT_POS_QUALIFIER.X1)));
    }

    public static double calcArcDisplacement(Pose2d robotPose, Pose2d targetPose) {
      double dh =
          Math.abs(
              ShooterConstants.TARGET_HEIGHT_METERS - ShooterConstants.SHOT_MOUNT_HEIGHT_METERS);
      double dx = robotPose.getTranslation().getDistance(targetPose.getTranslation());
      return Math.sqrt(Math.pow(dx, 2) + Math.pow(dh, 2))
          + ShooterConstants.CHORD_TO_CURVE_OFFSET.get();
    }

    private static double calcQuadraticCoefficient(double arcDisplacement) {
      return (ShooterConstants.PROJECTILE_MASS_KG / 2)
          - ((ShooterConstants.K_EFF.get() * arcDisplacement) / 4);
    }

    private static double calcLinearCoefficient(double arcDisplacement) {
      return -(ShooterConstants.K_EFF.get()
              * arcDisplacement
              * ShooterConstants.DESIRED_END_VELOCITY.get())
          / 2;
    }

    private static double calcConstantTerm(double arcDisplacement) {
      double firstSegment =
          ShooterConstants.PROJECTILE_MASS_KG
              * ShooterConstants.GRAVITY
              * (ShooterConstants.TARGET_HEIGHT_METERS - ShooterConstants.SHOT_MOUNT_HEIGHT_METERS);
      double secondSegment =
          0.5
              * ShooterConstants.PROJECTILE_MASS_KG
              * Math.pow(ShooterConstants.DESIRED_END_VELOCITY.get(), 2);
      double thirdSegment = 0;
      double fourthSegment =
          (ShooterConstants.K_EFF.get()
                  * arcDisplacement
                  * Math.pow(ShooterConstants.DESIRED_END_VELOCITY.get(), 2))
              / 4;

      return -(firstSegment + secondSegment + thirdSegment + fourthSegment);
    }

    private static double calcInitialVelocity(Pose2d robotPose, Pose2d targetPose) {
      double arcDisplacement = calcArcDisplacement(robotPose, targetPose);
      double quadratic = calcQuadraticCoefficient(arcDisplacement);
      double linear = calcLinearCoefficient(arcDisplacement);
      double constant = calcConstantTerm(arcDisplacement);

      double topHalf = -linear + Math.sqrt(Math.pow(linear, 2) - (4 * quadratic * constant));
      double bottomHalf = 2 * quadratic;

      return (topHalf / bottomHalf)
          + ShooterConstants.COF.get()
          + ShooterConstants.DRAG_COEFFICIENT.get();
    }

    private static SHOT_VALIDITY isValidShot(Pose2d robotPose, Pose2d targetPose) {
      double initialVelocity = calcInitialVelocity(robotPose, targetPose);
      double dx = robotPose.getTranslation().getDistance(targetPose.getTranslation());
      double angle = calcShotAngle();

      double time = dx / (initialVelocity * Math.cos(angle));

      double predictedHeight =
          ShooterConstants.SHOT_MOUNT_HEIGHT_METERS
              + (initialVelocity * Math.sin(angle) * time)
              - 0.5 * ShooterConstants.GRAVITY * Math.pow(time, 2);
      double predictedX =
          (Math.pow(initialVelocity, 2) * Math.sin(2 * angle)) / ShooterConstants.GRAVITY;
      if (Math.abs(predictedHeight - ShooterConstants.SHOT_TOLERANCE_Z.get())
          > ShooterConstants.TARGET_HEIGHT_METERS) {
        return SHOT_VALIDITY.OVERSHOT;
      } else if (Math.abs(predictedHeight - ShooterConstants.TARGET_HEIGHT_METERS)
              <= ShooterConstants.SHOT_TOLERANCE_Z.get()
          && Math.abs(predictedX - dx) <= ShooterConstants.SHOT_TOLERANCE_X.get()) {
        return SHOT_VALIDITY.VALID;
      }

      return SHOT_VALIDITY.UNDERSHOT;
    }

    private static void updateHoodAngleUntilValid(Pose2d robotPose, Pose2d targetPose) {
      SHOT_VALIDITY validity = isValidShot(robotPose, targetPose);

      while (validity != SHOT_VALIDITY.VALID) {
        if (validity == SHOT_VALIDITY.UNDERSHOT) {
          shooterPivot.setGoalPosition(shooterPivot.getPosition() - 0.01);
        } else if (validity == SHOT_VALIDITY.OVERSHOT) {
          shooterPivot.setGoalPosition(shooterPivot.getPosition() + 0.01);
        }

        validity = isValidShot(robotPose, targetPose);
      }
    }

    private static AutoAlignToPoseCommand autoAlignToTarget(
        SwerveSubsystem drive, Pose2d targetPose) {
      Pose2d robotPose = drive.getPose();

      double dx = Math.abs(targetPose.getX() - robotPose.getX());
      double dy = Math.abs(targetPose.getY() - robotPose.getY());

      boolean isLeft = targetPose.getY() - robotPose.getY() > 0;

      double alignedAngle = Units.degreesToRadians(90) - Math.acos(dx / dy);
      alignedAngle = isLeft ? alignedAngle : -alignedAngle;

      Pose2d desiredPose = new Pose2d(robotPose.getTranslation(), new Rotation2d(alignedAngle));

      return new AutoAlignToPoseCommand(drive, desiredPose);
    }

    private static void runFullShooterSequence(SwerveSubsystem drive, Pose2d targetPose) {
      Pose2d robotPose = drive.getPose();

      AutoAlignToPoseCommand alignCommand = autoAlignToTarget(drive, targetPose);
      alignCommand.initialize();
      alignCommand.execute();

      updateHoodAngleUntilValid(robotPose, targetPose);

      double initialVelocity = calcInitialVelocity(robotPose, targetPose);
      double angularVelocity =
          (initialVelocity / ShooterConstants.TRANSFER_FACTOR)
              / ShooterConstants.ROLLER_RADIUS_METERS;

      shooter.setTargetVelocityRpm(angularVelocity);
    }
  }
}
