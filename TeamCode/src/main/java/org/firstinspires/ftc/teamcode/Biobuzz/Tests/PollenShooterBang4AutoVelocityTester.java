package org.firstinspires.ftc.teamcode.Vikings.Biobuzz.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import java.util.List;

@Config
@TeleOp(name = "Pollen Shooter Bang 4 Auto Velocity Tester", group = "Tests")
public class PollenShooterBang4AutoVelocityTester extends OpMode {

    // Hardware declarations
    private DcMotorEx pollenShooterMotor;
    private Servo pollenTriggerServo;
    private Servo shooterAngleServo;
    private Servo led0;
    private VoltageSensor batteryVoltageSensor;
    private List<LynxModule> allHubs;

    // goBILDA PWM LED Position Constants
    private static final double LED_OFF = 0.000;
    private static final double LED_RED = 0.290;    // Spinning up / Recovering
    private static final double LED_YELLOW = 0.360; // Close to target
    private static final double LED_BLUE = 0.610;   // Locked at target RPM (Ready to fire!)
    private static final double LED_WHITE = 0.950;

    // Encoder & Motor Constants (goBILDA 5202/5203/5204 6000 RPM bare motor = 28 ticks/rev)
    public static double TICKS_PER_REV = 28.0;
    public static double MAX_RPM = 6000.0;

    // --- CUSTOM FAST-RECOVERY TUNING GAINS (Live-tunable in FTC Dashboard) ---
    public static double kS = 0.04;                 // Static friction feedforward to overcome bearing drag
    public static double kF = 0.000165;             // Velocity feedforward
    public static double kP = 0.0018;               // Stronger proportional gain for fast Bang-Bang handoff
    public static double kI = 0.0005;               // Integral gain to eliminate steady-state drop
    public static double kD = 0.00005;              // Lower derivative gain to prevent sensor jitter braking
    public static double BANG_BANG_THRESHOLD = 250.0;  // Stay at 100% power closer to target
    public static double READY_TOLERANCE_RPM = 56.0;
    public static double RPM_SETTLE_TIME_MS = 10.0;   // Must stay within tolerance for this long before firing

    // Trigger servo positions & burst timing (Live-tunable in FTC Dashboard)
    public static double POLLEN_SERVO_HOLD = 0.50;
    public static double POLLEN_SERVO_RELEASE = 0.62;
    public static double POLLEN_SERVO_RELEASE_TIME_MS = 1000.0; // Milliseconds to stay open per shot
    public static double SERVO_HOLD_TIME_MS = 350.0;  // Milliseconds to stay closed between shots
    public static int BURST_COUNT = 4;                // Number of shots per 'A' press

    // Angle servo limits, step size, and live-tunable position
    public static double ANGLE_SERVO_MIN = 0.43;
    public static double ANGLE_SERVO_MAX = 0.54;
    public static double ANGLE_STEP = 0.01;
    public static double shooterAnglePos = 0.48;

    // Velocity targets (in RPM) and adjustable increment
    public static double targetRPM = 2600.0;
    public static double rpmIncrement = 50.0;
    public static double INCREMENT_STEP = 25.0;

    // Shooting State Machine
    private enum ShootState { IDLE, WAIT_FOR_RPM, RELEASING, HOLDING }
    private ShootState shootState = ShootState.IDLE;
    private int shotsRemaining = 0;

    // Dedicated Timers
    private ElapsedTime pollenTriggerServoTimer = new ElapsedTime(); // Controls servo open/close timing
    private ElapsedTime targetRpmTimer = new ElapsedTime();             // Controls RPM settle & recovery timing

    // Previous loop button states
    private boolean prevButtonA = false;
    private boolean prevRightTrigger = false;
    private boolean prevDpadUp = false;
    private boolean prevDpadDown = false;
    private boolean prevDpadLeft = false;
    private boolean prevDpadRight = false;
    private boolean prevLeftBumper = false;
    private boolean prevRightBumper = false;

