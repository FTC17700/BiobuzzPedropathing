package org.firstinspires.ftc.teamcode.Vikings.Biobuzz.Tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Elevator Motor Test", group = "Tests")
public class ElevatorMotorTest extends LinearOpMode {

    private DcMotorEx elevatorMotor;

    @Override
    public void runOpMode() {
        // Initialize the motor from the robot configuration
        elevatorMotor = hardwareMap.get(DcMotorEx.class, "elevatorMotor");
        elevatorMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        // State variables
        double targetPower = 0.5;
        boolean motorRunning = false;
        boolean isReversed = false;

        // Button edge-detection flags (prevents rapid toggling while holding a button)
        boolean prevUp = false;
        boolean prevDown = false;
        boolean prevA = false;
        boolean prevX = false;

        telemetry.addLine("Initialized. Press START to test elevatorMotor.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Read current button states
            boolean currUp = gamepad1.dpad_up;
            boolean currDown = gamepad1.dpad_down;
            boolean currA = gamepad1.a;
            boolean currX = gamepad1.x;

            // 1. Adjust power level (D-Pad Up / Down)
            if (currUp && !prevUp) {
                targetPower = Range.clip(targetPower + 0.05, 0.0, 1.0);
            }
            if (currDown && !prevDown) {
                targetPower = Range.clip(targetPower - 0.05, 0.0, 1.0);
            }

            // 2. Toggle motor ON / OFF (A button)
            if (currA && !prevA) {
                motorRunning = !motorRunning;
            }

            // 3. Reverse motor direction (X button)
            if (currX && !prevX) {
                isReversed = !isReversed;
                elevatorMotor.setDirection(isReversed ?
                        DcMotorSimple.Direction.REVERSE :
                        DcMotorSimple.Direction.FORWARD);
            }

            // Update previous button states
            prevUp = currUp;
            prevDown = currDown;
            prevA = currA;
            prevX = currX;

            // Apply power to the motor (Left Stick Y overrides toggle for manual control)
            double stickPower = -gamepad1.left_stick_y;
            double appliedPower = 0.0;

            if (Math.abs(stickPower) > 0.05) {
                appliedPower = stickPower;
            } else if (motorRunning) {
                appliedPower = targetPower;
            }

            elevatorMotor.setPower(appliedPower);

            // Display real-time feedback on the Driver Station
            telemetry.addData("Status", motorRunning ? "RUNNING" : "STOPPED");
            telemetry.addData("Preset Power", "%.1f (%.0f%%)", targetPower, targetPower * 100);
            telemetry.addData("Applied Power", "%.2f", appliedPower);
            telemetry.addData("Direction", isReversed ? "REVERSE" : "FORWARD");
            telemetry.addLine("\n--- Controls ---");
            telemetry.addLine("A: Toggle Motor On/Off");
            telemetry.addLine("X: Reverse Direction");
            telemetry.addLine("D-Pad Up/Down: Adjust Power (+/- 0.1)");
            telemetry.addLine("Left Stick Y: Manual Variable Override");
            telemetry.update();
        }
    }
}
