package com.github.lordzintick.scripting;

import com.github.lordzintick.scripting.config.ConfigAPI;
import com.github.lordzintick.scripting.lua.HardwareAPI;
import com.github.lordzintick.scripting.lua.InputAPI;
import com.github.lordzintick.scripting.lua.SoftwareAPI;
import com.github.lordzintick.scripting.lua.UtilAPI;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;
import com.qualcomm.robotcore.util.RobotLog;
import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.JsePlatform;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class LuaScriptRegistrar {

    private LuaScriptRegistrar() {}

    @OpModeRegistrar
    public static void registrar(OpModeManager manager) {
        //IFileManager fileManager = new DelegateFileManager(new SDCardFileManger(), new AssetsFileManager(AppUtil.getDefContext()));
        IFileManager fileManager = new SDCardFileManger();
        LuaManager luaManager = new LuaManager(fileManager);

        try {
            List<String> scriptList = Arrays.asList(fileManager.list("scripts"));
            List<String> opModeScripts = scriptList.stream()
                    .filter(path -> path.endsWith(".opmode.lua"))
                    .collect(Collectors.toList());

            RobotLog.w("Script folder contents: ");

            opModeScripts.forEach(path -> {
                LuaScriptOpMode opMode = new LuaScriptOpMode(luaManager, fileManager, "scripts/" + path);
                LuaString name = opMode.getFromMethod("meta_name", LuaString.valueOf(path.substring(path.lastIndexOf("/") + 1)));
                LuaString desc = opMode.getFromMethod("meta_description", LuaString.EMPTYSTRING);
                LuaString flavor = opMode.getFromMethod("meta_type", LuaString.valueOf("TELEOP"));
                LuaString group = opMode.getFromMethod("meta_group", LuaString.valueOf("lua-scripts"));
                LuaString transition = opMode.getFromMethod("meta_transition", null);


                manager.register(new OpModeMeta.Builder()
                                .setName("Lua Script - " + name.tojstring())
                                .setDescription(desc.tojstring())
                                .setFlavor(OpModeMeta.Flavor.valueOf(flavor.tojstring()))
                                .setGroup(group.tojstring())
                                .setSource(OpModeMeta.Source.ANDROID_STUDIO)
                                .setTransitionTarget(transition == null ? null : transition.tojstring())
                        .build(), opMode);
            });
        } catch (Exception e) {
            throw new RuntimeException("An error occurred when registering Lua OpModes:", e);
        }
    }

    public static HashMap<String, Object> api(LuaScriptOpMode opMode) {
        HashMap<String, Object> api = new HashMap<>();

        api.put("hardware", new HardwareAPI(opMode));
        api.put("input", new InputAPI(opMode));
        api.put("software", new SoftwareAPI(opMode));
        api.put("util", new UtilAPI(opMode));
        api.put("config", new ConfigAPI(opMode));

        return api;
    }

    /**
     * This should absolutely <strong>NOT</strong> be used for actually running code under any circumstances! This will cause many errors if used that way.
     * @return A {@link Globals} instance with the entire syntax tree of the custom API, but with all values set to <code>null</code>.
     */
    public static Globals getSyntaxGlobals() {
        Globals globals = JsePlatform.standardGlobals();
        api(null).forEach((key, api) -> globals.set(key, CoerceJavaToLua.coerce(api)));
        return globals;
    }
}
