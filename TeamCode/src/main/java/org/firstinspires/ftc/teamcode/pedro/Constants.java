package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.HashMap;

public class Constants {
    private static final HashMap<String, ForesightConfig> FORESIGHT_CONFIGS = new HashMap<>();
    private static ForesightConfig addForesightConfig(String key, ForesightConfig foresightConfig) {
        FORESIGHT_CONFIGS.put(key, foresightConfig);
        return foresightConfig;
    }
    public static ForesightConfig getForesightConfig(String key) {return FORESIGHT_CONFIGS.get(key);}

    public static Follower createBiobuzzFollower(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, biobuzzLocalizerConfig),
                new Mecanum(h, biobuzzConfig),
                new Foresight(biobuzzForesightConfig)
        );
    }

    public static Follower createTestFollower(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("leftFront");
        c.frontRightName.set("rightFront");
        c.backLeftName.set("leftBack");
        c.backRightName.set("rightBack");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static MecanumConfig prototypitronConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("leftFront");
        c.frontRightName.set("rightFront");
        c.backLeftName.set("leftBack");
        c.backRightName.set("rightBack");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });

    public static MecanumConfig biobuzzConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("leftFront");
        c.frontRightName.set("rightFront");
        c.backLeftName.set("leftBack");
        c.backRightName.set("rightBack");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(4.706946846068375);
        c.yPodOffset.set(0.8887544016199789);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static PinpointConfig biobuzzLocalizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(3.949932789239358);
        c.yPodOffset.set(9.88404461717981);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = addForesightConfig("test", new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.25921668584828406);
                Controller secondaryTranslationalForward = Controller.proportional(0.09577363902352978);
                Controller primaryTranslationalLateral = Controller.proportional(0.29171001074280556);
                Controller secondaryTranslationalLateral = Controller.proportional(0.10777905433442377);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.019844233160579382));
                c.brake.set(Controller.proportionalFeedforward(0.016867598186492475));

                c.headingFeedback.set(Controller.proportional(4.488517429965785));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.047137696958964984, 0.009628984862923379));

                c.linearBrakeCoefficients.set(Matrix.diag(0.06167688386112746, 0.049972128067816916));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0020200513037012193, 0.0022407633526995365));

                c.maxAchievableForwardVelocity.set(54.783013601254915);
                c.maxAchievableStrafeVelocity.set(47.64969889352764);
                c.naturalForwardDeceleration.set(39.63948597134551);
                c.naturalStrafeDeceleration.set(61.00210395340645);
            }
    ));

    public static ForesightConfig biobuzzForesightConfig = addForesightConfig("biobuzz", new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.39843723261661534);
                Controller secondaryTranslationalForward = Controller.proportional(0.1472119110129056);
                Controller primaryTranslationalLateral = Controller.proportional(0.5987398229034301);
                Controller secondaryTranslationalLateral = Controller.proportional(0.22121836594009858);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.019186053812597123));
                c.brake.set(Controller.proportionalFeedforward(0.016308145740707554));

                c.headingFeedback.set(Controller.proportional(5.161155571562648));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.03788867861286984, 0.008039141202469229));

                c.linearBrakeCoefficients.set(Matrix.diag(0.12540860287278538, 0.06695490379887012));
                c.quadraticBrakeCoefficients.set(Matrix.diag(-4.152245011353085E-4, 0.0011918417888105385));

                c.maxAchievableForwardVelocity.set(56.765255376874016);
                c.maxAchievableStrafeVelocity.set(44.30416889475184);
                c.naturalForwardDeceleration.set(32.49249612627947);
                c.naturalStrafeDeceleration.set(69.58435279391568);
            }
    ));
}