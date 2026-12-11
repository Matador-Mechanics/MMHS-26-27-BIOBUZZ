package org.firstinspires.ftc.teamcode.opmodes.testing;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.controller.PIDFController;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.psilynx.psikit.ftc.autolog.PsiKitNoAutoLog;

@Autonomous
@PsiKitNoAutoLog
public class AutoDrive extends OpMode {
	MotorEx fL, fR, bL, bR;
	Servo RampServo;
	private GoBildaPinpointDriver pinpoint;

	@Override
	public void init() {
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

		pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
		pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
		pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
		pinpoint.setOffsets(-1.0310976552585411, 0.2351593235281481, DistanceUnit.INCH);
		pinpoint.initialize();
		pinpoint.recalibrateIMU();
		pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
	}

	double Fpower = 0.5;
	double FMinPower = .3;
    double TPower = 0.7;
    double TMinPower = .3;
	double Correction = 1.5;
	double Initalx;
    double InitalDeg;
	double buffer = 10;
    double angle = 90;



	@Override
	public void start() {
		//forward(12, Fpower, FMinPower, buffer, Correction);

	}


	@Override
	public void loop() {
		pinpoint.update();
		telemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
		telemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
        telemetry.addData("xHeading", pinpoint.getHeading(AngleUnit.DEGREES));
        telemetry.addData("xDegree", -(pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg));
        telemetry.addData("desired angle", angle);
        telemetry.addData("heading error", angle + (pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg));
		telemetry.update();

        if (gamepad1.dpadDownWasPressed()) {
            angle--;
        }
        if (gamepad1.dpadUpWasPressed()) {
            angle++;
        }

        if (gamepad1.psWasPressed()) {
            TurnRight(angle, TPower, TMinPower, 15, Correction);
        }


//        pinpoint.getPosX(DistanceUnit.INCH);
//        if
//        double[] motorPower = forward();
//        fL.motor.setPower(motorPower[0]);
//        fR.motor.setPower(motorPower[1]);
//        bL.motor.setPower(motorPower[2]);
//        bR.motor.setPower(motorPower[3]);
	}

	public void forward(double Distance, double LocalPower, double LocalMinPower, double buffer, double correction) {
		Initalx = pinpoint.getPosX(DistanceUnit.INCH);
		double power;
		double error;
		while (pinpoint.getPosX(DistanceUnit.INCH) - Initalx <= Distance - buffer) {
			pinpoint.update();
			fL.motor.setPower(LocalPower);
			fR.motor.setPower(LocalPower);
			bL.motor.setPower(LocalPower);
			bR.motor.setPower(LocalPower);
			telemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
			telemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			telemetry.update();
		}

		while (pinpoint.getPosX(DistanceUnit.INCH) - Initalx <= Distance) {
			error = Distance - (pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
			power = LocalPower - correction * ((LocalPower - LocalMinPower) / buffer) * (buffer - error);
			PIDFController forwardPIDF = new PIDFController(new PIDFCoefficients(1, 1, 1, 1));
			forwardPIDF.calculate(pinpoint.getPosX(DistanceUnit.INCH), 12);
			fL.motor.setPower(power);
			fR.motor.setPower(power);
			bL.motor.setPower(power);
			bR.motor.setPower(power);
			pinpoint.update();
		}
		fL.motor.setPower(0);
		fR.motor.setPower(0);
		bL.motor.setPower(0);
		bR.motor.setPower(0);


	}
    public void backward(double Distance, double LocalPower, double LocalMinPower, double buffer, double correction) {
        Initalx = pinpoint.getPosX(DistanceUnit.INCH);
        double power;
        double error;
        while (pinpoint.getPosX(DistanceUnit.INCH) - Initalx <= Distance - buffer) {
            pinpoint.update();
            fL.motor.setPower(-LocalPower);
            fR.motor.setPower(-LocalPower);
            bL.motor.setPower(-LocalPower);
            bR.motor.setPower(-LocalPower);
            telemetry.addData("xPos", pinpoint.getPosX(DistanceUnit.INCH));
            telemetry.addData("xDist", pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
            telemetry.update();
        }

        while (pinpoint.getPosX(DistanceUnit.INCH) - Initalx <= Distance) {
            error = Distance - (pinpoint.getPosX(DistanceUnit.INCH) - Initalx);
            power = LocalPower - correction * ((LocalPower - LocalMinPower) / buffer) * (buffer - error);
            PIDFController forwardPIDF = new PIDFController(new PIDFCoefficients(1, 1, 1, 1));
            forwardPIDF.calculate(pinpoint.getPosX(DistanceUnit.INCH), 12);
            fL.motor.setPower(-power);
            fR.motor.setPower(-power);
            bL.motor.setPower(-power);
            bR.motor.setPower(-power);
            pinpoint.update();
        }
        fL.motor.setPower(0);
        fR.motor.setPower(0);
        bL.motor.setPower(0);
        bR.motor.setPower(0);


    }

    public void TurnRight(double Angle, double LocalPower, double LocalMinPower, double buffer, double correction) {
        InitalDeg = pinpoint.getHeading(AngleUnit.DEGREES);
        double power;
        double error;
        while (-(pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg) <= Angle - buffer) {
            pinpoint.update();
            fL.motor.setPower(LocalPower);
            fR.motor.setPower(-LocalPower);
            bL.motor.setPower(LocalPower);
            bR.motor.setPower(-LocalPower);
            telemetry.addData("xHeading", pinpoint.getHeading(AngleUnit.DEGREES));
            telemetry.addData("xDegree", -(pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg));
            telemetry.update();
        }

        while (-(pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg) <= Angle) {
            error = Angle + (pinpoint.getHeading(AngleUnit.DEGREES) - InitalDeg);
            power = LocalPower - correction * ((LocalPower - LocalMinPower) / buffer) * (buffer - error);
            PIDFController forwardPIDF = new PIDFController(new PIDFCoefficients(1, 1, 1, 1));
            forwardPIDF.calculate(pinpoint.getPosX(DistanceUnit.INCH), 12);
            fL.motor.setPower(power);
            fR.motor.setPower(-power);
            bL.motor.setPower(power);
            bR.motor.setPower(-power);
            pinpoint.update();
        }
        fL.motor.setPower(0);
        fR.motor.setPower(0);
        bL.motor.setPower(0);
        bR.motor.setPower(0);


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
