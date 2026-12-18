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
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.Timer;
import java.util.concurrent.TimeUnit;

@Config
@TeleOp(name = "Pollen Shooter Velocity Tester", group = "Tests")
public class PollenShooterVelocityTester extends LinearOpMode {

    // Hardware declarations
    private DcMotorEx pollenShooterMotor;
    private Servo pollenTriggerServo;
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
    public static double POLLEN_SERVO_HOLD = 0.50;    // Holding nectar back
    public static double POLLEN_SERVO_RELEASE = 0.62; // Releasing nectar to motor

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
    private boolean prevLeftTrigger = false;

    // Tracking variables to highlight telemetry changes and Dashboard updates
    private double prevTargetRPM = 0.0;
    private double prevAnglePos = 0.48;
    private double lastKP = kP, lastKI = kI, lastKD = kD, lastKF = kF;
    private String lastChangeLog = "None yet";

    private ElapsedTime timer_trust = new ElapsedTime();
    private double last_press = 0.0;
    private boolean pressed_test = false;

    @Override
    public void runOpMode() {
        // Combine Driver Station telemetry with FTC Dashboard telemetry
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Initialize hardware from the Robot Configuration
        pollenShooterMotor = hardwareMap.get(DcMotorEx.class, "pollenShooterMotor");
        pollenTriggerServo = hardwareMap.get(Servo.class, "pollenTriggerServo");
        shooterAngleServo = hardwareMap.get(Servo.class, "shooterAngleServo");
        led0 = hardwareMap.get(Servo.class,"led0");

        // Set motor direction and float behavior
        pollenShooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        pollenShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Reset encoder, apply velocity PIDF coefficients, and enable RUN_USING_ENCODER
        pollenShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        pollenShooterMotor.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        pollenShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set initial servo positions
        pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
        shooterAngleServo.setPosition(shooterAnglePos);

        led0.setPosition(LED_OFF);

        prevTargetRPM = targetRPM;
        prevAnglePos = shooterAnglePos;

        telemetry.addData("Status", "Initialized + FTC Dashboard Ready. Press Play.");
        telemetry.update();


        waitForStart();

        timer_trust.reset();

        while (opModeIsActive()) {

            // Update PIDF coefficients live if edited in FTC Dashboard
            if (kP != lastKP || kI != lastKI || kD != lastKD || kF != lastKF) {
                pollenShooterMotor.setVelocityPIDFCoefficients(kP, kI, kD, kF);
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
            if (gamepad1.a && dpadUpPressed) {
                shooterAnglePos += ANGLE_STEP;
            } else if (gamepad1.a && dpadDownPressed) {
                shooterAnglePos -= ANGLE_STEP;
            }

            if (!gamepad1.a && dpadRightPressed) {
                rpmIncrement += INCREMENT_STEP;
            } else if (!gamepad1.a && dpadLeftPressed) {
                rpmIncrement -= INCREMENT_STEP;
            }
            rpmIncrement = Range.clip(rpmIncrement, 25.0, 1000.0);

            // Adjust target RPM with D-Pad Up/Down
            if (!gamepad1.a && dpadUpPressed) {
                targetRPM += rpmIncrement;
            } else if (!gamepad1.a && dpadDownPressed) {
                targetRPM -= rpmIncrement;
            }



            // Quick RPM preset buttons scaled for a 6000 RPM motor (B, X, Y)
            if (gamepad1.b) {
                targetRPM = 2000.0;
            } else if (gamepad1.x) {
                targetRPM = 1000.0;
            } else if (gamepad1.y) {
                targetRPM = 0.0;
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
            pollenShooterMotor.setVelocity(targetTicksPerSec);

            // Read actual velocity back from the encoder and convert to RPM
            double actualTicksPerSec = pollenShooterMotor.getVelocity();
            double actualRPM = (actualTicksPerSec * 60.0) / TICKS_PER_REV;

            // --- 3. POLLEN TRIGGER SERVO CONTROL ---
            String servoState;
            boolean tmp = gamepad1.left_trigger_pressed && !prevLeftTrigger;
            telemetry.addData("Pressed", tmp);
            if (tmp) {
                pollenTriggerServo.setPosition(POLLEN_SERVO_RELEASE);
                servoState = "RELEASE";
                pressed_test = true;
            } else if (last_press >= 750) {
                last_press = 0;
                pressed_test = false;
                pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
                servoState = "HOLD";
            }

            // Save current D-pad states for the next loop iteration
            prevDpadUp = gamepad1.dpad_up;
            prevDpadDown = gamepad1.dpad_down;
            prevDpadLeft = gamepad1.dpad_left;
            prevDpadRight = gamepad1.dpad_right;
            prevLeftTrigger = gamepad1.left_trigger_pressed;

            if(Math.abs(targetRPM - actualRPM) <= 50.0) {
                led0.setPosition(LED_BLUE);
            }
                else{
                    led0.setPosition(LED_OFF);
            }


            // --- 4. TELEMETRY (Driver Station & FTC Dashboard) ---
            // Pure numeric keys allow FTC Dashboard to graph these values cleanly
            telemetry.addData("DT", timer_trust.time(TimeUnit.MILLISECONDS));
            telemetry.addData("Target RPM", targetRPM);
            telemetry.addData("Actual RPM", Math.round(actualRPM));
            telemetry.addData("RPM Error", Math.round(targetRPM - actualRPM));
            telemetry.addData("RPM Step Size", rpmIncrement);
            telemetry.addData("Angle Servo Pos", shooterAnglePos);
            telemetry.addData("Last Change", lastChangeLog);
            telemetry.addData("Trigger Servo", "(%.2f)", pollenTriggerServo.getPosition());
            telemetry.addLine("------------------------------------------------");
            telemetry.addLine("Speed: D-Pad Up/Down | Step Size: D-Pad Left/Right");
            telemetry.addLine("Angle: Hold A + D-Pad Up/Down");
            telemetry.addLine("Presets: B=4500 RPM, X=2800 RPM, Y=Stop | RT=Release");
            telemetry.update();

            if(pressed_test) {
                last_press += timer_trust.time(TimeUnit.MILLISECONDS);
            }
            timer_trust.reset();
        }
    }
}

