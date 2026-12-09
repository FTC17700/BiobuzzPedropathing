package com.github.lordzintick.api.lua.wrapper;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class LuaTelemetry {
    private final Telemetry telemetry;

    public LuaTelemetry(Telemetry telemetry) {
        this.telemetry = telemetry;
    }

    public void addData(String caption, String data) {
        telemetry.addData(caption, data);
    }

    public void update() {
        telemetry.update();
    }
}
