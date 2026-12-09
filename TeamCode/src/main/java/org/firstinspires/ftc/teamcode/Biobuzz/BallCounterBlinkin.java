package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.SwitchableLight;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import android.graphics.Color;

@TeleOp(name = "BallCounterBlinkin", group = "Tests")
@Disabled
public class BallCounterBlinkin extends LinearOpMode {

    // Hardware declarations
    private NormalizedColorSensor colorSensor;
    private DistanceSensor distanceSensor;
    private RevBlinkinLedDriver[] blinkins = new RevBlinkinLedDriver[4];

    // Touch Sensors
    private DigitalChannel nectarTouchSensor;
    private DigitalChannel pollenTouchSensor;

    // Count tracking variables
    private int nectarCount = 0;
    private int pollenCount = 0;

    // Toggle States (false = Count Up Mode, true = Count Down Mode)
    private boolean nectarCountDownMode = false;
    private boolean pollenCountDownMode = false;

    // Logic tracking variables
    private boolean ballDetectedInSensor = false;
    private RevBlinkinLedDriver.BlinkinPattern pendingPattern = RevBlinkinLedDriver.BlinkinPattern.BLACK;

    // Array to track the current active pattern on each of the 4 drivers
    private RevBlinkinLedDriver.BlinkinPattern[] currentPatterns = new RevBlinkinLedDriver.BlinkinPattern[4];

    // Edge detection states for Touch Sensors (REV Touch Sensor reads FALSE when pressed)
    private boolean nectarSensorPressedPrev = false;
    private boolean pollenSensorPressedPrev = false;

    // Thresholds
    private static final double DETECTION_DISTANCE_MM = 20.0;
    private static final double RELEASE_DISTANCE_MM = 45.0;

    @Override
    public void runOpMode() {
        // Initialize Hardware
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "sensorcolordistance");
        distanceSensor = hardwareMap.get(DistanceSensor.class, "sensorcolordistance");

        // Map Touch Sensors
        nectarTouchSensor = hardwareMap.get(DigitalChannel.class, "nectar_touch");
        pollenTouchSensor = hardwareMap.get(DigitalChannel.class, "pollen_touch");

        // Configure digital channels as INPUT
        nectarTouchSensor.setMode(DigitalChannel.Mode.INPUT);
        pollenTouchSensor.setMode(DigitalChannel.Mode.INPUT);

        // Explicitly turn on the color sensor LED
        if (colorSensor instanceof SwitchableLight) {
            ((SwitchableLight) colorSensor).enableLight(true);
        }

        colorSensor.setGain(2.0f);

