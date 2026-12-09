package org.firstinspires.ftc.teamcode.Vikings.Biobuzz.HiveVision;

import android.util.Size;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;

import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.GainControl;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.mechanisms.vision.AprilTagConfig;
import org.firstinspires.ftc.teamcode.mechanisms.vision.AprilTagTargeting;
import org.firstinspires.ftc.teamcode.mechanisms.vision.LimelightBridge;
import org.firstinspires.ftc.teamcode.mechanisms.vision.MjpegFrameGrabber;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMemberMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AprilTag detection with a live tuning dashboard, for a USB webcam or a
 * Limelight 3A.
 *
 * <p>
 * Open the address printed in the Driver Station telemetry from a laptop on the
 * robot's network, or use {@code adb reverse tcp:8080 tcp:8080} over USB. The
 * dashboard serves detections as JSON and changes exposure, gain, decimation,
 * pose solver, resolution and the targeting rules without a redeploy. If port
 * 8080 is taken, the next free port is used.
 *
 * <p>
 * Requires FTC SDK 12.0 or newer (AprilTag clusters).
 */
@TeleOp(name = "AprilTag Dashboard", group = "Vision")
public class AprilTagDashboardOpMode extends OpMode implements AprilTagDashboardServer.Backend {

    private AprilTagConfig config;
    private AprilTagProcessor aprilTag;
    private MjpegFrameGrabber frameGrabber;
    private VisionPortal portal;
    /**
     * Non-null while the Limelight is the source. It is polled directly, with no
     * VisionPortal.
     */
    private Limelight3A limelight;
    private String lastCameraMode = AprilTagConfig.MODE_WEBCAM;
    private int lastPollHzApplied = -1;
    /**
     * Pipeline slot last sent to the Limelight, or MIN_VALUE if none has been sent
     * yet.
     */
    private int lastPipelineApplied = Integer.MIN_VALUE;
    /**
     * Limits pipeline corrections to one a second, so a camera that keeps drifting
     * off its pipeline does not cost an HTTP call every loop.
     */
    private long lastPipelineSwitchNanos;
    private static final long PIPELINE_RETRY_NANOS = 1_000_000_000L;
    /**
     * Telemetry is cleared on every update, so this line is re-added each loop
     * instead of printed once in init().
     */
    private String dashboardLine = "";
    private AprilTagDashboardServer server;
    private List<AprilTagDetection> latestDetections = java.util.Collections.emptyList();

    private volatile String latestState = "{\"camState\":\"INIT\",\"detections\":[],\"config\":null}";
    private volatile String lastError = "";
    /** Outcome of the last "push tag size" press, shown on the dashboard. */
    private volatile String llSync = "";
    /**
     * Latest Limelight result. The active pipeline shown on the dashboard is read
     * from it.
     */
    private LLResult lastLLResult;

    private long loopMs;
    private long lastLoopNanos;
    private int lastResolution = -1;
    private String lastCameraName = "";
    private boolean lastLiveView = true;
    private boolean pendingCameraApply = true;
    private long lastExposureApplied = Long.MIN_VALUE;
    private int lastGainApplied = Integer.MIN_VALUE;
    private long cachedExpMin = 0;
    private long cachedExpMax = 0;
    private int cachedGainMin = 0;
    private int cachedGainMax = 0;
    private boolean cameraControlsProbed = false;

    @Override
    public void init() {
        config = createConfig();
        lastCameraMode = config.cameraMode;
        if (config.isLimelight()) {
            startLimelight();
        } else {
            aprilTag = createProcessor();
            rebuildPortal();
        }

        try {
            server = new AprilTagDashboardServer(this);
            String where = "Dashboard: http://" + AprilTagDashboardServer.firstLanIp()
                    + ":" + server.port();
            if (server.port() != AprilTagDashboardServer.PORT) {
                where += "  (port " + AprilTagDashboardServer.PORT + " was taken - on a Control Hub"
                        + " that is OnBot Java)";
            }
            dashboardLine = where;
            telemetry.addLine(where);
        } catch (IOException e) {
            lastError = "dashboard server failed: " + e;
            telemetry.addLine(lastError);
        }
        // The portal is built before the server exists, so the grabber is pointed at it
        // here.
        if (frameGrabber != null) {
            frameGrabber.setServer(server);
        }
    }

    @Override
    public void init_loop() {
        if (!dashboardLine.isEmpty()) {
            telemetry.addLine(dashboardLine);
        }
        try {
            latestState = buildStateJson();
        } catch (Throwable e) {
            lastError = describeFailure("state", e);
        }
    }

