package com.github.lordzintick;

import com.github.lordzintick.util.OpModeStorage;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import static com.pedropathing.api.Paths.*;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@TeleOp(name = "Auto Moving Test", group = "test")
public class AutoMovingTest extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private Pose startPose;
    private Pose waypoint;

    private Path returnToStart() {
        return line(follower.pose(), startPose).linear(follower.pose(), startPose);
    }

    private Path goToWaypoint() {
        return line(follower.pose(), waypoint).linear(follower.pose(), waypoint);
    }

    @Override
    public void init() {
        Scheduler.reset();

        startPose = OpModeStorage.getProp(OpModeStorage.keyOf(getClass(), "start_pos"), poseFactory.of(0, 0, 0));

        follower = Constants.createFollower(hardwareMap);
        follower.setPose(startPose);
    }

    @Override
    public void loop() {
        if (gamepad1.aWasPressed()) {
            schedule(follow(follower, returnToStart()));
        }

        if (gamepad1.xWasPressed()) {
            waypoint = follower.pose();
        }

        if (gamepad1.yWasPressed() && waypoint != null) {
            schedule(follow(follower, goToWaypoint()));
        }

        if (gamepad1.bWasPressed()) {
            follower.manual();
        }

        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                follower.pose().heading()
        );

        if (follower.mode() != Follower.Mode.FOLLOW)
            follower.manual(powers);

        follower.update();
        Scheduler.execute();
    }
}
