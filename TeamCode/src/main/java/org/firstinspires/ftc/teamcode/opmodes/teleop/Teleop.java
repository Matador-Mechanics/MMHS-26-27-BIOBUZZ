package org.firstinspires.ftc.teamcode.opmodes.teleop;

import androidx.annotation.NonNull;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.geometry.Pose2d;
import com.seattlesolvers.solverslib.geometry.Rotation2d;
import com.seattlesolvers.solverslib.geometry.Translation2d;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.util.Timing;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.globals.constants;

//@Disabled
@TeleOp(name = "TeleOp", group = "TeleOp")
public class Teleop extends OpMode {

	MotorEx fL, fR, bL, bR, IntakeMotor, PollenMotor, NectarMotor;
	MecanumDrive mecanumDrive;
	Servo PollenDoor, NectarDoor, RightRampServo, LeftRampServo;
	CRServo NectarIndicator, PollenIndicator;
	GamepadEx GP1, GP1Old, GP2, GP2Old;
	VoltageSensor voltageSensor;
	ElapsedTime PollenClock = new ElapsedTime();
	ElapsedTime NectarClock = new ElapsedTime();

	private GoBildaPinpointDriver pinpoint;
	//TODO: FIX PINPOINT
	final double deadZone = 0.325;
	final double nectarDownTime = 0.2;
	final double pollenDownTime = 0.18;
	double PollenWaitTime = 1.5;
	double NectarWaitTime = 1.7;
	double pollenRPM = 3700;
	double nectarRPM = 3700;//4250;
	boolean pollenDoorTrig = false;
	boolean nectarDoorTrig = false;
	boolean pollenButtonTrig = false;
	boolean nectarButtonTrig = false;
	boolean ramptrig = false;
	boolean driverSet = false;
	boolean rampToggle = false;
	Timing.Rate ledRefresh = new Timing().new Rate(500);
	private constants.Driver driver = null;

	@Override
	public void init() {
		telemetry.addData("State:", "Initializing");
		telemetry.update();

		resetRuntime();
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

		PollenDoor = hardwareMap.get(Servo.class, constants.hardwareStrings.get("pollenDoor"));

		NectarDoor = hardwareMap.get(Servo.class, constants.hardwareStrings.get("nectarDoor"));

		voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");

		PollenIndicator = hardwareMap.get(CRServo.class, "rightSignalLight");

		NectarIndicator = hardwareMap.get(CRServo.class, "leftSignalLight");

		RightRampServo  = hardwareMap.get(Servo.class, "pollenRampRight");
		LeftRampServo = hardwareMap.get(Servo.class, "pollenRampLeft");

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
	}

	@Override
	public void init_loop() {
		RightRampServo.setPosition(0);
		LeftRampServo.setPosition(1);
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
		if (ledRefresh.atTime()) {

		}

		if (GP1.getButton(GamepadKeys.Button.DPAD_DOWN)) {
			rampToggle = true;

		} else if (GP1.getButton(GamepadKeys.Button.DPAD_UP)){
			rampToggle = false;
		}
		if (rampToggle == true) {
			RightRampServo.setPosition(1);
			LeftRampServo.setPosition(0);
		} else if (rampToggle == false) {
			RightRampServo.setPosition(.4);
			LeftRampServo.setPosition(.6);
		}

		if (GP1.getButton(GamepadKeys.Button.LEFT_BUMPER)) {
			PollenMotor.setVelocity(ticksToVelocity(pollenRPM, 1));

		} else {
			PollenMotor.stopMotor();

		}
		if (GP1.getButton(GamepadKeys.Button.RIGHT_BUMPER)) {

			NectarMotor.setVelocity(ticksToVelocity(nectarRPM, 1));
		} else {

			NectarMotor.stopMotor();
		}
		if (PollenMotor.getVelocity() > (pollenRPM * 28 / 60) * .5) {
			if (PollenMotor.getVelocity() > (pollenRPM * 28 / 60) * .9) {
				ledManager("Good", PollenIndicator);
			} else {
				ledManager("Warn", PollenIndicator);
			}
		} else {
			ledManager("Error", PollenIndicator);
		}
		if (NectarMotor.getVelocity() > (nectarRPM * 28 / 60) * .5) {
			if (NectarMotor.getVelocity() > (nectarRPM * 28 / 60) * .9) {
				ledManager("Good", NectarIndicator);
			} else {
				ledManager("Warn", NectarIndicator);
			}
		} else {
			ledManager("Error", NectarIndicator);
		}
		timePollenDoor();
		timeNectarDoor();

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
		double rX = GP1.getRightX();
		double rY = deadZone(GP1.getRightY());
		double lX = deadZone(GP1.getLeftX());
		double lY = deadZone(GP1.getLeftY());

		if (driverSet == false) {
			driver = (constants.Driver) blackboard.get("Driver");
			driverSet = true;
		}

		if (driver == constants.Driver.J || driver == constants.Driver.UNKNOWN || driver == null) {
			mecanumDrive.driveRobotCentric(rX, -rY, lX, false);
		} else if (driver == constants.Driver.F || driver == constants.Driver.P || driver == constants.Driver.K) {
			mecanumDrive.driveRobotCentric(lX, lY, rX, false);
		}
//		}
	}

