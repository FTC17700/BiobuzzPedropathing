package com.github.lordzintick.scripting.lua.pedro;

import com.github.lordzintick.scripting.lua.wrapper.LuaGamepad;
import com.github.lordzintick.scripting.lua.wrapper.LuaWrapper;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;

public class LuaFollower extends LuaWrapper<Follower> {
    public LuaFollower(Follower object) {
        super(object);
        resetPose();
    }

    public void resetPose() {
        object.setPose(Pose.zero());
    }

    public void setPose(LuaPose pose) {
        object.setPose(pose.object());
    }

    public void globalDrive(LuaGamepad gamepad) {
        DrivePowers drivePowers = ManualDrive.fieldCentric(
                -gamepad.leftStickY(), -gamepad.leftStickX(),
                -gamepad.rightStickX(),
                object.pose().heading()
        );

        object.manual(drivePowers);
    }

    public void update() {object.update();}
}
