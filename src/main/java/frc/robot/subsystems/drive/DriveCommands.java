package frc.robot.subsystems.drive;
import edu.wpi.first.wpilibj2.command.Command;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
public final class DriveCommands {
  private DriveCommands() {}
  public static Command teleopDrive(Drive drive,DoubleSupplier forward,DoubleSupplier rotation,
      BooleanSupplier enabled,BooleanSupplier turbo) {
    return drive.runEnd(()-> {
      if (!enabled.getAsBoolean()) { drive.stop(); return; }
      drive.driveArcade(forward.getAsDouble(),rotation.getAsDouble(),
          turbo.getAsBoolean()?DriveConstants.TURBO_SPEED:DriveConstants.NORMAL_SPEED);
    },drive::stop).withName("TeleopDrive");
  }
}
