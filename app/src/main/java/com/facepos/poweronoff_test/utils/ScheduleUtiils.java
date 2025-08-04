/*
 * Copyright (C) 2023 xuexiangjys(xuexiangjys@163.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.facepos.poweronoff_test.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import com.facepos.poweronoff_test.BuildConfig;
import com.facepos.poweronoff_test.receiver.TimerPowerReceiver;

public class ScheduleUtiils {

    private static ScheduleUtiils b;
    private ScheduleUtiils() {
    }

    public static ScheduleUtiils b(){
        if(b == null) b = new ScheduleUtiils();
        return b;
    }

    //延迟30分钟再提示
    public void scheduledelayTip(Context context){
        scheduleReceiver(context,0x30
                , new Intent(context , TimerPowerReceiver.class).setAction(AlarmConstant.ACTION_REQUEST_DELAY_TIP)
                ,BuildConfig.DEBUG ? 60000 : 1800000);
    }

    //取消30分钟再提示
    public void canceldelayTip(Context context){
        cancelReceiver(context,0x30 , new Intent(context , TimerPowerReceiver.class).setAction(AlarmConstant.ACTION_REQUEST_DELAY_TIP));
    }

    //取消定时提醒
    public void cancelSettingTip(Context context){
        cancelReceiver(context,0x20 , new Intent(context , TimerPowerReceiver.class).setAction(AlarmConstant.ACTION_SET_CHECK));
    }

    //定时设置提醒 一小时提醒一次
    public void scheduleSettingTip(Context context){
        scheduleReceiver(context,0x20
                , new Intent(context , TimerPowerReceiver.class).setAction(AlarmConstant.ACTION_SET_CHECK)
                , BuildConfig.DEBUG ? 60000 : 3600000);
    }

    //临时提醒,关机后就不会再提醒
    public void scheduleReceiver(Context context , int requestCode , Intent intent , int spaceTime){
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP , SystemClock.elapsedRealtime()+spaceTime , pendingIntent);
    }

    //临时重复提醒,关机后就不会再提醒
//    public void scheduleRepeatReceiver(Context context , int requestCode , Intent intent , int spaceTime){
//        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_CANCEL_CURRENT);
//        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
//        alarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP , SystemClock.elapsedRealtime()+spaceTime , spaceTime , pendingIntent);
//    }

    public void cancelReceiver(Context context ,int requestCode , Intent intent){
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pendingIntent);
    }
}
