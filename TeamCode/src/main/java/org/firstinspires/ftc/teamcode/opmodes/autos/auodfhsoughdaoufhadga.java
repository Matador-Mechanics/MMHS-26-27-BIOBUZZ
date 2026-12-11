package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.globals.constants;
import org.psilynx.psikit.core.Logger;
import org.psilynx.psikit.core.wpi.math.Pose2d;
import org.psilynx.psikit.core.wpi.math.Rotation2d;
import org.psilynx.psikit.ftc.autolog.PsiKitAutoLog;
import org.psilynx.psikit.ftc.autolog.PsiKitNoAutoLog;

@Autonomous(name = "real")
@PsiKitAutoLog
public class auodfhsoughdaoufhadga extends LinearOpMode {
	MotorEx fL, fR, bL, bR, IntakeMotor, PollenMotor, NectarMotor;
	MecanumDrive mecanumDrive;
	Servo PollenDoor, NectarDoor;
	CRServo NectarIndicator, PollenIndicator;
	GamepadEx GP1, GP1Old, GP2, GP2Old;
	VoltageSensor voltageSensor;
	private GoBildaPinpointDriver pinpoint;

	@Override
	public void runOpMode() throws InterruptedException {
		telemetry.addData("State:", "Initializing");
		telemetry.update();
		resetRuntime();
		Logger.start();
		fL = new MotorEx(hardwareMap, "frontLeft");
		fL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		fR = new MotorEx(hardwareMap, "frontRight");
		fR.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		bL = new MotorEx(hardwareMap, "backLeft");
		bL.motor.setDirection(DcMotorSimple.Direction.FORWARD);
		bR = new MotorEx(hardwareMap, "backRight");
		bR.motor.setDirection(DcMotorSimple.Direction.FORWARD);

		mecanumDrive = new MecanumDrive(fL, fR, bL, bR);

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

		PollenDoor =  hardwareMap.get(Servo.class, constants.hardwareStrings.get("pollenDoor"));

		NectarDoor = hardwareMap.get(Servo.class, constants.hardwareStrings.get("nectarDoor"));

		voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");

		PollenIndicator = hardwareMap.get(CRServo.class, "rightSignalLight");

		NectarIndicator = hardwareMap.get(CRServo.class, "leftSignalLight");

		pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
		pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
		pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
		pinpoint.setOffsets(1.5, -.5, DistanceUnit.INCH);
		pinpoint.initialize();
		//TODO: FIX PINPOINT

		GP1 = new GamepadEx(gamepad1);
		GP2 = new GamepadEx(gamepad2);

		telemetry.addData("State:", "Ready");
		telemetry.update();

		waitForStart();

		while(opModeIsActive()) {
			pinpoint.update();
			log();
			Logger.recordOutput("velo", PollenMotor.getVelocity());
		}
		Logger.end();
	}
	private void log() {
		Logger.recordOutput("Pose", new Pose2d(pinpoint.getPosX(DistanceUnit.INCH), pinpoint.getPosY(DistanceUnit.INCH), new Rotation2d(pinpoint.getHeading(AngleUnit.DEGREES))));
		telemetry.addData("Pose", pinpoint.getPosX(DistanceUnit.INCH) + " " + pinpoint.getPosY(DistanceUnit.INCH) + " " + pinpoint.getHeading(AngleUnit.DEGREES));
		telemetry.update();
	}
}
