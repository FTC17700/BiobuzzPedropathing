package com.github.lordzintick.util;

import com.pedropathing.ivy.Command;

public interface IBiobuzzAuto {
    boolean isBlue();
    boolean canShoot();
    boolean isScoringSide();

    Command shootPollen();
    Command shootNectar();
    void update();
}
