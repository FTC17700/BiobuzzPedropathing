package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.SwitchableLight;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import android.graphics.Color;

@TeleOp(name = "BallCounterGoBildaLED", group = "Tests")
public class BallCountLED extends LinearOpMode {

    // goBILDA PWM LED Position Constants (0.0 to 1.0 maps to 500us - 2500us)
    private static final double LED_OFF    = 0.000; // 500us (Off / Black)
    private static final double LED_RED    = 0.29;//.277; // ~1055us (Solid Red)
    private static final double LED_YELLOW = 0.360; // ~1220us (Solid Yellow)
    private static final double LED_BLUE   = 0.610; // ~1720us (Solid Blue)
    private static final double LED_WHITE  = 0.950; // ~2400us (Solid White)

    // Trigger Servo Positions (Adjust these values to match your physical mechanism)
    private static final double NECTAR_SERVO_HOLD = 0.60;
    private static final double NECTAR_SERVO_RELEASE   = .36;
    private static final double POLLEN_SERVO_HOLD = 0.50;
    private static final double POLLEN_SERVO_RELEASE   = .62;

    private static final double SHOOTER_SERVO_ANGLE_START = .485;

    // Hardware declarations
    private NormalizedColorSensor colorSensor;
    private DistanceSensor distanceSensor;
    private Servo[] leds = new Servo[4];

    // Servos
    private Servo nectarTriggerServo;
    private Servo pollenTriggerServo;
    private Servo shooterAngleServo;

    // Count tracking variables
    private int nectarCount = 0;
    private int pollenCount = 0;

    // Toggle States (false = Count Up / HOLD, true = Count Down / RELEASE)
    private boolean nectarCountDownMode = false;
    private boolean pollenCountDownMode = false;

    // Logic tracking variables
    private boolean ballDetectedInSensor = false;
    private double pendingColor = LED_OFF;

    // Array to track the current active color value on each of the 4 LEDs
    private double[] currentColors = new double[4];

    // Edge detection states
    private boolean nectarTriggerPressedPrev = false;
    private boolean pollenTriggerPressedPrev = false;

    // Thresholds
    private static final double DETECTION_DISTANCE_MM = 20.0;
    private static final double RELEASE_DISTANCE_MM = 60.0;
    private static final double TRIGGER_THRESHOLD = 0.5;

    @Override
    public void runOpMode() {
        // Initialize Sensors
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "sensorcolordistance");
        distanceSensor = hardwareMap.get(DistanceSensor.class, "sensorcolordistance");

        // Map Trigger Servos
        nectarTriggerServo = hardwareMap.get(Servo.class, "nectarTriggerServo");
        pollenTriggerServo = hardwareMap.get(Servo.class, "pollenTriggerServo");
        shooterAngleServo = hardwareMap.get(Servo.class,"shooterAngleServo");

        // Set initial HOLD positions
        nectarTriggerServo.setPosition(NECTAR_SERVO_HOLD);
        pollenTriggerServo.setPosition(POLLEN_SERVO_HOLD);
        shooterAngleServo.setPosition(SHOOTER_SERVO_ANGLE_START);


        // Explicitly turn on the color sensor LED
        if (colorSensor instanceof SwitchableLight) {
            ((SwitchableLight) colorSensor).enableLight(true);
        }

        colorSensor.setGain(2.0f);

        // Initialize goBILDA PWM LEDs as Servos
        for (int i = 0; i < 4; i++) {
            leds[i] = hardwareMap.get(Servo.class, "led" + i);
            leds[i].setPosition(LED_OFF);
            currentColors[i] = LED_OFF;
        }

