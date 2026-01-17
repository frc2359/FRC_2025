package frc.robot.subsystems;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.*;
import com.revrobotics.spark.config.LimitSwitchConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import frc.robot.RobotMap.ButtonBOX;
import frc.robot.RobotMap.CageConstants.CANID;
import frc.robot.RobotMap.CageConstants.State;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.IO;
import frc.robot.IO.OperatorHID;
import frc.robot.IO.OperatorXbox;

public class CageHangSubsystem {
 /** Class Variables */
    //private int stateCurrent = State_CH.UNKNOWN;    // Cage Hang/Shooter Current State
    private int countLoop = 0; 
    private int stateCurrent = State.UNKNOWN;

    /** Cage Hange CAN Spark Flex Motor */
    private SparkFlex cageHanger = new SparkFlex(CANID.kCANCageHang, SparkLowLevel.MotorType.kBrushless);
    private SparkLimitSwitch hangSparkLimitSwitch = cageHanger.getForwardLimitSwitch();
    private RelativeEncoder cageEncoder;
 

   //private SparkMax cageHanger = new SparkMax(CANID.kCANCageHang, SparkLowLevel.MotorType.kBrushless);
    private SparkMaxConfig config_ = new SparkMaxConfig();
    private double spd = 0;
    private double inputSpd = 0;
   
    public void init() {
        cageHanger.set(0);
        stateCurrent = State.STOP;
        cageEncoder = cageHanger.getEncoder();
  
        cageHanger.clearFaults();
        config_.idleMode(SparkMaxConfig.IdleMode.kBrake);
        config_.limitSwitch.forwardLimitSwitchEnabled(true);
        config_.limitSwitch.forwardLimitSwitchType(LimitSwitchConfig.Type.kNormallyOpen);
        cageHanger.configure(config_, SparkBase.ResetMode.kResetSafeParameters, SparkBase.PersistMode.kPersistParameters);
    }

    public void execute() {
        //inputSpd = IO.OperatorXbox.getRightY();
        //if (Math.abs(spd)<.05) {inputSpd = 0.0;}

        if (IO.OperatorHID.getButton(ButtonBOX.BARB_BACK)) { stateCurrent = State.BARB_IN; }
        if (IO.OperatorHID.getButton(ButtonBOX.BARB_FORWARD)) { stateCurrent = State.BARB_OUT; }
        if (IO.OperatorHID.getButton(ButtonBOX.BARB_STOP)) { stateCurrent = State.STOP;}

        SmartDashboard.putNumber("Cage St", stateCurrent);
        SmartDashboard.putBoolean("cage LS", hangSparkLimitSwitch.isPressed());
        SmartDashboard.putNumber("Cage Enc", cageEncoder.getPosition());

        switch (stateCurrent) {
            case State.STOP:
                spd = 0;
                break;
            case State.BARB_OUT:
                spd = -.3;
                break;
            case State.BARB_IN:
                if (hangSparkLimitSwitch.isPressed()) {
                    spd = 0;
                    stateCurrent = State.STOP;
                    break;
                }
                spd = .3;
                break;
            default:
                break;
        }

        SmartDashboard.putNumber("Barb Spd", spd);
        cageHanger.set(spd);
    }    
}
