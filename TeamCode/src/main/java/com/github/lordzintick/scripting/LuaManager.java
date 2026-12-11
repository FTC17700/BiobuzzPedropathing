package com.github.lordzintick.scripting;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.JsePlatform;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;

public final class LuaManager {
    private final IFileManager manager;

    public LuaManager(IFileManager manager) {
        this.manager = manager;
    }

    public Globals getScriptGlobals(String path, Map<String, Object> apis) {
        try (InputStream in = manager.open(path)) {
            Globals globals = JsePlatform.standardGlobals();

            apis.forEach((name, obj) -> globals.set(name, CoerceJavaToLua.coerce(obj)));

            LuaValue script = globals.load(new InputStreamReader(in), path);
            script.call();

            return globals;
        } catch (Exception e) {
            throw new RuntimeException("Error in Lua script: ", e);
        }
    }

    public LuaValue loadScript(String path, Map<String, Object> apis) {
        try (InputStream in = manager.open(path)) {
            Globals globals = JsePlatform.standardGlobals();

            apis.forEach((name, obj) -> globals.set(name, CoerceJavaToLua.coerce(obj)));

            return globals.load(new InputStreamReader(in), path);
        } catch (Exception e) {
            throw new RuntimeException("Error in Lua script: ", e);
        }
    }
}
