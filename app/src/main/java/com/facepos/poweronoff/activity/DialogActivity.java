package com.facepos.poweronoff.activity;

import static com.facepos.poweronoff.utils.AlarmConstant.KEY_POWER_OFF_TIME;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.facepos.poweronoff.R;
import com.facepos.poweronoff.utils.BroadcastUtils;
import com.facepos.poweronoff.utils.DataAndLogUtil;
import com.facepos.poweronoff.utils.ScheduleUtiils;

public class DialogActivity extends AppCompatActivity {

    public static final String EXTRA_TYPE = "type";        // "shutdown" | "reboot"
    public static final String EXTRA_DELAY = "delay";      // 毫秒，默认60000

    private CountDownTimer countDownTimer;

    private DataAndLogUtil dataUtil;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        setFinishOnTouchOutside(false);

        String type = getIntent().getStringExtra(EXTRA_TYPE);
        long delay = getIntent().getLongExtra(EXTRA_DELAY, 60000);

        if ("reboot".equals(type)) {
            showRebootDialog(delay);
        } else {
            showShutdownDialog(delay);
        }
    }

    private void showShutdownDialog(long delayMillis) {
        final android.view.View root = LayoutInflater.from(this).inflate(R.layout.layout_shutdown_tip1, null);
        final TextView tvTitle = root.findViewById(R.id.tvTitle);
        tvTitle.setText(getString(R.string.second_shutdown, delayMillis / 1000));

        final TextView customTitle = (TextView) LayoutInflater.from(this).inflate(R.layout.dialog_title, null);
        customTitle.setText(R.string.power_off_timer_alarm);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setCustomTitle(customTitle)
                .setCancelable(false)
                .setView(root)
                .create();

        root.findViewById(R.id.tvNow).setOnClickListener(v -> {  //立即关机
            cancelTimer();
            dialog.dismiss();
            BroadcastUtils.poweroff(this);
            finish();
        });
        root.findViewById(R.id.tvDelay).setOnClickListener(v -> {  //推迟30分钟
            cancelTimer();
            dialog.dismiss();
            int time = dataUtil.getInt(KEY_POWER_OFF_TIME, -1);//当前关机时间
            if(time >= 0){ //设置了关机时间
                ScheduleUtiils.b().scheduledelayTip(this);
            }
            finish();
        });
        root.findViewById(R.id.tvSetting).setOnClickListener(v -> { //重新设置
            cancelTimer();
            dialog.dismiss();
            this.startActivity(new Intent(this, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        });

        countDownTimer = new CountDownTimer(delayMillis, 1000) {
            @Override public void onTick(long ms) {
                tvTitle.setText(getString(R.string.second_shutdown, ms / 1000));
            }
            @Override public void onFinish() {
                dialog.dismiss();
                BroadcastUtils.poweroff(DialogActivity.this);
                finish();
            }
        };
        countDownTimer.start();

        dialog.show();
        WindowManager.LayoutParams p = dialog.getWindow().getAttributes();
        dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        p.width = 700;
        dialog.getWindow().setAttributes(p);
    }

    private void showRebootDialog(long delayMillis) {
        final android.view.View root = LayoutInflater.from(this).inflate(R.layout.layout_shutdown_tip1, null);
        final TextView tvTitle = root.findViewById(R.id.tvTitle);
        tvTitle.setText(getString(R.string.second_reboot, delayMillis / 1000));
        final TextView cancel = root.findViewById(R.id.tvSetting);
        cancel.setText("取消");
        final TextView now = root.findViewById(R.id.tvNow);
        now.setText("立即重启");
        now.setVisibility(android.view.View.VISIBLE);
        root.findViewById(R.id.tvDelay).setVisibility(android.view.View.GONE);

        final TextView customTitle = (TextView) LayoutInflater.from(this).inflate(R.layout.dialog_title, null);
        customTitle.setText(R.string.reboot_timer_alarm);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setCustomTitle(customTitle)
                .setCancelable(false)
                .setView(root)
                .create();

        now.setOnClickListener(v -> {  //点击立即重启
            cancelTimer();
            dialog.dismiss();
            BroadcastUtils.reboot(this);
            finish();
        });
        cancel.setOnClickListener(v -> {  //点击取消
            cancelTimer();
            dialog.dismiss();
            finish();
        });

        countDownTimer = new CountDownTimer(delayMillis, 1000) {
            @Override public void onTick(long ms) {
                tvTitle.setText(getString(R.string.second_reboot, ms / 1000));
            }
            @Override public void onFinish() {
                dialog.dismiss();
                BroadcastUtils.reboot(DialogActivity.this);
                finish();
            }
        };
        countDownTimer.start();

        dialog.show();
        WindowManager.LayoutParams p = dialog.getWindow().getAttributes();
       //dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        p.width = 700;
        dialog.getWindow().setAttributes(p);
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        super.onDestroy();
    }
}