package frc.robot.subsystems.elevator;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.simulation.ElevatorSim;
import frc.robot.Constants;

final class ElevatorIOSim implements ElevatorIO {
  // Modelo de demonstração, sem medidas ou calibração do elevador real.
  private final ElevatorSim simulation =
      new ElevatorSim(DCMotor.getNEO(1), 10.0, 5.0, 0.025, 0.0, 0.75, true, 0.0);

  @Override public void update() { simulation.update(Constants.LOOP_PERIOD_SECONDS); }
  @Override public double positionMeters() { return simulation.getPositionMeters(); }
  @Override public void setVoltage(double volts) { simulation.setInputVoltage(volts); }
}