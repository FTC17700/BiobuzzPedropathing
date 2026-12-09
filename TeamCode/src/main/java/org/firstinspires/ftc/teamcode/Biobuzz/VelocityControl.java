package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Config
@TeleOp(name = "Shooter Velocity Control", group = "Test")

@Disabled
public class VelocityControl extends LinearOpMode {

    public final FtcDashboard dashboard = FtcDashboard.getInstance();


    // Use DcMotorEx to get access to getVelocity() methods
    private DcMotorEx shooterNectar;

    // REV Through Bore Encoder has 2048 Ticks Per Revolution in quadrature mode
    private final double REV_THROUGH_BORE_CPR = 2048.0;

    @Override
    public void runOpMode() {
        // Initialize the motor from the hardware map
        shooterNectar = hardwareMap.get(DcMotorEx.class, "shooterNectar");

        // Use RUN_WITHOUT_ENCODER so the internal PID doesn't conflict
        // with the custom resolution of the REV Through Bore sensor
        shooterNectar.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Define a target velocity in RPM (Revolutions Per Minute)
        double targetRPM = 1500.0;

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // 1. Read the raw encoder velocity (Ticks per Second)
            double currentTicksPerSecond = shooterNectar.getVelocity();

            // 2. Convert Ticks per Second to RPM
            // Formula: (Ticks/Sec * 60 Sec/Min) / (Ticks/Rev)
            double currentRPM = (currentTicksPerSecond * 60.0) / REV_THROUGH_BORE_CPR;

            // 3. Proportional control calculation (Simple feedback loop)
            // Kp is the tuning coefficient. Start very small (e.g., 0.0001)
            double Kp = 0.0003;
            double error = targetRPM - currentRPM;

            // Base feedforward guess to get the motor spinning near target speed
            // (e.g., if 2500 RPM is roughly 50% power, basePower = 0.5)
            double feedForward = targetRPM / 5000.0;

            // Adjust motor power based on the encoder error feedback
            double motorPower = feedForward + (error * Kp);

            // Clip the power to valid bounds [-1.0 to 1.0]
            if (motorPower > 1.0) motorPower = 1.0;
            if (motorPower < -1.0) motorPower = -1.0;

            // Apply power to the motor
            shooterNectar.setPower(motorPower);

            // Output telemetry to the Driver Station for debugging
            telemetry.addData("Target RPM", targetRPM);
            telemetry.addData("Current RPM", currentRPM);
            telemetry.addData("Velocity Error", error);
            telemetry.addData("Applied Power", motorPower);
            telemetry.update();
        }
    }
}
