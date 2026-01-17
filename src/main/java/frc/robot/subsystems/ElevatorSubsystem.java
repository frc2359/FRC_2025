package frc.robot.subsystems;

import com.revrobotics.spark.*;
import com.revrobotics.spark.SparkMax;
//import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.LimitSwitchConfig;

import java.util.EnumSet;

import javax.lang.model.util.ElementScanner14;

import com.ctre.phoenix.motorcontrol.LimitSwitchNormal;
import com.revrobotics.RelativeEncoder;

import frc.robot.RobotMap.ButtonBOX;
import frc.robot.RobotMap.DIO;
import frc.robot.RobotMap.ElevatorConstants.CANID;
import frc.robot.RobotMap.ElevatorConstants.State;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
//import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.IO;


public class ElevatorSubsystem {
    /** Class Variables */
    private int stateCurrent;    // Elevator Current State
    private int countLoop; 
    private double inputSpd;
    private double spdL;
    private double spdR;
    private double posLeft;
    private double posRight;
    private double posTarget;
    private double heightTarget;
    private double heightMin = 38.0;
    private double heightMax = 82;
    private double heightSafetyDist = 20;
    private double atTargetDist = 0.25;
    private boolean targetSet = false;
    private boolean targetReached = false;

    //Elevator Arms
    private ElevatorArm armLeft = new ElevatorArm(CANID.kCANElevatorLeft, false, DIO.ELEVATOR_ARM_LEFT_HOME, heightMin, heightMax, 50);
    private ElevatorArm armRight = new ElevatorArm(CANID.kCANElevatorRight, true, DIO.ELEVATOR_ARM_RIGHT_HOME, heightMin, heightMax, 50);

    private class ElevatorArm {     // Create Class for elevator arms
        private SparkMax elevatorMotor;
        private RelativeEncoder elevatorEncoder;
        private DigitalInput elevatorLimit;
        private SparkLimitSwitch elevatorLimitSw;
        private SparkMaxConfig config_;
        private boolean revFlag;
        private double heightL;       // height in inches of elevator arm from floor to top when all the way downn
        private double heightH;      // height in inches of elevator arm from floor to top when all the way up
        private double encHigh;         // Encoder value when elevator is all the way up
        
        private double heightTarg;
        private double encTarget;

        // Constructor
        public ElevatorArm (int canSparkMax, boolean revFlag, int limitDIO, double hLow, double hHigh, double eHigh) {
            elevatorMotor = new SparkMax(canSparkMax, SparkLowLevel.MotorType.kBrushless);
            elevatorEncoder = elevatorMotor.getEncoder();
            elevatorLimit = new DigitalInput(limitDIO);
            this.revFlag = revFlag;
            this.heightL = hLow;
            this.heightH = hHigh;
            this.heightTarg = 0;
            this.encHigh = eHigh;
            // Configure Motor
            config_ = new SparkMaxConfig();
            config_.idleMode(SparkMaxConfig.IdleMode.kBrake);
            if (revFlag) {
                config_.limitSwitch.forwardLimitSwitchEnabled(true);
                config_.limitSwitch.forwardLimitSwitchType(LimitSwitchConfig.Type.kNormallyOpen);
                config_.softLimit.reverseSoftLimitEnabled(false);
            //    config_.softLimit.reverseSoftLimit(-eHigh/2);
            }
            else {
                config_.limitSwitch.reverseLimitSwitchEnabled(true);
                config_.limitSwitch.reverseLimitSwitchType(LimitSwitchConfig.Type.kNormallyOpen);
                config_.softLimit.forwardSoftLimitEnabled(false);
            //    config_.softLimit.forwardSoftLimit(eHigh/2);
            }
            //elevatorMotor.restoreFactoryDefaults();  old... 
            elevatorMotor.clearFaults();
            elevatorMotor.configure(config_, SparkBase.ResetMode.kResetSafeParameters, SparkBase.PersistMode.kPersistParameters);        
        }

        public void setSpeed(Double setSpd) {
            if (revFlag) {
                elevatorMotor.set(-setSpd);
            } else {
                elevatorMotor.set(setSpd);
            }
        }

        public Double getPos() {
            if(this.revFlag) {
                return -elevatorEncoder.getPosition();
            } else {
                return elevatorEncoder.getPosition();
            }
        }

        public double getHeight() {
            return this.heightL + (this.heightH - this.heightL) * this.getPos() / this.encHigh;
        }

