package frc.robot.subsystems.drive;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.simulation.DifferentialDrivetrainSim;
import frc.robot.Constants;
public class DriveIOSim implements DriveIO {
  private final DifferentialDrivetrainSim sim = new DifferentialDrivetrainSim(DCMotor.getCIM(2),
      DriveConstants.GEAR_RATIO, DriveConstants.MOMENT_OF_INERTIA_KILOGRAM_SQUARE_METERS,
      DriveConstants.ROBOT_MASS_KILOGRAMS, DriveConstants.WHEEL_RADIUS_METERS, DriveConstants.TRACK_WIDTH_METERS,null);
  private double left, right;
  @Override public void updateInputs(DriveIOInputs i) {
    sim.update(Constants.LOOP_PERIOD_SECONDS);
    i.leftConnected=true; i.rightConnected=true; i.hardwareReady=true;
    i.encodersAvailable=true; i.gyroAvailable=true;
    i.leftPositionMeters=sim.getLeftPositionMeters(); i.rightPositionMeters=sim.getRightPositionMeters();
    i.leftVelocityMetersPerSecond=sim.getLeftVelocityMetersPerSecond(); i.rightVelocityMetersPerSecond=sim.getRightVelocityMetersPerSecond();
    i.leftCurrentAmps=sim.getLeftCurrentDrawAmps(); i.rightCurrentAmps=sim.getRightCurrentDrawAmps();
    i.leftAppliedVolts=left; i.rightAppliedVolts=right; i.gyroYawRadians=sim.getHeading().getRadians();
  }
  @Override public void setVoltage(double l,double r) {
    left=MathUtil.clamp(l,-DriveConstants.MAX_VOLTS,DriveConstants.MAX_VOLTS);
    right=MathUtil.clamp(r,-DriveConstants.MAX_VOLTS,DriveConstants.MAX_VOLTS); sim.setInputs(left,right);
  }
}
