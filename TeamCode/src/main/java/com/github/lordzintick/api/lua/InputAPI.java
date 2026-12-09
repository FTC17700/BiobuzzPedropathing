package com.github.lordzintick.api.lua;

import com.github.lordzintick.api.lua.wrapper.LuaGamepad;
import com.qualcomm.robotcore.hardware.Gamepad;

public class InputAPI {
    public final LuaGamepad gamepad1;
    public final LuaGamepad gamepad2;

    public InputAPI(Gamepad gamepad1, Gamepad gamepad2) {
        this.gamepad1 = new LuaGamepad(gamepad1);
        this.gamepad2 = new LuaGamepad(gamepad2);
    }
}
