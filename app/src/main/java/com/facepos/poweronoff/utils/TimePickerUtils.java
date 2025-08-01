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

package com.facepos.poweronoff.utils;

import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class TimePickerUtils {
    /**
     * 调整FrameLayout的大小
     * */
    public void resizePicker(FrameLayout tp){        //DatePicker和TimePicker继承自FrameLayout
        List<NumberPicker> npList = findNumberPicker(tp);  //找到组成的NumberPicker
        for(NumberPicker np:npList){
            resizeNumberPicker(np);      //调整每个NumberPicker的宽度
        }
        ViewGroup.LayoutParams layoutParams = tp.getLayoutParams();
        tp.setPadding(0 , 20 , 0 , 0);
        layoutParams.width = 800;
        layoutParams.height = 500;
        tp.setLayoutParams(layoutParams);
    }
    /**
     * 得到viewGroup 里面的numberpicker组件
     * */
    private List<NumberPicker> findNumberPicker(ViewGroup viewGroup) {
        List<NumberPicker> npList = new ArrayList<NumberPicker>();
        View child = null;
        if(null != viewGroup){
            for(int i=0;i<viewGroup.getChildCount();i++){
                child = viewGroup.getChildAt(i);
                if(child instanceof NumberPicker){
                    npList.add((NumberPicker)child);
                }else if(child instanceof LinearLayout){
                    List<NumberPicker> result = findNumberPicker((ViewGroup) child);
                    if(result.size()>0){
                        return result;
                    }
                } else if(child instanceof TextView) {
                    ((TextView) child).setTextSize(30);
                }
            }
        }
        return npList;
    }

    /**
     * 调整numberpicker大小
     * */
    private void resizeNumberPicker(NumberPicker np){
        np.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(100, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(10,20,10,20);
        params.width = 300;
        params.height = 300;
        np.setLayoutParams(params);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            np.setSelectionDividerHeight(1);
            np.setDividerPadding(0);
            np.setTextSize(40f);
        }

        np.setOnValueChangedListener((picker, oldVal, newVal) -> {

        });

    }
}
