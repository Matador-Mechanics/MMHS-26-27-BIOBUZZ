package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class AutoDrive extends OpMode {
    MotorEx fL, fR, bL, bR;
    GoBildaPinpointDriver pinpoint;

    @Override
    public void init() {
        fL = new MotorEx(hardwareMap, "frontLeft");
        fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
        fR = new MotorEx(hardwareMap, "frontRight");
        fR.motor.setDirection(DcMotorSimple.Direction.FORWARD);
        bL = new MotorEx(hardwareMap, "backLeft");
        bL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
        bR = new MotorEx(hardwareMap, "backRight");
        bR.motor.setDirection(DcMotorSimple.Direction.FORWARD);

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.setOffsets(-1.0310976552585411, 0.2351593235281481, DistanceUnit.INCH);
        pinpoint.initialize();
        pinpoint.recalibrateIMU();
    }

    @Override
    public void loop() {
        pinpoint.update();
        if 
        double[] motorPower = forward();
        fL.motor.setPower(motorPower[0]);
        fR.motor.setPower(motorPower[1]);
        bL.motor.setPower(motorPower[2]);
        bR.motor.setPower(motorPower[3]);
    }

    double[] forward() {
        return new double[]{1, 1, 1, 1};
    }
    double[] reverse() {
        return new double[]{-1, -1, -1, -1};
    }
    double[] left() {
        return new double[]{1, 1, -1, -1};
    }
    double[] right() {
        return new double[]{-1, -1, 1, 1};
    }
}
