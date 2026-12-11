package com.github.lordzintick.scripting.config;

import com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig;
import com.github.lordzintick.scripting.config.hardware.PinpointLocalizerConfig;
import com.mojang.serialization.Codec;

import java.util.HashMap;

public final class Configs {
    private static final HashMap<String, Codec<? extends IConfig<?>>> CONFIGS = new HashMap<>();

    public static final Codec<MecanumDrivetrainConfig> MECANUM_DRIVETRAIN = register("mecanum_drivetrain", MecanumDrivetrainConfig.CODEC);
    public static final Codec<PinpointLocalizerConfig> PINPOINT_LOCALIZER = register("pinpoint_localizer", PinpointLocalizerConfig.CODEC);

    private static <T extends Codec<? extends IConfig<?>>> T register(String name, T codec) {
        CONFIGS.put(name, codec);
        return codec;
    }

    public static <T extends Codec<? extends IConfig<?>>> T get(String name) {
        return (T) CONFIGS.get(name);
    }
}
