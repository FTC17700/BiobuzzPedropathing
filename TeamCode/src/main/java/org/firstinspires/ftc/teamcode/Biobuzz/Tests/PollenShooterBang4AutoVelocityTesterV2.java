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

/*
 * V2 of PollenShooterBang4AutoVelocityTester, focused on shot-to-shot consistency.
 *
 * Changes from V1:
 *  1. RPM_SETTLE_TIME_MS raised from 10 to 200 ms, so a shot can't fire while the
 *     RPM is just passing through the tolerance band on its way up or down.
 *  2. New stability check: the flywheel must also be "flat" (smoothed rate of change
 *     below MAX_RPM_RATE_PER_SEC) before a shot is released.
 *  3. The integral is FROZEN during bang-bang instead of being zeroed, so the
 *     controller doesn't have to rebuild it after every shot.
 *  4. BANG_BANG_THRESHOLD default lowered from 250 to 150 to reduce overshoot.
 *  5. Shot log: filtered RPM, error, and the RPM dip are recorded for the last
 *     SHOT_LOG_SIZE shots and shown in telemetry. "Release RPM" is also sent to the
 *     Dashboard graph.
 *  6. Right-trigger single shot now waits for settled RPM too (can be turned off
 *     with SINGLE_SHOT_WAITS_FOR_RPM = false to get the old instant-fire behavior).
 *  7. Integral zone and RPM filter strength are now @Config-tunable.
 *
 * All controls are the same as V1.
 */
@Config
@TeleOp(name = "Pollen Shooter Bang 4 Auto Velocity Tester V2", group = "Tests")
public class PollenShooterBang4AutoVelocityTesterV2 extends OpMode {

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
    private static final double LED_BLUE = 0.610;   // Settled AND stable at target RPM (Ready to fire!)
    private static final double LED_WHITE = 0.950;

    // Encoder & Motor Constants (goBILDA 5202/5203/5204 6000 RPM bare motor = 28 ticks/rev)
    public static double TICKS_PER_REV = 28.0;
    public static double MAX_RPM = 6000.0;

    // --- CUSTOM FAST-RECOVERY TUNING GAINS (Live-tunable in FTC Dashboard) ---
    public static double kS = 0.04;                 // Static friction feedforward to overcome bearing drag
    public static double kF = 0.000165;             // Velocity feedforward
    public static double kP = 0.0018;               // Proportional gain
    public static double kI = 0.0005;               // Integral gain to eliminate steady-state drop
    public static double kD = 0.00005;              // Small derivative gain (high values amplify sensor jitter)
    public static double BANG_BANG_THRESHOLD = 150.0;  // V2: was 250. Full power only when this far BELOW target
    public static double INTEGRAL_ZONE_RPM = 250.0;    // Integral only accumulates when |error| is inside this zone
    public static double INTEGRAL_LIMIT = 100.0;       // Anti-windup clamp on integralSum

    // RPM filter: filtered = ALPHA * raw + (1 - ALPHA) * previous. Lower = smoother but laggier.
    public static double RPM_FILTER_ALPHA = 0.7;

    // --- READY-TO-FIRE CONDITIONS ---
    public static double READY_TOLERANCE_RPM = 56.0;     // |error| must be inside this band...
    public static double RPM_SETTLE_TIME_MS = 200.0;     // V2: was 10. ...continuously for this long...
    public static double MAX_RPM_RATE_PER_SEC = 1500.0;  // ...AND the RPM must be changing slower than this.
                                                         // 1500 RPM/s is about 15 RPM per 10 ms loop.
                                                         // Set very high (e.g. 100000) to disable the check.
    public static double RPM_RATE_SMOOTHING = 0.3;       // Smoothing on the rate estimate (0..1, lower = smoother)
    public static boolean SINGLE_SHOT_WAITS_FOR_RPM = true; // Right trigger waits for settled RPM like 'A' does

    // Trigger servo positions & burst timing (Live-tunable in FTC Dashboard)
    public static double POLLEN_SERVO_HOLD = 0.57;
    public static double POLLEN_SERVO_RELEASE = 0.70;
    public static double POLLEN_SERVO_RELEASE_TIME_MS = 1000.0; // How long the gate stays OPEN per shot (1 second).
                                                                // Make sure only ONE ball can feed in this time.
    public static double SERVO_HOLD_TIME_MS = 350.0;  // Minimum time the gate stays CLOSED between burst shots
    public static int BURST_COUNT = 4;                // Number of shots per 'A' press

