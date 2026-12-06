package frc.robot.subsystems.elevator;

interface ElevatorIO {
  default void update() {}
  default double positionMeters() { return 0.0; }
  default void setVoltage(double volts) {}
}