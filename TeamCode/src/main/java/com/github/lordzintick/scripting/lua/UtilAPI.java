package com.github.lordzintick.scripting.lua;

import com.github.lordzintick.scripting.LuaScriptOpMode;

public class UtilAPI implements ILuaAPI {
    private final LuaScriptOpMode opMode;

    public UtilAPI(LuaScriptOpMode opMode) {
        this.opMode = opMode;
    }

    public double getTime() {
        return opMode.getTime();
    }
}
