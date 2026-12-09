package org.firstinspires.ftc.teamcode.Vikings.Biobuzz.Tests;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "April Tag Cluster Detector", group = "Tests")
public class AprilTagDetectionTester extends LinearOpMode {

    private static final double MIN_CLUSTER_FOUND_PERCENT = 50.0;
    private static final double CAMERA_OPEN_TIMEOUT_SEC = 3.0;

    public enum Alliance {
        RED("R"),
        BLUE("B");

        public final String prefix;
        Alliance(String prefix) {
            this.prefix = prefix;
        }
    }

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;
    private Alliance targetAlliance = Alliance.RED;

    @Override
    public void runOpMode() {
        try {
            initAprilTag();

            ElapsedTime initTimer = new ElapsedTime();

            // Wait up to 3 seconds for the camera to open and start streaming
            while (opModeInInit()
                    && visionPortal != null
                    && visionPortal.getCameraState() != VisionPortal.CameraState.STREAMING
                    && initTimer.seconds() < CAMERA_OPEN_TIMEOUT_SEC) {

                telemetry.addData("Camera State", visionPortal.getCameraState());
                telemetry.addLine("Waiting for camera to start streaming...");
                telemetry.update();
                sleep(20);
            }

            // Run camera detection AND allow alliance selection during Init
            while (opModeInInit()) {
                if (gamepad1.x) {
                    targetAlliance = Alliance.BLUE;
                } else if (gamepad1.b) {
                    targetAlliance = Alliance.RED;
                }

                if (visionPortal != null && visionPortal.getCameraState() == VisionPortal.CameraState.STREAMING) {
                    telemetry.addData("Camera State", "STREAMING");
                    telemetry.addData("Select Alliance", "Press X for BLUE, B for RED");
                    updateDetectionTelemetry();
                } else {
                    telemetry.addData("Camera Error", visionPortal != null ? visionPortal.getCameraState() : "NULL");
                    telemetry.addLine("Check USB cable and 'Webcam 1' config name!");
                }

                telemetry.update();
                sleep(20);
            }

            while (opModeIsActive()) {
                if (visionPortal != null && visionPortal.getCameraState() == VisionPortal.CameraState.STREAMING) {
                    telemetry.addData("Camera State", "STREAMING");
                    updateDetectionTelemetry();
                } else {
                    telemetry.addData("Camera Error", visionPortal != null ? visionPortal.getCameraState() : "NULL");
                }

                telemetry.update();
                sleep(20);
            }
        } finally {
            safeCloseVisionPortal();
        }
    }

    private void initAprilTag() {
        telemetry.addData("Init Step", "1/3 Finding Webcam 1 in hardwareMap...");
        telemetry.update();

        WebcamName webcam = hardwareMap.get(WebcamName.class, "Webcam 1");

        telemetry.addData("Init Step", "2/3 Building AprilTagProcessor...");
        telemetry.update();

        aprilTag = new AprilTagProcessor.Builder()
                .setDrawAxes(true)
                .setDrawTagOutline(true)
                .build();

        telemetry.addData("Init Step", "3/3 Building VisionPortal (640x480)...");
        telemetry.update();

        // Explicitly setting 640x480 prevents resolution negotiation hangs on several webcams
        visionPortal = new VisionPortal.Builder()
                .setCamera(webcam)
                .setCameraResolution(new Size(640, 480))
                .addProcessor(aprilTag)
                .enableLiveView(true)
                .build();
    }

    private void safeCloseVisionPortal() {
        if (visionPortal != null) {
            final VisionPortal portalToClose = visionPortal;
            visionPortal = null;
            Thread closeThread = new Thread(portalToClose::close);
            closeThread.setDaemon(true);
            closeThread.start();
        }
    }

    private void updateDetectionTelemetry() {
        List<AprilTagDetection> allDetections = aprilTag.getDetections();
        AprilTagClusterDetection validCell = findTargetAllianceCell(allDetections, targetAlliance);

        telemetry.addData("Target Alliance", targetAlliance.name());
        telemetry.addData("Min Cluster Threshold", String.format("%.0f%%", MIN_CLUSTER_FOUND_PERCENT));
        telemetry.addData("Total Targets Seen", allDetections.size());

        if (validCell != null) {
            telemetry.addLine(String.format("\n==== Scorable Target: %s ====",
                    validCell.metadata.name));
            telemetry.addLine(String.format("Cluster Found: %.0f%%",
                    validCell.percentClusterFound));
            telemetry.addLine(String.format("XYZ (in):   %6.1f, %6.1f, %6.1f",
                    validCell.ftcPose.x, validCell.ftcPose.y, validCell.ftcPose.z));
            telemetry.addLine(String.format("PRY (deg):  %6.1f, %6.1f, %6.1f",
                    validCell.ftcPose.pitch, validCell.ftcPose.roll, validCell.ftcPose.yaw));
            telemetry.addLine(String.format("RBE:        %6.1f in, %6.1f deg, %6.1f deg",
                    validCell.ftcPose.range, validCell.ftcPose.bearing, validCell.ftcPose.elevation));
        } else {
            telemetry.addLine(String.format("\nNo scorable %s CELL >= %.0f%% detected.",
                    targetAlliance.name(), MIN_CLUSTER_FOUND_PERCENT));
        }
    }

    private AprilTagClusterDetection findTargetAllianceCell(List<AprilTagDetection> detections, Alliance alliance) {
        AprilTagClusterDetection bestTarget = null;
        double closestRange = Double.MAX_VALUE;

        for (AprilTagDetection detection : detections) {
            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;

                boolean matchesAlliance = cluster.metadata.name.startsWith(alliance.prefix);
                boolean isRightSideUp = Math.abs(cluster.ftcPose.roll) < 90.0;
                boolean meetsThreshold = cluster.percentClusterFound >= MIN_CLUSTER_FOUND_PERCENT;

                if (matchesAlliance && isRightSideUp && meetsThreshold) {
                    if (cluster.ftcPose.range < closestRange) {
                        closestRange = cluster.ftcPose.range;
                        bestTarget = cluster;
                    }
                }
            }
        }
        return bestTarget;
    }
}


