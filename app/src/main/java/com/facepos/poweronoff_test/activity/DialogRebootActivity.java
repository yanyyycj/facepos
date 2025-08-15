package com.facepos.poweronoff_test.activity;

import static com.facepos.poweronoff_test.utils.BroadcastUtils.reboot;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;

import com.facepos.poweronoff_test.R;


public class DialogRebootActivity extends AppCompatActivity {

    private static final String TAG = "DialogRebootActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initRebootDialog(this);
    }

    CountDownTimer cdt = null;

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
        };

        cdt.start();
      //  mDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        mDialog.show();
        Window window = mDialog.getWindow();
        WindowManager.LayoutParams p = window.getAttributes();
        p.width = 700;
        window.setAttributes(p);
    }
}