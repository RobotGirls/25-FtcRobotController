package org.firstinspires.ftc.teamcode.biobuzz2627.pinpointTurretTesting.mechanisms;

public interface UpdatableMechanism {
    void update();
    void stop();
    boolean faulted();
    String status();
}
