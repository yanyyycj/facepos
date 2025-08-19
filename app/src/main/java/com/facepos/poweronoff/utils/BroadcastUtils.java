package com.facepos.poweronoff.utils;

import android.content.Context;
import android.content.Intent;

//广播发送
public class BroadcastUtils {
    private static final String TAG = "BroadcastUtils";
    //发送延迟提醒广播
    public static void sendDelayTipBroadcast(Context context, boolean enable) {
        Intent requestPowerOffIntent = new Intent(AlarmConstant.ACTION_REQUEST_DELAY_TIP);
        context.sendBroadcast(requestPowerOffIntent);
        LogUtils.d(TAG, "发送关机广播");
    }


    //发送重启广播
    public static void reboot(Context context) {
        try{
            Intent reboot = new Intent(AlarmConstant.ACTION_REQUEST_REBOOT);
            reboot.putExtra("nowait", 1);
            reboot.putExtra("interval", 1);
            reboot.putExtra("window", 0);
            reboot.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(reboot);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    //系统关机广播
    public static void poweroff(Context context) {
        try {
            //未获取系统签名，将无法关机
            Intent shutdownInten = new Intent(AlarmConstant.ACTION_REQUEST_SHUTDOWN);
            shutdownInten.putExtra("android.intent.extra.KEY_CONFIRM", false);
            shutdownInten.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(shutdownInten);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //发送关机设置广播
    public static void sendOffBroadcast(Context context, boolean enable) {
        Intent requestPowerOffIntent = new Intent(AlarmConstant.ACTION_REQUEST_TIMER_POWER_OFF);
        requestPowerOffIntent.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
        requestPowerOffIntent.putExtra("isShowToast", enable);
        context.sendBroadcast(requestPowerOffIntent);
        LogUtils.d(TAG, "发送关机广播");
    }

    //发送开机广播
    public static void sendOnBroadcast(Context context, boolean enable) {
        Intent requestPowerOnIntent = new Intent(AlarmConstant.ACTION_REQUEST_TIMER_POWER_ON);
        requestPowerOnIntent.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
        requestPowerOnIntent.putExtra("isShowToast", enable);
        context.sendBroadcast(requestPowerOnIntent);
        LogUtils.d(TAG, "发送开机广播");
    }


}