    @Override
    public void loop() {
        try {
            loopOnce();
        } catch (Throwable e) {
            // Throwable, not Exception: a mismatched SDK surfaces as NoClassDefFoundError,
            // and a webcam
            // that drops mid-stream or a control it refuses must not end the OpMode either.
            lastError = describeFailure("loop", e);
        }
    }

    /**
     * Formats a failure for the dashboard, e.g. "loop:
     * java.lang.NoClassDefFoundError: ... &lt;- AprilTagTargeting.isScorable:31".
     * An Error often has no message, so the throw site is what identifies the
     * fault.
     */
    private static String describeFailure(String where, Throwable e) {
        StringBuilder sb = new StringBuilder(where).append(": ").append(e);
        StackTraceElement[] frames = e.getStackTrace();
        for (int i = 0; frames != null && i < frames.length && i < 3; i++) {
            StackTraceElement f = frames[i];
            sb.append(" <- ").append(shortClass(f.getClassName())).append('.').append(f.getMethodName()).append(
                    ':'
            ).append(f.getLineNumber());
        }
        Throwable cause = e.getCause();
        if (cause != null && cause != e) {
            sb.append(" (caused by ").append(cause).append(')');
        }
        return sb.toString();
    }

    private static String shortClass(String className) {
        if (className == null) {
            return "?";
        }
        int dot = className.lastIndexOf('.');
        return dot < 0 ? className : className.substring(dot + 1);
    }

    private void loopOnce() {
        long now = System.nanoTime();
        if (lastLoopNanos != 0) {
            loopMs = (now - lastLoopNanos) / 1_000_000;
        }
        lastLoopNanos = now;

        if (config.consumeDirty()) {
            applyToVision();
            applyLimelightSettings();
            if (!config.cameraMode.equals(lastCameraMode)) {
                switchSource();
            }
            if (config.consumePushTagSize()) {
                syncTagSizeToLimelight(); // one HTTP round trip, made on the loop thread
            }
        }
        // Camera controls only exist once the stream is running.
        if (pendingCameraApply && portal != null
                && portal.getCameraState() == VisionPortal.CameraState.STREAMING) {
            applyCameraControls();
            pendingCameraApply = false;
        }

        // The Limelight streams on its own, so the live view is pointed at the camera
        // while it is the source.
        updateStreamRelay();

        latestDetections = fetchDetections();
        keepLimelightPipeline();
        if (frameGrabber != null) {
            frameGrabber.setDetections(latestDetections);
        }
        latestState = buildStateJson();

        if (!dashboardLine.isEmpty()) {
            telemetry.addLine(dashboardLine);
        }
        telemetry.addData("cam", camStateText());
        telemetry.addData("fps", currentFps());
        telemetry.addData("loop ms", loopMs);
        telemetry.addData("tags seen", latestDetections.size());
        AprilTagDetection target = null;
        try {
            target = AprilTagTargeting.bestTarget(latestDetections, config);
            if (target != null) {
                telemetry.addLine("TARGET " + describe(target));
                telemetry.addData(
                        "range (in)",
                        String.format(Locale.US, "%.1f", target.ftcPose.range)
                );
                telemetry.addData(
                        "bearing (deg)",
                        String.format(Locale.US, "%.1f", target.ftcPose.bearing)
                );
            } else {
                telemetry.addLine(
                        "no scorable target - "
                                + AprilTagTargeting.noTargetReason(latestDetections, config)
                );
            }
            for (AprilTagDetection d : latestDetections) {
                telemetry.addLine(
                        (AprilTagTargeting.isScorable(d, config) ? "[ok] " : "[  ] ")
                                + describe(d)
                );
            }
        } catch (Throwable e) {
            // A telemetry failure should not end the run.
            lastError = describeFailure("telemetry", e);
            telemetry.addLine("telemetry readout failed - " + e);
        }
        if (!lastError.isEmpty()) {
            telemetry.addLine(lastError);
        }
        if (!llSync.isEmpty()) {
            telemetry.addLine("push tag size: " + llSync);
        }
    }

    /**
     * The only per-loop call that touches the camera stack. Unplugging a USB webcam
     * throws from here, so the failure is recorded and the dashboard keeps serving.
     */
    private List<AprilTagDetection> fetchDetections() {
        try {
            if (config.isLimelight()) {
                lastLLResult = limelight == null ? null : limelight.getLatestResult();
                return LimelightBridge.toDetections(lastLLResult, config);
            }
            lastLLResult = null;
            return aprilTag == null
                    ? java.util.Collections.emptyList()
                    : new java.util.ArrayList<>(aprilTag.getDetections());
        } catch (Throwable e) {
            lastError = describeFailure("camera", e);
            return java.util.Collections.emptyList();
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.close();
            server = null;
        }
        if (frameGrabber != null) {
            frameGrabber.setServer(null);
        }
        if (portal != null) {
            portal.close();
            portal = null;
        }
        if (limelight != null) {
            try {
                limelight.stop();
            } catch (Exception ignored) {
            }
            try {
                limelight.close();
            } catch (Exception ignored) {
            }
            limelight = null;
        }
    }

