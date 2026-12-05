package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;

import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.gamepad.SlewRateLimiter;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.psilynx.psikit.ftc.autolog.PsiKitAutoLog;

@PsiKitAutoLog
@TeleOp(name = "DirectDriveTest", group = "Testing")
public class DirectDriveTest extends OpMode {
	MotorEx fL, fR, bL, bR;
	MecanumDrive mecanumDrive;
	GamepadEx GP1;
	IMU imu;
	final double deadZone = 0.325;

	@Override
	public void init() {
		fL = new MotorEx(hardwareMap, "frontLeft");
		fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		fR = new MotorEx(hardwareMap, "frontRight");
		fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		bL = new MotorEx(hardwareMap, "backLeft");
		fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		bR = new MotorEx(hardwareMap, "backRight");
		fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);

		mecanumDrive = new MecanumDrive(fL, fR, bL, bR);

		imu = hardwareMap.get(IMU.class, "imu");
	}

	@Override
	public void loop() {
		GP1 = new GamepadEx(gamepad1);

		double rX = deadZone(GP1.getRightX());
		double rY = deadZone(GP1.getRightY());
		double lX = deadZone(GP1.getLeftX());
		mecanumDrive.driveRobotCentric(-rX, -rY, lX, false);
	}

	public double deadZone(double input) {
		if (Math.abs(input) <= deadZone){
			return 0;
		} else {
			return input;
		}
	}
}
