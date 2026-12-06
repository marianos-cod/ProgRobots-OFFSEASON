package frc.robot.subsystems.drive;
import org.littletonrobotics.junction.AutoLog;
public interface DriveIO {
  @AutoLog
  class DriveIOInputs {
    public boolean leftConnected, rightConnected, hardwareReady, encodersAvailable, gyroAvailable;
    public boolean leftEncoderAvailable, rightEncoderAvailable;
    public boolean useWheelHeading;
    public double leftPositionMeters, rightPositionMeters, leftVelocityMetersPerSecond, rightVelocityMetersPerSecond;
    public double leftAppliedVolts, rightAppliedVolts, leftCurrentAmps, rightCurrentAmps, gyroYawRadians;
  }
  default void updateInputs(DriveIOInputs inputs) {}
  default void setVoltage(double leftVolts, double rightVolts) {}
  default void setBrakeMode(boolean enabled) {}
  default void resetEncoders() {}
  default void periodic() {}
}
