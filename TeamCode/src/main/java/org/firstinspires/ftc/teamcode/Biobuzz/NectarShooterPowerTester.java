package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Nectar Shooter Tester", group = "Tests")
public class NectarShooterPowerTester extends LinearOpMode {

    // Hardware declarations
    private DcMotor nectarShooterMotor;
    private Servo nectarTriggerServo;
    private Servo shooterAngleServo;

    // Trigger servo positions
    private static final double NECTAR_SERVO_HOLD = 0.60;    // Holding nectar back
    private static final double NECTAR_SERVO_RELEASE = 0.36; // Releasing nectar to motor

    // Angle servo limits and step size
    private static final double ANGLE_SERVO_MIN = 0.43;
    private static final double ANGLE_SERVO_MAX = 0.54;
    private static final double ANGLE_STEP = 0.01;
    private double shooterAnglePos = 0.48; // Starting midpoint between 0.43 and 0.54

    // Motor test power and adjustable increment
    private double shooterPower = 0.0;
    private double powerIncrement = 0.01
            ;
    private static final double INCREMENT_STEP = 0.01;

    // Previous loop D-pad states for single-press detection
    private boolean prevDpadUp = false;
    private boolean prevDpadDown = false;
    private boolean prevDpadLeft = false;
    private boolean prevDpadRight = false;

    @Override
    public void runOpMode() {
        // Initialize hardware from the Robot Configuration
        nectarShooterMotor = hardwareMap.get(DcMotor.class, "nectarShooterMotor");
        nectarTriggerServo = hardwareMap.get(Servo.class, "nectarTriggerServo");
        shooterAngleServo = hardwareMap.get(Servo.class, "shooterAngleServo");

        // Set motor direction (change to REVERSE if it spins backwards)
        nectarShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        // Allow shooter wheel to spin down smoothly when power is cut
        nectarShooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Set initial servo positions
        nectarTriggerServo.setPosition(NECTAR_SERVO_HOLD);
        shooterAngleServo.setPosition(shooterAnglePos);

        telemetry.addData("Status", "Initialized. Press Play to test.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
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
                // Keep position strictly between 0.43 and 0.54
                shooterAnglePos = Range.clip(shooterAnglePos, ANGLE_SERVO_MIN, ANGLE_SERVO_MAX);
            }
            // --- 2. SHOOTER MOTOR CONTROLS (D-Pad without 'A') ---
            else {
                // Adjust power increment with D-Pad Left/Right
                if (dpadRightPressed) {
                    powerIncrement += INCREMENT_STEP;
                } else if (dpadLeftPressed) {
                    powerIncrement -= INCREMENT_STEP;
                }
                powerIncrement = Range.clip(powerIncrement, 0.01, 0.50);

                // Adjust motor power with D-Pad Up/Down
                if (dpadUpPressed) {
                    shooterPower += powerIncrement;
                } else if (dpadDownPressed) {
                    shooterPower -= powerIncrement;
                }
                shooterPower = Range.clip(shooterPower, 0.0, 1.0);
            }

            // Quick preset buttons (B, X, Y)
            if (gamepad1.b) {
                shooterPower = 0.75; // 75% speed
            } else if (gamepad1.x) {
                shooterPower = 0.50; // 50% speed
            } else if (gamepad1.y) {
                shooterPower = 0.0;  // Stop motor
            }

            // Apply hardware outputs
            shooterAngleServo.setPosition(shooterAnglePos);
            nectarShooterMotor.setPower(shooterPower);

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

            // --- 4. TELEMETRY ---
            telemetry.addData("Shooter Power", "%.2f (Step: +/- %.2f)", shooterPower, powerIncrement);
            telemetry.addData("Angle Servo Pos", "%.3f [Range: 0.43 - 0.54]", shooterAnglePos);
            telemetry.addData("Trigger Servo", "%s (%.2f)", servoState, nectarTriggerServo.getPosition());
            telemetry.addLine("------------------------------------------------");
            telemetry.addLine("Power: D-Pad Up/Down | Step Size: D-Pad Left/Right");
            telemetry.addLine("Angle: Hold A + D-Pad Up/Down");
            telemetry.addLine("Presets: B=75%, X=50%, Y=Stop | RT=Release");
            telemetry.update();
        }
    }
}