        public void setTargetHeight(double hT) {
            this.heightTarg = hT;
            if (hT < heightL) {
                this.heightTarg = heightL;
            }
            if (hT > heightH) {
                this.heightTarg = heightH;
            }
            this.encTarget = encHigh * (hT - heightL) / this.heightH;
        }

        public boolean isHome() {
            return !elevatorLimit.get();
            //return elevatorLimitSw.isPressed();
        }

        public double distToTarget() {
            return encTarget - this.getPos();
        }

        public double distToTargetInches() {
            return heightTarg - this.getHeight();
        }

        public boolean atTarget() {
            if (Math.abs(this.distToTarget()) <= atTargetDist) {
                return true;
            } else {
                return false;
            }
        }

        public void resetPos() {
            elevatorEncoder.setPosition(0);
        }

    }
   
    public void init() {
        stateCurrent = State.UNKNOWN;    // Elevator Current State
        countLoop = 0; 
        posTarget = 0;
        spdL = 0;
        spdR = 0;
        armLeft.setSpeed(0.0);
        armRight.setSpeed(0.0);
        stateCurrent = State.STOP;
    }

    public void setTarget(double goalPos) {

    }

    public void setTargetHeight(double goalHeight) {
        this.heightTarget = goalHeight;
        if (goalHeight > heightMax) {
            this.heightTarget = heightMax;
        }
        armLeft.setTargetHeight(heightTarget);
        armRight.setTargetHeight(heightTarget);
        targetSet = true;
        targetReached = false;
        stateCurrent = State.MOVING;
        moveElevator(this.heightTarget);
    }

    private void moveElevator(double hT) {
        SmartDashboard.putNumber("hT", hT);
        double armLeftHeight = armLeft.getHeight();
        double distL = Math.abs(hT - armLeftHeight);
        SmartDashboard.putNumber("DistL",distL);
        double dirL = 0.0;
        if (distL != 0.0) {
            dirL = (hT - armLeftHeight) / distL;
        }
        SmartDashboard.putNumber("DirL",dirL);
        spdL =.2;
        if (distL > 6) { spdL = .5;}  // change to 1 when things are working right
        if (distL < 3) { spdL = .1;}
        if (distL < 1) { spdL = .05;}
        spdL = spdL * dirL;

        double armRightHeight = armRight.getHeight();
        double distR = Math.abs(hT - armRightHeight);
        SmartDashboard.putNumber("DistR",distR);
        double dirR = 0.0;
        if (distR != 0.0) {
            dirR = (hT - armRightHeight) / distR;
        }
        SmartDashboard.putNumber("DirR",dirR);
        spdR =.2;
        if (distR > 6) { spdR = .5;}  // change to 1 when things are working right
        if (distR < 3) { spdR = .1;}
        if (distR < 1) { spdR = .05;}
        spdR = spdR * dirR;

        //Safety Checks
        if (dirL < 0 && (armLeft.isHome() || armLeft.getPos() < 0)) { spdL = 0.0; }
        if (dirR < 0 && (armRight.isHome() || armRight.getPos() < 0)) { spdR = 0.0; }
        // add too high, too?

        if (spdL != 0 || spdR != 0) {
            stateCurrent = State.MOVING;
        } else {
            stateCurrent = State.STOP;
        }
        if (armLeft.atTarget() && armRight.atTarget() && targetSet) {
            stateCurrent = State.AT_TARGET;
            targetReached = true;
        }
        /*
        if (armLeft.isHome() && armRight.isHome()) {
            stateCurrent = State.HOME;
        }
        */

        armLeft.setSpeed(spdL);
        armRight.setSpeed(spdR);
    }

    public int getState() {
        return stateCurrent;
    }

