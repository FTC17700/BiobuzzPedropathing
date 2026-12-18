package com.github.lordzintick.scripting.lua.devices;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class LuaDcMotor extends LuaDevice<DcMotor> {
    public LuaDcMotor(DcMotor device) {
        super(device);
    }

    public void setPower(double power) {
        device.setPower(power);
    }

    public void setReversed(boolean reversed) {
        device.setDirection(reversed ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
    }

    public void stop() {
        setPower(0);
    }

    public void setZeroPowerBehaviour(String behaviour) {
        device.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.valueOf(behaviour));
    }

    public void setMode(String mode) {
        device.setMode(DcMotor.RunMode.valueOf(mode));
    }
}
