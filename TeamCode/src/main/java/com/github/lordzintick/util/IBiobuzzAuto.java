package com.github.lordzintick.util;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

public interface IBiobuzzAuto {
    boolean isBlue();
    boolean canShoot();
    boolean isOffset();

    Command shootPollen();
    Command shootNectar();
    void update();
}