    // Shot logging
    public static int SHOT_LOG_SIZE = 4;              // How many recent shots to show in telemetry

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
    private ElapsedTime targetRpmTimer = new ElapsedTime();             // How long RPM has been in band AND stable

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
    private double prevFilteredRPM = 0.0;
    private double rpmRate = 0.0;               // Smoothed rate of change of filteredRPM (RPM per second)
    private double integralSum = 0.0;
    private double cachedVoltage = 12.5;
    private String lastChangeLog = "None yet";
    private ElapsedTime loopTimer = new ElapsedTime();
    private ElapsedTime voltageTimer = new ElapsedTime();

    // Shot log (ring buffer, newest written at shotLogNext - 1)
    private static final int SHOT_LOG_CAPACITY = 20;
    private final int[] shotLogNumber = new int[SHOT_LOG_CAPACITY];
    private final double[] shotLogRPM = new double[SHOT_LOG_CAPACITY];
    private final double[] shotLogTarget = new double[SHOT_LOG_CAPACITY];
    private final double[] shotLogRate = new double[SHOT_LOG_CAPACITY];
    private final double[] shotLogDip = new double[SHOT_LOG_CAPACITY];
    private final double[] shotLogVoltage = new double[SHOT_LOG_CAPACITY];
    private int shotLogNext = 0;
    private int shotLogCount = 0;
    private int totalShots = 0;
    private double lastReleaseRPM = 0.0;
    private double minRPMDuringRelease = 0.0;   // Lowest RPM seen while the gate was open (shows the "dip")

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
        telemetry.addData("Status", "Fast-Recovery Shooter V2 Initialized. Press Play.");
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
        double alpha = Range.clip(RPM_FILTER_ALPHA, 0.05, 1.0);
        filteredRPM = (alpha * rawRPM) + ((1.0 - alpha) * filteredRPM);

        // Smoothed rate of change (RPM per second), used to tell "flat" from "passing through"
        double instantRate = (filteredRPM - prevFilteredRPM) / deltatime;
        double rateAlpha = Range.clip(RPM_RATE_SMOOTHING, 0.01, 1.0);
        rpmRate = (rateAlpha * instantRate) + ((1.0 - rateAlpha) * rpmRate);
        prevFilteredRPM = filteredRPM;

