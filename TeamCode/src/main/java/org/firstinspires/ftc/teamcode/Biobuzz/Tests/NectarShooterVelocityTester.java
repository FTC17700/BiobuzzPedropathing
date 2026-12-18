package org.firstinspires.ftc.teamcode.Biobuzz.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@Config
@TeleOp(name = "Nectar Shooter Velocity Tester", group = "Tests")
public class NectarShooterVelocityTester extends LinearOpMode {

    // Hardware declarations
    private DcMotorEx nectarShooterMotor;
    private Servo nectarTriggerServo;
    private Servo shooterAngleServo;
    private Servo led0;

    // goBILDA PWM LED Position Constants (0.0 to 1.0 maps to 500us - 2500us)
    private static final double LED_OFF    = 0.000; // 500us (Off / Black)
    private static final double LED_RED    = 0.29;//.277; // ~1055us (Solid Red)
    private static final double LED_YELLOW = 0.360; // ~1220us (Solid Yellow)
    private static final double LED_BLUE   = 0.610; // ~1720us (Solid Blue)
    private static final double LED_WHITE  = 0.950; // ~2400us (Solid White)

    // Encoder & Motor Constants
    public static double TICKS_PER_REV = 28.0;
    public static double MAX_RPM = 6000.0;

    // Baseline Velocity PIDF Gains (public static allows live tuning in FTC Dashboard)
    public static double kP =17.50;//20.0;
    public static double kI = 2.0;//0.0;
    public static double kD = 0.0;
    public static double kF = 13.1;//32767.0/2500.0;//32767.0 / 2800.0;

    // Trigger servo positions
    public static double NECTAR_SERVO_HOLD = 0.60;    // Holding nectar back
    public static double NECTAR_SERVO_RELEASE = 0.36; // Releasing nectar to motor

    // Angle servo limits, step size, and live-tunable position
    public static double ANGLE_SERVO_MIN = 0.43;
    public static double ANGLE_SERVO_MAX = 0.54;
    public static double ANGLE_STEP = 0.01;
    public static double shooterAnglePos = 0.48; // Starting midpoint between 0.43 and 0.54

    // Velocity targets (in RPM) and adjustable increment (live-tunable in FTC Dashboard)
    public static double targetRPM = 0.0;
    public static double rpmIncrement = 100.0;
    public static double INCREMENT_STEP = 25.0;

    // Previous loop D-pad states for single-press detection
    private boolean prevDpadUp = false;
    private boolean prevDpadDown = false;
    private boolean prevDpadLeft = false;
    private boolean prevDpadRight = false;

    // Tracking variables to highlight telemetry changes and Dashboard updates
    private double prevTargetRPM = 0.0;
    private double prevAnglePos = 0.48;
    private double lastKP = kP, lastKI = kI, lastKD = kD, lastKF = kF;
    private String lastChangeLog = "None yet";