    public void execute() {
        //boolean flagTemp = IO.OperatorHID.getPad(21);
        double targHeight;

        inputSpd = -IO.OperatorXbox.getLeftY() * .5;
        if (Math.abs(inputSpd) < 0.1) {inputSpd = 0.0;}
        SmartDashboard.putNumber("LY Axis", inputSpd);

        posLeft = armLeft.getPos();
        posRight = armRight.getPos();
        SmartDashboard.putNumber("Enc L", posLeft);
        SmartDashboard.putNumber("Height L", armLeft.getHeight());
        SmartDashboard.putNumber("Enc R", posRight);
        SmartDashboard.putNumber("Height R", armRight.getHeight());
        SmartDashboard.putNumber("Targ Pos", posTarget);
        SmartDashboard.putNumber("TargHeight", this.heightTarget);

        SmartDashboard.putNumber("spdL", spdL);
        SmartDashboard.putNumber("spdR", spdR);

        SmartDashboard.putNumber("El State", stateCurrent);
        SmartDashboard.putBoolean("El Lim L", armLeft.isHome());
        SmartDashboard.putBoolean("El Lim R", armRight.isHome());
       
        if(inputSpd != 0) {
            stateCurrent = State.MANUAL;
            SmartDashboard.putString("lvl", "Man");
            targetSet = false;
            targetReached = false;
        }
        if(armLeft.isHome()) { armLeft.resetPos(); }
        if(armRight.isHome()) { armRight.resetPos(); }

        if (IO.OperatorHID.getButton(1)) {  
            SmartDashboard.putString("lvl", "Home");
            setTargetHeight(37.5);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.HEIGHT_L1)) {
            SmartDashboard.putString("lvl", "L1");
            setTargetHeight(37.5);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.HEIGHT_L2)) {
            SmartDashboard.putString("lvl", "L2");
            setTargetHeight(46);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.HEIGHT_L3)) {
            SmartDashboard.putString("lvl", "L3");
            setTargetHeight(60);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.HEIGHT_L4)) {
            SmartDashboard.putString("lvl", "L4");
            setTargetHeight(75);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.ELEVATOR_STOP)) {
            targHeight = (armLeft.getHeight() + armRight.getHeight()) / 2;
            setTargetHeight(targHeight);
        }
        if (IO.OperatorHID.getButton(ButtonBOX.ELEVATOR_DOWN)) {
            stateCurrent = State.GOING_DOWN;
        }
        if (IO.OperatorHID.getButton(ButtonBOX.ELEVATOR_UP)) {
            stateCurrent = State.GOING_UP;
        }

        countLoop++;
        switch (stateCurrent) {
            case State.UNKNOWN:
                spdL = 0.0;
                spdR = 0.0;
                stateCurrent = State.STOP;
            case State.STOP:
                spdL = 0.0;
                spdR = 0.0;
                if (armLeft.isHome() && armRight.isHome()) {  // limit switch
                    stateCurrent = State.HOME;
                }
                break;
           case State.HOME:
                armLeft.resetPos();
                spdL = 0.0;
                armRight.resetPos();
                spdR = 0.0;
                break;
            case State.MOVING:
                moveElevator(this.heightTarget);
                break;
            case State.GOING_DOWN:
                //moveElevator(this.heightTarget);
                spdL = -.3;
                spdR = -.3;
                if (armLeft.isHome()) {
                    spdL = 0;
                    armLeft.resetPos();
                }
                else {
                    if (armLeft.getHeight() < heightMin + 3) {
                        spdL = -.05;
                    }
                }
                if (armRight.isHome()) {
                    spdR = 0;
                    armRight.resetPos();
                }
                else 
                {
                    if (armRight.getHeight() < heightMin + 3) {
                        spdR = -.05;
                    }
                }
                if (armLeft.isHome() && armRight.isHome()) {
                    stateCurrent = State.HOME;
                }
                break;
            case State.GOING_UP:
                //moveElevator(this.heightTarget);
                spdL = .2;
                spdR = .2;
                if (armLeft.getHeight() >= heightMax - heightSafetyDist) {
                    spdL = 0;
                }
                if (armRight.getHeight() >= heightMax - heightSafetyDist) {
                    spdR = 0;
                }
                if (spdL == 0 & spdR == 0) {
                    stateCurrent = State.STOP;
                }
                break;
            case State.AT_TARGET:
                moveElevator(this.heightTarget);
                targetReached = true;      
                break;
            case State.MANUAL:
                targetSet = false;
                targetReached = false;
                if (inputSpd == 0) {
                    stateCurrent = State.STOP;
                }
                spdL=inputSpd; 
                spdR=inputSpd;
                if (spdL < 0 && armLeft.isHome()) {
                    spdL = 0;
                }
                if (spdR < 0 && armRight.isHome()) {
                    spdR = 0;
                }
                break;
            default:
                break;                
        }

        SmartDashboard.putNumber("spdL", spdL);
        armLeft.setSpeed(spdL);
        SmartDashboard.putNumber("spdR", spdR);
        armRight.setSpeed(spdR);

    }    

}