    @Override
    public String snapshotJson() {
        return latestState;
    }

    @Override
    public void applyConfig(String jsonBody) {
        config.applyJson(jsonBody); // applied on the loop thread via consumeDirty()
    }

    /**
     * Starting configuration. Tests override it to start on the Limelight source,
     * which the dashboard cannot select before {@link #init()} has run.
     */
    protected AprilTagConfig createConfig() {
        return new AprilTagConfig();
    }

    /**
     * Separate from {@link #init()} so a JVM test can substitute a stub: {@code
     * easyCreateWithDefaults()} needs OpenCV's native library, which only exists on
     * the robot.
     */
    protected AprilTagProcessor createProcessor() {
        return new AprilTagProcessor.Builder().setTagLibrary(perTagLibrary()).setDrawAxes(false).setDrawCubeProjection(
                false
        ).setDrawTagOutline(false).setDrawTagID(false).build();
    }

    /**
     * The webcam tag library with every field tag registered on its own.
     *
     * <p>
     * SDK 12 folds the four tags of a hive cell into one
     * {@link AprilTagClusterDetection}, which has a pose for the cell and no
     * corners. Registering each member as a plain tag makes the detector report
     * them separately, so the dashboard lists four rows and the live view has
     * corners to box. If the cluster metadata cannot be read, the stock library is
     * used and cells are reported whole.
     */
    static AprilTagLibrary perTagLibrary() {
        AprilTagLibrary gameLibrary = AprilTagGameDatabase.getCurrentGameTagLibrary();
        AprilTagLibrary.Builder builder = new AprilTagLibrary.Builder().setAllowOverwrite(true);
        builder.addTags(gameLibrary);
        try {
            Field members = AprilTagClusterMetadata.class.getDeclaredField("clusterMembers");
            members.setAccessible(true);
            for (AprilTagClusterMetadata cluster : gameLibrary.getAllClusters()) {
                Object list = members.get(cluster);
                if (!(list instanceof List)) {
                    continue;
                }
                int index = 0;
                for (Object member : (List<?>) list) {
                    AprilTagClusterMemberMetadata tag = (AprilTagClusterMemberMetadata) member;
                    index++;
                    // The RED/BLUE prefix is what the alliance rule reads. The size is the real tag
                    // size, so
                    // ranges are correct.
                    builder.addTag(
                            new AprilTagMetadata(
                                    tag.id, cluster.name + " " + index,
                                    tag.tagsize, DistanceUnit.INCH
                            )
                    );
                }
            }
        } catch (Throwable e) {
            // Fall back to the stock library rather than to tags with no pose.
            builder = new AprilTagLibrary.Builder();
            builder.addLibrary(gameLibrary);
        }
        return builder.build();
    }

    protected void rebuildPortal() {
        if (frameGrabber == null) {
            frameGrabber = new MjpegFrameGrabber();
        }
        frameGrabber.setServer(server);
        if (portal != null) {
            try {
                portal.close();
            } catch (Exception ignored) {
            }
        }
        VisionPortal.Builder builder = new VisionPortal.Builder();
        if ("BACK".equalsIgnoreCase(config.cameraName) || "FRONT".equalsIgnoreCase(config.cameraName)) {
            // Built-in device camera, for an RC phone with no USB webcam.
            builder.setCamera(BuiltinCameraDirection.valueOf(config.cameraName.toUpperCase(Locale.US)));
        } else {
            try {
                builder.setCamera(hardwareMap.get(WebcamName.class, config.cameraName));
            } catch (Exception e) {
                lastError = "webcam '" + config.cameraName + "' not found (" + e + "); using BACK camera";
                telemetry.addLine(lastError);
                builder.setCamera(BuiltinCameraDirection.BACK);
            }
        }
        portal = builder.setCameraResolution(
                        new Size(
                                AprilTagConfig.RES_W[config.resolution],
                                AprilTagConfig.RES_H[config.resolution]
                        )
                ).enableLiveView(config.liveView)
                // The grabber goes first so it encodes the original frame, not one the AprilTag
                // processor has already converted in place.
                .addProcessor(frameGrabber).addProcessor(aprilTag).build();

        lastResolution = config.resolution;
        lastCameraName = config.cameraName;
        lastLiveView = config.liveView;
        pendingCameraApply = true;
        lastExposureApplied = Long.MIN_VALUE;
        lastGainApplied = Integer.MIN_VALUE;
        cameraControlsProbed = false;
    }

