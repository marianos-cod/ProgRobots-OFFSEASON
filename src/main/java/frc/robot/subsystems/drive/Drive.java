package frc.robot.subsystems.drive;
import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPLTVController;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.DifferentialDriveKinematics;
import edu.wpi.first.math.kinematics.DifferentialDriveOdometry;
import edu.wpi.first.math.kinematics.DifferentialDriveWheelSpeeds;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import frc.robot.Constants;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.function.DoubleSupplier;
import org.littletonrobotics.junction.Logger;
public class Drive extends SubsystemBase {
  private final DriveIO io;
  private final DriveIOInputsAutoLogged inputs = new DriveIOInputsAutoLogged();
  private final DifferentialDriveKinematics kinematics =
      new DifferentialDriveKinematics(DriveConstants.TRACK_WIDTH_METERS);
  private final DifferentialDriveOdometry odometry =
      new DifferentialDriveOdometry(new Rotation2d(), 0, 0);
  private final SimpleMotorFeedforward feedforward = new SimpleMotorFeedforward(0.15, 2.6);
  private final Field2d field = new Field2d();
  private static final double ENCODER_TEST_MIN_TRAVEL_METERS = 0.05;
  private double leftTestStart = Double.NaN;
  private double rightTestStart = Double.NaN;
  private boolean leftMovementSeen;
  private boolean rightMovementSeen;

  public boolean hasVerifiedEncoderMovement() {
    return leftMovementSeen && rightMovementSeen;
  }

  private void updateEncoderCheck() {
    if (!inputs.leftEncoderAvailable) {
      leftTestStart = Double.NaN;
      leftMovementSeen = false;
    } else if (DriverStation.isDisabled()) {
      if (Double.isNaN(leftTestStart)) leftTestStart = inputs.leftPositionMeters;
      leftMovementSeen |= Math.abs(inputs.leftPositionMeters - leftTestStart)
          >= ENCODER_TEST_MIN_TRAVEL_METERS;
    }

    if (!inputs.rightEncoderAvailable) {
      rightTestStart = Double.NaN;
      rightMovementSeen = false;
    } else if (DriverStation.isDisabled()) {
      if (Double.isNaN(rightTestStart)) rightTestStart = inputs.rightPositionMeters;
      rightMovementSeen |= Math.abs(inputs.rightPositionMeters - rightTestStart)
          >= ENCODER_TEST_MIN_TRAVEL_METERS;
    }

    SmartDashboard.putNumber("Encoder esquerdo (m)", inputs.leftPositionMeters);
    SmartDashboard.putNumber("Encoder direito (m)", inputs.rightPositionMeters);
    SmartDashboard.putBoolean("Encoder esquerdo responde", leftMovementSeen);
    SmartDashboard.putBoolean("Encoder direito responde", rightMovementSeen);
    SmartDashboard.putBoolean("Leitura CAN dos dois encoders", inputs.encodersAvailable);
  }

  public boolean configureAutoBuilder() {
    try {
      AutoBuilder.configure(this::getPose, this::resetPose, this::getChassisSpeeds,
          (speeds, feedforwards) -> runClosedLoop(speeds),
          new PPLTVController(Constants.LOOP_PERIOD_SECONDS),
          RobotConfig.fromGUISettings(), () -> false, this);
      SmartDashboard.putData("Field", field);
      return true;
    } catch (Exception exception) {
      DriverStation.reportError("PathPlanner: " + exception.getMessage(), exception.getStackTrace());
      return false;
    }
  }

  public Pose2d getPose() { return odometry.getPoseMeters(); }

  public boolean isAutonomousReady() {
    return inputs.hardwareReady && inputs.encodersAvailable && hasOdometryHeading();
  }

  private boolean hasOdometryHeading() {
    return inputs.useWheelHeading
        || (inputs.gyroAvailable && Double.isFinite(inputs.gyroYawRadians));
  }

  private Rotation2d getOdometryHeading() {
    if (!inputs.useWheelHeading) return getYaw();
    // Positive when the right wheel travels farther than the left.
    double wheelDelta = getRightPositionMeters() - getLeftPositionMeters();
    return Rotation2d.fromRadians(wheelDelta / DriveConstants.TRACK_WIDTH_METERS);
  }

  private void resetPose(Pose2d pose) {
    odometry.resetPosition(getOdometryHeading(), getLeftPositionMeters(), getRightPositionMeters(), pose);
  }