    // Tracking & filtering variables
    private double prevTargetRPM = 0.0;
    private double prevAnglePos = 0.48;
    private double lastError = 0.0;
    private double filteredRPM = 0.0;
    private double integralSum = 0.0;
    private double cachedVoltage = 12.5;
    private String lastChangeLog = "None yet";
    private ElapsedTime loopTimer = new ElapsedTime();
    private ElapsedTime voltageTimer = new ElapsedTime();

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Enable Manual Bulk Caching on all REV Hubs for maximum loop speed
        allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        // Initialize hardware
        pollenShooterMotor = hardwareMap.get(DcMotorEx.class, "pollenShooterMotor");
        pollenTriggerServo = hardwareMap.get(Servo.class, "pollenTriggerServo");
        shooterAngleServo = hardwareMap.get(Servo.class, "shooterAngleServo");
        led0 = hardwareMap.get(Servo.class, "led0");
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();

        // Set motor direction and FLOAT behavior (critical so flywheel doesn't brake violently)
        pollenShooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        pollenShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Reset encoder and switch to RUN_WITHOUT_ENCODER for direct voltage/power control
        pollenShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        pollenShooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Set initial servo positions
        pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
        shooterAngleServo.setPosition(shooterAnglePos);
        led0.setPosition(LED_OFF);

