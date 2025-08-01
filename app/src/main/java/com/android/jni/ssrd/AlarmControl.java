package com.android.jni.ssrd;

public class AlarmControl {
    static {
        System.loadLibrary("rtc_control");
    }

    public native boolean setRTCAlarm(long second);
}
