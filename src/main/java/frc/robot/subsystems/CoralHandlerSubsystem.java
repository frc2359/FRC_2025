package frc.robot.subsystems;

import com.revrobotics.spark.*;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import frc.robot.RobotMap.DIO;
import frc.robot.RobotMap.ButtonBOX;
import frc.robot.RobotMap.CoralConstants.CANID;
/*
import com.revrobotics.CANSparkBase;
import com.revrobotics.CANSparkMax;
import com.revrobotics.CANSparkLowLevel.MotorType;
import com.revrobotics.SparkPIDController.AccelStrategy;
import com.revrobotics.CANSparkBase.IdleMode;
import com.revrobotics.SparkPIDController;
import com.revrobotics.RelativeEncoder;
*/
import edu.wpi.first.wpilibj.DigitalInput;

import frc.robot.RobotMap.CoralConstants.State;
import frc.robot.RobotMap.CoralConstants.CANID;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.IO;
import frc.robot.IO.OperatorHID;
import frc.robot.IO.OperatorXbox;

public class CoralHandlerSubsystem {
    /** Class Variables */
    //private int stateCurrent = State_CS.UNKNOWN;    // Collector/Shooter Current State
    private int countLoop = 0; 
    private int stateCurrent = State.UNKNOWN;

    /** Coral Mover CAN Spark Flex Motor */
    private SparkMax coralMover = new SparkMax(CANID.kCANCoralIntake, SparkLowLevel.MotorType.kBrushless);
    private SparkMaxConfig config_ = new SparkMaxConfig();
    private double spd = 0.0;
    private double inputSpd = 0.0;
    private boolean flag1;
    private boolean flag2;
    private String labelSensor;
   
 /** Note Sensor Class*/
    
    /** Coral Sensor components **/   
    private static final int numSensors = 5;

    private static DigitalInput coralLimitSwitch = new DigitalInput(DIO.DIO_HAVE_CORAL);
    //private static DigitalInput[] sensorCoral = new DigitalInput[] 
    //    {new DigitalInput(5), new DigitalInput(6), new DigitalInput(7),
    //    new DigitalInput(8),new DigitalInput(9)};

    public static boolean haveCoral() {   // change to private later
        return !coralLimitSwitch.get();
    }

    /** Init Subsystem **/
    public void init() {
        stateCurrent = State.OFF;
        coralMover.set(0);

        //coralMover.restoreFactoryDefaults();   
        coralMover.clearFaults();
        config_.idleMode(SparkMaxConfig.IdleMode.kBrake);
        coralMover.configure(config_, SparkBase.ResetMode.kResetSafeParameters, SparkBase.PersistMode.kPersistParameters);
    }

    public void stop() {
        stateCurrent = State.OFF;
        spd = 0;
        coralMover.set(spd);
    }

    public void execute() {
        inputSpd = -IO.Operator2Xbox.getRightX() * .5;
        if (Math.abs(inputSpd)<.05) {inputSpd = 0.0;}
        SmartDashboard.putNumber("Coral Axis", inputSpd);
        if (inputSpd != 0.0) {
            spd = inputSpd;
            stateCurrent = State.MANUAL;
        }
       // flag1 = haveCoral();

        if(IO.OperatorHID.getButton(ButtonBOX.CORAL_STOP)) {
            coralMover.set(0);
            stateCurrent = State.OFF;
        }
        if (IO.OperatorXbox.isRightBumpPressed()) {
            countLoop = 0;
            stateCurrent = State.DEPOSIT_CORAL;
        }

        SmartDashboard.putNumber("Coral ST", stateCurrent);
        SmartDashboard.putNumber("loop", countLoop);
        SmartDashboard.putBoolean("Have Coral", haveCoral());
        countLoop++;
        if (countLoop > 2000) {countLoop = 0;}
        switch(stateCurrent){
            case State.UNKNOWN:
            if (haveCoral()) {
                stateCurrent = State.CORAL_READY;
                break;
            }
            case State.OFF:
                spd = 0;
                stateCurrent = State.OFF;
                if (IO.OperatorXbox.isXPressed()) {
                    countLoop = 0;
                    stateCurrent = State.CORAL_INTAKE;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.CORAL_INTAKE)) {
                    stateCurrent = State.CORAL_INTAKE;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.CORAL_DEPOSIT)) {
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_CORAL;
                }
                break;
            case State.MANUAL:
                spd = inputSpd;
                if (spd == 0.0) {
                    stateCurrent = State.OFF;
                }
                break;
            case State.CORAL_INTAKE:    // Run intake until we grab Coral
                spd = .25;
                if (haveCoral()) {
                    stateCurrent = State.HAVE_CORAL;
                    break;
                }

                if (IO.OperatorXbox.isAPressed()) {   // Temp
                    stateCurrent = State.OFF;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.CORAL_STOP)) {
                    stateCurrent = State.OFF;
                }
                break;
            case State.HAVE_CORAL:      // Have Coral; get it aligned in collector
                stateCurrent = State.CORAL_READY;
       
            case State.CORAL_READY:
                spd = 0;
               
                if (IO.OperatorXbox.isAPressed()) {   // Temp
                    stateCurrent = State.OFF;
                }if(IO.OperatorHID.getButton(ButtonBOX.CORAL_STOP)) {
                    stateCurrent = State.OFF;
                }
                if (IO.OperatorXbox.isYPressed()) {
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_CORAL;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.CORAL_DEPOSIT)) {
                    countLoop = 0;
                    stateCurrent = State.DEPOSIT_CORAL;
                }
                break;
            case State.DEPOSIT_CORAL:
                spd = -.25;
                if (countLoop > 50) {
                    spd = 0;
                    stateCurrent = State.OFF;
                }
                if(IO.OperatorHID.getButton(ButtonBOX.CORAL_STOP)) {
                    stateCurrent = State.OFF;
                }
                break;
            default:
                spd = 0;
                break;                
        }

        coralMover.set(spd);
    }
    
}
