package com.github.lordzintick.scripting.lua.wrapper;

import com.pedropathing.revhub.drivetrains.Mecanum;

public class LuaMecanumDrivetrain extends LuaWrapper<Mecanum> {
    public LuaMecanumDrivetrain(Mecanum object) {
        super(object);
    }

    public void drive(LuaGamepad gamepad) {
        object.drive(gamepad.getDefaultDrivePowers(), true);
    }
}
