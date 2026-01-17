package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.RobotMap.ElevatorConstants.State;
import frc.robot.subsystems.ElevatorSubsystem;

/**
 * A simple command that grabs a hatch with the {@link HatchSubsystem}. Written explicitly for
 * pedagogical purposes. Actual code should inline a command this simple with {@link
 * edu.wpi.first.wpilibj2.command.InstantCommand}.
 */
public class SetElevator extends Command {
  // The subsystem the command runs on
  private final ElevatorSubsystem elevator;
  private final Double posTargetHeight;

  public SetElevator(ElevatorSubsystem subsystem, Double heightGoal) {
    elevator = subsystem;
    posTargetHeight = heightGoal;
    //addRequirements(elevator);
  }

  @Override
  public void initialize() {
    elevator.setTargetHeight(posTargetHeight);;
  }

  @Override
  public boolean isFinished() {
    return (elevator.getState() == State.AT_TARGET);
  }
}