	//TODO: make it worky

	public double ticksToVelocity(double RPM, double gearRatio) {
		return RPM * 28 / 60 * gearRatio;
	}

	public double deadZone(double input) {
		if (Math.abs(input) <= deadZone) {
			return 0;
		} else {
			return input;
		}
	}

	public void logger() {
//		Logger.recordOutput("Time", getRuntime());
//		Logger.recordOutput("Voltage", voltageSensor.getVoltage());
//		Logger.recordOutput("Intake RPM", IntakeMotor.getVelocity() / (28 * 5) * 60);
//		Logger.recordOutput("Pollen RPM", PollenMotor.getVelocity() / 28 * 60);
//		Logger.recordOutput("Desired Pollen RPM", pollenRPM);
//		Logger.recordOutput("Nectar RPM", NectarMotor.getVelocity() / 28 * 60);
//		Logger.recordOutput("Front Left Current", fL.getCurrent(CurrentUnit.AMPS));
//		Logger.recordOutput("Front Right Current", fR.getCurrent(CurrentUnit.AMPS));
//		Logger.recordOutput("Back Left Current", bL.getCurrent(CurrentUnit.AMPS));
//		Logger.recordOutput("Back Right Current", bR.getCurrent(CurrentUnit.AMPS));
//		Logger.recordOutput("Pose", new Pose2d(pinpoint.getPosX(DistanceUnit.INCH), pinpoint.getPosY(DistanceUnit.INCH), new Rotation2d(pinpoint.getHeading(AngleUnit.DEGREES))));
		//TODO: FIX PINPOINT
		telemetry.addData("nectarRPM", nectarRPM);
		telemetry.addData("currentNectarRPM", NectarMotor.getVelocity());
		telemetry.addData("pollenRPM", PollenMotor.getVelocity());
		telemetry.addData("currentPollenRPM", pollenRPM);
		telemetry.update();
	}

