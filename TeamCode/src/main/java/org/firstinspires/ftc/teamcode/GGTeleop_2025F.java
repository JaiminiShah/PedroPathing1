package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;


@TeleOp(name="GGTeleop_2025F", group="GoldenGizmos")
 public class GGTeleop_2025F extends OpMode {
    //Motor variables
    HuskyLensTagDetector h1=new HuskyLensTagDetector(hardwareMap, "huskeyLens");
    DcMotor frontLeftMotor;
    DcMotor frontRightMotor;
    DcMotor backLeftMotor;
    DcMotor backRightMotor;
    DcMotor mainIntake;
    DcMotorEx Launcher1;
    DcMotorEx Launcher2;
    //second intake is the intake in the middle of the ramp
    DcMotor secondIntake;
    //why is is .8 and not 1?
    //governer
    double speedVariable=0.8;
    //Servo shooter;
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
        //init is initialize what it first does
        //runs when press initialize
        //runs once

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
        //shooter= hardwareMap.servo.get("shooter");
        //direction of motor
        backRightMotor.setDirection(DcMotor.Direction.REVERSE);
        frontRightMotor.setDirection(DcMotor.Direction.REVERSE);
        Launcher1.setDirection(DcMotorSimple.Direction.REVERSE);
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


    public void manualCoreHexAndServoControl() {
        // Manual control for the Core Hex intake
        if (gamepad2.dpad_left) {
            mainIntake.setPower(1.0);
        } else if (gamepad2.dpad_right) {
            mainIntake.setPower(-1.0);
        }else {
            mainIntake.setPower(0.0);
        }
        if (gamepad2.dpad_up){
            secondIntake.setPower(1.0);
        }else if (gamepad2.dpad_down){
            secondIntake.setPower(-1.0);
        }else {
            secondIntake.setPower(0);
        }
      /*  // Manual control for the hopper's servo
        if (gamepad1.dpad_left) {
            dservo.setPower(1);
        } else if (gamepad1.dpad_right) {
            servo.setPower(-1);
        } */
    }


    // Thanks to FTC16072 for sharing this code!!
  /*  public void drive(double forward, double right, double rotate) {
        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backLeftPower = forward - right + rotate;
        double backRightPower = forward + right - rotate;

        setPowers(frontLeftPower, frontRightPower, backLeftPower, backRightPower);
    }*/
    /**
     * This if/else statement contains the controls for the flywheel, both manual and auto.
     * Circle and Square will spin up ONLY the flywheel to the target velocity set.
     * The bumpers will activate the flywheel, Core Hex feeder, and servo to cycle a series of balls.
     */
    public void setFlywheelVelocity() {
        if (gamepad2.left_bumper) {
            farPowerAuto();
        } else if (gamepad2.right_bumper) {
            bankShotAuto();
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
    }
    /**
     * The far power velocity is intended for launching balls a few feet from the goal. It may require adjusting the deflector.
     * When running this function, the flywheel will spin up and the Core Hex will wait before balls can be fed.
     * The servo will spin until the bumper is released.
     */
    public void farPowerAuto() {
        ((DcMotorEx) Launcher1).setVelocity(farVelocity);
        ((DcMotorEx)Launcher2).setVelocity(farVelocity);
    }

    public void loop() {

        // This button choice was made so that it is hard to hit on accident,
        // it can be freely changed based on preference.
        // The equivalent button is start on Xbox-style controllers.
        if (gamepad1.options) {
            imu.resetYaw();
        }



        //Look at wheels to see which way they are moving
        float FLspeed = -gamepad1.left_stick_y + gamepad1.left_stick_x;
        float BLspeed = -gamepad1.left_stick_y - gamepad1.left_stick_x;
        float FRspeed = -gamepad1.right_stick_y - gamepad1.right_stick_x;
        float BRspeed = -gamepad1.right_stick_y + gamepad1.right_stick_x;
        //speed max and min
        backLeftMotor.setPower(Range.clip((-BLspeed * speedVariable), -1, 1));
        backRightMotor.setPower(Range.clip((BRspeed * speedVariable), -1, 1));
        frontLeftMotor.setPower(Range.clip((FLspeed * speedVariable), -1, 1));
        frontRightMotor.setPower(Range.clip((-FRspeed * speedVariable), -1, 1));


        //DriveTrain Speed Controls
        if (gamepad1.dpad_left) speedVariable -= 0.1;
        if (gamepad1.dpad_right) speedVariable += 0.1;


        //speedVariable = Range.clip(speedVariable, 0, 1);



        /*h1.scanForTags();
        if (h1.tagWasDetected()){
            bankShotAuto();
        }*/

        setFlywheelVelocity();
        manualCoreHexAndServoControl();



    }
}