        prevTargetRPM = targetRPM;
        prevAnglePos = shooterAnglePos;
        cachedVoltage = batteryVoltageSensor.getVoltage();
        telemetry.addData("Status", "Fast-Recovery Shooter Initialized. Press Play.");
    }

    @Override
    public void start() {
        loopTimer.reset();
        voltageTimer.reset();
        pollenTriggerServoTimer.reset();
        targetRpmTimer.reset();
    }

    @Override
    public void loop() {
        // Clear bulk cache at the start of every loop for fresh, fast encoder reads
        for (LynxModule hub : allHubs) {
            hub.clearBulkCache();
        }

        double deltatime = loopTimer.seconds();
        loopTimer.reset();
        if (deltatime <= 0) deltatime = 0.005;

        // Poll battery voltage 4 times a second to keep loop times fast
        if (voltageTimer.seconds() > 0.25) {
            cachedVoltage = batteryVoltageSensor.getVoltage();
            voltageTimer.reset();
        }

        // Detect single button presses (rising edge)
        boolean dpadUpPressed = gamepad1.dpad_up && !prevDpadUp;
        boolean dpadDownPressed = gamepad1.dpad_down && !prevDpadDown;
        boolean dpadLeftPressed = gamepad1.dpad_left && !prevDpadLeft;
        boolean dpadRightPressed = gamepad1.dpad_right && !prevDpadRight;
        boolean lbPressed = gamepad1.left_bumper && !prevLeftBumper;
        boolean rbPressed = gamepad1.right_bumper && !prevRightBumper;
        boolean buttonAPressed = gamepad1.a && !prevButtonA;
        boolean rightTriggerActive = gamepad1.right_trigger > 0.5;
        boolean rightTriggerPressed = rightTriggerActive && !prevRightTrigger;

        // --- 1. SHOOTER ANGLE SERVO CONTROLS (Hold Left Trigger + D-Pad Up/Down) ---
        if (gamepad1.left_trigger > 0.5) {
            if (dpadUpPressed) {
                shooterAnglePos += ANGLE_STEP;
            } else if (dpadDownPressed) {
                shooterAnglePos -= ANGLE_STEP;
            }
        }
        // --- 2. SHOOTER VELOCITY CONTROLS (D-Pad without Left Trigger) ---
        else {
            if (dpadRightPressed) {
                rpmIncrement += INCREMENT_STEP;
            } else if (dpadLeftPressed) {
                rpmIncrement -= INCREMENT_STEP;
            }
            rpmIncrement = Range.clip(rpmIncrement, 25.0, 1000.0);

            if (dpadUpPressed) {
                targetRPM += rpmIncrement;
            } else if (dpadDownPressed) {
                targetRPM -= rpmIncrement;
            }
        }

        // Live Gamepad Tuning for Bang-Bang Threshold (Bumpers)
        if (rbPressed) {
            BANG_BANG_THRESHOLD += 25.0;
            lastChangeLog = "Bang-Bang Threshold: " + BANG_BANG_THRESHOLD;
        } else if (lbPressed) {
            BANG_BANG_THRESHOLD = Math.max(25.0, BANG_BANG_THRESHOLD - 25.0);
            lastChangeLog = "Bang-Bang Threshold: " + BANG_BANG_THRESHOLD;
        }

        // Quick RPM preset buttons
        if (gamepad1.b) {
            targetRPM = 3000.0;
        } else if (gamepad1.x) {
            targetRPM = 2600.0;
        } else if (gamepad1.y) {
            targetRPM = 0.0;
        }

        // Enforce safe bounds
        shooterAnglePos = Range.clip(shooterAnglePos, ANGLE_SERVO_MIN, ANGLE_SERVO_MAX);
        targetRPM = Range.clip(targetRPM, 0.0, MAX_RPM);

        // Log changes and reset RPM timer when target RPM changes
        if (Math.abs(targetRPM - prevTargetRPM) > 0.01) {
            lastChangeLog = String.format("Target RPM: %.0f -> %.0f", prevTargetRPM, targetRPM);
            prevTargetRPM = targetRPM;
            targetRpmTimer.reset();
        }
        if (Math.abs(shooterAnglePos - prevAnglePos) > 0.0001) {
            lastChangeLog = String.format("Angle Pos: %.3f -> %.3f", prevAnglePos, shooterAnglePos);
            prevAnglePos = shooterAnglePos;
        }
// --- 3. FAST VELOCITY & RECOVERY CONTROL LOOP ---
        double rawRPM = (pollenShooterMotor.getVelocity() * 60.0) / TICKS_PER_REV;
        filteredRPM = (0.7 * rawRPM) + (0.3 * filteredRPM);
        double error = targetRPM - filteredRPM;
        double motorPower = 0.0;
        String controlMode = "IDLE";
        if (targetRPM <= 1.0) {
            motorPower = 0.0;
            integralSum = 0.0;
            controlMode = "COAST/STOP";
        } else if (error > BANG_BANG_THRESHOLD) {
// Full 100% power until very close to target
            motorPower = 1.0;
            integralSum = 0.0;
            controlMode = "BANG-BANG BOOST (100%)";
        } else {
// Accumulate integral only near target to lock onto exact RPM
            if (Math.abs(error) < 250.0) {
                integralSum += error * deltatime;
                integralSum = Range.clip(integralSum, -100.0, 100.0);
            }
            double feedforward = kS + (targetRPM * kF);
            double proportional = error * kP;
            double integral = integralSum * kI;
            double derivative = ((error - lastError) / deltatime) * kD;
            double voltageComp = 12.5 / Math.max(cachedVoltage, 10.0);
            motorPower = (feedforward + proportional + integral + derivative) * voltageComp;
            controlMode = "PIDF+S HOLD";
        }
// Never apply negative power to a high-inertia Rhino flywheel
        motorPower = Range.clip(motorPower, 0.0, 1.0);
        lastError = error;
// --- 4. TARGET RPM TIMER TRACKING ---
        boolean inTolerance = (targetRPM > 1.0) && (Math.abs(error) <= READY_TOLERANCE_RPM);
        if (!inTolerance) {
// Keep resetting targetRpmTimer until flywheel enters the target RPM band
            targetRpmTimer.reset();
        }
        boolean rpmSettled = inTolerance && (targetRpmTimer.milliseconds() >= RPM_SETTLE_TIME_MS);
// --- 5. APPLY HARDWARE OUTPUTS ---
       pollenShooterMotor.setPower(motorPower);
        shooterAngleServo.setPosition(shooterAnglePos);
// --- 6. 'A' BUTTON 4-SHOT BURST & 5ms SINGLE-SHOT PULSE LOGIC ---
// Cancel burst immediately if flywheel is turned off ('Y')
        if (targetRPM <= 1.0) {
            shootState = ShootState.IDLE;
            shotsRemaining = 0;
            pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
        } else {
// Press 'A' to start a 4-shot burst
            if (buttonAPressed && shootState == ShootState.IDLE) {
                shotsRemaining = BURST_COUNT;
                shootState = ShootState.WAIT_FOR_RPM;
            }
// Pull Right Trigger for a single 5ms release pulse
            else if (rightTriggerPressed && shootState == ShootState.IDLE) {
                shotsRemaining = 1;
                pollenTriggerServo.setPosition(POLLEN_SERVO_RELEASE);
                pollenTriggerServoTimer.reset();
                shootState = ShootState.RELEASING;
            }
            switch (shootState) {
                case IDLE:
                    pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
                    break;
                case WAIT_FOR_RPM:
                    pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
// Wait until targetRpmTimer confirms RPM is settled in tolerance
                    if (shotsRemaining > 0 && rpmSettled) {
                        pollenTriggerServo.setPosition(POLLEN_SERVO_RELEASE);
                        pollenTriggerServoTimer.reset();
                        shootState = ShootState.RELEASING;
                    }
                    break;
                case RELEASING:
// Hold servo in release position for POLLEN_SERVO_RELEASE_TIME_MS (10.0 ms)
                    if (pollenTriggerServoTimer.milliseconds() >= POLLEN_SERVO_RELEASE_TIME_MS) {
                        pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
                        shotsRemaining--;
                        pollenTriggerServoTimer.reset();
                        if (shotsRemaining > 0) {
                            shootState = ShootState.HOLDING;
                        } else {
                            shootState = ShootState.IDLE;
                        }
                    }
                    break;
                case HOLDING:
// Hold servo closed for SERVO_HOLD_TIME_MS before checking RPM for next shot
                    if (pollenTriggerServoTimer.milliseconds() >= SERVO_HOLD_TIME_MS) {
                        shootState = ShootState.WAIT_FOR_RPM;
                    }
                    break;
            }
        }
// LED Status Indicator
        if (targetRPM <= 1.0) {
            led0.setPosition(LED_OFF);
        } else if (rpmSettled) {
            led0.setPosition(LED_BLUE);
        } else if (Math.abs(error) <= BANG_BANG_THRESHOLD) {
            led0.setPosition(LED_YELLOW);
        } else {
            led0.setPosition(LED_RED);
        }
// Update previous button states
        prevDpadUp = gamepad1.dpad_up;
        prevDpadDown = gamepad1.dpad_down;
        prevDpadLeft = gamepad1.dpad_left;
        prevDpadRight = gamepad1.dpad_right;
        prevLeftBumper = gamepad1.left_bumper;
        prevRightBumper = gamepad1.right_bumper;
        prevButtonA = gamepad1.a;
        prevRightTrigger = rightTriggerActive;
// Telemetry
        telemetry.addData("Control Mode", controlMode);
        telemetry.addData("Shoot State", "%s (Left: %d)", shootState.name(), shotsRemaining);
        telemetry.addData("Servo Timer (ms)", "%.2f", pollenTriggerServoTimer.milliseconds());
        telemetry.addData("RPM Settled Timer (ms)", "%.2f", targetRpmTimer.milliseconds());
        telemetry.addData("Loop Time (ms)", "%.2f", deltatime * 1000.0);
        telemetry.addData("Target RPM", "%.0f", targetRPM);
        telemetry.addData("Filtered RPM", "%.0f", filteredRPM);
        telemetry.addData("Raw RPM", "%.0f", rawRPM);
        telemetry.addData("Error RPM", "%.0f", error);
        telemetry.addData("Motor Power", "%.2f", motorPower);
        telemetry.addData("Battery Voltage", "%.2f V", cachedVoltage);
        telemetry.addData("Angle Pos", "%.3f", shooterAnglePos);
        telemetry.addData("RPM Step", "%.0f", rpmIncrement);
        telemetry.addData("Last Change", lastChangeLog);
    }
    @Override
    public void stop() {
        pollenShooterMotor.setPower(0.0);
        led0.setPosition(LED_OFF);
    }
}

