package com.github.lordzintick.api.lua.devices;

import com.qualcomm.robotcore.hardware.DcMotor;

public class LuaMotor extends LuaDevice<DcMotor> {
    public LuaMotor(DcMotor device) {
        super(device);
    }

    public void setPower(double power) {
        device.setPower(power);
    }
}
