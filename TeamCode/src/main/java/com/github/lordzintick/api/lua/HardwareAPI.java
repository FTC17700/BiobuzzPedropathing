package com.github.lordzintick.api.lua;

import com.github.lordzintick.api.config.hardware.MecanumDrivetrainConfig;
import com.github.lordzintick.api.lua.devices.LuaDevice;
import com.github.lordzintick.api.lua.devices.LuaDeviceMapping;
import com.github.lordzintick.api.lua.devices.LuaDevices;
import com.github.lordzintick.api.lua.wrapper.LuaMecanumDrivetrain;
import com.github.lordzintick.api.lua.wrapper.LuaTelemetry;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class HardwareAPI implements ILuaAPI {
    private final Map<String, LuaDeviceMapping<? extends LuaDevice<?>>> map;
    public final LuaTelemetry telemetry;

    public HardwareAPI(OpMode opMode) {
        this.map = new HashMap<>();

        if (opMode != null) {
            opMode.hardwareMap.allDeviceMappings.forEach(hardwareDevices -> {
                HashMap<String, LuaDevice<?>> subMap = new HashMap<>();
                AtomicReference<Class<LuaDevice<?>>> type = new AtomicReference<>();
                hardwareDevices.entrySet().forEach(e -> {
                        type.set((Class<LuaDevice<?>>) LuaDevices.get(e.getValue()).getClass());
                        subMap.put(e.getKey(), LuaDevices.get(e.getValue()));
                });
                this.map.put(hardwareDevices.getDeviceTypeClass().getSimpleName().toLowerCase(Locale.ROOT),
                        new LuaDeviceMapping<>(subMap, type.get()));
            });

            this.telemetry = new LuaTelemetry(opMode.telemetry);
        } else {
            this.telemetry = new LuaTelemetry(null);
        }
    }

    public <T extends LuaDevice<?>> LuaDeviceMapping<T> getDeviceMap(String type) {
        return (LuaDeviceMapping<T>) map.get(type);
    }

    public LuaMecanumDrivetrain createMecanumDrivetrain(MecanumDrivetrainConfig config) {
        return new LuaMecanumDrivetrain(new Mecanum())
    }
}
