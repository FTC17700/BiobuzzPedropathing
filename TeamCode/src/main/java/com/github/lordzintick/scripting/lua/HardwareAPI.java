package com.github.lordzintick.scripting.lua;

import com.github.lordzintick.scripting.CachedHolder;
import com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig;
import com.github.lordzintick.scripting.config.hardware.PinpointLocalizerConfig;
import com.github.lordzintick.scripting.lua.devices.LuaDevice;
import com.github.lordzintick.scripting.lua.devices.LuaDeviceMapping;
import com.github.lordzintick.scripting.lua.devices.LuaDevices;
import com.github.lordzintick.scripting.lua.pedro.LuaFollower;
import com.github.lordzintick.scripting.lua.wrapper.LuaMecanumDrivetrain;
import com.github.lordzintick.scripting.lua.wrapper.LuaTelemetry;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class HardwareAPI implements ILuaAPI {
    private final CachedHolder<Follower> follower = new CachedHolder<>();

    private final OpMode opMode;
    private final Map<String, LuaDeviceMapping<? extends LuaDevice<?>>> map;
    public final LuaTelemetry telemetry;

    public HardwareAPI(OpMode opMode) {
        this.opMode = opMode;
        this.map = new HashMap<>();

        if (opMode != null && opMode.hardwareMap != null && opMode.telemetry != null) {
            opMode.hardwareMap.allDeviceMappings.forEach(hardwareDevices -> {
                HashMap<String, LuaDevice<?>> subMap = new HashMap<>();
                AtomicReference<Class<LuaDevice<?>>> type = new AtomicReference<>();
                hardwareDevices.entrySet().forEach(e -> {
                        type.set((Class<LuaDevice<?>>) LuaDevices.get(e.getValue()).getClass());
                        subMap.put(e.getKey(), LuaDevices.get(e.getValue()));
                });
                this.map.put(type.get().getSimpleName().toLowerCase(Locale.ROOT),
                        new LuaDeviceMapping<>(subMap, type.get()));
            });

            this.telemetry = new LuaTelemetry(opMode.telemetry);
        } else {
            this.telemetry = new LuaTelemetry(null);
        }
    }

    public <T extends LuaDevice<?>> LuaDeviceMapping<T> getDeviceMap(String type) {
        String formattedType = type.toLowerCase(Locale.ROOT);

        if (!map.containsKey(formattedType))
            throw new IllegalArgumentException("No hardware map found for '" + formattedType + "'");
        return (LuaDeviceMapping<T>) map.get(formattedType);
    }

    public LuaMecanumDrivetrain createMecanumDrivetrain(MecanumDrivetrainConfig config) {
        return new LuaMecanumDrivetrain(new Mecanum(opMode.hardwareMap, config.construct()));
    }

    public LuaFollower getOrCreateFollower(
            MecanumDrivetrainConfig drivetrainConfig,
            PinpointLocalizerConfig localizerConfig,
            String foresightConfigName
    ) {
        return new LuaFollower(follower.getOrCompute(() -> new Follower(
                new PinpointLocalizer(opMode.hardwareMap, localizerConfig.construct()),
                new Mecanum(opMode.hardwareMap, drivetrainConfig.construct()),
                new Foresight(Constants.getForesightConfig(foresightConfigName))
        )));
    }
}
