package com.github.lordzintick.api.config.hardware;

import android.content.res.Configuration;
import com.github.lordzintick.MecanumDrive;
import com.github.lordzintick.api.config.CodecUtil;
import com.github.lordzintick.api.config.IConfig;
import com.github.lordzintick.api.config.WrapperConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class MecanumDrivetrainConfig extends WrapperConfig<MecanumConfig> {
    public static final Codec<MecanumDrivetrainConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("front_left").forGetter(c -> c.frontLeft),
            Codec.STRING.fieldOf("front_right").forGetter(c -> c.frontRight),
            Codec.STRING.fieldOf("back_left").forGetter(c -> c.backLeft),
            Codec.STRING.fieldOf("back_right").forGetter(c -> c.backRight),
            CodecUtil.enumCodec(DcMotorSimple.Direction.class).fieldOf("front_left_direction").forGetter(c -> c.flDir),
            CodecUtil.enumCodec(DcMotorSimple.Direction.class).fieldOf("front_right_direction").forGetter(c -> c.frDir),
            CodecUtil.enumCodec(DcMotorSimple.Direction.class).fieldOf("back_left_direction").forGetter(c -> c.blDir),
            CodecUtil.enumCodec(DcMotorSimple.Direction.class).fieldOf("back_right_direction").forGetter(c -> c.brDir)
    ).apply(instance, MecanumDrivetrainConfig::new));

    private final String frontLeft, frontRight, backLeft, backRight;
    private final DcMotorSimple.Direction flDir, frDir, blDir, brDir;

    public MecanumDrivetrainConfig(String frontLeft, String frontRight, String backLeft, String backRight, DcMotorSimple.Direction flDir, DcMotorSimple.Direction frDir, DcMotorSimple.Direction blDir, DcMotorSimple.Direction brDir) {
        this.frontLeft = frontLeft;
        this.frontRight = frontRight;
        this.backLeft = backLeft;
        this.backRight = backRight;
        this.flDir = flDir;
        this.frDir = frDir;
        this.blDir = blDir;
        this.brDir = brDir;
    }

    @Override
    public MecanumConfig construct() {
        return new MecanumConfig(c -> {
            c.frontLeftName.set(frontLeft);
            c.frontRightName.set(frontRight);
            c.backLeftName.set(backLeft);
            c.backRightName.set(backRight);

            c.frontLeftDirection.set(flDir);
            c.frontRightDirection.set(frDir);
            c.backLeftDirection.set(blDir);
            c.backRightDirection.set(brDir);
        });
    }
}
