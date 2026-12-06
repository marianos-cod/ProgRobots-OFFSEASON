package frc.robot;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.auto.Autos;
import frc.robot.controls.DriverControls;
import frc.robot.subsystems.drive.*;
import frc.robot.subsystems.elevator.Elevator;

public class RobotContainer {
  private final SendableChooser<Boolean> odometryCheck = new SendableChooser<>();
  private final Drive drive;
  private final Elevator elevator;
  private final DriverControls controls = new DriverControls();
  private final SendableChooser<Command> autoChooser;
  private final Autos autos;

  public RobotContainer() {
    boolean simulation = Constants.getMode() == Constants.Mode.SIM;
    DriveIO io = switch (Constants.getMode()) {
      case REAL -> new DriveIOSparkMax();
      case SIM -> new DriveIOSim();
      case REPLAY -> new DriveIO() {};
    };
    drive = new Drive(io);
    elevator = new Elevator(simulation);
    drive.setDefaultCommand(DriveCommands.teleopDrive(drive, controls::forward,
        controls::rotation, () -> DriverStation.isTeleopEnabled() && controls.enabled(),
        controls::turbo));

    boolean real = Constants.getMode() == Constants.Mode.REAL;
    if (real) {
      odometryCheck.setDefaultOption("Pendente", false);
      odometryCheck.addOption("Encoders conferidos", true);
      SmartDashboard.putData("Odometria da tração", odometryCheck);
    }

    if ((simulation || real) && drive.configureAutoBuilder()) {
      autos = new Autos(drive, elevator, simulation
          && Boolean.parseBoolean(System.getenv("ROBOTS_SIM_ELEVATOR")));
      autoChooser = autos.buildChooser();
    } else {
      autos = null;
      autoChooser = new SendableChooser<>();
      autoChooser.setDefaultOption("Autônomo desabilitado", Commands.none());
      if (Constants.getMode() == Constants.Mode.REAL) {
        DriverStation.reportWarning(
            "Autônomo de tração bloqueado: odometria real ainda não configurada", false);
      }
    }
    SmartDashboard.putData("Autônomo", autoChooser);
  }

  public void updateControls() { controls.update(); }
  public void resetControls() { controls.reset(); drive.stop(); elevator.stop(); }

  public Command getAutonomousCommand() {
    Command selected = autoChooser.getSelected();
    if (autos == null || selected == null) return Commands.none();
    boolean real = Constants.getMode() == Constants.Mode.REAL;
    if (real && !drive.hasVerifiedEncoderMovement()) {
      DriverStation.reportWarning(
          "Autônomo bloqueado: mova as duas rodas à mão com o robô desabilitado"
              + " e confira os valores dos encoders no SmartDashboard",
          false);
      return Commands.none();
    }
    if (real && (!Boolean.TRUE.equals(odometryCheck.getSelected())
        || !drive.isAutonomousReady())) {
      DriverStation.reportWarning(
          "Autônomo bloqueado: valide os dois encoders e confirme a odometria no SmartDashboard",
          false);
      return Commands.none();
    }
    autos.reset();
    Command routine = selected.asProxy().until(() -> autos.hasFailed()
        || (real && (!drive.isAutonomousReady() || !Boolean.TRUE.equals(odometryCheck.getSelected()))));
    if (real) routine = routine.withTimeout(35.0);
    return routine.finallyDo(interrupted -> {
      drive.stop();
      elevator.stop();
    });
  }
}