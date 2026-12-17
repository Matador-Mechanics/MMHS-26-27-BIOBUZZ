package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.geometry.Pose2d;
import com.seattlesolvers.solverslib.geometry.Rotation2d;
import com.seattlesolvers.solverslib.geometry.Translation2d;
import com.seattlesolvers.solverslib.geometry.Vector2d;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.globals.constants;

@Autonomous
public class realAutoTrust extends LinearOpMode {
	MotorEx fL, fR, bL, bR;
	Servo RampServo, PollenDoor, PollenHood, NectarDoor, NectarHood;
	MotorEx IntakeMotor, PollenMotor, NectarMotor;
	CRServo NectarIndicator, PollenIndicator;
	GamepadEx GP1, GP1Old, GP2, GP2Old;
	VoltageSensor voltageSensor;
	GoBildaPinpointDriver pinpoint;
	double Fpower = 0.5;
	double FMinPower = .3;
	double TPower = 0.7;
	double TMinPower = .3;
	double Correction = 1.5;
	double buffer = 10;
	double angle = 90;
	final long pollenDownTime = 200;
	long PollenWaitTime = 1500;
	double pollenRPM = 2000;
	double nectarRPM = 0;//4250;
	FtcDashboard dashboard;
	Telemetry dashboardTelemetry;
//	Limelight3A limelight;

	@Override
	public void runOpMode() throws InterruptedException {
//		limelight = hardwareMap.get(Limelight3A.class, "limelight");
//		limelight.setPollRateHz(100); // This sets how often we ask Limelight for data (100 times per second)
//		limelight.start(); // This tells Limelight to start looking!
//		limelight.pipelineSwitch(0);

		dashboard = FtcDashboard.getInstance();
		dashboardTelemetry = dashboard.getTelemetry();

		fL = new MotorEx(hardwareMap, "frontLeft");
		fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		fR = new MotorEx(hardwareMap, "frontRight");
		fR.motor.setDirection(DcMotorSimple.Direction.REVERSE);
		bL = new MotorEx(hardwareMap, "backLeft");
		bL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		bR = new MotorEx(hardwareMap, "backRight");
		bR.motor.setDirection(DcMotorSimple.Direction.REVERSE);

		RampServo = hardwareMap.get(Servo.class, "pollenRampRight");
		RampServo.setPosition(.2);
		IntakeMotor = new MotorEx(hardwareMap, constants.hardwareStrings.get("intakeMotor"));
		IntakeMotor.setRunMode(Motor.RunMode.RawPower);
		IntakeMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT);
		IntakeMotor.setInverted(false);

		PollenMotor = new MotorEx(hardwareMap, constants.hardwareStrings.get("pollenMotor"));
		PollenMotor.setRunMode(Motor.RunMode.VelocityControl);
		PollenMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT);
		PollenMotor.setInverted(true);

		NectarMotor = new MotorEx(hardwareMap, constants.hardwareStrings.get("nectarMotor"));
		NectarMotor.setRunMode(Motor.RunMode.VelocityControl);
		NectarMotor.setZeroPowerBehavior(Motor.ZeroPowerBehavior.FLOAT);
		NectarMotor.setInverted(false);

		PollenDoor = hardwareMap.get(Servo.class, constants.hardwareStrings.get("pollenDoor"));

		NectarDoor = hardwareMap.get(Servo.class, constants.hardwareStrings.get("nectarDoor"));

		voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");

		PollenHood = hardwareMap.get(Servo.class, "pollenHood");

		NectarHood = hardwareMap.get(Servo.class, "nectarHood");
		PollenDoor = hardwareMap.get(Servo.class, constants.hardwareStrings.get("pollenDoor"));


		pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
		pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
		pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
		pinpoint.setOffsets(-1.0310976552585411, 0.2351593235281481, DistanceUnit.INCH);
		pinpoint.initialize();
		pinpoint.recalibrateIMU();
		pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));

		PollenDoor.setPosition(.5);

		while (opModeInInit()) {


		}

		PollenMotor.setVelocity(ticksToVelocity(pollenRPM, 1));

		sleep(5000);

		PollenDoor.setPosition(0);
		sleep(pollenDownTime);
		PollenDoor.setPosition(.5);
		sleep(PollenWaitTime);

		PollenDoor.setPosition(0);
		sleep(pollenDownTime);
		PollenDoor.setPosition(.5);
		sleep(PollenWaitTime);

		PollenDoor.setPosition(0);
		sleep(pollenDownTime);
		PollenDoor.setPosition(.5);
		sleep(PollenWaitTime);

		PollenDoor.setPosition(0);
		sleep(pollenDownTime);
		PollenDoor.setPosition(.5);

		PollenMotor.stopMotor();

		sleep(200);


		backward(6, 0.5, FMinPower, 2, Correction);
