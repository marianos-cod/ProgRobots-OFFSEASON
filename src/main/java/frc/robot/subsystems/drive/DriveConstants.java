package frc.robot.subsystems.drive;
public final class DriveConstants {
  private DriveConstants() {}
  public static final double MAX_VOLTS = 12.0;
  public static final int CURRENT_LIMIT_AMPS = 40;
  public static final double REAL_AUTO_MAX_OUTPUT = 0.40;
  public static final double REAL_AUTO_VOLTAGE_SIGN = -1.0;
  public static final double NORMAL_SPEED = 0.5, TURBO_SPEED = 0.8;
  public static final double DEADBAND = 0.08;
  // Corrige frente/re e giro em relacao a versao 2.2, sem mudar a polaridade fisica.
  public static final double FORWARD_SIGN = -1.0;
  public static final double TURN_SIGN = -1.0;
  public static final double TURN_GAIN = 1.0;
  // Valores do modelo de referencia; nao calibrados no chassi real.
  public static final double WHEEL_RADIUS_METERS = 0.0762, TRACK_WIDTH_METERS = 0.5469;
  public static final double GEAR_RATIO = 12.75, ROBOT_MASS_KILOGRAMS = 50.0;
  public static final double MOMENT_OF_INERTIA_KILOGRAM_SQUARE_METERS = 4.5;
}
