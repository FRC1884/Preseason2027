package org.Griffins1884.frc2027.subsystems.pincer;

import org.wpilib.math.system.DCMotor;
import org.wpilib.simulation.DCMotorSim;
import org.wpilib.simulation.SingleJointedArmSim;

public class SimPincerMotorIO implements PincerMotorIO {
  SingleJointedArmSim sim;
  DCMotorSim motorSim;

  public SimPincerMotorIO(
      int numMotors,
      double gearing,
      double j,
      double armLength,
      double minAngleRads,
      double maxAngleRads,
      boolean simulateGravity,
      double startingAngleRads) {
    this.sim =
        new SingleJointedArmSim(
            DCMotor.getKrakenX44(numMotors),
            gearing,
            j,
            armLength,
            minAngleRads,
            maxAngleRads,
            simulateGravity,
            startingAngleRads);
  }

  public void set(double output) {
    sim.setInputVoltage(output * 12);
    sim.update(0.02);
  }

  public void stop() {
    set(0);
  }
}