        for (int i = 0; i < 4; i++) {
            blinkins[i] = hardwareMap.get(RevBlinkinLedDriver.class, "blinkin" + i);
            blinkins[i].setPattern(RevBlinkinLedDriver.BlinkinPattern.BLACK);
            currentPatterns[i] = RevBlinkinLedDriver.BlinkinPattern.BLACK; // Initialize tracking array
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

            // Helper: Find out how many patterns are currently occupied (not BLACK)
            int activeBallCount = 0;
            for (int i = 0; i < 4; i++) {
                if (currentPatterns[i] != RevBlinkinLedDriver.BlinkinPattern.BLACK) {
                    activeBallCount++;
                }
            }

            // STEP 1: ARRIVAL DETECTION & PATTERN CONFIGURATION
            // Only detect a new ball if we actually have room for it (less than 4 items currently tracked)
            if (currentDistance > 2.0 && currentDistance < DETECTION_DISTANCE_MM) {
                if (!ballDetectedInSensor && activeBallCount < 4) {
                    ballDetectedInSensor = true;
                }

                if (ballDetectedInSensor) {
                    if (hue >= 90 && hue <= 140) {
                        pendingPattern = RevBlinkinLedDriver.BlinkinPattern.YELLOW; // Pollen
                    } else if (hue <= 60 || hue >= 340) {
                        pendingPattern = RevBlinkinLedDriver.BlinkinPattern.RED;    // Nectar
                    } else if (hue >= 210 && hue <= 240) {
                        pendingPattern = RevBlinkinLedDriver.BlinkinPattern.BLUE;   // Nectar
                    } else {
                        pendingPattern = RevBlinkinLedDriver.BlinkinPattern.WHITE;
                    }
                }
            }

            // STEP 2: RELEASE DETECTION & DYNAMIC COUNTING (UP OR DOWN)
            else if (currentDistance >= RELEASE_DISTANCE_MM) {
                if (ballDetectedInSensor) {

                    // NEW: Dynamically find the FIRST available slot that is BLACK
                    int targetSlot = -1;
                    for (int i = 0; i < 4; i++) {
                        if (currentPatterns[i] == RevBlinkinLedDriver.BlinkinPattern.BLACK) {
                            targetSlot = i;
                            break; // Found our empty slot, stop looking
                        }
                    }

                    // If an empty slot was found, assign the new pattern to it
                    if (targetSlot != -1) {
                        blinkins[targetSlot].setPattern(pendingPattern);
                        currentPatterns[targetSlot] = pendingPattern; // Track what pattern was assigned

                        // Dynamic Counting logic based on current Toggle Mode
                        if (pendingPattern == RevBlinkinLedDriver.BlinkinPattern.RED ||
                                pendingPattern == RevBlinkinLedDriver.BlinkinPattern.BLUE) {

                            if (nectarCountDownMode) {
                                if (nectarCount > 0) nectarCount--;
                            } else {
                                nectarCount++;
                            }

                        } else if (pendingPattern == RevBlinkinLedDriver.BlinkinPattern.YELLOW) {

                            if (pollenCountDownMode) {
                                if (pollenCount > 0) pollenCount--;
                            } else {
                                pollenCount++;
                            }
                        }
                    }

                    // Reset tracking states for the next element
                    ballDetectedInSensor = false;
                    pendingPattern = RevBlinkinLedDriver.BlinkinPattern.BLACK;
                }
            }

            // STEP 3: CONCURRENT TOUCH SENSOR PROCESSING (TOGGLE CONDITION)
            boolean nectarSensorPressedCurr = !nectarTouchSensor.getState();
            boolean pollenSensorPressedCurr = !pollenTouchSensor.getState();

            // Nectar Sensor Edge Trigger
            if (nectarSensorPressedCurr && !nectarSensorPressedPrev) {
                nectarCountDownMode = !nectarCountDownMode; // Toggle reading mode

                // Loops through modules; only changes the FIRST red or blue pattern it finds
                for (int i = 0; i < 4; i++) {
                    if (currentPatterns[i] == RevBlinkinLedDriver.BlinkinPattern.RED ||
                            currentPatterns[i] == RevBlinkinLedDriver.BlinkinPattern.BLUE) {

                        blinkins[i].setPattern(RevBlinkinLedDriver.BlinkinPattern.BLACK);
                        currentPatterns[i] = RevBlinkinLedDriver.BlinkinPattern.BLACK; // Free up this slot!
                        break; // Stop looking after changing exactly one pattern
                    }
                }
            }
            nectarSensorPressedPrev = nectarSensorPressedCurr;

            // Pollen Sensor Edge Trigger
            if (pollenSensorPressedCurr && !pollenSensorPressedPrev) {
                pollenCountDownMode = !pollenCountDownMode; // Toggle reading mode
                if (pollenCount > 0) pollenCount--;        // Counts down pollen on press

                // Loops through modules; only changes the FIRST yellow pattern it finds
                for (int i = 0; i < 4; i++) {
                    if (currentPatterns[i] == RevBlinkinLedDriver.BlinkinPattern.YELLOW) {

                        blinkins[i].setPattern(RevBlinkinLedDriver.BlinkinPattern.BLACK);
                        currentPatterns[i] = RevBlinkinLedDriver.BlinkinPattern.BLACK; // Free up this slot!
                        break; // Stop looking after changing exactly one pattern
                    }
                }
            }
            pollenSensorPressedPrev = pollenSensorPressedCurr;

            // Telemetry Outputs
            telemetry.addData("Active Items on Robot", activeBallCount);
            telemetry.addData("Current Ball Color", pendingPattern);
            telemetry.addData("Sensor Distance (mm)", "%.2f", currentDistance);
            telemetry.addData("Ball Staged in Sensor?", ballDetectedInSensor);
            telemetry.addData("Hue", "%.0f", hue);

            // Real-Time Inventory Trackers & Mode Displays
            telemetry.addData("Nectar Count Total", nectarCount);
            telemetry.addData("Pollen Count Total", pollenCount);
            telemetry.update();
        }
    }
}
