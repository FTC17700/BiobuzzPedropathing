package com.github.lordzintick.api;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;

public class LuaScriptOpMode extends LinearOpMode {
    private Globals script;
    public final LuaManager luaManager;
    public final String scriptPath;

    public LuaScriptOpMode(LuaManager luaManager, String scriptPath) {
        this.luaManager = luaManager;
        this.scriptPath = scriptPath;
    }

    @Override
    public void runOpMode() throws InterruptedException {
        if (script == null) script = luaManager.getScriptGlobals(scriptPath, LuaScriptRegistrar.api(this));

        LuaValue init = script.get("init");
        LuaValue start = script.get("start");
        LuaValue loop = script.get("loop");
        LuaValue stop = script.get("stop");

        if (!init.isnil()) init.call();

        waitForStart();
        if (!start.isnil()) start.call();

        while (opModeIsActive() && !loop.isnil()) {
            loop.call();
        }

        if (!stop.isnil()) stop.call();
    }
}
