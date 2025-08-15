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

package com.facepos.poweronoff_test.receiver;

import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_OFF;
import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_OFF_CYCLE;
import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_OFF_TIME;
import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_ON;
import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_ON_CYCLE;
import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_ON_TIME;
//import static com.facepos.poweronoff_test.utils.RebootScheduler.keyPowerOffTime;

import android.annotation.SuppressLint;
import android.app.AlarmManager;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;

import com.facepos.poweronoff_test.R;
import com.facepos.poweronoff_test.activity.MainActivity;
import com.facepos.poweronoff_test.utils.AlarmConstant;
import com.facepos.poweronoff_test.utils.BroadcastUtils;
import com.facepos.poweronoff_test.utils.DataAndLogUtil;
import com.facepos.poweronoff_test.utils.LogUtils;
import com.facepos.poweronoff_test.utils.ScheduleUtiils;
import com.facepos.poweronoff_test.utils.RebootScheduler;

import java.util.Calendar;
import java.util.Objects;
import java.util.TimeZone;


public class TimerPowerReceiver extends BroadcastReceiver {
    private static final String TAG = "TimerPowerReceiver";
    public static final int POWER_OFF_WAKE_UP = 7;
    // Extra key to set the desired state change.
    public static final String ALARM_STATE_EXTRA = "intent.extra.alarm.state";
    // Extra key to set the global broadcast id.
    private static final String ALARM_GLOBAL_ID_EXTRA = "intent.extra.alarm.global.id";
    public static final String CHANGE_STATE_ACTION = "com.android.deskclock.change_state";

