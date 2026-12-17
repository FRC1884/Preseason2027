package org.Griffins1884.frc2027;

import com.ctre.phoenix6.CANBus;
import org.Griffins1884.frc2027.GlobalConstants.RobotType;
import org.wpilib.hardware.bus.CANPort;

public class CanIDConstants {
  public static RobotType ROBOT = GlobalConstants.ROBOT;

  // CANPorts and CANBus
  public static final CANPort INTAKE_PIVOT_IO_FLEX = CANPort.CAN_S0;
  public static final CANPort INTAKE_PIVOT_IO_MAX = CANPort.CAN_S0;
  public static final CANBus INTAKE_PIVOT_BUS = new CANBus(CANPort.CAN_S0);
  public static final CANBus INTAKE_BUS = new CANBus(CANPort.CAN_S0);
  public static final CANPort SHOOTER_PIVOT_IO_FLEX = CANPort.CAN_S0;
  public static final CANPort SHOOTER_PIVOT_IO_MAX = CANPort.CAN_S0;
  public static final CANPort SWERVE = CANPort.CAN_S0;

  public static final String MODULE_IO_FULL_KRAKEN = "can_s0";

  // Intake
  public static final int[] INTAKE_PIVOT_IDS = {19, 20};
  public static int[] INTAKE_IDS = {21};
  public static int TOOTH_ROLLOUT_ID = 90;
  public static final CANBus INTAKE_PIVOT_CAN_BUS = new CANBus("can_s0");
  public static final CANBus INTAKE_CAN_BUS = new CANBus("can_s0");

  public static final int[] ALGAE_INTAKE_IDS = {91, 92};
  public static final CANBus ALGAE_INTAKE_BUS = new CANBus("can_s0");
  public static final int[] ALGAE_INTAKE_PIVOT_IDS = {93};
  public static final CANBus ALGAE_INTAKE_PIVOT_BUS = new CANBus("can_s0");

  // Indexer
  public static int[] INDEXER_IDS = {18};
  public static final CANBus INDEXER_BUS = new CANBus("can_s0");
  public static int SPINDEXER_ID = 91;

  // Shooter
  public static int[] SHOOTER_IDS = {22, 23};
  public static int[] SHOOTER_PIVOT_IDS = {9};
  public static final CANBus SHOOTER_CAN_BUS = new CANBus("can_s0");
  public static final CANBus SHOOTER_PIVOT_CAN_BUS = new CANBus("can_s0");

  // Elevator
  public static int[] ELEVATOR_CAN = {0, 1}; // First id is leader, second is follower
  public static CANBus ELEVATOR_CAN_BUS = new CANBus("can_s0");

  // Turret
  public static final int TURRET_ID = 25;
  public static final CANBus TURRET_CAN_BUS = new CANBus("can_s0");

  // NOTE: For the 2026 FRC Compbot The Front is the side without the intake

  // Swerve Constants
  public static final int PIGEON_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 60;
      };

  // Front Right
  public static final int FRD_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 13;
      };
  public static final int FRR_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 12;
      };
  public static final int FRR_CANCODER_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 4;
      };

  // Front Left
  public static final int FLD_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 11;
      };
  public static final int FLR_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 10;
      };
  public static final int FLR_CANCODER_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 3;
      };

  // Back Right
  public static final int BRD_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 58;
      };
  public static final int BRR_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 59;
      };
  public static final int BRR_CANCODER_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 57;
      };

  // Back Left
  public static final int BLD_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 16;
      };
  public static final int BLR_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 17;
      };
  public static final int BLR_CANCODER_ID =
      switch (ROBOT) {
        case COMPBOT, SIMBOT -> 6;
      };
}
