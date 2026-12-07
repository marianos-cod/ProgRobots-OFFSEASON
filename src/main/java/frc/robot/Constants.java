package frc.robot;

import edu.wpi.first.wpilibj.RobotBase;
import frc.robot.config.RobotType;

public final class Constants {
  private Constants() {
  }

  public static final RobotType ROBOT_TYPE = RobotType.COMPETITION;
  public static final double LOOP_PERIOD_SECONDS = 0.02;
  public static final int TEAM_NUMBER = 9484;

  public enum Mode {
    REAL, SIM, REPLAY
  }

  private static final Mode SIMULATION_MODE = Mode.SIM;

  public static Mode getMode() {
    return RobotBase.isReal() ? Mode.REAL : SIMULATION_MODE;
  }
}
