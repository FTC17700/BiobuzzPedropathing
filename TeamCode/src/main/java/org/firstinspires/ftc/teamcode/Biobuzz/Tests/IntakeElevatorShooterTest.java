package org.firstinspires.ftc.teamcode.Biobuzz.Tests;


import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Elevator Intake Shooter Motor Test", group = "Tests")
public class IntakeElevatorShooterTest extends OpMode {

    // Declare Hardware
    private DcMotorEx elevatorMotor;
    private DcMotorEx pollenShooterMotor;
    private DcMotorEx nectarShooterMotor;
    private Servo nectarTriggerServo;
    private Servo pollenTriggerServo;
    private Servo shooterAngleServo;
    private Servo led0;


    // Elevator Values y
    private double elevatorPower = 0.5;
    private boolean elevatorOn = true;

    // Light Values
    private static final double LED_OFF    = 0.000;
    private static final double LED_BLUE   = 0.610;

    // Other Constants
    public static double TICKS_PER_REV = 28.0;
    public static double MAX_RPM = 6000.0;

    // PIDF
    public static double nkP = 17.50;
    public static double nkI = 2.0;
    public static double nkD = 0.0;
    public static double nkF = 13.1;

    public static double pkP =17.50;
    public static double pkI = 2.0;
    public static double pkD = 0.0;
    public static double pkF = 13.1;

    // Servo Positions
    public static double NECTAR_SERVO_HOLD = 0.60;
    public static double NECTAR_SERVO_RELEASE = 0.36;

    public static double POLLEN_SERVO_HOLD = 0.50;
    public static double POLLEN_SERVO_RELEASE = 0.62;

    public static double ANGLE_SERVO_MIN = 0.43;
    public static double ANGLE_SERVO_MAX = 0.54;
    public static double ANGLE_STEP = 0.01;
    public static double shooterAnglePos = 0.48;

    // Target & Increments
    public static int selectedIncrement = 0;
    public static double nectarTargetRPM = 2800.0;
    public static double pollenTargetRPM = 2500.0;
    public static double rpmIncrement = 100.0;
    public final double INCREMENT_STEP = 25.0;

    // Button Press
    private boolean prevDpadUp = false;
    private boolean prevDpadDown = false;
    private boolean prevDpadLeft = false;
    private boolean prevDpadRight = false;
    private boolean prevLeftTrigger = false;
    private boolean prevLeftBumper = false;
    private boolean prevRightBumper = false;

    @Override
    public void init() {
        elevatorMotor = hardwareMap.get(DcMotorEx.class, "elevatorMotor");

        pollenShooterMotor = hardwareMap.get(DcMotorEx.class, "pollenShooterMotor");
        pollenTriggerServo = hardwareMap.get(Servo.class, "pollenTriggerServo");

        nectarShooterMotor = hardwareMap.get(DcMotorEx.class, "nectarShooterMotor");
        nectarTriggerServo = hardwareMap.get(Servo.class, "nectarTriggerServo");

        shooterAngleServo = hardwareMap.get(Servo.class, "shooterAngleServo");
        led0 = hardwareMap.get(Servo.class,"led0");

        // Set Direction & Behavior
        pollenShooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        pollenShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        nectarShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        nectarShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Reset Encoder & PIDF
        pollenShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        pollenShooterMotor.setVelocityPIDFCoefficients(pkP, pkI, pkD, pkF);
        pollenShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        nectarShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        nectarShooterMotor.setVelocityPIDFCoefficients(nkP, nkI, nkD, nkF);
        nectarShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Initial Servo Positions
        pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
        nectarTriggerServo.setPosition(NECTAR_SERVO_HOLD);
        shooterAngleServo.setPosition(shooterAnglePos);

        led0.setPosition(LED_OFF);
    }

