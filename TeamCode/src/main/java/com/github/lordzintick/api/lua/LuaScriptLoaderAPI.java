package com.github.lordzintick.api.lua;

import com.github.lordzintick.api.LuaScriptOpMode;
import com.github.lordzintick.api.LuaScriptRegistrar;

import org.luaj.vm2.LuaValue;

public class LuaScriptLoaderAPI {
    private final LuaScriptOpMode opMode;

    public LuaScriptLoaderAPI(LuaScriptOpMode opMode) {
        this.opMode = opMode;
    }

    public LuaValue require(String path) {
        return opMode.luaManager.loadScript(path, LuaScriptRegistrar.api(opMode));
    }
}
