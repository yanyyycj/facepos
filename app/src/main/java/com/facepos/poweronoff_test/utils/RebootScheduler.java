package com.facepos.poweronoff_test.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import java.util.Calendar;

public class RebootScheduler {
    private static final boolean debug = true;
    private static final String TAG = "TZH " + RebootScheduler.class.getSimpleName();

    public static void scheduleWeeklyReboot(Context context,int time) {
        int week = time/10000;
        int daytime = time%10000;
        int h = daytime/100;
        int m = daytime%100;
        try{
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(Intent.ACTION_REBOOT);
            intent.putExtra("nowait", 1);
            intent.putExtra("interval", 1);
            intent.putExtra("window", 0);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            // 设置每周一16:00触发
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, h);
            calendar.set(Calendar.MINUTE, m);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); // 设置周一
            if(debug)Log.d(TAG, " Calendartime: " + calendar.getTimeInMillis()+",cur:"+System.currentTimeMillis());
            // 若当前时间已过，则顺延到下一周
            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                calendar.add(Calendar.WEEK_OF_YEAR, week);
            }

            // 使用精确唤醒闹钟（适配 Android 14 的 Doze 模式）
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
                Log.d(TAG, " Calendartime setExactAndAllowWhileIdle: " + calendar.getTimeInMillis());
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            calendar.getTimeInMillis(),
                            pendingIntent
                    );
                    if(debug)Log.d(TAG, " Calendartime setExact: " + calendar.getTimeInMillis());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}