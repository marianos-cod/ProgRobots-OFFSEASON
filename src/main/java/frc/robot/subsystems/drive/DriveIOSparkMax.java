package frc.robot.subsystems.drive;

import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.hardware.Pigeon2;
import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

public class DriveIOSparkMax implements DriveIO {
  private final SparkMax leftLeader = new SparkMax(10, MotorType.kBrushed);
  private final SparkMax leftFollower = new SparkMax(11, MotorType.kBrushed);
  private final SparkMax rightLeader = new SparkMax(5, MotorType.kBrushed);
  private final SparkMax rightFollower = new SparkMax(3, MotorType.kBrushed);

  private final RelativeEncoder leftEncoder = leftFollower.getEncoder();
  private final RelativeEncoder rightEncoder = rightLeader.getEncoder();
  private final Pigeon2 pigeon = new Pigeon2(22);
  private final StatusSignal<Angle> pigeonYaw = pigeon.getYaw();

  private final boolean ready;
  private final boolean leftEncoderReady;
  private final boolean rightEncoderReady;

  public DriveIOSparkMax() {
    ready = configure(leftLeader, false) & configure(leftFollower, false)
        & configure(rightLeader, true) & configure(rightFollower, true);
    leftEncoderReady = configureEncoder(leftFollower, false);
    rightEncoderReady = configureEncoder(rightLeader, true);
    pigeonYaw.setUpdateFrequency(50.0);
    setVoltage(0, 0);
  }

  private boolean configure(SparkMax motor, boolean inverted) {
    var config = new SparkMaxConfig();
    config.inverted(inverted).idleMode(IdleMode.kBrake)
        .smartCurrentLimit(DriveConstants.CURRENT_LIMIT_AMPS).disableFollowerMode();
    var result = motor.configure(config, ResetMode.kResetSafeParameters,
        PersistMode.kNoPersistParameters);
    if (result != REVLibError.kOk) {
      DriverStation.reportError("Drive CAN " + motor.getDeviceId() + ": " + result, false);
    }
    return result == REVLibError.kOk;
  }

  private boolean configureEncoder(SparkMax motor, boolean inverted) {
    double metersPerRevolution = Math.PI * 0.1524;
    var config = new SparkMaxConfig();
    config.encoder.countsPerRevolution(8192).inverted(inverted)
        .positionConversionFactor(metersPerRevolution)
        .velocityConversionFactor(metersPerRevolution / 60.0);
    config.signals.primaryEncoderPositionPeriodMs(20).primaryEncoderPositionAlwaysOn(true)
        .primaryEncoderVelocityPeriodMs(20).primaryEncoderVelocityAlwaysOn(true);
    var result = motor.configure(config, ResetMode.kNoResetSafeParameters,
        PersistMode.kNoPersistParameters);
    if (result != REVLibError.kOk) {
      DriverStation.reportError("Encoder CAN " + motor.getDeviceId() + ": " + result, false);
      return false;
    }

    return true;
  }
  @Override public void updateInputs(DriveIOInputs inputs) {
    inputs.leftConnected = leftLeader.getFirmwareVersion() != 0
        && leftFollower.getFirmwareVersion() != 0;
    inputs.rightConnected = rightLeader.getFirmwareVersion() != 0
        && rightFollower.getFirmwareVersion() != 0;
    inputs.hardwareReady = ready && inputs.leftConnected && inputs.rightConnected;
    inputs.leftAppliedVolts = leftLeader.getAppliedOutput() * leftLeader.getBusVoltage();
    inputs.rightAppliedVolts = rightLeader.getAppliedOutput() * rightLeader.getBusVoltage();
    inputs.leftCurrentAmps = leftLeader.getOutputCurrent() + leftFollower.getOutputCurrent();
    inputs.rightCurrentAmps = rightLeader.getOutputCurrent() + rightFollower.getOutputCurrent();

    // O Pigeon fornece o heading real; nao trocar silenciosamente para as rodas.
    inputs.useWheelHeading = false;
    pigeonYaw.refresh();
    double yawDegrees = pigeonYaw.getValueAsDouble();
    inputs.gyroAvailable = pigeonYaw.getStatus().isOK()
        && pigeonYaw.getTimestamp().getLatency() < 0.25 && Double.isFinite(yawDegrees);
    inputs.gyroYawRadians = inputs.gyroAvailable ? Math.toRadians(yawDegrees) : Double.NaN;
    SmartDashboard.putBoolean("Pigeon conectado", inputs.gyroAvailable);
    SmartDashboard.putNumber("Pigeon yaw (graus)", inputs.gyroAvailable ? yawDegrees : Double.NaN);
    double leftPosition = leftEncoder.getPosition();
    boolean leftPositionOk = leftFollower.getLastError() == REVLibError.kOk;
    double leftVelocity = leftEncoder.getVelocity();
    inputs.leftEncoderAvailable = leftEncoderReady && leftPositionOk
        && leftFollower.getLastError() == REVLibError.kOk
        && Double.isFinite(leftPosition) && Double.isFinite(leftVelocity);
    if (inputs.leftEncoderAvailable) {
      inputs.leftPositionMeters = leftPosition;
      inputs.leftVelocityMetersPerSecond = leftVelocity;
    }

    double rightPosition = rightEncoder.getPosition();
    boolean rightPositionOk = rightLeader.getLastError() == REVLibError.kOk;
    double rightVelocity = rightEncoder.getVelocity();
    inputs.rightEncoderAvailable = rightEncoderReady && rightPositionOk
        && rightLeader.getLastError() == REVLibError.kOk
        && Double.isFinite(rightPosition) && Double.isFinite(rightVelocity);
    if (inputs.rightEncoderAvailable) {
      inputs.rightPositionMeters = rightPosition;
      inputs.rightVelocityMetersPerSecond = rightVelocity;
    }
    inputs.encodersAvailable = inputs.leftEncoderAvailable && inputs.rightEncoderAvailable;
    SmartDashboard.putNumber("esquerdo", leftPosition);
    SmartDashboard.putNumber("direito", rightPosition);
  }

  @Override public void setVoltage(double left, double right) {
    if (!ready || DriverStation.isDisabled() || !Double.isFinite(left) || !Double.isFinite(right)) {
      left = 0;
      right = 0;
    }
    left = MathUtil.clamp(left, -DriveConstants.MAX_VOLTS, DriveConstants.MAX_VOLTS);
    right = MathUtil.clamp(right, -DriveConstants.MAX_VOLTS, DriveConstants.MAX_VOLTS);
    leftLeader.setVoltage(left);
    leftFollower.setVoltage(left);
    rightLeader.setVoltage(right);
    rightFollower.setVoltage(right);
  }

  @Override public void setBrakeMode(boolean enabled) {
    var config = new SparkMaxConfig();
    config.idleMode(enabled ? IdleMode.kBrake : IdleMode.kCoast);
    for (var motor : new SparkMax[] {leftLeader, leftFollower, rightLeader, rightFollower}) {
      motor.configure(config, ResetMode.kNoResetSafeParameters, PersistMode.kNoPersistParameters);
    }
  }
  
}
