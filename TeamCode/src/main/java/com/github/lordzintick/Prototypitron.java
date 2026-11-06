package com.github.lordzintick;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Prototypitron", group = "prototype")
public class Prototypitron extends OpMode {
    private Mecanum drivetrain;
    private DcMotorEx intake;
    private boolean active = false;

    @Override
    public void init() {
        drivetrain = new Mecanum(hardwareMap, Constants.prototypitronConfig);
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    @Override
    public void loop() {
        drivetrain.drive(new DrivePowers(-gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x), true);

        if (gamepad1.aWasPressed()) {
            active = !active;
        }

        intake.setPower(active ? 1 : 0);
    }
}
