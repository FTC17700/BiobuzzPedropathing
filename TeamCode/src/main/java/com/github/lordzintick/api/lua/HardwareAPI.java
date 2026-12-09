package com.github.lordzintick.api.lua;

import com.github.lordzintick.api.lua.devices.LuaDevice;
import com.github.lordzintick.api.lua.devices.LuaDeviceMapping;
import com.github.lordzintick.api.lua.devices.LuaDevices;
import com.github.lordzintick.api.lua.wrapper.LuaTelemetry;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HardwareAPI {
    public final Map<String, LuaDeviceMapping<?>> map;
    public final LuaTelemetry telemetry;

    public HardwareAPI(HardwareMap map, Telemetry telemetry) {
        this.map = new HashMap<>();

        map.allDeviceMappings.forEach(hardwareDevices -> {
            HashMap<String, LuaDevice<?>> subMap = new HashMap<>();
            hardwareDevices.entrySet().forEach(e ->
                    subMap.put(e.getKey(), LuaDevices.get(e.getValue())));
            this.map.put(hardwareDevices.getDeviceTypeClass().getSimpleName().toLowerCase(Locale.ROOT),
                    new LuaDeviceMapping<>(subMap));
        });

        this.telemetry = new LuaTelemetry(telemetry);
    }
}
