package com.github.lordzintick.api.config.hardware;

import com.github.lordzintick.api.config.IConfig;
import com.github.lordzintick.api.config.WrapperConfig;
import com.mojang.serialization.Codec;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;

public class MecanumDrivetrainConfig extends WrapperConfig<MecanumConfig> {
    public final String frontLeft, frontRight, backLeft, backRight;

    public MecanumDrivetrainConfig(String frontLeft, String frontRight, String backLeft, String backRight) {
        this.frontLeft = frontLeft;
        this.frontRight = frontRight;
        this.backLeft = backLeft;
        this.backRight = backRight;
    }

    @Override
    public MecanumConfig construct() {
        return null;
    }

    @Override
    public Codec<WrapperConfig<MecanumConfig>> getCodec() {
        return null;
    }
}