  private ChassisSpeeds getChassisSpeeds() {
    return kinematics.toChassisSpeeds(new DifferentialDriveWheelSpeeds(
        inputs.leftVelocityMetersPerSecond, inputs.rightVelocityMetersPerSecond));
  }

  public void runClosedLoop(ChassisSpeeds speeds) {
    if (!isAutonomousReady()) {
      stop();
      return;
    }
    var wheels = kinematics.toWheelSpeeds(speeds);
    double leftVolts = feedforward.calculate(wheels.leftMetersPerSecond);
    double rightVolts = feedforward.calculate(wheels.rightMetersPerSecond);
    if (Constants.getMode() == Constants.Mode.REAL) {
      double limit = DriveConstants.REAL_AUTO_MAX_OUTPUT * DriveConstants.MAX_VOLTS;
      double scale = DriveConstants.REAL_AUTO_VOLTAGE_SIGN
          * limit / Math.max(limit, Math.max(Math.abs(leftVolts), Math.abs(rightVolts)));
      leftVolts *= scale;
      rightVolts *= scale;
    }
    io.setVoltage(leftVolts, rightVolts);
    Logger.recordOutput("Drive/RequestedLeftVolts", leftVolts);
    Logger.recordOutput("Drive/RequestedRightVolts", rightVolts);
  }

  public Drive(DriveIO io) { this.io=io; }
  @Override public void periodic() { io.updateInputs(inputs); Logger.processInputs("Drive",inputs);
    if (Constants.getMode() == Constants.Mode.REAL) updateEncoderCheck();
    boolean odometryValid = inputs.encodersAvailable && hasOdometryHeading();
    Logger.recordOutput("Drive/OdometryValid", odometryValid);
    Logger.recordOutput("Drive/HeadingSource", inputs.useWheelHeading ? "WheelEncoders" : "Gyro");
    if (odometryValid) {
      odometry.update(getOdometryHeading(), getLeftPositionMeters(), getRightPositionMeters());
      field.setRobotPose(getPose());
      Logger.recordOutput("Simulation/RobotPose", getPose());
    }
  }
  public void driveArcade(double forward, double rotation) { driveArcade(forward,rotation,DriveConstants.NORMAL_SPEED); }
  public void driveArcade(double forward,double rotation,double scale) {
    if (!Double.isFinite(forward)||!Double.isFinite(rotation)||!Double.isFinite(scale)) { stop(); return; }
    forward=MathUtil.applyDeadband(MathUtil.clamp(forward,-1,1),DriveConstants.DEADBAND)*DriveConstants.FORWARD_SIGN;
    rotation=MathUtil.applyDeadband(MathUtil.clamp(rotation,-1,1),DriveConstants.DEADBAND)*DriveConstants.TURN_SIGN*DriveConstants.TURN_GAIN;
    double left=forward+rotation, right=forward-rotation;
    double norm=Math.max(1,Math.max(Math.abs(left),Math.abs(right)));
    double volts=MathUtil.clamp(scale,0,DriveConstants.TURBO_SPEED)*DriveConstants.MAX_VOLTS;
    io.setVoltage(left/norm*volts,right/norm*volts);
    Logger.recordOutput("Drive/RequestedLeftVolts",left/norm*volts);
    Logger.recordOutput("Drive/RequestedRightVolts",right/norm*volts);
  }
  public void stop() { io.setVoltage(0,0); Logger.recordOutput("Drive/RequestedLeftVolts",0.0); Logger.recordOutput("Drive/RequestedRightVolts",0.0); }
  public void resetEncoders() { io.resetEncoders(); }
  public void setBrakeMode(boolean enabled) { io.setBrakeMode(enabled); }
  public boolean hasEncoders() { return inputs.encodersAvailable; }
  public double getLeftPositionMeters() { return inputs.leftPositionMeters; }
  public double getRightPositionMeters() { return inputs.rightPositionMeters; }
  public double getAveragePositionMeters() { return (getLeftPositionMeters()+getRightPositionMeters())/2; }
  public Rotation2d getYaw() { return new Rotation2d(inputs.gyroYawRadians); }
  public Command arcadeDriveCommand(DoubleSupplier forward,DoubleSupplier rotation) {
    return runEnd(()->driveArcade(forward.getAsDouble(),rotation.getAsDouble()),this::stop).withName("ArcadeDrive");
  }
  public Command stopCommand() { return runOnce(this::stop).withName("Stop"); }
}
