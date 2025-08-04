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

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

public class DataAndLogUtil {
    //用于存储各种数据以及记录Log功能
    private static final String TAG = "xzong DataAndLogUtil";
    private final static String TESTBOX_DATA = "testbox_data";
    private SharedPreferences.Editor editor;
    private SharedPreferences reader;

    public DataAndLogUtil(Context context) {
        editor = context.getSharedPreferences(TESTBOX_DATA, Context.MODE_PRIVATE).edit();
        reader = context.getSharedPreferences(TESTBOX_DATA, Context.MODE_PRIVATE);
        editor.apply();
    }

    public void setLong(String name, long value) { editor.putLong(name, value); editor.apply(); }
    public void setInt(String name, int value) { editor.putInt(name, value); editor.apply(); }
    public void setBoolean(String name, boolean value) { editor.putBoolean(name, value); editor.apply(); }
    public void setString(String name, String value) { editor.putString(name, value); editor.apply(); }

    public long getLong(String name, long defValue) { return reader.getLong(name, defValue); }
    public int getInt(String name, int defValue) { return reader.getInt(name, defValue); }
    public boolean getBoolean(String name, boolean defValue) { return reader.getBoolean(name, defValue); }
    public String getString(String name, String defValue) { return reader.getString(name, defValue); }


    public void setIntFromSet(String name, Set<String> set) {
        int intValue = 0;
        for (String value : set) {
            try {
                intValue |= 1 << Integer.parseInt(value);
            } catch (NumberFormatException e) {
               LogUtils.d(TAG, "setIntFromSet:" + e);

            }
        }
        setInt(name, intValue);
    }

    public Set<String> getSetFromInt(String name) {
        int intValue = getInt(name, 0);
        Set<String> set = new HashSet<String>();

        for(int i = 0; i < 7; i++) {
            if (((intValue >> i) & 1) == 1) {
                set.add(String.valueOf(i));
            }
        }
        return set;
    }

    public int setTestResult(String name, boolean result, TextView textView) {
        int successCount = getInt(name + "success", 0);
        int failCount = getInt(name + "fail", 0);

        LogUtils.d(TAG, "setTestResult:  name = " + name);
        LogUtils.d(TAG, "setTestResult:  result = " + result);
        if (result) {
            successCount += 1;
            setInt(name + "success", successCount);
        } else {
            failCount += 1;
            setInt(name + "fail", failCount);
            //recordLog(name);
        }
        LogUtils.d(TAG, "setTestResult:  successCount = " + successCount);
        LogUtils.d(TAG, "setTestResult:  failCount = " + failCount);

        int count = successCount + failCount;
        textView.setText("测试总数: " + count + " 成功：" + successCount + " 失败：" + failCount);

        return count;//返回测试总数
    }

    public void clearTestResult(String name, TextView textView) {
        setInt(name + "success", 0);
        setInt(name + "fail", 0);
        textView.setText("测试总数: " + 0 + " 成功：" + 0 + " 失败：" + 0);
    }

    public void initTestResult(String name, TextView textView) {
        int successCount = getInt(name + "success", 0);
        int failCount = getInt(name + "fail", 0);
        int count = successCount + failCount;
        textView.setText("测试总数: " + count + " 成功：" + successCount + " 失败：" + failCount);
    }

    public void recordLog(String name, int count) {
        LogUtils.d(TAG, "xzong 记录Log: " + name);
        String cmds = "dmesg > /sdcard/Logs/" + name + count + ".log";
        String cmds1 = "logcat -d > /sdcard/Logs/" + name + count +".log";
        ShellUtils.execCommand(cmds,false,false);
        ShellUtils.execCommand(cmds1,false,false);
    }
}
