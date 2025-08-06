package com.facepos.poweronoff_test.utils;


import android.app.TimePickerDialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TimePicker;

/**
 * 从 TimePickerDialog 中获取 TimePicker 实例的工具类
 * 采用遍历子视图方式，不依赖反射，兼容性强
 */
public class TimePickerHelper {

    /**
     * 从 TimePickerDialog 中获取 TimePicker 实例
     *
     * @param dialog 目标时间选择对话框
     * @return 找到的 TimePicker，若未找到则返回 null
     */
    public static TimePicker getTimePicker(TimePickerDialog dialog) {
        if (dialog == null) {
            return null;
        }

        // 获取 TimePickerDialog 的根视图（DecorView）
        View decorView = dialog.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return null; // 根视图不是 ViewGroup，无法遍历子视图
        }

        // 递归遍历根视图的所有子视图，查找 TimePicker
        return findTimePickerInViewGroup((ViewGroup) decorView);
    }

    /**
     * 递归遍历 ViewGroup，查找 TimePicker 实例
     *
     * @param parent 父容器
     * @return 找到的 TimePicker，若未找到则返回 null
     */
    private static TimePicker findTimePickerInViewGroup(ViewGroup parent) {
        // 遍历父容器的所有子视图
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);

            // 若子视图是 TimePicker，直接返回
            if (child instanceof TimePicker) {
                return (TimePicker) child;
            }

            // 若子视图是 ViewGroup，递归查找其内部的子视图
            if (child instanceof ViewGroup) {
                TimePicker found = findTimePickerInViewGroup((ViewGroup) child);
                if (found != null) {
                    return found;
                }
            }
        }

        // 遍历完所有子视图仍未找到
        return null;
    }

}