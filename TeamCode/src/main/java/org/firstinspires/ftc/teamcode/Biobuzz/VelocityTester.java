package org.firstinspires.ftc.teamcode.Vikings.Decode.VelocityStuff;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@Config
@TeleOp(name = "Test: Velocity Motor", group = "Tests")
@Disabled
public class VelocityTester extends LinearOpMode {

    public final FtcDashboard dashboard = FtcDashboard.getInstance();

    public DcMotorEx shooter;

    public static double RPM = 1150;
    public static double encoderResolution = 145.0909091; //((1+(46/11))*28);
    public static double limitMaxFactor = .8;

    public static double highVelocity = ((RPM*encoderResolution)/60)*limitMaxFactor;


    public static double lowVelocity = 200;//1500;

    public static double currentTargetVelocity = highVelocity;

    public static double F = 10;
    public static double P = 10;
    public static double I = 0;
    public static double D = 0;



    @Override
    public void runOpMode() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");

        // Put initialization blocks here.
        waitForStart();
        if (opModeIsActive()) {
            // Put run blocks here.
            while (opModeIsActive()) {
                // Put loop blocks here.

                telemetry = new MultipleTelemetry(telemetry, dashboard.getTelemetry());


                shooter.setDirection(DcMotor.Direction.REVERSE);
                shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                PIDFCoefficients pidfCoefficients = new PIDFCoefficients(10,0,0,0);
                shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);


                shooter.setVelocity(highVelocity);

                double currentVelocity = shooter.getVelocity();
                double error = currentTargetVelocity - currentVelocity;
                telemetry.addData("Target Velocity",currentTargetVelocity);
                telemetry.addData("Current Velocity","%.2f",currentVelocity);
                telemetry.addData("Error","%.2f",error);
                telemetry.update();
            }
        }
    }
}


