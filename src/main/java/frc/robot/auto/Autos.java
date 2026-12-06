package frc.robot.auto;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.elevator.Elevator;
import edu.wpi.first.wpilibj.DriverStation;

public final class Autos {
  private static final PIDController PID = new PIDController(3, 0, 0);

  static {
    PID.enableContinuousInput(-Math.PI, Math.PI);
    PID.setTolerance(AutoConstants.ROTATE_TOLERANCE_RADIANS);
  }

  private boolean failed;

  public Autos(Drive drive, Elevator elevator, boolean useSimulatedElevator) {
    NamedCommands.registerCommand("intakeSkystone",
        Commands.print("pegar").andThen(Commands.waitSeconds(AutoConstants.PLACEHOLDER_ACTION_SECONDS)));

    NamedCommands.registerCommand("scoreSkystone", useSimulatedElevator
        ? scoreWithElevator(drive, elevator)
        : drive.runEnd(drive::stop, drive::stop).withTimeout(1.0));
    NamedCommands.registerCommand("rotate180", rotate180(drive));
  }

  private Command scoreWithElevator(Drive drive, Elevator elevator) {
    return drive.stopCommand()
        .andThen(elevator.moveTo(Elevator.SIM_SCORE_METERS, this::fail))
        .andThen(Commands.print("entregar")
            .andThen(elevator.holdAt(Elevator.SIM_SCORE_METERS).withTimeout(1.0))
            .unless(this::hasFailed))
        .andThen(elevator.moveTo(0.0, this::fail).unless(this::hasFailed))
        .finallyDo(interrupted -> {
          drive.stop();
          elevator.stop();
        });
  }

  public boolean hasFailed() { return failed; }
  public void reset() { failed = false; }

  private void fail() {
    failed = true;
    DriverStation.reportError("Autônomo cancelado: timeout de posição do elevador", false);
  }

  /** Monta o seletor com todos os autos de deploy/pathplanner/autos. */
  public SendableChooser<Command> buildChooser() {
    return AutoBuilder.buildAutoChooser("AutonomoOficial");
  }

  /** Gira 180 graus no lugar, com PID no ângulo, e para. */
  public static Command rotate180(Drive drive) {
    double[] alvo = new double[1];

    return Commands.runOnce(
        () -> {
          alvo[0] = drive.getPose().getRotation().getRadians() + Math.PI;
          PID.reset();
        },
        drive)
        .andThen(
            Commands.run(
                () -> {
                  double omega = PID.calculate(drive.getPose().getRotation().getRadians(), alvo[0]);
                  drive.runClosedLoop(
                      new ChassisSpeeds(0, 0,
                       MathUtil.clamp(
                          omega,
                         -AutoConstants.ROTATE_MAX_RADIANS_PER_SECOND,
                          AutoConstants.ROTATE_MAX_RADIANS_PER_SECOND
                    )));
                },
                drive)
                .until(PID::atSetpoint))
        .finallyDo(interrupted -> drive.runClosedLoop(new ChassisSpeeds()))
        .withName("Rotate180");

  }

}
