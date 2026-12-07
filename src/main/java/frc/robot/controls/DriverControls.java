package frc.robot.controls;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.XboxController;

public final class DriverControls {
  private static final int DRIVER_PORT = 0;
  private final XboxController controller = new XboxController(DRIVER_PORT);
  private boolean turbo, lastA = true, armed;

  public void update() {
    if (!DriverStation.isTeleopEnabled() || !DriverStation.isJoystickConnected(DRIVER_PORT)) {
      reset();
      return;
    }

    boolean a = controller.getAButton();
    if (!armed) {
      lastA = a;
      if (Math.abs(forward()) <= frc.robot.subsystems.drive.DriveConstants.DEADBAND
          && Math.abs(rotation()) <= frc.robot.subsystems.drive.DriveConstants.DEADBAND && !a)
        armed = true;
      return;
      
    }
    if (a && !lastA)
      turbo = !turbo;
    lastA = a;
  }

  public void reset() {
    turbo = false;
    lastA = true;
    armed = false;
  }

  public boolean enabled() {
    return armed && DriverStation.isTeleopEnabled() && DriverStation.isJoystickConnected(DRIVER_PORT);
  }

  public double forward() {
    return -controller.getLeftY();
  }

  public double rotation() {
    return controller.getRightX();
  }

  public boolean turbo() {
    return turbo;
  }
}