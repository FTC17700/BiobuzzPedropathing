package com.github.lordzintick.util;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

public abstract class ProxyOpMode extends OpMode {
    private final OpMode target;

    protected abstract OpMode getTarget();

    public ProxyOpMode() {
        this.target = getTarget();
    }

    @Override
    public void init() {
        target.init();
    }

    @Override
    public void init_loop() {
        target.init_loop();
    }

    @Override
    public void start() {
        target.start();
    }

    @Override
    public void loop() {
        target.loop();
    }

    @Override
    public void stop() {
        target.stop();
    }
}
