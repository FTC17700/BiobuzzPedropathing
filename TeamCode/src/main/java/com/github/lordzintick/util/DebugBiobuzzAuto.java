package com.github.lordzintick.util;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.groups.Groups;
import com.qualcomm.robotcore.util.RobotLog;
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
    public boolean isScoringSide() {
        return isOffset;
    }

    @Override
    public Command shootPollen() {
        RobotLog.i("Shot pollen!");
        return Command.build().setStart(() -> pollenFired++);
    }

    @Override
    public Command shootNectar() {
        RobotLog.i("Shot nectar!");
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
