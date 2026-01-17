// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.security.spec.EdECPoint;

import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.subsystems.CageHangSubsystem;
import frc.robot.subsystems.CandleSubsystem;
import frc.robot.subsystems.AlgaeSubsystem;
import frc.robot.subsystems.ArmSubsystem;
import frc.robot.subsystems.CoralHandlerSubsystem;
import frc.robot.subsystems.ElevatorSubsystem;
import frc.robot.subsystems.VisionSubsystem;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
  private Command m_autonomousCommand;
  private final CoralHandlerSubsystem coralHandler = new CoralHandlerSubsystem();
  private final AlgaeSubsystem algaeHandler = new AlgaeSubsystem();
  //private final CageHangSubsystem cageHang = new CageHangSubsystem();
  private final ElevatorSubsystem elevatorSubsystem = new ElevatorSubsystem();
  private final ArmSubsystem armSubsystem = new ArmSubsystem();
  //private final CandleSubsystem candleSubsystem = new CandleSubsystem();
  private final VisionSubsystem visionSubsystem = new VisionSubsystem();

  private final RobotContainer m_robotContainer;
  //private final IO m_IO;

  /**
   * This function is run when the robot is first started up and should be used for any
   * initialization code.
   */
  public Robot() {
    // Instantiate our RobotContainer.  This will perform all our button bindings, and put our
    // autonomous chooser on the dashboard.
    m_robotContainer = new RobotContainer();
    //m_IO = new IO();
    algaeHandler.init();
    coralHandler.init();
    elevatorSubsystem.init();
    armSubsystem.init();
    //candleSubsystem.init();
    visionSubsystem.init();
    //cageHang.init();
    
    //m_robotContainer.coralSubsystem.init();
    //cageHang.init();  // TEMP because Arm motor is using hang motor
  }

  /**
   * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
   * that you want ran during disabled, autonomous, teleoperated and test.
   *
   * <p>This runs after the mode specific periodic functions, but before LiveWindow and
   * SmartDashboard integrated updating.
   */
  @Override
  public void robotPeriodic() {
    // Runs the Scheduler.  This is responsible for polling buttons, adding newly-scheduled
    // commands, running already-scheduled commands, removing finished or interrupted commands,
    // and running subsystem periodic() methods.  This must be called from the robot's periodic
    // block in order for anything in the Command-based framework to work.
    CommandScheduler.getInstance().run();
  }

  /** This function is called once each time the robot enters Disabled mode. */
  @Override
  public void disabledInit() {
    //candleSubsystem.set(255,0,0,0,0,100);
  }

  @Override
  public void disabledPeriodic() {
    armSubsystem.execute();       // should let us move arm to 0 position and reset encoder
  }

  /** This autonomous runs the autonomous command selected by your {@link RobotContainer} class. */
  @Override
  public void autonomousInit() {
    m_autonomousCommand = m_robotContainer.getAutonomousCommand();

    // schedule the autonomous command (example)
    if (m_autonomousCommand != null) {
      m_autonomousCommand.schedule();
    }

    SmartDashboard.putString("Alliance", m_robotContainer.get_Alliance());
  }

  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {}

  @Override
  public void autonomousExit() {}

  @Override
  public void teleopInit() {
    // This makes sure that the autonomous stops running when
    // teleop starts running. If you want the autonomous to
    // continue until interrupted by another command, remove
    // this line or comment it out.
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
      //lines below were added b/c arm would try to run when intiating teleop? IDK - Aeon
      armSubsystem.stop();
      algaeHandler.stop();
      coralHandler.init();
      
    }

   // candleSubsystem.set(0,255,0,0,0,100);

    SmartDashboard.putString("Alliance", m_robotContainer.get_Alliance());

  }

  /** This function is called periodically during operator control. */
  @Override
  public void teleopPeriodic() {
    //SmartDashboard.putBoolean("X Button", IO.OperatorXbox.isXPressed());
    elevatorSubsystem.execute();
    armSubsystem.execute();
    coralHandler.execute();
    algaeHandler.execute();
    //cageHang.execute();  // disabled currently since arm motor is using hang motor
    //candleSystem.execute();
    visionSubsystem.execute();
    m_robotContainer.checkIO();
  }

  @Override
  public void teleopExit() {}

  @Override
  public void testInit() {
    // Cancels all running commands at the start of test mode.
    CommandScheduler.getInstance().cancelAll();
  }

  /** This function is called periodically during test mode. */
  @Override
  public void testPeriodic() {}

  @Override
  public void testExit() {}

  /** This function is called once when the robot is first started up. */
  @Override
  public void simulationInit() {}

  /** This function is called periodically whilst in simulation. */
  @Override
  public void simulationPeriodic() {}
}
