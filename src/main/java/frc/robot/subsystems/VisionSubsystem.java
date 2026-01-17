package frc.robot.subsystems;

import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import frc.robot.IO;
import frc.robot.LimelightHelpers;

public class VisionSubsystem {
    private final String limelightName = "limelight-main";
    //NetworkTableInstance.getDefault().getTable("limelight").getEntry("<variablename>").getDoubleArray(new double[6]);
    

    public void init() {
        
        
    }

    public void execute() {
        // Basic targeting data
        double tx = LimelightHelpers.getTX(limelightName);  // Horizontal offset from crosshair to target in degrees
        double ty = LimelightHelpers.getTY(limelightName);  // Vertical offset from crosshair to target in degrees
        double ta = LimelightHelpers.getTA(limelightName);  // Target area (0% to 100% of image)
        boolean hasTarget = LimelightHelpers.getTV(limelightName); // Do you have a valid target?

        SmartDashboard.putNumber("tx", tx);
        SmartDashboard.putNumber("ty", ty);
        SmartDashboard.putNumber("ta", ta);
        SmartDashboard.putBoolean("hasTarget", hasTarget);
       
        double txnc = LimelightHelpers.getTXNC(limelightName);  // Horizontal offset from principal pixel/point to target in degrees
        double tync = LimelightHelpers.getTYNC(limelightName);  // Vertical  offset from principal pixel/point to target in degrees
        
        SmartDashboard.putNumber("txnc", txnc);
        SmartDashboard.putNumber("txny", tync);

        double targetCount = LimelightHelpers.getTargetCount(limelightName);
        SmartDashboard.putNumber("targets",targetCount);

    }    



    
}
