package com.poweronoff_test.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class RebootReceiver extends BroadcastReceiver {
    private static final String TAG = "MyBroadcastReceiver";
    // 定义广播动作常量
    public static final String CUSTOM_ACTION = "com.facepos.poweronoff_test.action.MY_CUSTOM_ACTION";

    @Override
    public void onReceive(Context context, Intent intent) {
        // 检查接收到的广播动作
        if (intent != null && CUSTOM_ACTION.equals(intent.getAction())) {
            // 获取从广播中传递的数据
            String message = intent.getStringExtra("message");
            int value = intent.getIntExtra("value", 0);

            // 日志输出接收到的信息
            Log.d(TAG, "Received custom broadcast");
            Log.d(TAG, "Message: " + message);
            Log.d(TAG, "Value: " + value);

            // 显示Toast提示用户
            Toast.makeText(context, "Received: " + message + " (Value: " + value + ")",
                    Toast.LENGTH_LONG).show();
        }
    }
}