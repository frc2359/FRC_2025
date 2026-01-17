package frc.robot.subsystems;

import com.revrobotics.spark.*;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import frc.robot.RobotMap.ButtonBOX;
import frc.robot.RobotMap.DIO;
import frc.robot.RobotMap.AlgaeConstants.CANID;
import frc.robot.RobotMap.AlgaeConstants.State;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.IO;
import frc.robot.IO.OperatorHID;
import frc.robot.IO.OperatorXbox;

public class AlgaeSubsystem {
    /** Class Variables */
    private int stateCurrent = State.UNKNOWN;    // Algae Handler Current State
    private int countLoop = 0;
    private double inputSpd;


    /** Algae Intake CAN Spark Flex Motor */
    private SparkFlex algaeIntake = new SparkFlex(CANID.kCANAlgaeIntake, SparkLowLevel.MotorType.kBrushless);
    private SparkMaxConfig config_ = new SparkMaxConfig();
    private double spdIntake = 0;
    private static DigitalInput sensorAlgaeIntake = new DigitalInput(DIO.HAVE_ALGAE);  // Algae Intake Switch

    private SparkLimitSwitch limitSwitchForward;
    private SparkLimitSwitch limitSwitchReverse;


    public void init() {
        algaeIntake.set(0);
        stateCurrent = State.OFF;

        //algaeIntake.restoreFactoryDefaults();
        algaeIntake.clearFaults();
        config_.idleMode(SparkMaxConfig.IdleMode.kBrake);
        algaeIntake.configure(config_, SparkBase.ResetMode.kResetSafeParameters, SparkBase.PersistMode.kPersistParameters);
        algaeIntake.set(0);

        limitSwitchForward = algaeIntake.getForwardLimitSwitch();   //  .TypeNormallyOpen);
        limitSwitchReverse = algaeIntake.getReverseLimitSwitch();
    }

    public void stop() {
        stateCurrent = State.OFF;
        spdIntake = 0;
        algaeIntake.set(spdIntake);
    }

    public void execute() {
        inputSpd = IO.Operator2Xbox.getLeftX();
        if (Math.abs(inputSpd)<.1) {inputSpd = 0.0;}
        SmartDashboard.putNumber("Algae Axis", inputSpd);
        if (inputSpd != 0.0) {
            spdIntake = inputSpd;
            stateCurrent = State.MANUAL;
        }
        if(IO.OperatorXbox.isLeftBumpPressed()) {
            stateCurrent = State.ALGAE_INTAKE;
        }

        SmartDashboard.putNumber("Algae ST", stateCurrent);
        SmartDashboard.putBoolean("Algae LS",haveAlgae());
        countLoop++;
        if (countLoop > 2000) {countLoop = 0;}
        switch (stateCurrent) {
            case State.UNKNOWN:
                spdIntake = 0;
                stateCurrent = State.OFF;
            case State.OFF:
                spdIntake = 0;
                stateCurrent = State.OFF;
                //if(IO.OperatorXbox.isLeftBumpPressed()) {
                //    stateCurrent = State.ALGAE_INTAKE;
                //}
                if(IO.OperatorHID.getButton(ButtonBOX.ALGAE_INTAKE)) {
                    stateCurrent = State.ALGAE_INTAKE;
                }
                if(IO.OperatorXbox.isLeftBumpPressed()) {       // right
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_ALGAE;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.ALGAE_OUT)) {
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_ALGAE;
                }
                break;
            case State.MANUAL:
                spdIntake = inputSpd;
                if (spdIntake == 0.0) {
                    stateCurrent = State.OFF;
                }
                break;
            case State.ALGAE_INTAKE:
                spdIntake = .5;
                SmartDashboard.putBoolean("Algae Intake SW", sensorAlgaeIntake.get());
                if(haveAlgae()) {
                    stateCurrent = State.HAVE_ALGAE;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.ALGAE_STOP)) {
                    stateCurrent = State.OFF;
                }
                break;
            case State.HAVE_ALGAE:
                spdIntake = .1;
                if(IO.OperatorXbox.isRightBumpPressed()) {
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_ALGAE;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.ALGAE_OUT)) {
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_ALGAE;
                }
                break;
            case State.DEPOSIT_ALGAE:
                spdIntake = -.5;
                // Testing different values - 25 is 0.5 seconds (at 50 Hz)
                if(countLoop > 25) {
                    spdIntake = 0;
                    stateCurrent = State.OFF;
                }
                break;       
            default:
                break;
        }

        SmartDashboard.putNumber("Algae Intake Spd", spdIntake);
        algaeIntake.set(spdIntake);
    }

    public boolean haveAlgae() {
        SmartDashboard.putBoolean("For Lim Sw", limitSwitchForward.isPressed());
        SmartDashboard.putBoolean("Rev Lim Sw", limitSwitchReverse.isPressed());
        //return limitSwitchForward.isPressed();
        return !sensorAlgaeIntake.get();
    }

}
