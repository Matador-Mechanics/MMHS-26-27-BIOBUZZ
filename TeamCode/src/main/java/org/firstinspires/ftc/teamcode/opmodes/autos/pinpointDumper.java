package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Autonomous
public class pinpointDumper extends OpMode {
	private GoBildaPinpointDriver pinpoint;

	@Override
	public void init() {
		pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
		pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
		pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
		pinpoint.setOffsets(-1.0310976552585411, 0.2351593235281481, DistanceUnit.INCH);
		pinpoint.initialize();
		pinpoint.resetPosAndIMU();
		pinpoint.recalibrateIMU();
		pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
	}

	@Override
	public void loop() {
		pinpoint.update();
		telemetry.addData("RawEncoderX", pinpoint.getEncoderX());
		telemetry.addData("RawEncoderY", pinpoint.getEncoderY());
		telemetry.addData("Heading", pinpoint.getHeading(AngleUnit.DEGREES));
		telemetry.addData("X", pinpoint.getPosX(DistanceUnit.INCH));
		telemetry.addData("X Vel", pinpoint.getVelX(DistanceUnit.INCH));
		telemetry.addData("Y", pinpoint.getPosY(DistanceUnit.INCH));
		telemetry.addData("Y Vel", pinpoint.getVelY(DistanceUnit.INCH));
		telemetry.update();
	}
}