        telemetry.addData("Status", "Initialized. Ready!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Cache values once per loop
            double currentDistance = distanceSensor.getDistance(DistanceUnit.MM);
            NormalizedRGBA colors = colorSensor.getNormalizedColors();

            float[] hsv = new float[3];
            Color.RGBToHSV(
                    (int) (colors.red * 255),
                    (int) (colors.green * 255),
                    (int) (colors.blue * 255),
                    hsv
            );
            float hue = hsv[0];

            // Helper: Find out how many slots are currently occupied (not LED_OFF)
            int activeBallCount = 0;
            for (int i = 0; i < 4; i++) {
                if (currentColors[i] != LED_OFF) {
                    activeBallCount++;
                }
            }

            // STEP 1: ARRIVAL DETECTION & COLOR CONFIGURATION
            if (currentDistance > 2.0 && currentDistance < DETECTION_DISTANCE_MM) {
                if (!ballDetectedInSensor && activeBallCount < 4) {
                    ballDetectedInSensor = true;
                }

                if (ballDetectedInSensor) {
                    if (hue >= 90 && hue <= 140) {
                        pendingColor = LED_YELLOW; // Pollen
                    } else if (hue <= 60 || hue >= 340) {
                        pendingColor = LED_RED;    // Nectar
                    } else if (hue >= 210 && hue <= 240) {
                        pendingColor = LED_BLUE;   // Nectar
                    } else {
                        pendingColor = LED_WHITE;
                    }
                }
            }

            // STEP 2: RELEASE DETECTION & DYNAMIC COUNTING (UP OR DOWN)
            else if (currentDistance >= RELEASE_DISTANCE_MM) {
                if (ballDetectedInSensor) {

                    // Dynamically find the FIRST available slot that is LED_OFF
                    int targetSlot = -1;
                    for (int i = 0; i < 4; i++) {
                        if (currentColors[i] == LED_OFF) {
                            targetSlot = i;
                            break;
                        }
                    }

                    // If an empty slot was found, assign the new color to it
                    if (targetSlot != -1) {
                        leds[targetSlot].setPosition(pendingColor);
                        currentColors[targetSlot] = pendingColor;

                        // Dynamic Counting logic based on current Toggle Mode
                        if (pendingColor == LED_RED || pendingColor == LED_BLUE) {
                            if (nectarCountDownMode) {
                                if (nectarCount > 0) nectarCount--;
                            } else {
                                nectarCount++;
                            }
                        } else if (pendingColor == LED_YELLOW || pendingColor ==LED_WHITE) {
                            if (pollenCountDownMode) {
                                if (pollenCount > 0) pollenCount--;
                            } else {
                                pollenCount++;
                            }
                        }
                    }

                    // Reset tracking states for the next element
                    ballDetectedInSensor = false;
                    pendingColor = LED_OFF;
                }
            }

            // STEP 3: CONCURRENT TRIGGER SERVO PROCESSING
            // Right Trigger = Nectar, Left Trigger = Pollen (change to gamepad2 if needed)
            boolean nectarTriggerPressedCurr = gamepad1.right_trigger > TRIGGER_THRESHOLD;
            boolean pollenTriggerPressedCurr = gamepad1.left_trigger > TRIGGER_THRESHOLD;




            if (nectarTriggerPressedCurr && !nectarTriggerPressedPrev) {
                // Nectar Trigger Edge Detection
                nectarCountDownMode = !nectarCountDownMode;

                // Move nectarTriggerServo between RELEASE and HOLD positions
                nectarTriggerServo.setPosition(nectarCountDownMode ? NECTAR_SERVO_RELEASE : NECTAR_SERVO_HOLD);

                // Clear the FIRST red or blue LED found
                for (int i = 0; i < 4; i++) {
                    if (currentColors[i] == LED_RED || currentColors[i] == LED_BLUE) {
                        leds[i].setPosition(LED_OFF);
                        currentColors[i] = LED_OFF;
                        break;
                    }
                }
            }

            // Pollen Trigger Edge Detection
            if (pollenTriggerPressedCurr && !pollenTriggerPressedPrev) {
                pollenCountDownMode = !pollenCountDownMode;

                // Move pollenTriggerServo between RELEASE and HOLD positions
                pollenTriggerServo.setPosition(pollenCountDownMode ? POLLEN_SERVO_RELEASE : POLLEN_SERVO_HOLD);

                // Clear the FIRST yellow LED found
                for (int i = 0; i < 4; i++) {
                    if (currentColors[i] == LED_YELLOW) {
                        leds[i].setPosition(LED_OFF);
                        currentColors[i] = LED_OFF;
                        break;
                    }
                }
            }

            // Update previous edge states
            nectarTriggerPressedPrev = nectarTriggerPressedCurr;
            pollenTriggerPressedPrev = pollenTriggerPressedCurr;

            // Telemetry
            telemetry.addData("Nectar Count", nectarCount + (nectarCountDownMode ? " (DOWN / RELEASE)" : " (UP / HOLD)"));
            telemetry.addData("Pollen Count", pollenCount + (pollenCountDownMode ? " (DOWN / RELEASE)" : " (UP / HOLD)"));
            telemetry.addData("Active Slots", activeBallCount + " / 4");

            //telemetry.addData("Active Items on Robot", activeBallCount);
            telemetry.addData("Current Ball Color", currentColors );
            telemetry.addData("Sensor Distance (mm)", "%.2f", currentDistance);
            telemetry.addData("Ball Staged in Sensor?", ballDetectedInSensor);
            telemetry.addData("Hue", "%.0f", hue);


            telemetry.update();
        }
    }
}