	private void ledManager(String type, CRServo light) {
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

	private void timePollenDoor() {
		if (GP1.getButton(GamepadKeys.Button.DPAD_RIGHT) && !pollenButtonTrig) {
			PollenClock.reset();
			telemetry.addData("Elapsed Time", PollenClock.seconds());
			pollenButtonTrig = true;
			pollenDoorTrig = true;
		}
		if (!GP1.getButton(GamepadKeys.Button.DPAD_RIGHT) && pollenButtonTrig) {
			pollenButtonTrig = false;
			pollenDoorTrig = false;
			PollenDoor.setPosition(.5);
		}
		if (pollenDoorTrig) {
			if (PollenClock.seconds() >= 0 && PollenClock.seconds() <= pollenDownTime) {
				PollenDoor.setPosition(0);
				telemetry.update();
			} else if (PollenClock.seconds() >= pollenDownTime && PollenClock.seconds() <= pollenDownTime + PollenWaitTime) {
				PollenDoor.setPosition(.5);
				telemetry.update();

			} else if (PollenClock.seconds() >= pollenDownTime + PollenWaitTime && PollenClock.seconds() <= 2 * pollenDownTime + PollenWaitTime) { //door up and waiting bwteen launches (1-2)
				PollenDoor.setPosition(0);
				telemetry.update();
			} else if (PollenClock.seconds() >= 2 * pollenDownTime + PollenWaitTime && PollenClock.seconds() <= 2 * pollenDownTime + 2 * PollenWaitTime) {
				PollenDoor.setPosition(.5);
				telemetry.update();

			}
			//door up and waiting bwteen launches (2-3)
			else if (PollenClock.seconds() >= 2 * pollenDownTime + 2 * PollenWaitTime && PollenClock.seconds() <= 3 * pollenDownTime + 2 * PollenWaitTime) {
				PollenDoor.setPosition(0);
				telemetry.update();
			} else if (PollenClock.seconds() >= 3 * pollenDownTime + 2 * PollenWaitTime && PollenClock.seconds() <= 3 * pollenDownTime + 3 * PollenWaitTime) {
				PollenDoor.setPosition(.5);
				telemetry.update();

			}
			//door up and waiting bwteen launches (3-4)
			else if (PollenClock.seconds() >= 3 * pollenDownTime + 3 * PollenWaitTime && PollenClock.seconds() <= 4 * pollenDownTime + 3 * PollenWaitTime) {
				PollenDoor.setPosition(0);
				telemetry.update();
			} else if (PollenClock.seconds() >= 4 * pollenDownTime + 3 * PollenWaitTime && PollenClock.seconds() <= 4 * pollenDownTime + 4 * PollenWaitTime) {
				PollenDoor.setPosition(.5);
				telemetry.update();
				pollenDoorTrig = false;
			}
		}
	}



		private void timeNectarDoor() {
			if (GP1.getButton(GamepadKeys.Button.DPAD_LEFT) && !nectarButtonTrig) {
				NectarClock.reset();
				telemetry.addData("Elapsed Time", NectarClock.seconds());
				nectarButtonTrig = true;
				nectarDoorTrig = true;
			}
			if (!GP1.getButton(GamepadKeys.Button.DPAD_LEFT) && nectarButtonTrig) {
				nectarButtonTrig = false;
				nectarDoorTrig = false;
				NectarDoor.setPosition(.5);
			}
			if (nectarDoorTrig) {
				if (NectarClock.seconds() >= 0 && NectarClock.seconds() <= nectarDownTime) {
					NectarDoor.setPosition(0);
					telemetry.update();
				} else if (NectarClock.seconds() >= nectarDownTime && NectarClock.seconds() <= nectarDownTime + NectarWaitTime) {
					NectarDoor.setPosition(.5);
					telemetry.update();

				} else if (NectarClock.seconds() >= nectarDownTime + NectarWaitTime && NectarClock.seconds() <= 2 * nectarDownTime + NectarWaitTime) { //door up and waiting bwteen launches (1-2)
					NectarDoor.setPosition(0);
					telemetry.update();
				} else if (NectarClock.seconds() >= 2 * nectarDownTime + NectarWaitTime && NectarClock.seconds() <= 2 * nectarDownTime + 2 * NectarWaitTime) {
					NectarDoor.setPosition(.5);
					telemetry.update();

				}
				//door up and waiting bwteen launches (2-3)
				else if (NectarClock.seconds() >= 2 * nectarDownTime + 2 * NectarWaitTime && NectarClock.seconds() <= 3 * nectarDownTime + 2 * NectarWaitTime) {
					NectarDoor.setPosition(0);
					telemetry.update();
				} else if (NectarClock.seconds() >= 3 * nectarDownTime + 2 * NectarWaitTime && NectarClock.seconds() <= 3 * nectarDownTime + 3 * NectarWaitTime) {
					NectarDoor.setPosition(.5);
					telemetry.update();

				}
				//door up and waiting bwteen launches (3-4)
				else if (NectarClock.seconds() >= 3 * nectarDownTime + 3 * NectarWaitTime && NectarClock.seconds() <= 4 * nectarDownTime + 3 * NectarWaitTime) {
					NectarDoor.setPosition(0);
					telemetry.update();
				} else if (NectarClock.seconds() >= 4 * nectarDownTime + 3 * NectarWaitTime && NectarClock.seconds() <= 4 * nectarDownTime + 4 * NectarWaitTime) {
					NectarDoor.setPosition(.5);
					telemetry.update();
					pollenDoorTrig = false;
				}
			}


		}


	/**
	 *
	 * @param theta Angle of the observer to the target in degrees?
	 * @param x Distance from observer to the target
	 * @param offset Offset of the pivot
	 * @return thetaAngle of pivot
	 */

	public static Rotation2d launcherAline(Rotation2d theta, double x, Translation2d offset) {
		//gets the horizontal distance from the target to the observer
		double l = x * Math.sin(theta.getRadians());
		//gets the vertical distance from the target to the observer
		double d = x * Math.cos(theta.getRadians());
		//finds the angle needed for a pivot to face the same point as the observer
		Rotation2d thetaP = new Rotation2d(90 - Math.atan((d - offset.getY()) / (l - offset.getX())));

		return thetaP;
	}
}
