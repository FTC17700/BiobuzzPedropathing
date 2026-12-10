package com.github.lordzintick.api.lua;

import com.github.lordzintick.api.lua.wrapper.LuaGamepad;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.Map;

public class InputAPI implements ILuaAPI {
    public final LuaGamepad gamepad1;
    public final LuaGamepad gamepad2;

    public InputAPI(OpMode opMode) {
        if (opMode != null) {
            this.gamepad1 = new LuaGamepad(opMode.gamepad1);
            this.gamepad2 = new LuaGamepad(opMode.gamepad2);
        } else {
            this.gamepad1 = new LuaGamepad(null);
            this.gamepad2 = new LuaGamepad(null);
        }
    }
}
