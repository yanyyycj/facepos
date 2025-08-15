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

public class AlarmConstant {


    //action

    //延迟30分钟提醒
    public static final String ACTION_REQUEST_DELAY_TIP = "com.android.jni.ssrd.REQUEST_DELAY_TIP";

    //设置提醒 1小时一次
    public static final String ACTION_SET_CHECK = "com.facepos.poweronoff.action.ACTION_SET_CHECK";

    //关机60秒提醒
    public static final String ACTION_TIMER_POWER_OFF = "com.android.jni.ssrd.TIMER_POWER_OFF";

    //重启60秒提醒
    public static final String ACTION_TIMER_REBOOT = "com.facepos.poweronoff.action.TIMER_REBOOT";

    //开机设置广播
    public static final String ACTION_REQUEST_TIMER_POWER_ON = "com.android.jni.ssrd.REQUEST_TIMER_POWER_ON";

    //关机设置广播
    public static final String ACTION_REQUEST_TIMER_POWER_OFF = "com.android.jni.ssrd.REQUEST_TIMER_POWER_OFF";

    //系统关机
    public static final String ACTION_REQUEST_SHUTDOWN = "com.android.internal.intent.action.REQUEST_SHUTDOWN";

    //系统重启
    public static final String ACTION_REQUEST_REBOOT = "android.intent.action.REBOOT";

    // ------------------

    //是否提示过
    public static final String KEY_CLIENT_DIALOGED = "client_dialoged";

    //定时的开闭设置
    public static String KEY_TIMER_SETTTINS = "timer_settings";//定时状态
    public static String KEY_TIMER_CLOSE = "timer_close";//关闭状态 关闭状态不弹窗提示设置
    public static String KEY_POWER_CYCLE = "power_cycle";//重复周期

    //设置开关，统一开关设置
    public static String KEY_POWER_OFF = KEY_TIMER_SETTTINS;//定时关机状态
    public static String KEY_POWER_ON = KEY_TIMER_SETTTINS;//定时开机状态

    public static String KEY_POWER_OFF_TIME = "timer_power_close_time";//关机时间
    public static String KEY_POWER_ON_TIME = "timer_power_open_time";//开机时间

    //统一重复周期的设置
    public static String KEY_POWER_OFF_CYCLE = KEY_POWER_CYCLE;//关机重复次数
    public static String KEY_POWER_ON_CYCLE = KEY_POWER_CYCLE;//开机重复次数
}
