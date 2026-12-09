package com.github.lordzintick.util;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.groups.Groups;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class DebugBiobuzzAuto implements IBiobuzzAuto {
    public final Telemetry telemetry;
    private int pollenFired, nectarFired;
    private final boolean isBlue, isOffset;

    public DebugBiobuzzAuto(Telemetry telemetry) {
        this.telemetry = telemetry;
        isBlue = OpModeStorage.getProp("generic.is_blue", true);
        isOffset = OpModeStorage.getProp("generic.is_offset", false);
    }

    static {
        OpModeStorage.setProp("generic.is_blue", true);
        OpModeStorage.setProp("generic.is_offset", false);
    }

    @Override
    public boolean isBlue() {
        return isBlue;
    }

    @Override
    public boolean canShoot() {
        return true;
    }

    @Override
    public boolean isOffset() {
        return isOffset;
    }

    @Override
    public Command shootPollen() {
        return Command.build().setStart(() -> pollenFired++);
    }

    @Override
    public Command shootNectar() {
        return Command.build().setStart(() -> nectarFired++);
    }

    @Override
    public void update() {
        telemetry.addData("IS_BLUE", isBlue);
        telemetry.addData("IS_OFFSET", isOffset);
        telemetry.addData("POLLEN_FIRED", pollenFired);
        telemetry.addData("NECTAR_FIRED", nectarFired);
    }
}
