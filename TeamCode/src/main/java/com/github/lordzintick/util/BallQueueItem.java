package com.github.lordzintick.util;

import com.qualcomm.hardware.rev.RevBlinkinLedDriver;

public class BallQueueItem {
    public final Type type;

    public BallQueueItem(Type type) {
        this.type = type;
    }

    public enum Type {
        POLLEN(RevBlinkinLedDriver.BlinkinPattern.YELLOW),
        NECTAR_BLUE(RevBlinkinLedDriver.BlinkinPattern.BLUE),
        NECTAR_RED(RevBlinkinLedDriver.BlinkinPattern.RED);
        public final RevBlinkinLedDriver.BlinkinPattern pattern;

        Type(RevBlinkinLedDriver.BlinkinPattern pattern) {
            this.pattern = pattern;
        }
    }
}
