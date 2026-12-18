package com.github.lordzintick.scripting;

import com.github.lordzintick.scripting.lua.ILuaAPI;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaNumber;
import org.luaj.vm2.LuaValue;

import java.util.Map;

public class LuaScriptOpMode extends OpMode {
    private Globals script;
    private Map<String, Object> api;
    private ElapsedTime dt;
    private ElapsedTime time;

    public final LuaManager luaManager;
    public final IFileManager fileManager;
    public final String scriptPath;

    public LuaScriptOpMode(LuaManager luaManager, IFileManager fileManager, String scriptPath) {
        this.luaManager = luaManager;
        this.fileManager = fileManager;
        this.scriptPath = scriptPath;
    }

    public Globals getScript() {return script;}

    public LuaValue getValue(String name) {
        checkScriptInit();
        return script.get(name);
    }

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

    public void tryCall(String methodName, LuaValue param) {
        LuaValue method = getValue(methodName);
        if (method.isfunction() && !method.isnil()) {
            method.call(param);
        }
    }

    private void checkScriptInit() {
        if (api == null) api = LuaScriptRegistrar.api(this);
        if (script == null) script = luaManager.getScriptGlobals(scriptPath, api);
    }

    public double getDt() {
        double dt = this.dt.seconds();
        this.dt.reset();
        return dt;
    }
    public double getTime() {return time.seconds();}


    @Override
    public void init() {
        this.dt = new ElapsedTime();
        this.time = new ElapsedTime();

        checkScriptInit();
        api.forEach((name, obj) -> {
            if (obj instanceof ILuaAPI) {
                ((ILuaAPI) obj).init();
            }
        });
        tryCall("init");
    }

    @Override
    public void init_loop() {
        checkScriptInit();
        tryCall("initLoop", LuaNumber.valueOf(getDt()));
    }

    @Override
    public void start() {
        dt.reset();
        time.reset();

        checkScriptInit();
        api.forEach((name, obj) -> {
            if (obj instanceof ILuaAPI) {
                ((ILuaAPI) obj).start();
            }
        });
        tryCall("start");
    }

    @Override
    public void loop() {
        checkScriptInit();
        tryCall("loop", LuaNumber.valueOf(getDt()));
    }

    @Override
    public void stop() {
        checkScriptInit();
        api.forEach((name, obj) -> {
            if (obj instanceof ILuaAPI) {
                ((ILuaAPI) obj).stop();
            }
        });
        tryCall("stop");
    }
}
