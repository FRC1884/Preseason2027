package org.Griffins1884.frc2027.subsystems.intakePivotAlgae;

import org.Griffins1884.frc2027.mechanisms.arms.MechanismArmIOSim;

public class IntakePivotAlgaeIOSim extends MechanismArmIOSim implements IntakePivotAlgaeIO {
  public IntakePivotAlgaeIOSim(int numMotors, double startingAngle) {
    super(numMotors, startingAngle, 0.01);
  }
}
