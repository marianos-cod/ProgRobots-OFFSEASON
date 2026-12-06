package frc.robot.subsystems.elevator;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;

public final class Elevator extends SubsystemBase {
  public static final double SIM_SCORE_METERS = 0.45;
  private static final double SIM_TOLERANCE_METERS = 0.02;
  private static final double SIM_MOVE_TIMEOUT_SECONDS = 1.0;
  private final ElevatorIO io;

  public Elevator(boolean simulation) {
    io = simulation ? new ElevatorIOSim() : new ElevatorIO() {};
  }

  @Override public void periodic() {
    io.update();
    Logger.recordOutput("Simulation/ElevatorHeightMeters", io.positionMeters());
  }

  public Command moveTo(double meters, Runnable onTimeout) {
    return holdAt(meters).until(() -> atPosition(meters))
        .withTimeout(SIM_MOVE_TIMEOUT_SECONDS)
        .finallyDo(interrupted -> {
          stop();
          if (!interrupted && !atPosition(meters)) onTimeout.run();
        });
  }

  public Command holdAt(double meters) {
    return runEnd(() -> {
      double error = meters - io.positionMeters();
      io.setVoltage(MathUtil.clamp(40.0 * error + 0.65, -6.0, 8.0));
    }, this::stop);
  }

  public void stop() { io.setVoltage(0.0); }

  private boolean atPosition(double meters) {
    return Math.abs(meters - io.positionMeters()) <= SIM_TOLERANCE_METERS;
  }
}