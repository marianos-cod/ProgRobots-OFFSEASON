package frc.robot;

import edu.wpi.first.hal.AllianceStationID;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import org.littletonrobotics.junction.*;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGReader;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;

public class Robot extends LoggedRobot {
  private RobotContainer robotContainer;
  private Command autonomousCommand;
  private boolean autoStartPending;
  private boolean automaticRun;
  private double autoStartAt;

  @Override
  public void simulationInit() {
    autoStartPending = Constants.getMode() == Constants.Mode.SIM
        && Boolean.parseBoolean(System.getenv("ROBOTS_ROUTE_AUTOSTART"));
    autoStartAt = Timer.getFPGATimestamp() + 0.5;
  }

  @Override
  public void simulationPeriodic() {
    if (autoStartPending && DriverStation.isEnabled())
      autoStartPending = false;
    if (autoStartPending && Timer.getFPGATimestamp() >= autoStartAt) {
      autoStartPending = false;
      automaticRun = true;
      DriverStationSim.setDsAttached(true);
      DriverStationSim.setAllianceStationId(AllianceStationID.Blue1);
      DriverStationSim.setAutonomous(true);
      DriverStationSim.setEnabled(true);
      DriverStationSim.notifyNewData();
      System.out.println("SIM: iniciando AutonomoOficial");
    }
    if (automaticRun && autonomousCommand != null && !autonomousCommand.isScheduled()) {
      automaticRun = false;
      if (DriverStation.isAutonomousEnabled()) {
        DriverStationSim.setEnabled(false);
        DriverStationSim.notifyNewData();
      }
      System.out.println("SIM: rotina encerrada; saidas zeradas");
    }
  }

  @Override
  public void robotInit() {
    Logger.recordMetadata("Equipe", String.valueOf(Constants.TEAM_NUMBER));
    Logger.recordMetadata("Robo", Constants.ROBOT_TYPE.toString());
    Logger.recordMetadata("Versao", "2.3");
    switch (Constants.getMode()) {
      case REAL -> {
        Logger.addDataReceiver(new WPILOGWriter());
        Logger.addDataReceiver(new NT4Publisher());
      }
      case SIM -> {
        Logger.addDataReceiver(new NT4Publisher());
        Logger.addDataReceiver(new WPILOGWriter("logs"));
      }
      case REPLAY -> {
        setUseTiming(false);
        String log = LogFileUtil.findReplayLog();
        Logger.setReplaySource(new WPILOGReader(log));
        Logger.addDataReceiver(new WPILOGWriter(LogFileUtil.addPathSuffix(log, "_replay")));
      }
    }
    Logger.start();
    robotContainer = new RobotContainer();
  }

  @Override
  public void robotPeriodic() {
    robotContainer.updateControls();
    CommandScheduler.getInstance().run();
  }

  @Override
  public void disabledInit() {
    if (autonomousCommand != null)
      autonomousCommand.cancel();
    robotContainer.resetControls();
  }

  @Override
  public void autonomousInit() {
    robotContainer.resetControls();
    autonomousCommand = robotContainer.getAutonomousCommand();
    CommandScheduler.getInstance().schedule(autonomousCommand);
  }

  @Override
  public void teleopInit() {
    if (autonomousCommand != null)
      autonomousCommand.cancel();
    robotContainer.resetControls();
  }

  @Override
  public void testInit() {
    CommandScheduler.getInstance().cancelAll();
    robotContainer.resetControls();
  }
}
