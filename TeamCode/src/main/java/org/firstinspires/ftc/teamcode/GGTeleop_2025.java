package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;


@TeleOp()
public class GGTeleop_2025 extends OpMode {
    HuskyLensTagDetector h1=new HuskyLensTagDetector(hardwareMap, "huskeyLens");
    DcMotor frontLeftMotor;
    DcMotor frontRightMotor;
    DcMotor backLeftMotor;
    DcMotor backRightMotor;
    DcMotor mainIntake;
    DcMotorEx Launcher1;
    DcMotorEx Launcher2;
    DcMotor secondIntake;
    Servo shooter;
    final String TELEOP = "TELEOP";
    final String AUTO_BLUE = "AUTO BLUE";
    final String AUTO_RED = " AUTO RED";
    String operationSelected = TELEOP;
    double WHEELS_INCHES_TO_TICKS = (28 * 5 * 3) / (3 * Math.PI);
    ElapsedTime autoLaunchTimer = new ElapsedTime();
    ElapsedTime autoDriveTimer = new ElapsedTime();
    int bankVelocity = 1500;
    int farVelocity = 3000;
    int maxVelocity = 3500;

    IMU imu;
    // Setting our velocity targets. These values are in ticks per second!
  /*  private static final int bankVelocity = 1300;
    private static final int farVelocity = 1900;
    private static final int maxVelocity = 2200;*/