        double error = targetRPM - filteredRPM;
        double motorPower = 0.0;
        String controlMode = "IDLE";
        if (targetRPM <= 1.0) {
            motorPower = 0.0;
            integralSum = 0.0;          // Flywheel off: OK to clear the integral
            controlMode = "COAST/STOP";
        } else if (error > BANG_BANG_THRESHOLD) {
            // Full 100% power to recover quickly.
            // V2: integralSum is FROZEN here (not zeroed), so the PID picks up where it left off
            // after a shot instead of rebuilding the integral from zero every time.
            motorPower = 1.0;
            controlMode = "BANG-BANG BOOST (100%)";
        } else {
            // Accumulate integral only near target to lock onto exact RPM
            if (Math.abs(error) < INTEGRAL_ZONE_RPM) {
                integralSum += error * deltatime;
                integralSum = Range.clip(integralSum, -INTEGRAL_LIMIT, INTEGRAL_LIMIT);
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

        // --- 4. READY-TO-FIRE TRACKING ---
        boolean inTolerance = (targetRPM > 1.0) && (Math.abs(error) <= READY_TOLERANCE_RPM);
        boolean rpmStable = Math.abs(rpmRate) <= MAX_RPM_RATE_PER_SEC;
        if (!inTolerance || !rpmStable) {
            // Keep resetting until the flywheel is in the band AND not still climbing/falling
            targetRpmTimer.reset();
        }
        boolean rpmSettled = inTolerance && rpmStable && (targetRpmTimer.milliseconds() >= RPM_SETTLE_TIME_MS);

        // --- 5. APPLY HARDWARE OUTPUTS ---
        pollenShooterMotor.setPower(motorPower);
        shooterAngleServo.setPosition(shooterAnglePos);

        // --- 6. 'A' BUTTON BURST & RIGHT-TRIGGER SINGLE SHOT ---
        // Each shot opens the gate for POLLEN_SERVO_RELEASE_TIME_MS, then closes it.
        // Cancel burst immediately if flywheel is turned off ('Y')
        if (targetRPM <= 1.0) {
            shootState = ShootState.IDLE;
            shotsRemaining = 0;
            pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
        } else {
            // Press 'A' to start a BURST_COUNT-shot burst
            if (buttonAPressed && shootState == ShootState.IDLE) {
                shotsRemaining = BURST_COUNT;
                shootState = ShootState.WAIT_FOR_RPM;
            }
            // Pull Right Trigger for a single shot
            else if (rightTriggerPressed && shootState == ShootState.IDLE) {
                shotsRemaining = 1;
                if (SINGLE_SHOT_WAITS_FOR_RPM) {
                    shootState = ShootState.WAIT_FOR_RPM;
                } else {
                    // Old V1 behavior: fire immediately, even if RPM isn't ready
                    openGate();
                }
            }
            switch (shootState) {
                case IDLE:
                    pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
                    break;
                case WAIT_FOR_RPM:
                    pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
                    // Wait until RPM is in tolerance, stable, and has stayed that way for RPM_SETTLE_TIME_MS
                    if (shotsRemaining > 0 && rpmSettled) {
                        openGate();
                    }
                    break;
                case RELEASING:
                    // Track the lowest RPM while the gate is open (how hard the ball loads the wheel)
                    minRPMDuringRelease = Math.min(minRPMDuringRelease, filteredRPM);
                    // Keep the gate open for POLLEN_SERVO_RELEASE_TIME_MS, then close it
                    if (pollenTriggerServoTimer.milliseconds() >= POLLEN_SERVO_RELEASE_TIME_MS) {
                        pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
                        // Store the dip for the shot that just finished
                        int last = (shotLogNext - 1 + SHOT_LOG_CAPACITY) % SHOT_LOG_CAPACITY;
                        shotLogDip[last] = shotLogRPM[last] - minRPMDuringRelease;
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
                    // Keep the gate closed for SERVO_HOLD_TIME_MS before checking RPM for the next shot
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
        telemetry.addData("Ready", "inBand=%b stable=%b settled=%b", inTolerance, rpmStable, rpmSettled);
        telemetry.addData("Servo Timer (ms)", "%.2f", pollenTriggerServoTimer.milliseconds());
        telemetry.addData("RPM Settled Timer (ms)", "%.2f", targetRpmTimer.milliseconds());
        telemetry.addData("Loop Time (ms)", "%.2f", deltatime * 1000.0);
        telemetry.addData("Target RPM", "%.0f", targetRPM);
        telemetry.addData("Filtered RPM", "%.0f", filteredRPM);
        telemetry.addData("Raw RPM", "%.0f", rawRPM);
        telemetry.addData("Error RPM", "%.0f", error);
        telemetry.addData("RPM Rate (RPM/s)", "%.0f", rpmRate);
        telemetry.addData("Integral Sum", "%.2f", integralSum);
        telemetry.addData("Motor Power", "%.2f", motorPower);
        telemetry.addData("Release RPM", "%.0f", lastReleaseRPM);   // Graph this in Dashboard
        telemetry.addData("Battery Voltage", "%.2f V", cachedVoltage);
        telemetry.addData("Angle Pos", "%.3f", shooterAnglePos);
        telemetry.addData("RPM Step", "%.0f", rpmIncrement);
        telemetry.addData("Last Change", lastChangeLog);

        // Shot log: newest first
        int show = Math.min(Math.max(SHOT_LOG_SIZE, 0), Math.min(shotLogCount, SHOT_LOG_CAPACITY));
        telemetry.addData("Total Shots", totalShots);
        for (int i = 0; i < show; i++) {
            int idx = (shotLogNext - 1 - i + SHOT_LOG_CAPACITY) % SHOT_LOG_CAPACITY;
            telemetry.addData("Shot #" + shotLogNumber[idx],
                    "RPM %.0f (err %+.0f) rate %.0f dip %.0f  %.2fV",
                    shotLogRPM[idx], shotLogTarget[idx] - shotLogRPM[idx],
                    shotLogRate[idx], shotLogDip[idx], shotLogVoltage[idx]);
        }
        if (show >= 2) {
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            for (int i = 0; i < show; i++) {
                int idx = (shotLogNext - 1 - i + SHOT_LOG_CAPACITY) % SHOT_LOG_CAPACITY;
                lo = Math.min(lo, shotLogRPM[idx]);
                hi = Math.max(hi, shotLogRPM[idx]);
            }
            telemetry.addData("Release RPM Spread", "%.0f (last %d shots)", hi - lo, show);
        }
    }

    /** Opens the trigger gate and records the flywheel state at the moment of release. */
    private void openGate() {
        pollenTriggerServo.setPosition(POLLEN_SERVO_RELEASE);
        pollenTriggerServoTimer.reset();
        shootState = ShootState.RELEASING;

        totalShots++;
        lastReleaseRPM = filteredRPM;
        minRPMDuringRelease = filteredRPM;
        shotLogNumber[shotLogNext] = totalShots;
        shotLogRPM[shotLogNext] = filteredRPM;
        shotLogTarget[shotLogNext] = targetRPM;
        shotLogRate[shotLogNext] = rpmRate;
        shotLogDip[shotLogNext] = 0.0;
        shotLogVoltage[shotLogNext] = cachedVoltage;
        shotLogNext = (shotLogNext + 1) % SHOT_LOG_CAPACITY;
        shotLogCount++;
    }

    @Override
    public void stop() {
        pollenShooterMotor.setPower(0.0);
        led0.setPosition(LED_OFF);
    }
}
