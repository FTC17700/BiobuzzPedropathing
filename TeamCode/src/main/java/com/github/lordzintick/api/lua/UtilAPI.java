package com.github.lordzintick.api.lua;

import com.github.lordzintick.api.IFileManager;
import com.github.lordzintick.api.LuaScriptOpMode;
import com.github.lordzintick.api.config.ConfigAPI;

public class UtilAPI implements ILuaAPI {
    private final LuaScriptOpMode opMode;

    public UtilAPI(LuaScriptOpMode opMode) {
        this.opMode = opMode;
    }

    public double getTime() {
        return opMode.getTime();
    }
}