    private void startLimelight() {
        try {
            limelight = hardwareMap.get(Limelight3A.class, config.limelightName);
            lastPollHzApplied = config.limelightPollHz;
            limelight.setPollRateHz(lastPollHzApplied);
            limelight.start();
            lastPipelineApplied = Integer.MIN_VALUE;
            String where = limelight.getConnectionInfo();
            telemetry.addLine(
                    "Limelight: " + config.limelightName
                            + (where == null || where.isEmpty() ? "" : " @ " + where)
            );
        } catch (Exception e) {
            limelight = null;
            lastError = "limelight '" + config.limelightName + "' not found (" + e + ")";
            telemetry.addLine(lastError);
        }
    }

    /**
     * Settings the Limelight owns (poll rate for now) are pushed from the loop
     * thread.
     */
    private void applyLimelightSettings() {
        if (limelight == null) {
            return;
        }
        if (config.limelightPollHz != lastPollHzApplied) {
            lastPollHzApplied = config.limelightPollHz;
            limelight.setPollRateHz(lastPollHzApplied);
        }
    }

    /**
     * Re-sends the chosen pipeline when the choice changes or the camera reports a
     * different one; a Limelight returns to its default slot after a restart. At
     * most one send per second, and -1 leaves the camera alone.
     */
    private void keepLimelightPipeline() {
        int want = config.limelightPipeline;
        if (limelight == null || !config.isLimelight() || want < 0) {
            return;
        }
        long now = System.nanoTime();
        boolean changed = want != lastPipelineApplied;
        LLResult r = lastLLResult;
        boolean drifted = r != null && r.isValid() && r.getPipelineIndex() != want
                && now - lastPipelineSwitchNanos >= PIPELINE_RETRY_NANOS;
        if (!changed && !drifted) {
            return;
        }
        lastPipelineApplied = want;
        lastPipelineSwitchNanos = now;
        try {
            if (!limelight.pipelineSwitch(want)) {
                lastError = "Limelight refused pipeline " + want;
            }
        } catch (Exception e) {
            lastError = describeFailure("pipeline", e);
        }
    }

    /**
     * The dashboard's "push tag size" button: reads the pipeline file, rewrites
     * only the tag size to match {@code config.tagSizeIn}, and uploads it again.
     * Each refusal is a sentence the dashboard can show. If the file does not give
     * a confident answer, nothing is written.
     */
    protected void syncTagSizeToLimelight() {
        try {
            if (limelight == null || !config.isLimelight()) {
                llSync = "not in Limelight mode";
                return;
            }
            if (!limelight.isConnected()) {
                llSync = "the Limelight is not responding";
                return;
            }
            LLStatus status = limelight.getStatus();
            int slot = status == null ? -1 : status.getPipelineIndex();
            String type = status == null ? null : status.getPipelineType();
            if (slot < 0) {
                llSync = "no pipeline status from the Limelight";
                return;
            }
            if (type != null && !type.isEmpty() && !"pipe_fiducial".equals(type)) {
                llSync = "pipeline " + slot + " is " + type + ", not AprilTag - select an "
                        + "AprilTag pipeline in the Limelight UI first";
                return;
            }
            String base = llRestBase();
            if (base == null) {
                llSync = "no address for the Limelight's REST API";
                return;
            }
            String url = base + "/pipeline-atindex?index=" + slot;
            String json = httpGetJson(url);
            if (json == null) {
                llSync = "no response from " + url;
                return;
            }
            LimelightBridge.PipelinePatch patch = LimelightBridge.patchTagSize(json, config.tagSizeIn);
            if (patch.json == null) {
                llSync = "pipeline " + slot + ": " + patch.message;
                return;
            }
            if (!uploadPipelineJson(patch.json, slot)) {
                llSync = "pipeline " + slot + ": the Limelight rejected the upload";
                return;
            }
            try {
                limelight.reloadPipeline();
            } catch (Exception ignored) {
                // The file is saved either way. The next pipeline load picks it up.
            }
            llSync = "pipeline " + slot + ": " + patch.message + " - uploaded";
        } catch (Exception e) {
            llSync = "sync failed: " + e;
        }
    }

