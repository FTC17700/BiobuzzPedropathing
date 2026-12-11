package com.github.lordzintick.scripting.lua;

import com.github.lordzintick.scripting.CachedHolder;
import com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig;
import com.github.lordzintick.scripting.config.hardware.PinpointLocalizerConfig;
import com.github.lordzintick.scripting.lua.devices.LuaDcMotor;
import com.github.lordzintick.scripting.lua.devices.LuaDevice;
import com.github.lordzintick.scripting.lua.devices.LuaDevices;
import com.github.lordzintick.scripting.lua.devices.LuaServo;
import com.github.lordzintick.scripting.lua.pedro.LuaFollower;
import com.github.lordzintick.scripting.lua.wrapper.LuaMecanumDrivetrain;
import com.github.lordzintick.scripting.lua.wrapper.LuaTelemetry;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.RobotLog;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.HashMap;
import java.util.Locale;

public class HardwareAPI implements ILuaAPI {
    private final CachedHolder<Follower> follower = new CachedHolder<>();

    private final OpMode opMode;
    private LuaTelemetry telemetry;

    public HardwareAPI(OpMode opMode) {
        this.opMode = opMode;
    }

    @Override
    public void init() {
        if (opMode != null) {

            this.telemetry = new LuaTelemetry(opMode.telemetry);
        } else {
            this.telemetry = new LuaTelemetry(null);
        }
    }

    public LuaTelemetry getTelemetry() {return telemetry;}

    public LuaDcMotor getMotor(String name) {
        return LuaDevices.get("dcmotor", opMode.hardwareMap.get(DcMotor.class, name));
    }

    public LuaServo getServo(String name) {
        return LuaDevices.get("servo", opMode.hardwareMap.get(Servo.class, name));
    }

    public <D extends HardwareDevice> LuaDevice<D> getDevice(String name, String typeName) {
        return LuaDevices.get(typeName, opMode.hardwareMap.get(name));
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
