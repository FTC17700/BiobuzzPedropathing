package org.firstinspires.ftc.teamcode.Vikings.Decode.VelocityStuff;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@Config
@TeleOp(name = "Test: Velocity", group = "Tests")

@Disabled
public class Test_VelocityPIDF_Vikings extends OpMode {

    public final FtcDashboard dashboard = FtcDashboard.getInstance();

    public DcMotorEx shooterNectar;
    /* velocity estimator take motors RPM
    this case 1150 rpm golbida spec ((1+(46/11))*28) = 145.0909091
    tics per second = (RPM * Encoder Resolution)/ 60
     */

    public static double RPM = 1150;
    public static double encoderResolution = 145.0909091; //((1+(46/11))*28);
    public static double limitMaxFactor = .8;

    public static double highVelocityA = ((RPM*encoderResolution)/60)*limitMaxFactor;
    public static int highVelocity = Math.toIntExact(Math.round(highVelocityA));

    public static double lowVelocity = 200;//1500;

    public static double currentTargetVelocity = highVelocity;

    public static double F = 10;
    public static double P = 10;
    public static double I = 0;
    public static double D = 0;

    double[] stepSizes = {10.00, 1.0, 0.10, .001, .0001};

    int stepIndex = 1; // start at increment of 1.0 from list




    @Override
    public void init() {

        telemetry = new MultipleTelemetry(telemetry, dashboard.getTelemetry());

        shooterNectar = hardwareMap.get(DcMotorEx.class, "shooterNectar");

        shooterNectar.setDirection(DcMotor.Direction.REVERSE);
        shooterNectar.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        PIDFCoefficients  pidfCoefficients = new PIDFCoefficients(0,0,0,0);
        shooterNectar.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        telemetry.addLine("Init Done");


    }
    @Override
    public void start(){


    }

    @Override
    public void loop() {

        shooterNectar = hardwareMap.get(DcMotorEx.class, "shooterNectar");
        shooterNectar.setDirection(DcMotor.Direction.REVERSE);
        shooterNectar.setMode(DcMotor.RunMode.RUN_USING_ENCODER);




        if (gamepad1.b){
            shooterNectar.setVelocity(highVelocity);

        }

        if (gamepad1.xWasPressed()) {
            if (currentTargetVelocity == highVelocity) {
                currentTargetVelocity = lowVelocity;
            } else {
                currentTargetVelocity = highVelocity;
            }

        }
        if (gamepad1.backWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }
        if (gamepad1.dpadLeftWasPressed()) {
            F -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed()) {
            F += stepSizes[stepIndex];
        }
        if (gamepad1.dpadUpWasPressed()) {
            P += stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()) {
            P -= stepSizes[stepIndex];
        }

        //set new pidf coefficients

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(0, 0, 0, 0);
        shooterNectar.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        // set velocity

        shooterNectar.setVelocity(highVelocity);

        double currentVelocity = shooterNectar.getVelocity();
        double error = currentTargetVelocity - currentVelocity;

        telemetry.addData("Target Velocity",currentTargetVelocity);
        telemetry.addData("Current Velocity","%.2f",currentVelocity);
        telemetry.addData("Error","%.2f",error);
        telemetry.addLine("----------------------------");
        telemetry.addData("Tuning P","%.4f(DPAD UP or DOWN)",P);
        telemetry.addData("Tuning F","%.4f(DPAD LEFT or RIGHT)",F);
        telemetry.addData("Step Size","%.4f(B Button)",stepSizes[stepIndex]);






    }
}