    @Override
    public void init_loop() {
        boolean dpadUpPressed = gamepad1.dpad_up && !prevDpadUp;
        boolean dpadDownPressed = gamepad1.dpad_down && !prevDpadDown;
        boolean dpadLeftPressed = gamepad1.dpad_left && !prevDpadLeft;
        boolean dpadRightPressed = gamepad1.dpad_right && !prevDpadRight;
        boolean leftBumperPressed = gamepad1.left_bumper && !prevLeftBumper;
        boolean rightBumperPressed = gamepad1.right_bumper && !prevRightBumper;
        boolean leftTriggerPressed = gamepad1.left_trigger_pressed && !prevLeftTrigger;

        if (rightBumperPressed) {
            selectedIncrement += 1;
            if (selectedIncrement > 3) {
                selectedIncrement = 0;
            }
        }
        if (leftBumperPressed) {
            selectedIncrement -= 1;
            if (selectedIncrement < 0) {
                selectedIncrement = 3;
            }
        }
        if (dpadLeftPressed) {
            rpmIncrement -= INCREMENT_STEP;
        }
        if (dpadRightPressed) {
            rpmIncrement += INCREMENT_STEP;
        }
        telemetry.addData("RPM Increment", rpmIncrement);

        switch (selectedIncrement) {
            case 0:
                telemetry.addData("Selected", "Pollen Shooter Motor");
                if (dpadUpPressed) {
                    pollenTargetRPM = Range.clip(pollenTargetRPM + rpmIncrement, 0.0, MAX_RPM);
                }
                if (dpadDownPressed) {
                    pollenTargetRPM = Range.clip(pollenTargetRPM - rpmIncrement, 0.0, MAX_RPM);
                }
                break;
            case 1:
                telemetry.addData("Selected", "Nectar Shooter Motor");
                if (dpadUpPressed) {
                    nectarTargetRPM = Range.clip(nectarTargetRPM + rpmIncrement, 0.0, MAX_RPM);
                }
                if (dpadDownPressed) {
                    nectarTargetRPM = Range.clip(nectarTargetRPM - rpmIncrement, 0.0, MAX_RPM);
                }
                break;
            case 2:
                telemetry.addData("Selected", "Shooter Angle Servo");
                if (dpadUpPressed) {
                    shooterAnglePos = Range.clip(shooterAnglePos + ANGLE_STEP, ANGLE_SERVO_MIN, ANGLE_SERVO_MAX);
                }
                if (dpadDownPressed) {
                    shooterAnglePos = Range.clip(shooterAnglePos - ANGLE_STEP, ANGLE_SERVO_MIN, ANGLE_SERVO_MAX);
                }
                break;
            case 3:
                telemetry.addData("Selected", "Elevator Motor");
                if (dpadUpPressed) {
                    elevatorPower = Range.clip(elevatorPower + ANGLE_STEP, 0.0, 1.0);
                }
                if (dpadDownPressed) {
                    elevatorPower = Range.clip(elevatorPower - ANGLE_STEP, 0.0, 1.0);
                }
                break;
        }
        boolean prevDpadUp = gamepad1.dpad_up;
        boolean prevDpadDown = gamepad1.dpad_down;
        boolean prevDpadLeft = gamepad1.dpad_left;
        boolean prevDpadRight = gamepad1.dpad_right;
        boolean prevLeftBumper = gamepad1.left_bumper;
        boolean prevRightBumper = gamepad1.right_bumper;
        boolean prevLeftTrigger = gamepad1.left_trigger_pressed;
    }

    @Override
    public void loop() {
        boolean dpadUpPressed = gamepad1.dpad_up && !prevDpadUp;
        boolean dpadDownPressed = gamepad1.dpad_down && !prevDpadDown;
        boolean dpadLeftPressed = gamepad1.dpad_left && !prevDpadLeft;
        boolean dpadRightPressed = gamepad1.dpad_right && !prevDpadRight;
        boolean leftBumperPressed = gamepad1.left_bumper && !prevLeftBumper;
        boolean rightBumperPressed = gamepad1.right_bumper && !prevRightBumper;
        boolean leftTriggerPressed = gamepad1.left_trigger_pressed && !prevLeftTrigger;

        boolean prevDpadUp = gamepad1.dpad_up;
        boolean prevDpadDown = gamepad1.dpad_down;
        boolean prevDpadLeft = gamepad1.dpad_left;
        boolean prevDpadRight = gamepad1.dpad_right;
        boolean prevLeftBumper = gamepad1.left_bumper;
        boolean prevRightBumper = gamepad1.right_bumper;
        boolean prevLeftTrigger = gamepad1.left_trigger_pressed;
    }
}
