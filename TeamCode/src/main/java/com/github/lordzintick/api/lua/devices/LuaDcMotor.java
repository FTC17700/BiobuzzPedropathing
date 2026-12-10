package com.github.lordzintick.api.lua.devices;

import com.qualcomm.robotcore.hardware.DcMotor;

public class LuaDcMotor extends LuaDevice<DcMotor> {
    public LuaDcMotor(DcMotor device) {
        super(device);
    }

    public void setPower(double power) {
        device.setPower(power);
    }
}
