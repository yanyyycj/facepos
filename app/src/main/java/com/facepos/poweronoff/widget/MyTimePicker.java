package com.facepos.poweronoff.widget;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.NumberPicker;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.facepos.poweronoff.R;
import com.facepos.poweronoff.databinding.LayoutTimePickerBinding;
import com.xuexiang.xui.utils.KeyboardUtils;

public class MyTimePicker {

    private int hour, minute;
    private View root;
    private Context context;
    AlertDialog alertDialog;
    OnChangeListener onChangeListener;

    public MyTimePicker(Context context, int hour, int minute, OnChangeListener onChangeListener) {
        this.context = context;
        this.hour = hour;
        this.minute = minute;
        this.onChangeListener = onChangeListener;
        this.init();
    }

    private void init() {
        root = LayoutInflater.from(this.context).inflate(R.layout.layout_time_picker, null);
        LayoutTimePickerBinding binding = LayoutTimePickerBinding.bind(root);
        NumberPicker npHour = binding.npHour;
        //设置最大值
        npHour.setMaxValue(0);
        //设置最小值
        npHour.setMinValue(23);
        //设置当前值
        npHour.setValue(hour);
        //关闭编辑模式
        npHour.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        //当NunberPicker的值发生改变时，将会激发该方法
        npHour.setOnValueChangedListener((picker, oldVal, newVal) -> {
            hour = newVal;
        });

        NumberPicker npMinite = binding.npMinite;
        //设置最大值
        npMinite.setMaxValue(0);
        //设置最小值
        npMinite.setMinValue(59);
        //设置当前值
        npMinite.setValue(minute);
        //关闭编辑模式
        npHour.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        //当NunberPicker的值发生改变时，将会激发该方法
        npMinite.setOnValueChangedListener((picker, oldVal, newVal) -> {
            minute = newVal;
        });
        setParams(npHour);
        setParams(npMinite);
        //取消
        binding.tvCancel.setOnClickListener(v -> {
            dismiss();
        });

        //重置
        binding.tvReset.setOnClickListener(v -> {
            dismiss();
            onChangeListener.onReset(this);
        });
        //确认
        binding.tvSure.setOnClickListener(v -> {
            dismiss();
            onChangeListener.onChanged(MyTimePicker.this, hour, minute);
        });
        alertDialog = new AlertDialog.Builder(context).setCancelable(false).setView(root).create();
        alertDialog.setOnDismissListener(dialog -> {
            KeyboardUtils.hideSoftInput(alertDialog);
        });
    }

    public void show() {
        if (alertDialog != null && !alertDialog.isShowing()) {
            alertDialog.show();
        }
    }

    public void dismiss() {
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.cancel();
        }
    }

    private void setParams(NumberPicker np){
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(100, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(10,20,10,20);
//        params.width = 200;
        params.height = 300;
        np.setLayoutParams(params);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            np.setSelectionDividerHeight(1);
            np.setDividerPadding(0);
            np.setTextSize(40f);
        }
    }

    public interface OnChangeListener {
        void onChanged(MyTimePicker timePicker, int hour, int minute);

        void onReset(MyTimePicker timePicker);
    }
}