    @Override
    public void init() {


        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot revHubOrientationOnRobot =
                new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP,
                        RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
        imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));
        frontLeftMotor = hardwareMap.dcMotor.get("front_left_motor");
        frontRightMotor = hardwareMap.dcMotor.get("front_right_motor");
        backLeftMotor = hardwareMap.dcMotor.get("back_left_motor");
        backRightMotor = hardwareMap.dcMotor.get("back_right_motor");
        mainIntake=hardwareMap.dcMotor.get("intake");
        Launcher1= (DcMotorEx) hardwareMap.dcMotor.get("launcher1");
        Launcher2=(DcMotorEx) hardwareMap.dcMotor.get("launcher2");
        secondIntake= hardwareMap.dcMotor.get("intake1");
        shooter= hardwareMap.servo.get("shooter");

        backRightMotor.setDirection(DcMotor.Direction.REVERSE);
        frontRightMotor.setDirection(DcMotor.Direction.REVERSE);
        Launcher2.setDirection(DcMotorSimple.Direction.REVERSE);
        mainIntake.setDirection(DcMotorSimple.Direction.REVERSE);
        secondIntake.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Launcher1.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        Launcher2.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        mainIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        secondIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);





    }

    public void driveFieldRelative(double forward, double right, double rotate) {
        double robotAngle = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        // convert to polar
        double theta = Math.atan2(forward, right);
        double r = Math.hypot(forward, right);
        // rotate angle
        theta = AngleUnit.normalizeRadians(theta - robotAngle);
        // convert back to cartesian
        double newForward = r * Math.sin(theta);
        double newRight = r * Math.cos(theta);
        drive(newForward, newRight, rotate);
    }
    public void manualCoreHexAndServoControl() {
        // Manual control for the Core Hex intake
        if (gamepad2.dpad_left) {
            mainIntake.setPower(1.0);
        } else if (gamepad2.dpad_right) {
            mainIntake.setPower(-1.0);
        }
      /*  // Manual control for the hopper's servo
        if (gamepad1.dpad_left) {
            dservo.setPower(1);
        } else if (gamepad1.dpad_right) {
            servo.setPower(-1);
        } */
    }
    public void setPowers(double frontLeftPower, double frontRightPower, double backLeftPower, double backRightPower) {
        double maxSpeed = 1.0;
        maxSpeed = Math.max(maxSpeed, Math.abs(frontLeftPower));
        maxSpeed = Math.max(maxSpeed, Math.abs(frontRightPower));
        maxSpeed = Math.max(maxSpeed, Math.abs(backLeftPower));
        maxSpeed = Math.max(maxSpeed, Math.abs(backRightPower));

        frontLeftPower /= maxSpeed;
        frontRightPower /= maxSpeed;
        backLeftPower /= maxSpeed;
        backRightPower /= maxSpeed;

        frontLeftMotor.setPower(frontLeftPower);
        frontRightMotor.setPower(frontRightPower);
        backLeftMotor.setPower(backLeftPower);
        backRightMotor.setPower(backRightPower);
    }

    // Thanks to FTC16072 for sharing this code!!
    public void drive(double forward, double right, double rotate) {
        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backLeftPower = forward - right + rotate;
        double backRightPower = forward + right - rotate;

        setPowers(frontLeftPower, frontRightPower, backLeftPower, backRightPower);
    }
    /**
     * This if/else statement contains the controls for the flywheel, both manual and auto.
     * Circle and Square will spin up ONLY the flywheel to the target velocity set.
     * The bumpers will activate the flywheel, Core Hex feeder, and servo to cycle a series of balls.
     */
    public void setFlywheelVelocity() {
        if (gamepad2.options) {
            Launcher1.setPower(-1.0);
            Launcher2.setPower(-1.0);
        } else if (gamepad2.left_bumper) {
            farPowerAuto();
        } else if (gamepad2.right_bumper) {
            bankShotAuto();
        } else if (gamepad2.circle) {
            ((DcMotorEx) Launcher1).setVelocity(bankVelocity);
            ((DcMotorEx) Launcher2).setVelocity(bankVelocity);

        } else if (gamepad2.square) {
            ((DcMotorEx) Launcher1).setVelocity(maxVelocity);
            ((DcMotorEx) Launcher2).setVelocity(maxVelocity);

        } else {
            ((DcMotorEx) Launcher1).setVelocity(0);
            ((DcMotorEx) Launcher2).setVelocity(0);
            mainIntake.setPower(0);
            // The check below is in place to prevent stuttering with the servo. It checks if the servo is under manual control!
           /* if (!gamepad1.dpad_right && !gamepad1.dpad_left) {
                servo.setPower(0);
            }*/
        }
    }
    /**
     * The bank shot or near velocity is intended for launching balls touching or a few inches from the goal.
     * When running this function, the flywheel will spin up and the Core Hex will wait before balls can be fed.
     * The servo will spin until the bumper is released.
     */
    public void bankShotAuto() {
        ((DcMotorEx) Launcher1).setVelocity(bankVelocity);
        ((DcMotorEx) Launcher2).setVelocity(bankVelocity);
        Launcher1.setPower(-1.0);
        Launcher2.setPower(-1.0);
        //servo.setPower(-1);
        if ((((DcMotorEx) Launcher1).getVelocity() >= bankVelocity - 50) && (((DcMotorEx)Launcher2).getVelocity()>=bankVelocity-50)) {
            mainIntake.setPower(1);
        } else {
            mainIntake.setPower(0);
        }
    }
    /**
     * The far power velocity is intended for launching balls a few feet from the goal. It may require adjusting the deflector.
     * When running this function, the flywheel will spin up and the Core Hex will wait before balls can be fed.
     * The servo will spin until the bumper is released.
     */
    public void farPowerAuto() {
        ((DcMotorEx) Launcher1).setVelocity(farVelocity);
        ((DcMotorEx)Launcher2).setVelocity(farVelocity);
        Launcher1.setPower(-0.5);
        Launcher2.setPower(-0.5);
        //servo.setPower(-1);
        if ((((DcMotorEx) Launcher1).getVelocity() >= farVelocity - 100) && (((DcMotorEx) Launcher2).getVelocity() >= farVelocity - 100)){
            mainIntake.setPower(1);
        } else {
            mainIntake.setPower(0);
        }
    }

    public void loop() {
        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;
        h1.scanForTags();
        if (h1.tagWasDetected()){
            bankShotAuto();
        }
        driveFieldRelative(forward, right, rotate);
        setFlywheelVelocity();
        manualCoreHexAndServoControl();



    }
}
