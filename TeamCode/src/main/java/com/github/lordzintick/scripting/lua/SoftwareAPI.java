package com.github.lordzintick.scripting.lua;

import com.github.lordzintick.scripting.LuaScriptOpMode;
import com.github.lordzintick.scripting.LuaScriptRegistrar;
import com.github.lordzintick.scripting.lua.pedro.LuaPose;
import com.github.lordzintick.util.OpModeStorage;
import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.luaj.vm2.LuaValue;

public class SoftwareAPI implements ILuaAPI {
    private final OpMode opMode;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    public SoftwareAPI(OpMode opMode) {
        this.opMode = opMode;
    }

    public LuaPose getPose(double x, double y, double headingDeg) {
        return new LuaPose(poseFactory.of(x, y, headingDeg));
    }

    public LuaValue require(String path) {
        if (opMode == null) return LuaValue.NIL;
        if (!(opMode instanceof LuaScriptOpMode)) return LuaValue.NIL;
        return ((LuaScriptOpMode) opMode).luaManager.loadScript(path, LuaScriptRegistrar.api((LuaScriptOpMode) opMode));
    }

    public LuaValue getProp(String prop) {
        Object obj = OpModeStorage.getProp(prop);
        if (obj instanceof LuaValue) return (LuaValue) obj;
        return LuaValue.NIL;
    }

    public LuaValue getPropOr(String prop, LuaValue fallback) {
        LuaValue property = getProp(prop);
        if (property.isnil()) return fallback;
        return property;
    }

    public LuaValue setProp(String prop, LuaValue value) {
        LuaValue prevVal = getProp(prop);
        OpModeStorage.setProp(prop, value);
        return prevVal;
    }
}
