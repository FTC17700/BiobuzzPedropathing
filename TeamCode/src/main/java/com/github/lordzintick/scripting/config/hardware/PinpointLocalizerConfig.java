package com.github.lordzintick.scripting.config.hardware;

import com.github.lordzintick.scripting.config.CodecUtil;
import com.github.lordzintick.scripting.config.WrapperConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.Optional;
import java.util.OptionalDouble;

public class PinpointLocalizerConfig extends WrapperConfig<PinpointConfig> {
    public static final Codec<PinpointLocalizerConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(c -> c.name),
            CodecUtil.enumCodec(GoBildaPinpointDriver.EncoderDirection.class).optionalFieldOf("x_pod_direction", GoBildaPinpointDriver.EncoderDirection.FORWARD).forGetter(c -> c.xPodDir),
            CodecUtil.enumCodec(GoBildaPinpointDriver.EncoderDirection.class).optionalFieldOf("y_pod_direction", GoBildaPinpointDriver.EncoderDirection.FORWARD).forGetter(c -> c.yPodDir),
            Codec.DOUBLE.fieldOf("x_pod_offset").forGetter(c -> c.xPodOffset),
            Codec.DOUBLE.fieldOf("y_pod_offset").forGetter(c -> c.yPodOffset),
            Codec.DOUBLE.optionalFieldOf("ticks_per_unit").forGetter(c -> c.ticksPerUnit),
            CodecUtil.enumCodec(DistanceUnit.class).optionalFieldOf("offset_units", DistanceUnit.INCH).forGetter(c -> c.offsetUnits),
            CodecUtil.enumCodec(DistanceUnit.class).optionalFieldOf("global_distance_units", DistanceUnit.INCH).forGetter(c -> c.globalUnits),
            CodecUtil.enumCodec(DistanceUnit.class).optionalFieldOf("resolution_units", DistanceUnit.INCH).forGetter(c -> c.resolutionUnits),
            CodecUtil.enumCodec(GoBildaPinpointDriver.GoBildaOdometryPods.class).fieldOf("pod_type").forGetter(c -> c.podType),
            CodecUtil.enumCodec(PinpointLocalizer.ResetMode.class).optionalFieldOf("reset_mode", PinpointLocalizer.ResetMode.RECALIBRATE_IMU).forGetter(c -> c.resetMode)
    ).apply(instance, PinpointLocalizerConfig::new));

    private final String name;
    private final GoBildaPinpointDriver.EncoderDirection xPodDir, yPodDir;
    private final double xPodOffset, yPodOffset;
    private final Optional<Double> ticksPerUnit;
    private final DistanceUnit offsetUnits, globalUnits, resolutionUnits;
    private final GoBildaPinpointDriver.GoBildaOdometryPods podType;
    private final PinpointLocalizer.ResetMode resetMode;

    public PinpointLocalizerConfig(String name, GoBildaPinpointDriver.EncoderDirection xPodDir, GoBildaPinpointDriver.EncoderDirection yPodDir, double xPodOffset, double yPodOffset, Optional<Double> ticksPerUnit, DistanceUnit offsetUnits, DistanceUnit globalUnits, DistanceUnit resolutionUnits, GoBildaPinpointDriver.GoBildaOdometryPods podType, PinpointLocalizer.ResetMode resetMode) {
        this.name = name;
        this.xPodDir = xPodDir;
        this.yPodDir = yPodDir;
        this.xPodOffset = xPodOffset;
        this.yPodOffset = yPodOffset;
        this.ticksPerUnit = ticksPerUnit;
        this.offsetUnits = offsetUnits;
        this.globalUnits = globalUnits;
        this.resolutionUnits = resolutionUnits;
        this.podType = podType;
        this.resetMode = resetMode;
    }

    @Override
    public PinpointConfig construct() {
        return new PinpointConfig(c -> {
            c.name.set(name);
            c.xPodDirection.set(xPodDir);
            c.yPodDirection.set(yPodDir);
            c.xPodOffset.set(xPodOffset);
            c.yPodOffset.set(yPodOffset);
            c.ticksPerUnit.set(ticksPerUnit.map(OptionalDouble::of).orElseGet(OptionalDouble::empty));
            c.offsetUnits.set(offsetUnits);
            c.globalDistanceUnit.set(globalUnits);
            c.encoderResolutionUnit.set(resolutionUnits);
            c.podType.set(podType);
            c.resetMode.set(resetMode);
        });
    }
}
