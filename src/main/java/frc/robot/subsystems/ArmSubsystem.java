package frc.robot.subsystems;

//import com.revrobotics.spark.*;
import com.revrobotics.spark.SparkFlex;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;

import frc.robot.RobotMap.ButtonBOX;
import frc.robot.RobotMap.DIO;
import frc.robot.RobotMap.RotatorConstants.CANID;
import frc.robot.RobotMap.RotatorConstants.State;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
//import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.IO;


public class ArmSubsystem {
    /** Class Variables */
    private int stateCurrent = State.UNKNOWN;    // Arm Current State
    private int countLoop = 0;
    private double inputSpd;

    private double encMax = 70.0;
    private double encTarget;
    private boolean targetSet;
    private boolean targetReached;


    /** Arm CAN Spark Flex Motor */
    private SparkFlex armMotor = new SparkFlex(CANID.kCANRotator, MotorType.kBrushless);
    private RelativeEncoder armPosEncoder;
    private SparkMaxConfig config_ = new SparkMaxConfig();
    private double spdArm = 0;
    private static DigitalInput sensorArmHome = new DigitalInput(DIO.ELEVATOR_ROTATOR_HOME);  // Arm Home Switch

    public void init() {
        stateCurrent = State.UNKNOWN;

        armMotor.clearFaults();
        config_.idleMode(SparkMaxConfig.IdleMode.kBrake);
        armMotor.configure(config_, SparkBase.ResetMode.kResetSafeParameters, SparkBase.PersistMode.kPersistParameters);
        armMotor.set(0);
        armPosEncoder = armMotor.getEncoder();
    } 

    public void stop() {
        stateCurrent = State.STOP;
        spdArm = 0;
        armMotor.set(spdArm);
    } 

    public void execute() {
        inputSpd = -1* IO.OperatorXbox.getRightX() *.5;
        if (Math.abs(inputSpd)<.05) {inputSpd = 0.0;}
        SmartDashboard.putNumber("Arm Y Axis", inputSpd);
        if (inputSpd != 0.0) {
            spdArm = inputSpd;
            stateCurrent = State.MANUAL;
        }
        SmartDashboard.putBoolean("Arm LS", isArmHome());
        if (isArmHome()) {
            armPosEncoder.setPosition(0);
            // check if driving back and set speed to 0
        }
        if (IO.OperatorHID.getButton(ButtonBOX.REEF_BOTTOM_LEFT)) {
            setArmTarget(0);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.REEF_TOP)) {
            setArmTarget(60);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.REEF_TOP_RIGHT)) {
            setArmTarget(40);
        }
        if (IO.OperatorHID.isButtonPressed(ButtonBOX.ROTATOR_FORWARD)) {
            stateCurrent = State.GOING_OUT;
        }
        if (IO.OperatorHID.isButtonPressed(ButtonBOX.ROTATOR_BACK)) {
            stateCurrent = State.GOING_IN;
        }
        if (IO.OperatorHID.getButton(ButtonBOX.REEF_BOTTOM)) {
            encTarget = getArmPos();
            setArmTarget(getArmPos());
            stateCurrent = State.AT_TARGET;
        }
        
        SmartDashboard.putNumber("Arm ST", stateCurrent);
        SmartDashboard.putNumber("Arm Pos", getArmPos());
        countLoop++;
        if (countLoop > 2000) {countLoop = 0;}
        switch (stateCurrent) {
            case State.UNKNOWN:
                spdArm = 0;
                stateCurrent = State.STOP;
            case State.STOP:
                spdArm = 0;
                stateCurrent = State.STOP;
                break;
            case State.GOING_OUT:
                spdArm =.3;
                if (getArmPos() >= encMax) {
                    spdArm = 0;
                    stateCurrent = State.STOP;
                }
                if (IO.OperatorHID.isButtonReleased(ButtonBOX.ROTATOR_FORWARD)) {
                    encTarget = getArmPos();
                    setArmTarget(getArmPos());
                    stateCurrent = State.AT_TARGET;
                }
                break;
            case State.GOING_IN:
                spdArm = -.3;
                if (isArmHome() )  {  // || getArmPos() <= 0
                   spdArm = 0;
                    stateCurrent = State.STOP;
                }
                if (IO.OperatorHID.isButtonReleased(ButtonBOX.ROTATOR_BACK)) {
                    encTarget = getArmPos();
                    setArmTarget(getArmPos());
                    stateCurrent = State.AT_TARGET;
                }
                break;
            case State.MOVING:
                moveArm(encTarget);
                break;
            case State.AT_TARGET:
                moveArm(encTarget);
                targetReached = true;
                break;
            case State.MANUAL:
                spdArm = inputSpd;
                if (spdArm == 0.0) {
                    stateCurrent = State.STOP;
                }
                if (isArmHome() && spdArm < 0) {
                    spdArm = 0;
                }
                break;   
            default:
                spdArm = 0;
                break;
        }

        SmartDashboard.putNumber("Arm Spd", spdArm);
        setArmSpeed(spdArm);
    }

    private boolean atTarget() {
        if (Math.abs(encTarget - getArmPos()) < .5) {
            return true;
        }
        else
        {
            return false;
        }
    }

    private void moveArm(double eT) {
        encTarget = eT;
        SmartDashboard.putNumber("arm Enc Targ", encTarget);
        double armPos = getArmPos();
        double dist = Math.abs(encTarget - armPos);
        SmartDashboard.putNumber("Dist Arm",dist);
        double dir = 0.0;
        if (dist != 0.0) {
            dir = (encTarget - armPos) / dist;
        }
        SmartDashboard.putNumber("Dir Arm",dir);
        spdArm =.2;
        if (dist > 10) { spdArm = .3;}  // change to higher speed when things are working right
        if (dist < 5) { spdArm = .1;}
        if (dist < 3) { spdArm = .07;}
        if (dist < 1) { spdArm = .03;}
        spdArm = spdArm * dir;

               //Safety Checks
        if (dir > 0 && isArmHome() ) { spdArm = 0.0; }

        if (spdArm != 0) {
            stateCurrent = State.MOVING;
        } else {
            stateCurrent = State.STOP;
        }
        if (atTarget() && targetSet) {
            stateCurrent = State.AT_TARGET;
            targetReached = true;
        }
       
       setArmSpeed(spdArm);
    }

    private double getArmPos() {
        return -armPosEncoder.getPosition();
    }

    public void setArmTarget (double encT) {
        encTarget = encT;
        targetReached = false;
        targetSet = true;
        moveArm(encTarget);
    }

    public void setArmSpeed (double spdSet) {
        armMotor.set(-spdSet);
    }

    public boolean isArmHome() {
        return sensorArmHome.get();  // ! - wired wrong?
    }

}
