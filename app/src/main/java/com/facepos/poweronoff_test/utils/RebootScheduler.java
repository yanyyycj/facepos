package com.facepos.poweronoff_test.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class RebootScheduler {
    private static final boolean debug = true;
    private static final String TAG = "TZH " + RebootScheduler.class.getSimpleName();

    /**
     * time 编码：W HHmm
     *  - W: 1..7 表示 周一..周日
     *  - HHmm: 小时分钟，例如 1630
     */
    public static void scheduleWeeklyReboot(Context context,int time) {
        int week = time / 10000;          // 1..7 (周一..周日)
        int daytime = time % 10000;       // HHmm
        int h = daytime / 100;
        int m = daytime % 100;


        try{
  //          AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            // 1) 计算计划重启时间
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, h);
            calendar.set(Calendar.MINUTE, m);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            // 将 1..7(周一..周日) 映射为 Calendar 的常量(周日=1..周六=7)
            int calendarWeekDay = (week % 7) + 1; // 1->2(MON), ..., 6->7(SAT), 7->1(SUN)
            calendar.set(Calendar.DAY_OF_WEEK, calendarWeekDay);

            if(debug) Log.d(TAG, "Target week="+week+", calendarWeekDay="+calendarWeekDay+", h="+h+", m="+m+", ts="+calendar.getTimeInMillis());

            // 若目标时间已过，则顺延到下一周（+7天）
            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 7);
            }


            // 定义时间格式（根据需求调整）
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            // 将Calendar的时间转换为格式化的字符串
            String formattedTime = sdf.format(calendar.getTime());
            Log.d(TAG, "scheduleWeeklyReboot: " + formattedTime);

            long selectTime = calendar.getTimeInMillis();   //计算出设定的时间
            long systemTime = System.currentTimeMillis();
            long useTime = selectTime - systemTime;

            LogUtils.i(TAG, "ShutDown: 距离关机剩余时间ms " + useTime);

            Intent shutdownInten = new Intent(AlarmConstant.ACTION_TIMER_POWER_OFF);
            shutdownInten.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, shutdownInten, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, selectTime, pendingIntent);//更新api解决启动延时问题
            }



//            // 3) 安排实际重启
//            Intent intent = new Intent(Intent.ACTION_REBOOT);
//            intent.putExtra("nowait", 1);
//            intent.putExtra("interval", 1);
//            intent.putExtra("window", 0);
//            PendingIntent pendingIntent = PendingIntent.getBroadcast(
//                    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                alarmManager.setExactAndAllowWhileIdle(
//                        AlarmManager.RTC_WAKEUP,
//                        rebootAt,
//                        pendingIntent
//                );
//                Log.d(TAG, "set reboot at: " + rebootAt);
//            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
//                alarmManager.setExact(AlarmManager.RTC_WAKEUP, rebootAt, pendingIntent);
//                if(debug) Log.d(TAG, "setExact reboot at: " + rebootAt);
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}