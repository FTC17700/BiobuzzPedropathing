package org.firstinspires.ftc.teamcode.pedro.VikingsDecode;


import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

@Config // Exposes these variables live to Pedro Pathing Panels / FTC Dashboard
@TeleOp(name = "Velocity PIDF Tuning1", group = "Tuning")

@Disabled
public class FlywheelVelocityTuner extends LinearOpMode {
    public final FtcDashboard dashboard = FtcDashboard.getInstance();



    // Declare your motor configuration name
    public static String MOTOR_NAME = "shooterNectar";

    // Dynamic tuning parameters adjustable via Panels Dashboard
    public static double P = 0.01;
    public static double I = 0.0;
    public static double D = 0.0001;
    public static double F = 0.0005; // Feedforward component based on motor max velocity

    public static double TARGET_VELOCITY = 1000.0; // Target ticks per second
    public static double VELOCITY_TOLERANCE = 50.0; // Acceptable deviation threshold

    private DcMotorEx motor;
    private ElapsedTime timer;

    private double lastError = 0;
    private double integralSum = 0;

    @Override
    public void runOpMode() throws InterruptedException {

        //FtcDashboard.getInstance();
        //FtcDashboard dashboard = FtcDashboard.getInstance();
        // Initialize the motor using the generic hub mapping
        motor = hardwareMap.get(DcMotorEx.class, MOTOR_NAME);

        // Reset encoders and set standard running mode
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER); // Use manual PIDF loop control
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        timer = new ElapsedTime();

        telemetry.addData("Status", "Initialized. Connect to Pedro Panels to tune.");
        telemetry.update();

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {
            // 1. Read current velocity from the motor encoder (ticks per second)
            double currentVelocity = motor.getVelocity();

            // 2. Calculate time step and errors
            double dt = timer.seconds();
            timer.reset();

            if (dt == 0) dt = 0.001; // Avoid divide-by-zero errors

            double error = TARGET_VELOCITY - currentVelocity;

            // 3. Calculate PIDF components
            integralSum += error * dt;
            // Prevent integral windup by limiting its range
            integralSum = Math.max(-100, Math.min(100, integralSum));

            double derivative = (error - lastError) / dt;
            lastError = error;

            // Compute motor power output (-1.0 to 1.0)
            double pidOutput = (error * P) + (integralSum * I) + (derivative * D);
            double feedForward = TARGET_VELOCITY * F;
            double totalPower = pidOutput + feedForward;

            // Clip power to safe thresholds
            totalPower = Math.max(-1.0, Math.min(1.0, totalPower));
            motor.setPower(totalPower);

            // 4. Check if current velocity sits safely within the targeted tolerance window
            boolean withinTolerance = Math.abs(error) <= VELOCITY_TOLERANCE;

            // 5. Send structural telemetry data back to the Panels interface dashboard
            telemetry.addData("Target Velocity", TARGET_VELOCITY);
            telemetry.addData("Current Velocity", currentVelocity);
            telemetry.addData("Error", error);
            telemetry.addData("Motor Power", totalPower);
            telemetry.addData("At Target", withinTolerance);
            telemetry.update();

            ;

            telemetry = new MultipleTelemetry(telemetry, dashboard.getTelemetry());
        }
    }
}
