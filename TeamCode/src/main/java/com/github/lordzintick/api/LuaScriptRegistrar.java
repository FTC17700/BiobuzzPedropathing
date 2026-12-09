package com.github.lordzintick.api;

import com.github.lordzintick.api.lua.HardwareAPI;
import com.github.lordzintick.api.lua.InputAPI;
import com.github.lordzintick.api.lua.LuaScriptLoaderAPI;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class LuaScriptRegistrar {

    private LuaScriptRegistrar() {}

    @OpModeRegistrar
    public static void registrar(OpModeManager manager) {
        IFileManager fileManager = new AssetsFileManager(AppUtil.getDefContext());
        LuaManager luaManager = new LuaManager(fileManager);

        try {
            List<String> scriptList = Arrays.asList(fileManager.list("scripts"));
            List<String> opModeScripts = scriptList.stream()
                    .filter(path -> path.endsWith(".opmode.lua"))
                    .collect(Collectors.toList());

            opModeScripts.forEach(path -> {
                LuaScriptOpMode opMode = new LuaScriptOpMode(luaManager, "scripts/" + path);
                manager.register(path.substring(path.lastIndexOf("/") + 1), opMode);
            });
        } catch (Exception e) {
            throw new RuntimeException("An error occurred when registering Lua OpModes:", e);
        }
    }

    public static HashMap<String, Object> api(OpMode opMode) {
        HashMap<String, Object> api = new HashMap<>();

        api.put("hardware", new HardwareAPI(opMode.hardwareMap, opMode.telemetry));
        api.put("input", new InputAPI(opMode.gamepad1, opMode.gamepad2));
        if (opMode instanceof LuaScriptOpMode) {
            api.put("loader", new LuaScriptLoaderAPI((LuaScriptOpMode) opMode));
        }

        return api;
    }
}
