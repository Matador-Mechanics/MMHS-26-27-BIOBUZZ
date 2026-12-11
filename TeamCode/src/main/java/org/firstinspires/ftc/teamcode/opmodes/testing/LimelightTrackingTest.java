package org.firstinspires.ftc.teamcode.opmodes.testing;


import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.geometry.Rotation2d;
import com.seattlesolvers.solverslib.util.MathUtils;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.globals.constants;
import org.firstinspires.ftc.teamcode.opmodes.teleop.Teleop;
import org.psilynx.psikit.core.Logger;
import org.psilynx.psikit.ftc.autolog.PsiKitAutoLog;

@PsiKitAutoLog(rlogPort = constants.rlogPort)
@Autonomous(name = "LimelightTrackingTest")
public class LimelightTrackingTest extends LinearOpMode {

	Limelight3A limelight;
	private Servo limelightServo, PollenHood, NectarHood;
	CRServo NectarIndicator, PollenIndicator;
	GoBildaPinpointDriver pinpoint;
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
			localize();
			telemetry.update();
		}
	}

	public void localize() {
		//boolean localizing = true;

		LLResult result = limelight.getLatestResult();
		double tx;
		double ty;
		double ta;
		if (result != null && result.isValid()) {
			lookingTrig = false;
			tx = result.getTx(); // How far left or right the target is (degrees)
			ty = result.getTy(); // How far up or down the target is (degrees)
			ta = result.getTa(); // How big the target looks (0%-100% of the image)

			double targetOffsetAngle_Vertical = ty;
			double limelightMountAngleDegrees = 45; // how many degrees back is your limelight rotated from perfectly vertical?
			double limelightLensHeightInches = 14.625;  // distance from the center of the Limelight lens to the floor
			double goalHeightInches = 50; // distance from the target to the floor

			double angleToGoalDegrees = limelightMountAngleDegrees + targetOffsetAngle_Vertical; //calculate distance


			double distanceFromLimelightToGoalInches = (goalHeightInches - limelightLensHeightInches) / Math.tan(Math.toRadians(angleToGoalDegrees));

			telemetry.addData("Target X", tx);
			telemetry.addData("Target Y", ty);
			telemetry.addData("Target Area", ta);
			telemetry.addData("Estimated angle (degree)", degree);
			telemetry.addData("distance away", distanceFromLimelightToGoalInches);
			telemetry.addData("distance rounded", MathUtils.round(distanceFromLimelightToGoalInches, 0));
			Logger.recordOutput("Target X", tx);
			Logger.recordOutput("Target Y", ty);
			Logger.recordOutput("Target Area", ta);
			Logger.recordOutput("Estimated angle (degree)", degree);





//			degree += tx;
//			if (degree / 300 > 1) {
//				servoInput = degree % maxDegree;
//			} else {
//				servoInput = degree;
//			}
//			limelightServo.setPosition(servoInput);
//			sleep(sleepTime);

			double degreeOffset = multiplier * (tx * tx);
			telemetry.addData("dps", degreeOffset * 1000 / sleepTime);

			if (tx < txMin) {
				// turn right
				ledManager("Error", NectarIndicator);
				ledManager("Null", PollenIndicator);
				degree -= degreeOffset;
				if (degree <= -WrapInterval) {
					degree = MaxDegree;
				} else if (degree >= MaxDegree + WrapInterval) {
					degree = 0;
				}
				servoInput = degree / MaxDegree;
				limelightServo.setPosition(servoInput);
				sleep(sleepTime);
			} else if (tx > txMax) {
				//turn left
				ledManager("Error", PollenIndicator);
				ledManager("Null", NectarIndicator);
				degree += degreeOffset;
				if (degree <= -WrapInterval) {
					degree = MaxDegree;
				} else if (degree >= MaxDegree + WrapInterval) {
					degree = 0;
				}
				servoInput = degree / MaxDegree;
				limelightServo.setPosition(servoInput);
				sleep(sleepTime);

//			} else if (ta > taMax) {
//				//move backward
//
//			} else if (ta < taMin) {
//				//move Forward
//				//TODO:  ^^^  this year we won't be moving the physical bot but instead varying launcher velocity based on distance
//				// so this should be a distance to velocity LUT - G

			} else {
				ledManager("Good", PollenIndicator);
				ledManager("Good", NectarIndicator);
				telemetry.addData("done", 0);
			}

			PollenHood.setPosition(
					Teleop.launcherAline(
									new Rotation2d(degree),
									45,//MathUtils.round(distanceFromLimelightToGoalInches, 0),
									constants.POLLENHOODOFFSET)
							.getDegrees()
							/ constants.POLLENHOODRATIO / 300);

		} else {
			telemetry.addData("Limelight", "No Targets");
			if (lookingCounter <= 5 && !pinpointExp) {
				lookingCounter++;
				lookingTrig = false;
				sleep(sleepTime);
			} else if (lookingCounter > 5 || lookingTrig) {
				lookingTrig = true;
				lookingCounter = 0;
				ledManager("Blue", PollenIndicator);
				ledManager("Blue", NectarIndicator);
				if (lookingDirection) {

					degree += SearchSpeed;
					servoInput = degree / MaxDegree;
					limelightServo.setPosition(servoInput);
					sleep(sleepTime);
					if (degree >= MaxDegree) {
						lookingDirection = false;
					}
				} else if (!lookingDirection) {

					degree -= SearchSpeed;
					servoInput = degree / MaxDegree;
					limelightServo.setPosition(servoInput);
					sleep(sleepTime);
					if (degree <= 0) {
						lookingDirection = true;
					}
				}

			} else if (pinpointExp) {
				limelightServo.setPosition(180 - (pinpoint.getHeading(AngleUnit.DEGREES)) / MaxDegree);
			}

		}
	}

//	double normalizer(double tx) {
//		//TODO: Don't use this unless currently used tx min and max code is removed, this function should mostly be a drop in replacement
//		if (tx > txMax) {
//			txMax = tx;
//		} else if (tx > txMin) {
//			txMin = tx;
//		}
//		// where we update the centerpoint for the normalizer, we want to take both bounds and get the point between them (presumably where the camera's centerpoint is)
//		double centerpoint = (txMax + txMin) / 2;
//
//		// where we actually want to normalize the input tx to the normalized output from 1 to 0
//		return tx;
//		// TODO: Replace with the actual code.
//	}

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
}