    @Override
    public void runOpMode() {
        // Combine Driver Station telemetry with FTC Dashboard telemetry
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Initialize hardware from the Robot Configuration
        nectarShooterMotor = hardwareMap.get(DcMotorEx.class, "nectarShooterMotor");
        nectarTriggerServo = hardwareMap.get(Servo.class, "nectarTriggerServo");
        shooterAngleServo = hardwareMap.get(Servo.class, "shooterAngleServo");
        led0 = hardwareMap.get(Servo.class,"led0");

        // Set motor direction and float behavior
        nectarShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        nectarShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Reset encoder, apply velocity PIDF coefficients, and enable RUN_USING_ENCODER
        nectarShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        nectarShooterMotor.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        nectarShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set initial servo positions
        nectarTriggerServo.setPosition(NECTAR_SERVO_HOLD);
        shooterAngleServo.setPosition(shooterAnglePos);

        led0.setPosition(LED_OFF);

        prevTargetRPM = targetRPM;
        prevAnglePos = shooterAnglePos;

        telemetry.addData("Status", "Initialized + FTC Dashboard Ready. Press Play.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Update PIDF coefficients live if edited in FTC Dashboard
            if (kP != lastKP || kI != lastKI || kD != lastKD || kF != lastKF) {
                nectarShooterMotor.setVelocityPIDFCoefficients(kP, kI, kD, kF);
                lastKP = kP;
                lastKI = kI;
                lastKD = kD;
                lastKF = kF;
                lastChangeLog = String.format("PIDF Updated (P:%.2f I:%.2f D:%.2f F:%.2f)", kP, kI, kD, kF);
            }


            // Detect single button presses (rising edge) for D-pad
            boolean dpadUpPressed = gamepad1.dpad_up && !prevDpadUp;
            boolean dpadDownPressed = gamepad1.dpad_down && !prevDpadDown;
            boolean dpadLeftPressed = gamepad1.dpad_left && !prevDpadLeft;
            boolean dpadRightPressed = gamepad1.dpad_right && !prevDpadRight;

            // --- 1. SHOOTER ANGLE SERVO CONTROLS (Hold 'A' + D-Pad Up/Down) ---
            if (gamepad1.a) {
                if (dpadUpPressed) {
                    shooterAnglePos += ANGLE_STEP;
                } else if (dpadDownPressed) {
                    shooterAnglePos -= ANGLE_STEP;
                }
            }
            // --- 2. SHOOTER VELOCITY CONTROLS (D-Pad without 'A') ---
            else {
                // Adjust RPM increment with D-Pad Left/Right
                if (dpadRightPressed) {
                    rpmIncrement += INCREMENT_STEP;
                } else if (dpadLeftPressed) {
                    rpmIncrement -= INCREMENT_STEP;
                }
                rpmIncrement = Range.clip(rpmIncrement, 25.0, 1000.0);

                // Adjust target RPM with D-Pad Up/Down
                if (dpadUpPressed) {
                    targetRPM += rpmIncrement;
                } else if (dpadDownPressed) {
                    targetRPM -= rpmIncrement;
                }
            }

            // Quick RPM preset buttons scaled for a 6000 RPM motor (B, X, Y)
            if (gamepad1.b) {
                targetRPM = 4500.0; // 75% of 6000 RPM
            } else if (gamepad1.x) {
                targetRPM = 3000.0; // 50% of 6000 RPM
            } else if (gamepad1.y) {
                targetRPM = 0.0;    // Stop motor
            }

            // Enforce safe bounds (also protects against out-of-range Dashboard inputs)
            shooterAnglePos = Range.clip(shooterAnglePos, ANGLE_SERVO_MIN, ANGLE_SERVO_MAX);
            targetRPM = Range.clip(targetRPM, 0.0, MAX_RPM);

            // Detect and log any changes to Target RPM or Angle Servo Position
            if (Math.abs(targetRPM - prevTargetRPM) > 0.01) {
                lastChangeLog = String.format("Target RPM: %.0f -> %.0f (Step: +/-%.0f)", prevTargetRPM, targetRPM, rpmIncrement);
                prevTargetRPM = targetRPM;
            }
            if (Math.abs(shooterAnglePos - prevAnglePos) > 0.0001) {
                lastChangeLog = String.format("Angle Pos: %.3f -> %.3f", prevAnglePos, shooterAnglePos);
                prevAnglePos = shooterAnglePos;
            }

            // Convert Target RPM to Ticks Per Second
            double targetTicksPerSec = (targetRPM * TICKS_PER_REV) / 60.0;

            // Apply hardware outputs
            shooterAngleServo.setPosition(shooterAnglePos);
            nectarShooterMotor.setVelocity(targetTicksPerSec);

            // Read actual velocity back from the encoder and convert to RPM
            double actualTicksPerSec = nectarShooterMotor.getVelocity();
            double actualRPM = (actualTicksPerSec * 60.0) / TICKS_PER_REV;
            rightTriggerPressed
            // --- 3. NECTAR TRIGGER SERVO CONTROL ---
            String servoState;
            if (gamepad1.right_trigger > 0.1) {
                nectarTriggerServo.setPosition(NECTAR_SERVO_RELEASE);
                servoState = "RELEASE";
            } else {
                nectarTriggerServo.setPosition(NECTAR_SERVO_HOLD);
                servoState = "HOLD";
            }

            // Save current D-pad states for the next loop iteration
            prevDpadUp = gamepad1.dpad_up;
            prevDpadDown = gamepad1.dpad_down;
            prevDpadLeft = gamepad1.dpad_left;
            prevDpadRight = gamepad1.dpad_right;

            if(Math.abs(targetRPM - actualRPM) <= 50.0) {
                led0.setPosition(LED_BLUE);
            }
                else{
                    led0.setPosition(LED_OFF);
            }


            // --- 4. TELEMETRY (Driver Station & FTC Dashboard) ---
            // Pure numeric keys allow FTC Dashboard to graph these values cleanly
            telemetry.addData("Target RPM", targetRPM);
            telemetry.addData("Actual RPM", Math.round(actualRPM));
            telemetry.addData("RPM Error", Math.round(targetRPM - actualRPM));
            telemetry.addData("RPM Step Size", rpmIncrement);
            telemetry.addData("Angle Servo Pos", shooterAnglePos);
            telemetry.addData("Last Change", lastChangeLog);
            telemetry.addData("Trigger Servo", "%s (%.2f)", servoState, nectarTriggerServo.getPosition());
            telemetry.addLine("------------------------------------------------");
            telemetry.addLine("Speed: D-Pad Up/Down | Step Size: D-Pad Left/Right");
            telemetry.addLine("Angle: Hold A + D-Pad Up/Down");
            telemetry.addLine("Presets: B=4500 RPM, X=3000 RPM, Y=Stop | RT=Release");
            telemetry.update();
        }
    }
}

