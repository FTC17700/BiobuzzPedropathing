package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Config
@TeleOp(name = "Shooter Nectar Flywheel PIDF-Rev_Through_Bore_Encoder", group = "Test")
public class Velocity_Controller_Tester_Nectar extends LinearOpMode {

    private DcMotorEx nectarShooterMotor;

    // Declare the goBILDA PWM LED and Nectar Trigger Servo
    private Servo led0;
    private Servo nectarTriggerServo;
    private Servo shooterAngleServo;

    // goBILDA PWM LED Position Constants (Tunable in FTC Dashboard)
    public static double LED_OFF   = 0.000; // ~500us (Off)
    public static double LED_RED   = 0.29; // ~1055us (Solid Red)
    public static double LED_GREEN = 0.500; // ~1500us (Solid Green)
    public static double LED_OCEAN = 0.560; // ~1620us (Cyan / Ocean Blue for gamepad1.a)

    // Nectar Trigger Servo Positions (Tunable in FTC Dashboard)
    public static double NECTAR_SERVO_HOLD = 0.60;
    public static double NECTAR_SERVO_RELEASE   = 0.34;

    private static final double SHOOTER_SERVO_ANGLE_START = .485;

    // Toggle and edge-detection tracking for nectarTriggerServo
    private boolean nectarGateOpen = false;
    private boolean nectarToggleBtnPrev = false;

    // Timer and tracking variables
    private final ElapsedTime timer = new ElapsedTime();
    private double lastTime = 0.0;
    private int lastPosition = 0;

    // Filter Config: Optimized for shooters (fast response, minimal lag)
    public static double FILTER_ALPHA = 0.25;
    private double filteredVelocityTicks = 0.0;

    // Live-tunable coefficients via FTC Dashboard
    public static double P = 0.0006;
    public static double I = 0.0003;
    public static double D = 0.00002;

    // F (Feedforward) = 1.0 (Max power) / 819200.0 (Max Ticks/Sec of 6000 RPM motor)
    public static double F = 1.0 / 819200.0;

    public static double TARGET_RPM = 3000.0;

    // Threshold where the shooterNectar is considered "ready to shoot" (e.g., within 50 RPM)
    public static double RPM_TOLERANCE = 50.0;

    private double integralSum = 0.0;
    private double lastError = 0.0;

    @Override
    public void runOpMode(){
    //public void runOpMode() throws InterruptedException {
        //telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Initialize goBILDA PWM LED as a Servo
        led0 = hardwareMap.get(Servo.class, "led0");
        led0.setPosition(LED_OFF);

        // Initialize Nectar Trigger Servo in the closed position
        nectarTriggerServo = hardwareMap.get(Servo.class, "nectarTriggerServo");
        nectarTriggerServo.setPosition(NECTAR_SERVO_HOLD);

        shooterAngleServo = hardwareMap.get(Servo.class,"shooterAngleServo");
        shooterAngleServo.setPosition(SHOOTER_SERVO_ANGLE_START);

        nectarShooterMotor = hardwareMap.get(DcMotorEx.class, "nectarShooterMotor");

        nectarShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        nectarShooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // CRITICAL FOR SHOOTERS: Always use FLOAT.
        // BRAKE mode will violently strain your gearboxes/motors when you drop power to 0.
        nectarShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        telemetry.addData("Status", "Shooter Nectar Initialized.");
        telemetry.update();

        waitForStart();

        timer.reset();
        lastTime = timer.seconds();
        lastPosition = nectarShooterMotor.getCurrentPosition();
        filteredVelocityTicks = 0.0;

        while (opModeIsActive()) {

            double currentTime = timer.seconds();
            double deltaTime = currentTime - lastTime;

            if (deltaTime < 0.0001) continue;

            int currentPosition = nectarShooterMotor.getCurrentPosition();
            int deltaPosition = currentPosition - lastPosition;

            // Raw calculation
            double rawVelocityTicks = deltaPosition / deltaTime;

            // Low-Pass Filter
            filteredVelocityTicks = (FILTER_ALPHA * rawVelocityTicks) + ((1.0 - FILTER_ALPHA) * filteredVelocityTicks);

            double filteredRPM = (filteredVelocityTicks / 8192.0) * 60.0;

            lastTime = currentTime;
            lastPosition = currentPosition;

            // Target Math
            double targetTicksPerSec = (TARGET_RPM / 60.0) * 8192.0;
            double error = targetTicksPerSec - filteredVelocityTicks;

            // PID Math
            double derivative = (error - lastError) / deltaTime;

            // SHOOTER MODIFICATION: Only accumulate Integral error if we are within 400 RPM of target.
            // This completely eliminates loop spin-up overshoot.
            if (Math.abs(filteredRPM - TARGET_RPM) < 400.0) {
                integralSum += error * deltaTime;
            } else {
                integralSum = 0.0; // Clear it out if we drop significantly or are spinning up
            }

            // Limit the total impact of the integral term to prevent over-correction
            double maxIntegralContribution = 0.15;
            if (I != 0) {
                integralSum = Math.max(-maxIntegralContribution / I, Math.min(maxIntegralContribution / I, integralSum));
            }

            // Power mixing
            double power = (P * error) + (I * integralSum) + (D * derivative) + (F * targetTicksPerSec);

            // Prevent backwards voltage if error goes negative due to overspeeding
            if (power < 0.0) power = 0.0;
            if (power > 1.0) power = 1.0;

            nectarShooterMotor.setPower(power);
            lastError = error;

            // Status Check: Useful for automation (e.g., green light on driver station to shoot)
            boolean isReadyToShoot = Math.abs(filteredRPM - TARGET_RPM) <= RPM_TOLERANCE;

            // Toggled Nectar Trigger Servo (Press gamepad1.right_bumper to toggle Open / Closed)
            boolean nectarToggleBtnCurr = gamepad1.right_bumper;
            if (nectarToggleBtnCurr && !nectarToggleBtnPrev) {
                nectarGateOpen = !nectarGateOpen;
            }
            nectarToggleBtnPrev = nectarToggleBtnCurr;

            // Continuously apply current Dashboard-tunable position
            nectarTriggerServo.setPosition(nectarGateOpen ? NECTAR_SERVO_RELEASE : NECTAR_SERVO_HOLD);

            // LED Status Output
            if (gamepad1.a) {
                led0.setPosition(LED_OCEAN);
            } else if (isReadyToShoot) {
                led0.setPosition(LED_GREEN);
            } else {
                led0.setPosition(LED_RED);
            }

            // Dashboard Telemetry
            telemetry.addData("01_Target RPM", TARGET_RPM);
            telemetry.addData("02_Filtered RPM", filteredRPM);
            telemetry.addData("03_Raw RPM (Noisy)", (rawVelocityTicks / 8192.0) * 60.0);
            telemetry.addData("04_Ready To Shoot", isReadyToShoot ? 1.0 : 0.0);
            telemetry.addData("05_Motor Power", power);
            telemetry.addData("06_Nectar Gate", nectarGateOpen ? "RELEASE" : "HOLD");
            telemetry.update();
        }
    }
}