    public static final String keyPowerOffTime = AlarmConstant.KEY_POWER_OFF_TIME;
    private DataAndLogUtil dataUtil;
    @SuppressLint({"LongLogTag", "NewApi"})
    @Override
    public void onReceive(Context context, Intent intent) {
        LogUtils.d(TAG, "wyf:receive broadcast");
        dataUtil = new DataAndLogUtil(context);

        //监听app广播
        if (Objects.requireNonNull(intent.getAction()).equals(AlarmConstant.ACTION_REQUEST_TIMER_POWER_OFF)) {
            LogUtils.d(TAG, "开始执行定时关机检测流程");
            ShutDown(context, intent.getBooleanExtra("isShowToast", true));

            if(checkNotSet()){//没有完全设置开关机
                ScheduleUtiils.b().scheduleSettingTip(context);
            } else {
                ScheduleUtiils.b().cancelSettingTip(context);
            }
        } else if (intent.getAction().equals(AlarmConstant.ACTION_TIMER_POWER_OFF)) {
            Log.i(TAG, "com.android.jni.ssrd.TIMER_POWER_OFF");
            //显示倒计时弹窗
            //initDialog(context);

            context.startActivity(
                    new Intent(context, com.facepos.poweronoff_test.activity.DialogActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            .putExtra(com.facepos.poweronoff_test.activity.DialogActivity.EXTRA_TYPE, "powor_off")
                            .putExtra(com.facepos.poweronoff_test.activity.DialogActivity.EXTRA_DELAY, 60000L));

        } else if (intent.getAction().equals(AlarmConstant.ACTION_TIMER_REBOOT)) {
            Log.d(TAG, "收到重启弹窗广播");
            //显示重启倒计时弹窗
            //initRebootDialog(context);

            //结局主题不匹配的弹窗问题
            context.startActivity(
                    new Intent(context, com.facepos.poweronoff_test.activity.DialogActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            .putExtra(com.facepos.poweronoff_test.activity.DialogActivity.EXTRA_TYPE, "reboot")
                            .putExtra(com.facepos.poweronoff_test.activity.DialogActivity.EXTRA_DELAY, 60000L));

        } else if(intent.getAction().equals(AlarmConstant.ACTION_REQUEST_DELAY_TIP)){ //延迟30分钟
            //initDialog(context);
        } else if (Objects.requireNonNull(intent.getAction()).equals(AlarmConstant.ACTION_REQUEST_TIMER_POWER_ON)) {
           LogUtils.d(TAG, "开始执行定时开机机检测流程");
            PowerOn(context, intent.getBooleanExtra("isShowToast", true));

            if(checkNotSet()){//没有完全设置开关机
                ScheduleUtiils.b().scheduleSettingTip(context);
            } else {
                ScheduleUtiils.b().cancelSettingTip(context);
            }
        } else if (intent.getAction().equals(Intent.ACTION_BOOT_COMPLETED)) {//监听开机广播
           LogUtils.d(TAG, "onReceive: 开机广播");
            dataUtil.setBoolean(AlarmConstant.KEY_CLIENT_DIALOGED , false); //重置标志
           //检测是否设置，没有设置的话，弹窗提示

            if(checkNotSet()) { //没有完全设置开关机
                dialog2Client(context);
                return;
            }
            sendOffBroadcast(context, false);
            sendOnBroadcast(context, false);
        }
        else if (intent.getAction().equals(Intent.ACTION_TIME_CHANGED)) {//监听时间变化
           LogUtils.d(TAG, "onReceive: 时间变化");
            sendOffBroadcast(context, true);
            sendOnBroadcast(context, true);
        }
        else if (intent.getAction().equals(Intent.ACTION_TIMEZONE_CHANGED)) {//监听时区变化
           LogUtils.d(TAG, "onReceive: 时区变化");
            sendOffBroadcast(context, true);
            sendOnBroadcast(context, true);
        }
        else if(intent.getAction().equals(AlarmConstant.ACTION_SET_CHECK)){
            LogUtils.d(TAG, "未设置提醒");
            if(checkNotSet()){
                dialog2Client(context);
            }
        }
        else if (intent.getAction().equals("com.tzh.timepoweroff.action.ACTION_SET_TIMER")) {//接收外部数据
            LogUtils.d(TAG, "onReceive: 其他应用设置定时关机或者开机");
            if(intent.hasExtra(KEY_POWER_OFF)){
                boolean powerOffChecked = intent.getBooleanExtra(KEY_POWER_OFF, false);
                dataUtil.setBoolean(KEY_POWER_OFF, powerOffChecked);
                if(powerOffChecked){ //关机设置
                    dataUtil.setInt(KEY_POWER_OFF_CYCLE, intent.getIntExtra(KEY_POWER_OFF_CYCLE, 0));
                    dataUtil.setInt(KEY_POWER_OFF_TIME, intent.getIntExtra(KEY_POWER_OFF_TIME, 0));
                }
                ShutDown(context , false);
            }

            if(intent.hasExtra(KEY_POWER_ON)){
                boolean powerOnChecked = intent.getBooleanExtra(KEY_POWER_ON, false);
                dataUtil.setBoolean(KEY_POWER_ON, powerOnChecked);
                if(powerOnChecked) {//开机设置
                    dataUtil.setInt(KEY_POWER_ON_CYCLE, intent.getIntExtra(KEY_POWER_ON_CYCLE, 0));
                    dataUtil.setInt(KEY_POWER_ON_TIME, intent.getIntExtra(KEY_POWER_ON_TIME, 0));
                }
                PowerOn(context , false);
            }

            if(checkNotSet()){//没有完全设置开关机
                ScheduleUtiils.b().scheduleSettingTip(context);
            } else {
                ScheduleUtiils.b().cancelSettingTip(context);
            }

        }
        else if (intent.getAction().equals("com.facepos.poweronoff.action.REBOOT")){
            LogUtils.d(TAG, "设置每周按时重启");
            MainActivity.toastShow(context,"收到了重启广播");
            //time为5位数  11600表述周一16:00
            int time = intent.getIntExtra("time",-1);
            if(time==-1){
                time = 11600;
            }
           // dataUtil.setInt(keyPowerOffTime , time%10000);
            RebootScheduler.scheduleWeeklyReboot(context,time);
        }


    }

    private boolean checkNotSet(){
        boolean closed = dataUtil.getBoolean(AlarmConstant.KEY_TIMER_CLOSE, false);
        if(closed){ //已经关闭,不检查设置
            return false;
        }
        boolean setted = dataUtil.getBoolean(AlarmConstant.KEY_TIMER_SETTTINS , false);
        int powerCycle = dataUtil.getInt(AlarmConstant.KEY_POWER_CYCLE, 0); //定时周期
        int offTime = dataUtil.getInt(AlarmConstant.KEY_POWER_OFF_TIME, 0); //关机时间
//        int onTime = dataUtil.getInt(AlarmConstant.KEY_POWER_ON_TIME, 0); //开机时间
        return !setted || powerCycle == 0 || offTime < 0;
    }

    //未设置 弹窗提醒用户
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void dialog2Client(Context context) {
        if(dataUtil.getBoolean(AlarmConstant.KEY_CLIENT_DIALOGED , false)){
            return;
        }
        dataUtil.setBoolean(AlarmConstant.KEY_CLIENT_DIALOGED , true); //设置标志已经提示
        View root = LayoutInflater.from(context).inflate(R.layout.layout_poweroff_tip, null);
        AlertDialog alertDialog = new AlertDialog.Builder(context)
                .setCancelable(false).setView(root).create();
        root.findViewById(R.id.tvLater).setOnClickListener(v -> {
            alertDialog.dismiss();
            //继续提醒
            ScheduleUtiils.b().scheduleSettingTip(context);
        });
        root.findViewById(R.id.tvSetting).setOnClickListener(v -> {
            alertDialog.dismiss();
            context.startActivity(new Intent(context , MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        alertDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        alertDialog.setOnDismissListener(dialogInterface -> {
            Log.i(TAG , "重置未设置提示标志");
            dataUtil.setBoolean(AlarmConstant.KEY_CLIENT_DIALOGED , false); //重置标志
        });
        alertDialog.show();
//        WindowManager.LayoutParams p = alertDialog.getWindow().getAttributes(); //改变对话框大小
//        p.width = 800;
//        p.height = 500;
//        alertDialog.getWindow().setAttributes(p);
    }

    //倒计时对话框
//    private TextView mOffTextView;
//    private Handler mOffHandler;
//    private Timer mOffTime;
//    private Dialog mDialog;
//    private int delaySecond = 10;

    private void off(Context context) {
        BroadcastUtils.poweroff(context);
//        try {
//            //未获取系统签名，将无法关机
//            Intent shutdownInten = new Intent("com.android.internal.intent.action.REQUEST_SHUTDOWN");
//            shutdownInten.putExtra("android.intent.extra.KEY_CONFIRM", false);
//            shutdownInten.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            context.startActivity(shutdownInten);
//        }catch (Exception e){
//            e.printStackTrace();
//        }
    }

    private void reboot(Context context){
        BroadcastUtils.reboot(context);
    }

    CountDownTimer cdt = null;
    @SuppressLint({"LongLogTag", "HandlerLeak"})
    private void initDialog(final Context context) {
        int delayMillis = 60000;
        View root = LayoutInflater.from(context).inflate(R.layout.layout_shutdown_tip1, null);
        TextView tvTitle = root.findViewById(R.id.tvTitle);
        tvTitle.setText(String.format(context.getString(R.string.second_shutdown) , delayMillis));

        // 加载自定义标题布局
        TextView customTitle = (TextView) LayoutInflater.from(context)
                .inflate(R.layout.dialog_title, null);
        // 设置标题文本
        customTitle.setText(R.string.power_off_timer_alarm);

        AlertDialog mDialog = new AlertDialog.Builder(context)
                .setCustomTitle(customTitle)    //设置自定义
                .setTitle(R.string.power_off_timer_alarm)
                .setCancelable(false)
                .setView(root)
                .create();

        root.findViewById(R.id.tvNow).setOnClickListener(v -> { //立即关机
            if(cdt != null){
                Log.i(TAG , "取消关机倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
            off(context);
        });
        root.findViewById(R.id.tvDelay).setOnClickListener(v -> { //延迟30分钟
            if(cdt != null){
                Log.i(TAG , "取消关机倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
            int time = dataUtil.getInt(KEY_POWER_OFF_TIME, -1);//当前关机时间
            if(time >= 0){ //设置了关机时间
                ScheduleUtiils.b().scheduledelayTip(context);
            }

        });
        root.findViewById(R.id.tvSetting).setOnClickListener(v -> { //重设
            if(cdt != null){
                Log.i(TAG , "取消关机倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
            context.startActivity(new Intent(context , MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });

        //增加倒计时
        cdt = new CountDownTimer(delayMillis , 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTitle.setText(String.format(context.getString(R.string.second_shutdown) ,millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() { //倒计时结束,关机
                mDialog.dismiss();
                off(context);
            }
        };
        cdt.start();
        mDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        mDialog.show();
        Window window = mDialog.getWindow();
        WindowManager.LayoutParams p = window.getAttributes();
        p.width = 700;
        window.setAttributes(p);


    }


    @SuppressLint({"LongLogTag", "HandlerLeak"})
    private void initRebootDialog(final Context context) {
        int delayMillis = 60000;

        View root = LayoutInflater.from(context).inflate(R.layout.layout_shutdown_tip1, null);
        TextView tvTitle = root.findViewById(R.id.tvTitle);
        tvTitle.setText(String.format(context.getString(R.string.second_reboot), delayMillis/1000));
        TextView cancle =  root.findViewById(R.id.tvSetting);
        cancle.setText("取消");
        TextView rightNow = root.findViewById(R.id.tvNow);
        rightNow.setText("立即重启");
        rightNow.setVisibility(View.VISIBLE);
        TextView deley = root.findViewById(R.id.tvDelay);
        deley.setVisibility(View.GONE);

        // 加载自定义标题布局
        // TextView customTitle = (TextView) LayoutInflater.from(context)
        TextView customTitle = (TextView) LayoutInflater.from(context)
                .inflate(R.layout.dialog_title, null);
        // 设置标题文本
        customTitle.setText(R.string.reboot_timer_alarm);

        // AlertDialog mDialog = new AlertDialog.Builder(context)
        androidx.appcompat.app.AlertDialog mDialog = new androidx.appcompat.app.AlertDialog.Builder(context)
                .setCustomTitle(customTitle)    //设置自定义
                .setCancelable(false)
                .setView(root)
                .create();

        root.findViewById(R.id.tvNow).setOnClickListener(v -> { //立即重启
            if (cdt != null) {
                Log.i(TAG, "取消关机倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
            reboot(context);
        });

        root.findViewById(R.id.tvSetting).setOnClickListener(v -> { //取消
            if (cdt != null) {
                Log.i(TAG, "取消重启倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
        });

        //增加倒计时
        cdt = new CountDownTimer(delayMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTitle.setText(String.format(context.getString(R.string.second_shutdown), millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() { //倒计时结束,重启
                mDialog.dismiss();
                reboot(context);
            }
        };

        //增加倒计时
        cdt = new CountDownTimer(delayMillis , 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTitle.setText(String.format(context.getString(R.string.second_reboot) ,millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() { //倒计时结束,关机
                mDialog.dismiss();
            }
        }
;

        cdt.start();
        mDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        mDialog.show();
        Window window = mDialog.getWindow();
        WindowManager.LayoutParams p = window.getAttributes();
        p.width = 700;
        window.setAttributes(p);
    }

    //设置关机
    @RequiresApi(api = Build.VERSION_CODES.M)
    @SuppressLint({"WrongConstant", "LongLogTag"})
    private void ShutDown(Context context , boolean isShowToast) {
        isShowToast = false;
        boolean powerOffChecked = dataUtil.getBoolean(KEY_POWER_OFF, false);
        int powerOffCircle = dataUtil.getInt(KEY_POWER_OFF_CYCLE, 0);
        int powerOffTime = dataUtil.getInt(KEY_POWER_OFF_TIME, 0);
        if (powerOffChecked && (powerOffCircle != 0) && (powerOffTime >= 0) ) {
            int powerCloseHour = powerOffTime / 100;
            int powerCloseMenute = powerOffTime % 100;
            LogUtils.i(TAG, "ShutDown: 读出需要关机的时间 " + powerOffTime + " / 转换小时" + powerCloseHour +" / 转换分钟" + powerCloseMenute);


            long systemTime = System.currentTimeMillis();//java.lang.System.currentTimeMillis()，它返回从 UTC 1970 年 1 月 1 日午夜开始经过的毫秒数。
           LogUtils.i(TAG, "ShutDown:  当前时间为 " + systemTime);
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(systemTime);
//            String timeZone = TimeZone.getDefault().getDisplayName(false, TimeZone.SHORT);
//            calendar.setTimeZone(TimeZone.getTimeZone(timeZone)); //  这里时区需要设置一下，不然会有8个小时的时间差
            calendar.set(Calendar.HOUR_OF_DAY, powerCloseHour);
            calendar.set(Calendar.MINUTE, powerCloseMenute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            long selectTime = calendar.getTimeInMillis();   //计算出设定的时间

            //1 2 3 4 5 6 7 对应一周的 7 1 2 3 4 5 6
            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
            int nextDay = 0;

            //如果关机时间比现在时间早，说明至少要到第二天才能关机，否则可能在今天关机
            //但第二天可能不需要关机，假如没设置的话，对此需要判断过几天关机
            if(selectTime > systemTime) {
                //判断是否需要今天关机
                while(((powerOffCircle >> dayOfWeek) & 1) != 1) {
                    nextDay ++;
                    dayOfWeek = (dayOfWeek + 1) % 7;
                }
            } else {
                do {
                    nextDay ++;
                    dayOfWeek = (dayOfWeek + 1) % 7;
                } while(((powerOffCircle >> dayOfWeek) & 1) != 1);
            }
            selectTime += (long) nextDay * 24 * 60 *60 * 1000;
            Log.i(TAG, String.format("power off after %d day!", nextDay));


            Intent shutdownInten = new Intent(AlarmConstant.ACTION_TIMER_POWER_OFF);
            shutdownInten.addFlags(0x01000000);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, shutdownInten, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            try {
                AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, selectTime, pendingIntent);//更新api解决启动延时问题
            } catch (Exception e) {
                e.printStackTrace();
            }
            long useTime = selectTime - systemTime;

            int duringDay = (int) (useTime / 1000 / 3600 / 24);
            int duringHour = (int) (useTime / 1000 / 3600 % 24);
            int duringMinute = (int) (useTime / 1000 % 3600 / 60);
            int duringSecond = (int) (useTime / 1000 % 60);
           LogUtils.i(TAG, "ShutDown: 关机预计需要时间ms " + useTime);

            if (isShowToast) {
                if (duringHour == 0) {
                    MainActivity.toastShow(context, String.format(context.getString(R.string.min_sec_shutdown) , duringMinute , duringSecond));
                } else if (duringDay == 0) {
                    MainActivity.toastShow(context, String.format(context.getString(R.string.hour_min_sec_shutdown) , duringHour , duringMinute , duringSecond ));
                } else {
                    //  MainActivity.ToastShow(context, String.format("系统将在 %02d 天 %02d 小时 %02d 分 %02d 秒后关机！", duringDay, duringHour, duringMinute, duringSecond));
                }
            }

        } else {
            //尝试取消已经设定的定时关机
            Log.i(TAG, "Canel RequestPowerOff");
//            if (powerOffCircle == 0 && powerOffChecked)
//                MainActivity.toastShow(context, context.getString(R.string.non_choise_shutdown_data));
            Intent shutdownInten = new Intent(AlarmConstant.ACTION_TIMER_POWER_OFF);
            shutdownInten.addFlags(0x01000000);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, shutdownInten, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            try {
                AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                am.cancel(pendingIntent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    @SuppressLint({"LongLogTag", "WrongConstant", "NewApi"})
    private void PowerOn(Context context, boolean isShowToast) {
        isShowToast = false;
        boolean powerOnChecked = dataUtil.getBoolean(KEY_POWER_ON, false);
        int powerOnCircle = dataUtil.getInt(KEY_POWER_ON_CYCLE, 0);
        int powerOnTime = dataUtil.getInt(KEY_POWER_ON_TIME, 0);
        LogUtils.i(TAG, "PowerOn:  定时开机状态 = " + powerOnChecked + " / 开机时间 = " + powerOnTime + " / 开机重复次数 = " + powerOnCircle);
        if (powerOnChecked && (powerOnCircle != 0 ) && (powerOnTime >= 0) ) {
           LogUtils.i(TAG, "PowerOn: 开始计算定时开机");
            int powerOpenHour = powerOnTime / 100;
            int powerOpenMinute = powerOnTime % 100;

            long systemTime = System.currentTimeMillis();//java.lang.System.currentTimeMillis()，它返回从 UTC 1970 年 1 月 1 日午夜开始经过的毫秒数。
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(systemTime);
            String timeZone = TimeZone.getDefault().getDisplayName(false, TimeZone.SHORT);
            calendar.setTimeZone(TimeZone.getTimeZone(timeZone)); //  这里时区需要设置一下，不然会有8个小时的时间差
            calendar.set(Calendar.HOUR_OF_DAY, powerOpenHour);
            calendar.set(Calendar.MINUTE, powerOpenMinute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            long selectTime = calendar.getTimeInMillis();   //计算出设定的时间
            int selecYear = calendar.get(Calendar.YEAR);
            int selecMonth = calendar.get(Calendar.MONTH)+1;
            int selecDay = calendar.get(Calendar.DATE);
            int selecHour = calendar.get(Calendar.HOUR);
            int selecMinute = calendar.get(Calendar.MINUTE);
            LogUtils.i(TAG, "PowerOn: 设定的开机需时间ms " + selectTime+","+selecYear+","+selecMonth+","+selecDay+","+selecHour+":"+selecMinute);

            //1 2 3 4 5 6 7 对应一周的 7 1 2 3 4 5 6
            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
            int nextDay = 0;
            LogUtils.d(TAG, "PowerOn: dayOfWeek:"+dayOfWeek+",selectTime:"+selectTime+",systemTime:"+systemTime);
            //如果开机时间比现在时间早，说明至少要到第二天才能开机，否则可能在今天开机
            //但第二天可能不需要开机，假如没设置的话，对此需要判断过几天开机
            if(selectTime > systemTime) {
                //判断是否需要今天开机
                while(((powerOnCircle >> dayOfWeek) & 1) != 1) {
                    nextDay ++;
                    dayOfWeek = (dayOfWeek + 1) % 7;
                    LogUtils.d(TAG, "PowerOn new: dayOfWeek:"+dayOfWeek+",nextDay:"+nextDay);
                }
            } else {
                do {
                    nextDay ++;
                    dayOfWeek = (dayOfWeek + 1) % 7;
                    LogUtils.d(TAG, "PowerOn: dayOfWeek:"+dayOfWeek+",nextDay:"+nextDay);
                } while(((powerOnCircle >> dayOfWeek) & 1) != 1);
            }
            selectTime += nextDay * 24 * 60 * 60 * 1000L;
           LogUtils.i(TAG, String.format("power on after %d day!", nextDay));

            long useTime = selectTime - systemTime;
            boolean ret = false;
            /*try {
                AlarmControl loadJNI = new AlarmControl();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { //Android11以上版本
                    ret = loadJNI.setRTCAlarm(selectTime / 1000); //Android 11不兼容
                }
            }catch (Exception e){
                e.printStackTrace();
            }*/
            LogUtils.i(TAG, "设置定时开机 - " + ret+",useTime:"+useTime+",selectTime:"+selectTime+",dayOfWeek:"+dayOfWeek);
            if(!ret){
                if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.R) {//兼容Android11以上版本
                    timedSetAlarm(selectTime);
                }
//                Intent shutdownIntent = new Intent("com.android.jni.ssrd.TIMER_POWER_ON");
//                shutdownIntent.addFlags(0x01000000);
                try {
    //                PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, shutdownIntent, PendingIntent.FLAG_CANCEL_CURRENT);
                    AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    //                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, selectTime, pendingIntent);//更新api解决启动延时问题
    //                long timeInMillis = nextAlarm.getAlarmTime().getTimeInMillis();

                    Intent stateChangeIntent = new Intent();
                    stateChangeIntent.setAction(CHANGE_STATE_ACTION);
                    stateChangeIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                    stateChangeIntent.addCategory("ALARM_MANAGER");
                    stateChangeIntent.putExtra(ALARM_GLOBAL_ID_EXTRA, 1);
                    stateChangeIntent.putExtra(ALARM_STATE_EXTRA, 5);
                    // Power off alarm should use the different pendingIntent to normal alarm
                    PendingIntent pendingIntent2 = PendingIntent.getBroadcast(context, 0,
                            stateChangeIntent, PendingIntent.FLAG_UPDATE_CURRENT |
                                    PendingIntent.FLAG_IMMUTABLE);
                    // MtkAlarmManagerService.java schedulePoweroffAlarm function triggerAtTime will be subtract 150*1000
                    am.setExact(/*AlarmManager.RTC_WAKEUP*/ POWER_OFF_WAKE_UP, selectTime + 150000, pendingIntent2);
                    LogUtils.i(TAG, "设置定时开机 -setExact selectTime:"+(selectTime + 150000));
                }catch (Exception e){
                    e.printStackTrace();
                }
            }

            int duringDay = (int) (useTime / 1000 / 3600 / 24);
            int duringHour = (int) (useTime/ 1000 / 3600 % 24);
            int duringMinute = (int) (useTime / 1000 % 3600 / 60);
            int duringSecond = (int) (useTime / 1000 % 60);
            LogUtils.i(TAG, "PowerOn: 开机预计需要时间ms " + useTime+","+duringDay+","+duringHour+":"+duringMinute+":"+duringSecond);
            if (isShowToast) {
                if (duringHour == 0) {
                    MainActivity.toastShowDown(context, String.format(context.getString(R.string.min_sec_boot), duringMinute, duringSecond));
                } else if (duringDay == 0) {
                    MainActivity.toastShowDown(context, String.format(context.getString(R.string.hour_min_sec_boot), duringHour, duringMinute, duringSecond));
                } else {
                    MainActivity.toastShowDown(context, String.format(context.getString(R.string.day_hour_min_sec), duringDay, duringHour, duringMinute, duringSecond));
                }
            }
        }
        else {
           LogUtils.d(TAG, "PowerOn: 取消定时开机");
//            if (powerOnCircle == 0 && powerOnChecked)
//                MainActivity.toastShow(context, String.format(context.getString(R.string.non_choise_boot_date)));
        }
    }

    @SuppressLint("LongLogTag")
    private void sendOffBroadcast(Context context, boolean enable) {
//        Intent requestPowerOffIntent = new Intent("com.android.jni.ssrd.REQUEST_TIMER_POWER_OFF");
//        requestPowerOffIntent.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
//        requestPowerOffIntent.putExtra("isShowToast", enable);
//        context.sendBroadcast(requestPowerOffIntent);
//       LogUtils.d(TAG, "发送关机广播");
        BroadcastUtils.sendOffBroadcast(context, enable);
    }

    @SuppressLint("LongLogTag")
    private void sendOnBroadcast(Context context, boolean enable) {
//        Intent requestPowerOnIntent = new Intent("com.android.jni.ssrd.REQUEST_TIMER_POWER_ON");
//        requestPowerOnIntent.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
//        requestPowerOnIntent.putExtra("isShowToast", enable);
//        context.sendBroadcast(requestPowerOnIntent);
//       LogUtils.d(TAG, "发送开机广播");
        BroadcastUtils.sendOnBroadcast(context , enable);
    }
    private void timedSetAlarm(long time) {
        LogUtils.i(TAG, "PowerOn: timedSetAlarm:"+time);
        String cmds = String.format("echo %02d > sys/class/rtc/rtc0/setalarm \\n",time);
//        String[] cmds = new String[]{"logcat", "-v", "time", "*:v"};
//        List<String> cmds = new ArrayList<String>();  //设置命令logcat -c 清除日志
//        cmds.add("su");
//        cmds.add(String.format("echo %02d > sys/class/rtc/rtc0/setalarm \\n",time));
        try {
//            Process exeEcho = Runtime.getRuntime().exec(cmds.toArray(new String[cmds.size()]));
            Process exeEcho = Runtime.getRuntime().exec(cmds);
            exeEcho.waitFor();
        } catch (Exception e) {
            Log.e("Exception", e.getMessage());
        }
    }
}
