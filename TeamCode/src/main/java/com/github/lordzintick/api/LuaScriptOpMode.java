package com.github.lordzintick.api;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaValue;

public class LuaScriptOpMode extends OpMode {
    private Globals script;
    public final LuaManager luaManager;
    public final String scriptPath;

    public LuaScriptOpMode(LuaManager luaManager, String scriptPath) {
        this.luaManager = luaManager;
        this.scriptPath = scriptPath;
    }

    public Globals getScript() {return script;}
    public LuaValue getValue(String name) {return script.get(name);}
    public <T extends LuaValue> T getFromMethod(String methodName, T fallback) {
        LuaValue method = getValue(methodName);
        if (method.isnil() || !method.isfunction()) return fallback;
        return (T) method.call();
    }
    public void tryCall(String methodName) {
        LuaValue method = getValue(methodName);
        if (method.isfunction() && !method.isnil()) {
            method.call();
        }
    }

    private void checkScriptInit() {if (script == null) script = luaManager.getScriptGlobals(scriptPath, LuaScriptRegistrar.api(this));}

    @Override
    public void init() {
        checkScriptInit();
        tryCall("init");
    }

    @Override
    public void init_loop() {
        checkScriptInit();
        tryCall("initLoop");
    }

    @Override
    public void start() {
        checkScriptInit();
        tryCall("start");
    }

    @Override
    public void loop() {
        checkScriptInit();
        tryCall("loop");
    }

    @Override
    public void stop() {
        checkScriptInit();
        tryCall("stop");
    }
}
