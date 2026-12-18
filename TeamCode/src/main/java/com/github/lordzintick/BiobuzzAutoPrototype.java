package com.github.lordzintick;

import com.github.lordzintick.util.DebugBiobuzzAuto;
import com.github.lordzintick.util.IBiobuzzAuto;
import com.github.lordzintick.util.OpModeStorage;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.groups.Groups;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.api.Paths.*;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Biobuzz Autonomous Prototype", group = "test")
public class BiobuzzAutoPrototype extends OpMode {
    private Follower follower;
    private static final PoseFactory PF = PoseFactory.degrees();
    private IBiobuzzAuto biobuzzAuto;
    private Pose startPose;

    // Start Poses
    // UPSIDE_BLUE = pf.of(82.75, 132, -90)
    // DOWNSIDE_BLUE = pf.of(82.75, 9, 90)
    // UPSIDE_RED = pf.of(58.75, 9, 90)
    // DOWNSIDE_RED = pf.of(58.75, 132, -90)

    static {
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "blue.shoot.start_pos"), PF.of(82.75, 132, -90));
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "blue.start_pos"), PF.of(82.75, 9, 90));
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "red.shoot.start_pos"), PF.of(58, 9, 90));
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "red.start_pos"), PF.of(58, 132, -90));
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "blue.park_pos"), PF.of(132, 24, 180));
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "red.park_pos"), PF.of(10, 118, 0));
        OpModeStorage.setProp(OpModeStorage.keyOf(BiobuzzAutoPrototype.class, "blue.shoot.shoot_pos"), PF.of(82.75, 18, 90));
    }

    private Pose getStartPose() {
        return OpModeStorage.getProp(
                OpModeStorage.keyOf(BiobuzzAutoPrototype.class,
                        (biobuzzAuto.isBlue() ? "blue." : "red.") +
                                (biobuzzAuto.canShoot() ? "shoot." : "") +
                                (biobuzzAuto.isScoringSide() ? "scoring." : "") + "start_pos"), Pose.zero());
    }

    private Pose getShootPose() {
        return OpModeStorage.getProp(
                OpModeStorage.keyOf(BiobuzzAutoPrototype.class,
                        (biobuzzAuto.isBlue() ? "blue." : "red.") +
                                (biobuzzAuto.canShoot() ? "shoot." : "") + "shoot_pos"), Pose.zero());
    }

    private Pose getParkPose() {
        return OpModeStorage.getProp(
                OpModeStorage.keyOf(BiobuzzAutoPrototype.class, (biobuzzAuto.isBlue() ? "blue." : "red.") + "park_pos"),
                Pose.zero()
        );
    }

    private Path gotoPos(Pose pos) {
        return line(follower.pose(), pos).linear(follower.pose(), pos);
    }

    private Path gotoShootPos() {
        return gotoPos(getShootPose());
    }

    private Path gotoStartPos() {
        return gotoPos(getStartPose());
    }

    private Path gotoParkPos() {return gotoPos(getParkPose());}

    private Command shootPreload() {
        return Groups.sequential(
                follow(follower, gotoShootPos()),
                biobuzzAuto.shootPollen(),
                biobuzzAuto.shootPollen(),
                biobuzzAuto.shootPollen(),
                biobuzzAuto.shootPollen()
        );
    }

    @Override
    public void init() {
        Scheduler.reset();
        biobuzzAuto = new DebugBiobuzzAuto(telemetry);

        follower = Constants.createTestFollower(hardwareMap);
        startPose = getStartPose();
    }

    @Override
    public void start() {
        schedule(follow(follower, gotoShootPos()));
        if (biobuzzAuto.canShoot()) {
            schedule(shootPreload());
        }
        schedule(follow(follower, gotoParkPos()));
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }
}
