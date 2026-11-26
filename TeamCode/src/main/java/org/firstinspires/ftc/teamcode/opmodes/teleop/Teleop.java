package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.util.MathUtils;

import org.firstinspires.ftc.robotcontroller.external.samples.SensorGoBildaPinpoint;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.globals.constants;
import org.psilynx.psikit.core.Logger;
import org.psilynx.psikit.ftc.autolog.PsiKitAutoLog;

@PsiKitAutoLog(rlogPort = 5800, rlogFolder = "/sdcard/FIRST/PsiKit/")
//@Disabled
@TeleOp(name = "TeleOp", group = "TeleOp")
public class Teleop extends OpMode {

	MotorEx fL, fR, bL, bR, IntakeMotor, PollenMotor, NectarMotor;
	MecanumDrive mecanumDrive;
	Servo PollenDoor, NectarDoor;
	CRServo NectarIndicator, PollenIndicator;
	GamepadEx GP1, GP1Old, GP2, GP2Old;
	VoltageSensor voltageSensor;
	//GoBildaPinpointDriver pinpoint;
	//TODO: FIX PINPOINT
	final double deadzone = 0.325;
	double pollenRPM = 4250;
	double nectarRPM = 0;//4250;

	@Override
	public void init() {
		telemetry.addData("State:", "Initializing");
		telemetry.update();
		Logger.start();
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

		//pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
		//TODO: FIX PINPOINT

		GP1 = new GamepadEx(gamepad1);
		GP2 = new GamepadEx(gamepad2);

		telemetry.addData("State:", "Ready");
		telemetry.update();
	}

	@Override
	public void init_loop() {
		logger();
	}

	@Override
	public void start() {
		//pinpoint.initialize();
		//TODO: FIX PINPOINT
	}

	@Override
	public void loop() {
		logger();
		if (pollenRPM > 4500) {
			pollenRPM = 4500;
		}
		if (nectarRPM > 3000) {
			nectarRPM = 3000;
		}
		GP1Old = GP1;
		GP2Old = GP2;
		GP1 = new GamepadEx(gamepad1);
		GP2 = new GamepadEx(gamepad2);
		if (GP1 != GP1Old) {
			drive();
		}
		if (GP1.getButton(GamepadKeys.Button.TRIANGLE)) {
			pollenRPM += 50;
		} else if (GP1.getButton(GamepadKeys.Button.CIRCLE)) {
			pollenRPM -= 50;
		}
		if (GP1.getButton(GamepadKeys.Button.SQUARE)) {
			//nectarRPM += 50;
		} else if (GP1.getButton(GamepadKeys.Button.X)) {
			//nectarRPM -= 50;
		}
		if (GP1.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) > 0.1) {
			IntakeMotor.motor.setPower(0.5);
		} else if (GP1.getButton(GamepadKeys.Button.PS)) {
			IntakeMotor.motor.setPower(-0.5);
		} else {
			IntakeMotor.stopMotor();
		}

		if (GP1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.1) {
			PollenMotor.setVelocity(ticksToVelocity(pollenRPM, 1));
			NectarMotor.setVelocity(ticksToVelocity(nectarRPM, 1));
		} else {
			PollenMotor.stopMotor();
			NectarMotor.stopMotor();
		}
		if (PollenMotor.getVelocity() > pollenRPM * .5) {
			if (PollenMotor.getVelocity() > pollenRPM * .9) {
				ledManager("Good", PollenIndicator);
			} else {
				ledManager("Warn", PollenIndicator);
			}
		} else {
			ledManager("Error", PollenIndicator);
		}
		if (NectarMotor.getVelocity() > nectarRPM * .5) {
			if (NectarMotor.getVelocity() > nectarRPM * .9) {
				ledManager("Good", NectarIndicator);
			} else {
				ledManager("Warn", NectarIndicator);
			}
		} else {
			ledManager("Error", NectarIndicator);
		}
		if (GP1.getButton(GamepadKeys.Button.DPAD_LEFT)) {
			NectarDoor.setPosition(1);
		} else {
			NectarDoor.setPosition(0);
		}
		if (GP1.getButton(GamepadKeys.Button.DPAD_RIGHT)) {
			PollenDoor.setPosition(0);
		} else {
			PollenDoor.setPosition(1);
		}
	}

	public double motorVoltage(double volts) {
		return volts / voltageSensor.getVoltage();
	}

	public void drive() {
//		if (GP1.getRightX() != 0) {
//			if (Math.signum(GP1.getRightX()) != Math.signum(GP1Old.getRightX())) {
//				mecanumDrive.stop();
//			}
//		} else if (GP1.getRightY() != 0) {
//			if (Math.signum(GP1.getRightY()) != Math.signum(GP1Old.getRightY())) {
//				mecanumDrive.stop();
//			}
//		} else if (GP1.getLeftX() != 0) {
//			if (Math.signum(GP1.getLeftX()) != Math.signum(GP1Old.getLeftX())) {
//				mecanumDrive.stop();
//			}
//		} else {
			double rX = deadzone(GP1.getRightX());
			double rY = deadzone(GP1.getRightY());
			double lX = deadzone(GP1.getLeftX());
			mecanumDrive.driveRobotCentric(rX, -rY, lX, false);
//		}
	}

	public double ticksToVelocity(double RPM, double gearRatio) {
		return RPM * 28 / 60 * gearRatio;
	}

	public double deadzone(double input) {
		if (Math.abs(input) <= deadzone){
			return 0;
		} else {
			return input;
		}
	}

	public void logger() {
		Logger.recordOutput("Time", getRuntime());
		Logger.recordOutput("Voltage", voltageSensor.getVoltage());
		Logger.recordOutput("Intake RPM", IntakeMotor.getVelocity() / (28 * 5) * 60);
		Logger.recordOutput("Pollen RPM", PollenMotor.getVelocity() / 28 * 60);
		Logger.recordOutput("Nectar RPM", NectarMotor.getVelocity() / 28 * 60);
		Logger.recordOutput("Front Left Current", fL.getCurrent(CurrentUnit.AMPS));
		Logger.recordOutput("Front Right Current", fR.getCurrent(CurrentUnit.AMPS));
		Logger.recordOutput("Back Left Current", bL.getCurrent(CurrentUnit.AMPS));
		Logger.recordOutput("Back Right Current", bR.getCurrent(CurrentUnit.AMPS));
		//Logger.recordOutput("Pose", pinpoint.getPosition().toString());
		//TODO: FIX PINPOINT
		telemetry.addData("nectarRPM", nectarRPM);
		telemetry.addData("currentPollenRPM", NectarMotor.getVelocity());
		telemetry.addData("pollenRPM", PollenMotor.getVelocity());
		telemetry.addData("currentPollenRPM", pollenRPM);
		telemetry.update();
	}
	private void ledManager(String type, CRServo light){
		switch (type) {
			case "Clear":
				light.setPower(.5); //White

				break;
			case "Good":
				light.setPower(0); //Green

				break;
			case "Warn":
				light.setPower(-.25); //Yellow

				break;
			case "Alert":
				light.setPower(-.35); //Orange

				break;
			case "Error":
				light.setPower(-0.44); //red

				break;
			case "Null":
				light.setPower(-.6); //Blank

				break;
			case "Match Alert":
				light.setPower(0); //Purple

				break;
			case "Blue":
				light.setPower(0.216); //Blue

				break;
			case "Purple":
				light.setPower(0.415); //Purple

				break;
			case "Pink":
				light.setPower(0.275); //Pink

				break;
			default:
				telemetry.addData("Led Manager Error", "Wrong or Invalid Input");
				break;
		}
	}
}