    /**
     * Base URL for REST calls. A host typed on the dashboard wins, for a camera
     * renamed away from limelight.local. Otherwise it is read from the SDK's own
     * field so REST calls reach the same host as the driver connection, falling
     * back to {@code getConnectionInfo()} (for example
     * {@code "usbnic0:172.29.1.1"}) if reflection is denied.
     */
    protected String llRestBase() {
        String host = config == null ? null : config.limelightHost;
        if (host != null && !host.isEmpty()) {
            return "http://" + host + ":5807";
        }
        if (limelight == null) {
            return null;
        }
        try {
            Field f = Limelight3A.class.getDeclaredField("baseUrl");
            f.setAccessible(true);
            Object v = f.get(limelight);
            if (v instanceof String && !((String) v).isEmpty()) {
                return (String) v;
            }
        } catch (Throwable ignored) {
            // fall through to the connection info
        }
        String info = limelightIp();
        if (info == null || info.isEmpty()) {
            return null;
        }
        Matcher ip = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}").matcher(info);
        if (ip.find()) {
            return "http://" + ip.group() + ":5807";
        }
        if (info.indexOf(':') < 0 && info.indexOf('/') < 0) {
            return "http://" + info + ":5807"; // a bare hostname, e.g. limelight.local
        }
        return null;
    }

    /** Split out so tests can stub the network. */
    protected String httpGetJson(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1500);
            if (conn.getResponseCode() != 200) {
                return null;
            }
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream buf = new ByteArrayOutputStream(16 * 1024);
                byte[] chunk = new byte[8192];
                int n;
                while ((n = in.read(chunk)) != -1 && buf.size() < 256 * 1024) {
                    buf.write(chunk, 0, n);
                }
                return new String(buf.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
            }
        } finally {
            conn.disconnect();
        }
    }

    /** Split out so tests can stub the network. */
    protected boolean uploadPipelineJson(String json, int slot) {
        return limelight != null && limelight.uploadPipeline(json, slot);
    }

    /**
     * Teardown and setup both happen on the loop thread, as with the webcam's
     * portal rebuild, so the two sources never run at the same time.
     */
    private void switchSource() {
        String from = lastCameraMode;
        String to = AprilTagConfig.normalizeMode(config.cameraMode);
        config.cameraMode = to;
        lastCameraMode = to;

        if (AprilTagConfig.MODE_LIMELIGHT.equals(to)) {
            if (portal != null) {
                try {
                    portal.close();
                } catch (Exception ignored) {
                }
                portal = null;
            }
            startLimelight();
        } else {
            if (limelight != null) {
                try {
                    limelight.stop();
                } catch (Exception ignored) {
                }
                try {
                    limelight.close();
                } catch (Exception ignored) {
                }
                limelight = null;
            }
            if (aprilTag == null) {
                aprilTag = createProcessor();
            }
            rebuildPortal();
        }
        lastError = "";
        telemetry.addLine("source " + from + " -> " + to);
    }

    private String camStateText() {
        if (config != null && config.isLimelight()) {
            if (limelight == null) {
                return "LIMELIGHT:MISSING";
            }
            if (!limelight.isConnected()) {
                return "LIMELIGHT:OFFLINE";
            }
            long staleMs = limelight.getTimeSinceLastUpdate();
            return staleMs > 2000 ? "LIMELIGHT:STALE" : "LIMELIGHT:OK";
        }
        return portal == null ? "CLOSED" : portal.getCameraState().name();
    }

    private double currentFps() {
        if (config != null && config.isLimelight()) {
            if (limelight == null || !limelight.isConnected()) {
                return 0;
            }
            LLStatus status = limelight.getStatus();
            return status == null ? 0 : status.getFps();
        }
        return portal == null ? 0 : portal.getFps();
    }

    private void applyToVision() {
        if (aprilTag != null) {
            aprilTag.setDecimation(
                    Math.max(
                            AprilTagConfig.DECIMATION_MIN,
                            Math.min(AprilTagConfig.DECIMATION_MAX, config.decimation)
                    )
            );
            try {
                AprilTagProcessor.PoseSolver solver = AprilTagProcessor.PoseSolver.valueOf(config.poseSolver);
                if (solver == AprilTagProcessor.PoseSolver.APRILTAG_BUILTIN) {
                    solver = AprilTagProcessor.PoseSolver.OPENCV_ITERATIVE;
                }
                aprilTag.setPoseSolver(solver);
            } catch (Exception e) {
                lastError = "unknown pose solver: " + config.poseSolver;
                aprilTag.setPoseSolver(AprilTagProcessor.PoseSolver.OPENCV_ITERATIVE);
            }
        }

        if (portal != null
                && (config.resolution != lastResolution || !config.cameraName.equals(lastCameraName))) {
            rebuildPortal(); // resolution / camera changes need a new portal
        }

        if (portal != null && config.liveView != lastLiveView) {
            if (config.liveView) {
                portal.resumeLiveView();
            } else {
                portal.stopLiveView();
            }
            lastLiveView = config.liveView;
        }

        pendingCameraApply = true;
    }

    private void applyCameraControls() {
        if (portal == null) {
            return;
        }
        try {
            applyExposure();
        } catch (Exception e) {
            // Some webcam drivers refuse this mode. Skip it rather than end the run.
            lastError = "exposure: " + e;
            lastExposureApplied = config.exposureUs;
        }
        try {
            applyGain();
        } catch (Exception e) {
            lastError = "gain: " + e;
            lastGainApplied = config.gain;
        }
    }

    private void applyExposure() {
        if (config.exposureUs == lastExposureApplied) {
            return;
        }
        ExposureControl exposure = portal.getCameraControl(ExposureControl.class);
        if (exposure != null && exposure.isExposureSupported()) {
            if (config.exposureUs <= 0) {
                if (exposure.isModeSupported(ExposureControl.Mode.Auto)) {
                    exposure.setMode(ExposureControl.Mode.Auto);
                }
            } else if (exposure.isModeSupported(ExposureControl.Mode.Manual)) {
                exposure.setMode(ExposureControl.Mode.Manual);
                long minUs = exposure.getMinExposure(TimeUnit.MICROSECONDS);
                long maxUs = exposure.getMaxExposure(TimeUnit.MICROSECONDS);
                exposure.setExposure(
                        Math.max(minUs, Math.min(maxUs, config.exposureUs)),
                        TimeUnit.MICROSECONDS
                );
            }
        }
        lastExposureApplied = config.exposureUs;
    }

    private void applyGain() {
        if (config.gain == lastGainApplied) {
            return;
        }
        if (config.gain < 0) {
            lastGainApplied = config.gain; // -1 means leave it alone; nothing to push
            return;
        }
        GainControl gain = portal.getCameraControl(GainControl.class);
        if (gain != null) {
            gain.setGain(Math.max(gain.getMinGain(), Math.min(gain.getMaxGain(), config.gain)));
            lastGainApplied = config.gain;
        }
    }

    private String limelightIp() {
        if (limelight == null) {
            return null;
        }
        try {
            return limelight.getConnectionInfo();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Read from the result the loop already fetched; {@code getStatus()} would be
     * an extra HTTP call.
     */
    private String llPipeText() {
        LLResult r = lastLLResult;
        if (r == null || !r.isValid()) {
            return "";
        }
        String type = r.getPipelineType();
        return r.getPipelineIndex() + "/" + (type == null || type.isEmpty() ? "?" : type);
    }

    private String streamUrl() {
        return "/stream.mjpg";
    }

    /**
     * The Limelight's MJPEG feed on port 5802, which has no pipeline overlay.
     * Derived from the REST address, so a host typed on the dashboard moves the
     * video with it. Empty when there is none.
     */
    protected String llStreamUrl() {
        String rest = llRestBase(); // http://<host>:5807
        if (rest == null) {
            return "";
        }
        int scheme = rest.indexOf("//");
        int port = rest.lastIndexOf(':');
        if (port <= scheme) {
            return "";
        }
        return rest.substring(0, port) + ":5802/";
    }

    /**
     * Webcam frames are published by {@link MjpegFrameGrabber}. The Limelight's
     * feed is relayed by the server, opened once and only while a page is watching.
     */
    private void updateStreamRelay() {
        if (server == null) {
            return;
        }
        server.setRelayUrl(config != null && config.isLimelight() ? llStreamUrl() : "");
    }

    private String buildStateJson() {
        StringBuilder sb = new StringBuilder(4096);
        sb.append('{');
        AprilTagConfig.field(sb, "camState", camStateText()).append(',');
        AprilTagConfig.field(sb, "fps", currentFps(), 1).append(',');
        AprilTagConfig.field(sb, "loopMs", (double) loopMs).append(',');
        AprilTagConfig.field(sb, "ip", AprilTagDashboardServer.firstLanIp()).append(',');
        // Lets the dashboard link to the Limelight's own page (port 5801).
        AprilTagConfig.field(sb, "llIp", limelightIp()).append(',');
        // The "push tag size" button's outcome, and the pipeline the device is running.
        AprilTagConfig.field(sb, "llSync", llSync).append(',');
        AprilTagConfig.field(sb, "llPipe", llPipeText()).append(',');
        AprilTagConfig.field(sb, "error", lastError).append(',');
        // Same origin as the page, so the stream works over wifi and through adb
        // reverse.
        AprilTagConfig.field(sb, "streamUrl", streamUrl()).append(',');

        // Live camera control ranges, so the dashboard sliders can adapt to the webcam.
        // Probed once when streaming starts, to avoid querying the USB camera on every
        // frame.
        if (!cameraControlsProbed && portal != null
                && portal.getCameraState() == VisionPortal.CameraState.STREAMING) {
            try {
                ExposureControl exposure = portal.getCameraControl(ExposureControl.class);
                if (exposure != null && exposure.isExposureSupported()) {
                    cachedExpMin = exposure.getMinExposure(TimeUnit.MICROSECONDS);
                    cachedExpMax = exposure.getMaxExposure(TimeUnit.MICROSECONDS);
                }
            } catch (Exception ignored) {
                // Sliders keep their defaults.
            }
            try {
                GainControl gain = portal.getCameraControl(GainControl.class);
                if (gain != null) {
                    cachedGainMin = gain.getMinGain();
                    cachedGainMax = gain.getMaxGain();
                }
            } catch (Exception ignored) {
                // Sliders keep their defaults.
            }
            cameraControlsProbed = true;
        }
        AprilTagConfig.field(sb, "expMinUs", (double) cachedExpMin).append(',');
        AprilTagConfig.field(sb, "expMaxUs", (double) cachedExpMax).append(',');
        AprilTagConfig.field(sb, "gainMin", (double) cachedGainMin).append(',');
        AprilTagConfig.field(sb, "gainMax", (double) cachedGainMax).append(',');

        sb.append("\"config\":").append(config.toJson()).append(',');

        AprilTagDetection target = null;
        String targetWhy = "";
        try {
            target = AprilTagTargeting.bestTarget(latestDetections, config);
            if (target == null) {
                targetWhy = AprilTagTargeting.noTargetReason(latestDetections, config);
            }
        } catch (Throwable e) {
            // Targeting depends on SDK detection classes. Keep serving the page if they are
            // missing.
            lastError = describeFailure("targeting", e);
            target = null;
            targetWhy = "targeting failed - " + e;
        }
        if (target == null) {
            sb.append("\"target\":null,");
        } else {
            sb.append("\"target\":");
            appendDetection(sb, target);
            sb.append(',');
        }
        AprilTagConfig.field(sb, "targetWhy", targetWhy).append(',');

        // Hive cell tip check (see AprilTagConfig.isTipped). Uses the nearest cell
        // whether or not
        // it is scorable: a tipped cell is one whose tags are not scorable, so limiting
        // this to
        // scorable targets would hide the case it exists to report.
        AprilTagDetection nearest = null;
        for (AprilTagDetection d : latestDetections) {
            if (d.ftcPose != null
                    && (nearest == null || d.ftcPose.range < nearest.ftcPose.range)) {
                nearest = d;
            }
        }
        double hivePitch = nearest == null ? Double.NaN : nearest.ftcPose.pitch;
        boolean isTipped = AprilTagConfig.isTipped(
                hivePitch, config.hiveBaselinePitchDeg,
                config.hiveTippedThresholdDeg
        );
        sb.append("\"hive\":{");
        AprilTagConfig.field(sb, "isTipped", isTipped).append(',');
        AprilTagConfig.field(sb, "pitch", hivePitch, 1).append(',');
        AprilTagConfig.field(sb, "baselinePitchDeg", config.hiveBaselinePitchDeg, 1).append(',');
        AprilTagConfig.field(sb, "thresholdDeg", config.hiveTippedThresholdDeg, 1).append(',');
        AprilTagConfig.field(sb, "visible", nearest != null);
        sb.append("},");

        sb.append("\"detections\":[");
        boolean showUnscorable = config.showUnscorable;
        boolean first = true;
        for (AprilTagDetection d : latestDetections) {
            boolean scorable;
            try {
                scorable = AprilTagTargeting.isScorable(d, config);
            } catch (Throwable e) {
                lastError = describeFailure("scorable", e);
                scorable = false;
            }
            if (!scorable && !showUnscorable) {
                continue;
            }
            if (!first) {
                sb.append(',');
            }
            first = false;
            appendDetection(sb, d);
        }
        sb.append("]}");
        return sb.toString();
    }

    /**
     * A tag that cannot be described (a class missing from the running SDK, say)
     * still gets a valid row, because a broken array would take the page down.
     */
    private void appendDetection(StringBuilder sb, AprilTagDetection d) {
        StringBuilder one = new StringBuilder(256);
        try {
            appendDetectionFields(one, d);
            sb.append(one);
        } catch (Throwable e) {
            lastError = describeFailure("detection", e);
            sb.append("{\"kind\":\"single\",\"name\":null,\"id\":-1,\"meta\":false,").append(
                    "\"scorable\":false,\"percent\":0,\"margin\":0,\"hamming\":0,"
            ).append("\"hasPose\":false,\"range\":null,\"bearing\":null,\"elevation\":null,").append(
                    "\"x\":null,\"y\":null,\"z\":null,\"pitch\":null,\"roll\":null,"
            ).append("\"yaw\":null}");
        }
    }

    private void appendDetectionFields(StringBuilder sb, AprilTagDetection d) {
        boolean cluster = d instanceof AprilTagClusterDetection;
        boolean single = d instanceof AprilTagSingleDetection;
        String name = null;
        int id = -1;
        int percent = 0;
        boolean meta = false;
        float margin = 0;
        int hamming = 0;

        if (cluster) {
            AprilTagClusterDetection c = (AprilTagClusterDetection) d;
            percent = c.percentClusterFound;
            meta = c.metadata != null;
            name = meta ? c.metadata.name : null;
        } else if (single) {
            AprilTagSingleDetection s = (AprilTagSingleDetection) d;
            id = s.id;
            margin = s.decisionMargin;
            hamming = s.hamming;
            meta = s.metadata != null;
            name = meta ? s.metadata.name : null;
        }

        sb.append('{');
        AprilTagConfig.field(sb, "kind", cluster ? true : false).append(',');
        if (name == null) {
            sb.append("\"name\":null,");
        } else {
            AprilTagConfig.field(sb, "name", name).append(',');
        }
        AprilTagConfig.field(sb, "id", (double) id).append(',');
        AprilTagConfig.field(sb, "meta", meta).append(',');
        AprilTagConfig.field(sb, "scorable", AprilTagTargeting.isScorable(d, config)).append(',');
        AprilTagConfig.field(sb, "percent", (double) percent).append(',');
        AprilTagConfig.field(sb, "margin", (double) margin, 1).append(',');
        AprilTagConfig.field(sb, "hamming", (double) hamming).append(',');
        // A detection can have no solved pose (no solver, a failed solve, or a tag the
        // SDK could not
        // localise). Sending nulls keeps the tag on the dashboard instead of throwing
        // from the
        // state builder.
        AprilTagConfig.field(sb, "hasPose", d.ftcPose != null).append(',');
        AprilTagConfig.field(sb, "range", d.ftcPose == null ? Double.NaN : d.ftcPose.range, 1).append(',');
        AprilTagConfig.field(sb, "bearing", d.ftcPose == null ? Double.NaN : d.ftcPose.bearing, 1).append(',');
        AprilTagConfig.field(sb, "elevation", d.ftcPose == null ? Double.NaN : d.ftcPose.elevation, 1).append(',');
        AprilTagConfig.field(sb, "x", d.ftcPose == null ? Double.NaN : d.ftcPose.x, 1).append(',');
        AprilTagConfig.field(sb, "y", d.ftcPose == null ? Double.NaN : d.ftcPose.y, 1).append(',');
        AprilTagConfig.field(sb, "z", d.ftcPose == null ? Double.NaN : d.ftcPose.z, 1).append(',');
        AprilTagConfig.field(sb, "pitch", d.ftcPose == null ? Double.NaN : d.ftcPose.pitch, 1).append(',');
        AprilTagConfig.field(sb, "roll", d.ftcPose == null ? Double.NaN : d.ftcPose.roll, 1).append(',');
        AprilTagConfig.field(sb, "yaw", d.ftcPose == null ? Double.NaN : d.ftcPose.yaw, 1);
        sb.append('}');
    }

    private static String describe(AprilTagDetection d) {
        if (d instanceof AprilTagClusterDetection) {
            AprilTagClusterDetection c = (AprilTagClusterDetection) d;
            return String.format(
                    Locale.US, "cluster %s  %d%% visible  roll %.0f deg  range %.1f in",
                    c.metadata == null ? "?" : c.metadata.name,
                    c.percentClusterFound,
                    c.ftcPose == null ? Double.NaN : c.ftcPose.roll,
                    c.ftcPose == null ? Double.NaN : c.ftcPose.range
            );
        }
        if (d instanceof AprilTagSingleDetection) {
            AprilTagSingleDetection s = (AprilTagSingleDetection) d;
            return String.format(
                    Locale.US, "single ID %d (%s)  margin %.0f  range %.1f in",
                    s.id, s.metadata == null ? "no metadata" : s.metadata.name,
                    s.decisionMargin,
                    s.ftcPose == null ? Double.NaN : s.ftcPose.range
            );
        }
        return "unknown detection type";
    }
}