//		sleep(300);
//		TurnRight(90, TPower, TMinPower, 20, Correction);
//		sleep(300);
//		forward(35, 0.5, FMinPower, 2, Correction);
//		sleep(300);
//	//	backward(2, 0.5, FMinPower, 0, Correction);



		//forward(12, 0.5, FMinPower, 2, Correction);
//		sleep(300);
//		TurnRight(90, TPower, TMinPower, 20, Correction);
//		sleep(300);
//		backward(6, 0.5, FMinPower, 2, Correction);


	}

	public double ticksToVelocity(double RPM, double gearRatio) {
		return RPM * 28 / 60 * gearRatio;
	}

	public void forward(double Distance, double LocalPower, double LocalMinPower, double buffer, double correction) {
		pinpoint.update();
		double Initalx = pinpoint.getPosX(DistanceUnit.INCH);
		double power = 0;
		double error = 0;
		while ((pinpoint.getPosX(DistanceUnit.INCH) - Initalx <= Distance - buffer) && opModeIsActive()) {
			pinpoint.update();
			fL.motor.setPower(LocalPower);
			fR.motor.setPower(LocalPower);
			bL.motor.setPower(LocalPower);
			bR.motor.setPower(LocalPower);
			telemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
			telemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			telemetry.update();
			dashboardTelemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
			dashboardTelemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			dashboardTelemetry.addData("xerror", Distance + (pinpoint.getPosX(DistanceUnit.INCH)) - Initalx);
			dashboardTelemetry.addData("fLCurrent", fL.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("fRCurrent", fR.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("rLCurrent", bL.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("rBCurrent", bR.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.update();
		}
		fL.motor.setPower(0);
		fR.motor.setPower(0);
		bL.motor.setPower(0);
		bR.motor.setPower(0);
//		while (pinpoint.getPosX(DistanceUnit.INCH) - Initalx <= Distance) {
//			error = Distance - (pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
//			power = LocalPower - correction * ((LocalPower - LocalMinPower) / buffer) * (buffer - error);
//			fL.motor.setPower(power);
//			fR.motor.setPower(power);
//			bL.motor.setPower(power);
//			bR.motor.setPower(power);
//			pinpoint.update();
//		}
	}

	public void backward(double Distance, double LocalPower, double LocalMinPower, double buffer, double correction) {
		pinpoint.update();
		double Initalx = pinpoint.getPosX(DistanceUnit.INCH);
		double power = 0;
		double error = 0;
		while (-(pinpoint.getPosX(DistanceUnit.INCH) - Initalx) <= Distance - buffer && opModeIsActive()) {
			pinpoint.update();
			fL.motor.setPower(-LocalPower);
			fR.motor.setPower(-LocalPower);
			bL.motor.setPower(-LocalPower);
			bR.motor.setPower(-LocalPower);
			telemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
			telemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			telemetry.update();
			dashboardTelemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
			dashboardTelemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			dashboardTelemetry.addData("xerror", Distance + (pinpoint.getPosX(DistanceUnit.INCH)) - Initalx);
			dashboardTelemetry.addData("fLCurrent", fL.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("fRCurrent", fR.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("rLCurrent", bL.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("rBCurrent", bR.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.update();
		}
		fL.motor.setPower(0);
		fR.motor.setPower(0);
		bL.motor.setPower(0);
		bR.motor.setPower(0);
		/*

		while (-(pinpoint.getPosX(DistanceUnit.INCH) - Initalx) <= Distance) {
			error = Distance + (pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			power = LocalPower - correction * ((LocalPower - LocalMinPower) / buffer) * (buffer - error);
			PIDFController forwardPIDF = new PIDFController(new PIDFCoefficients(1, 1, 1, 1));
			forwardPIDF.calculate(pinpoint.getPosX(DistanceUnit.INCH), 12);
			fL.motor.setPower(-power);
			fR.motor.setPower(-power);
			bL.motor.setPower(-power);
			bR.motor.setPower(-power);
			pinpoint.update();
		}

		 */
	}

	public void TurnRight(double Angle, double LocalPower, double LocalMinPower, double buffer, double correction) {
		double InitialDeg;
		pinpoint.update();
		InitialDeg = pinpoint.getHeading(AngleUnit.DEGREES);
		double power = 0;
		double error = 0;
		while (-(pinpoint.getHeading(AngleUnit.DEGREES) - InitialDeg) <= Angle - buffer && opModeIsActive()) {
			pinpoint.update();
			fL.motor.setPower(LocalPower);
			fR.motor.setPower(-LocalPower);
			bL.motor.setPower(LocalPower);
			bR.motor.setPower(-LocalPower);
			telemetry.addData("xHeading", pinpoint.getHeading(AngleUnit.DEGREES));
			telemetry.addData("xDegree", -(pinpoint.getHeading(AngleUnit.DEGREES) - InitialDeg));
			telemetry.update();
			dashboardTelemetry.addData("xHeading", pinpoint.getHeading(AngleUnit.DEGREES));
			dashboardTelemetry.addData("xDegree", -(pinpoint.getHeading(AngleUnit.DEGREES) - InitialDeg));
			dashboardTelemetry.addData("xHeadingError", Angle + (pinpoint.getHeading(AngleUnit.DEGREES) - InitialDeg));
			dashboardTelemetry.addData("fLCurrent", fL.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("fRCurrent", fR.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("rLCurrent", bL.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.addData("rBCurrent", bR.getCurrent(CurrentUnit.AMPS));
			dashboardTelemetry.update();
		}
		fL.motor.setPower(0);
		fR.motor.setPower(0);
		bL.motor.setPower(0);
		bR.motor.setPower(0);
//		while (-(pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg) <= Angle) {
//			error = Angle + (pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg);
//			power = LocalPower - correction * ((LocalPower - LocalMinPower) / buffer) * (buffer - error);
//			PIDFController forwardPIDF = new PIDFController(new PIDFCoefficients(1, 1, 1, 1));
//			forwardPIDF.calculate(pinpoint.getPosX(DistanceUnit.INCH), 12);
//			fL.motor.setPower(power);
//			fR.motor.setPower(-power);
//			bL.motor.setPower(power);
//			bR.motor.setPower(-power);
//			pinpoint.update();
//		}
	}

	/**
	 * <a href="https://www.desmos.com/geometry/ofomkmvhit">Desmos Link</a> Should work but no guarantees
	 * @param target Target point
	 * @param observer Observer pose
	 * @param offset Offset of the pivot point from the observer point
	 * @return The angle in degrees of the pivot point to the target point
	 */
	Rotation2d P2PAline(Translation2d target, Pose2d observer, Translation2d offset){
		Translation2d pivot = new Translation2d(
				observer.getX() + offset.getX() * Math.cos(observer.getHeading()) - offset.getY() * Math.sin(observer.getHeading()),
				observer.getY() + offset.getX() * Math.sin(observer.getHeading()) + offset.getY() * Math.cos(observer.getHeading()));
		Translation2d pivotDirection = new Translation2d(
				pivot.getX() - Math.cos(observer.getHeading() - 90),
				pivot.getY() - Math.sin(observer.getHeading() - 90));

		Vector2d v1 = new Vector2d(pivotDirection.getX()-pivot.getX(), pivotDirection.getY()-pivot.getY());
		Vector2d v2 = new Vector2d(target.getX()-pivot.getX(), target.getY()-pivot.getY());

		return new Rotation2d(Math.acos(v1.dot(v2) / (v1.magnitude() * v2.magnitude())));
	}
}
