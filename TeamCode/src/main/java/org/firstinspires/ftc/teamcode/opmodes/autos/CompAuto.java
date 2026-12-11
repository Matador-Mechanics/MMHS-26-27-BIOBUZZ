package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

@Autonomous(name = "Auto")
public class CompAuto extends LinearOpMode {
	MotorEx fL, fR, bL, bR;
	MecanumDrive mecanumDrive;

	@Override
	public void runOpMode() throws InterruptedException {
		resetRuntime();
		fL = new MotorEx(hardwareMap, "frontLeft");
		fL.motor.setDirection(DcMotorSimple.Direction.REVERSE);
		fR = new MotorEx(hardwareMap, "frontRight");
		fR.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		bL = new MotorEx(hardwareMap, "backLeft");
		bL.motor.setDirection(DcMotorSimple.Direction.REVERSE);
		bR = new MotorEx(hardwareMap, "backRight");
		bR.motor.setDirection(DcMotorSimple.Direction.REVERSE);

		mecanumDrive = new MecanumDrive(fL, fR, bL, bR);

		waitForStart();
		mecanumDrive.driveRobotCentric(0, .5, 0);
		sleep(1000);
		mecanumDrive.stop();
	}
}