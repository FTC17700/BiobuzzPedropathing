package com.github.lordzintick;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Mecanum Drive", group = "test")
public class MecanumDrive extends OpMode {
    private Mecanum drivetrain;

    @Override
    public void init() {
        drivetrain = new Mecanum(hardwareMap, Constants.drivetrainConfig);
    }

    @Override
    public void loop() {
        drivetrain.drive(new DrivePowers(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x), true);
    }
}
