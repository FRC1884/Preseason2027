package org.Griffins1884.frc2027.commands;

import java.util.HashMap;
import java.util.Map;
import org.Griffins1884.frc2027.subsystems.groups.Arms;
import org.Griffins1884.frc2027.subsystems.shooter.ShooterPivotSubsystem;
import org.Griffins1884.frc2027.util.LoggedTunableNumber;
import org.wpilib.math.util.Units;

public class ShooterCommandsV2 {
  public static ShooterPivotSubsystem shooterPivot;

  public ShooterCommandsV2(Arms arms) {
    shooterPivot = arms.shooterPivot;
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

    public static final double DRAG_COEFFICIENT = calculateDragCoefficient();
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

  public static final class ShotProfile {
    public enum SHOT_POS_QUALIFIER {
      X1,
      Y1,
      X2,
      Y2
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

      double X2, Y2 = 0;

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
  }
}
