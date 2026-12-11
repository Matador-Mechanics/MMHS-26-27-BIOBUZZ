package org.firstinspires.ftc.teamcode.opmodes.testing;


import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.seattlesolvers.solverslib.geometry.Rotation2d;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.util.MathUtils;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.globals.constants;
import org.firstinspires.ftc.teamcode.opmodes.teleop.Teleop;
import org.psilynx.psikit.core.Logger;
import org.psilynx.psikit.ftc.autolog.PsiKitAutoLog;
import org.psilynx.psikit.ftc.autolog.PsiKitNoAutoLog;

@PsiKitNoAutoLog
@Autonomous(name = "PinPointAimingTest")
public class PinPointAimingTest extends LinearOpMode {

	Limelight3A limelight;
	private Servo limelightServo, PollenHood, NectarHood;
	CRServo NectarIndicator, PollenIndicator;
	private GoBildaPinpointDriver pinpoint;
	final long sleepTime = 5;
	double power = .35;

	double txMax = 5;
	double txMin = -5;
	double tyMax = 13.5;
	double tyMin = 12;
	double taMax = 2.35;
	double taMin = 2.07;
	double MaxDegree = 300; //300 max for our GoBilda servos, 270 for rev
	double degree = MaxDegree / 2;
	double multiplier = 0.021 / 3;  //.1 for linear
	double SearchSpeed = 3;
	double servoInput = degree / MaxDegree;
	boolean lookingDirection;
	int WrapInterval = 10;
	int lookingCounter = 0;
	boolean lookingTrig = false;
	boolean pinpointExp = false;

	double targetx=-15;
	double targety=-12.5;
	double pollenxOffset = 3.5;
	double pollenyOffset = 7;


	@Override
	public void runOpMode() {
		PollenIndicator = hardwareMap.get(CRServo.class, "rightSignalLight");

		NectarIndicator = hardwareMap.get(CRServo.class, "leftSignalLight");

		PollenHood = hardwareMap.get(Servo.class, "pollenHood");

		NectarHood = hardwareMap.get(Servo.class, "nectarHood");

		limelight = hardwareMap.get(Limelight3A.class, "limelight");
		limelight.setPollRateHz(40); // This sets how often we ask Limelight for data (40 times per second)
		limelight.start(); // This tells Limelight to start looking!
		limelightServo = hardwareMap.get(Servo.class, "limelightServo");

		limelight.pipelineSwitch(0); // red pipeline this year

		waitForStart();

		while (opModeIsActive()) {
			if (gamepad1.dpadDownWasPressed()) {
				multiplier -= 0.005;
			} else if (gamepad1.dpadUpWasPressed()) {
				multiplier += 0.005;
			}
			Aim();
			telemetry.update();
		}
	}
	public void Aim() {
		double Centerx=-15;
		double Centery=-144+9;
		double lPrimePollen = (Centerx-targetx)- pollenxOffset;
		double dPrimePollen = (Centery-targety)- pollenyOffset;
		double angle = Math.atan(dPrimePollen/lPrimePollen);





	}
	}