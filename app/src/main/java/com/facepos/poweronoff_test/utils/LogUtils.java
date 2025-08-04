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

import android.util.Log;

import com.facepos.poweronoff_test.BuildConfig;


/**
 * 日志打印模块
 *
 */
public class LogUtils {

    //是否开启日志输出,在Debug状态下开启, 在Release状态下关闭以提高程序性能，Info和Error级别的日志不受影响。
    private static boolean DEBUG = BuildConfig.LOG_DEBUG;

    private final static String TAG = "TimePowerOff";

    /**
     * 设置是否输入日志
     * @param isDebug true:输出日志;false:不输出日志;
     */
    public static void setDebugLog(boolean isDebug) {
		DEBUG = isDebug;
	}

    /**
     * debug 日志
     * @param strLog 日志
     */
    public static void d(String strLog) {
        if (DEBUG)
            Log.d(TAG, strLog);
    }

    /**
     * debug 日志
     * @param tag TAG标记
     * @param strLog 日志
     */
    public static void d(String tag, String strLog) {
        if (DEBUG)
            Log.d(TAG, tag+" "+ strLog);
    }

    /**
     * waring 日志
     * @param strLog 日志
     */
    public static void w(String strLog) {
        if (DEBUG)
            Log.w(TAG, strLog);
    }

    /**
     * waring 日志
     * @param tag TAG标记
     * @param strLog 日志
     */
    public static void w(String tag, String strLog) {
        if (DEBUG)
            Log.w(TAG, tag+" "+ strLog);
    }

    /**
     * error 日志
     * @param strLog 日志
     */
    public static void e(String strLog) {
        Log.e(TAG, strLog);
    }

    /**
     * error 日志
     * @param tag TAG标记
     * @param strLog 日志
     */
    public static void e(String tag, String strLog) {
        Log.e(TAG, tag+" "+ strLog);
    }

    /**
     * info 日志
     * @param strLog 日志
     */
    public static void i(String strLog) {
        Log.i(TAG, strLog);
    }

    /**
     * info 日志
     * @param tag TAG标记
     * @param strLog 日志
     */
    public static void i(String tag, String strLog) {
        Log.i(TAG, tag+" "+ strLog);
    }

    /**
     * verbose 日志
     * @param strLog 日志
     */
    public static void v(String strLog) {
        if (DEBUG)
            Log.v(TAG, strLog);
    }
    /**
     * verbose 日志
     * @param tag TAG标记
     * @param strLog 日志
     */
    public static void v(String tag, String strLog) {
        Log.v(TAG, tag+" "+ strLog);
    }

}
