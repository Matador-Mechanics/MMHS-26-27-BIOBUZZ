package org.firstinspires.ftc.teamcode.globals;

import com.seattlesolvers.solverslib.geometry.Pose2d;
import com.seattlesolvers.solverslib.geometry.Translation2d;

import java.util.Map;

public class constants {
	public static final int rlogPort = 5500;
	public enum Alliance {
		BLUE,
		RED,
		UNKNOWN
	}

	public enum HiveSide {
		BLUE,
		RED,
		UNKNOWN
	}

	public enum Driver {
		J,
		F,
		K,
		P,
		UNKNOWN
	}

	public static final Map<String, String> hardwareStrings = Map.ofEntries(
			Map.entry("fL", "frontLeft"),
			Map.entry("fR", "frontRight"),
			Map.entry("bL", "backLeft"),
			Map.entry("bR", "backRight"),
			Map.entry("intakeMotor", "intakeMotor"),
			Map.entry("pollenMotor", "pollenMotor"),
			Map.entry("pollenDoor", "pollenDoor"),
			Map.entry("pollenHood", "pollenHood"),
			Map.entry("nectarMotor", "nectarMotor"),
			Map.entry("nectarDoor", "nectarDoor"),
			Map.entry("nectarHood", "nectarHood"),
			Map.entry("flowerRamp","flowerRamp"),
			Map.entry("pinpoint", "pinpoint")
	);

	public static final double INTAKESPEED = 500; //RPM

	public static final Translation2d NECTARHOODOFFSET = new Translation2d(-3.5,14.25);
	public static final Translation2d POLLENHOODOFFSET = new Translation2d(3.5,13.5);
	public static final double NECTARHOODRATIO = 58d / 19;
	public static final double POLLENHOODRATIO = 48d / 19;
}
