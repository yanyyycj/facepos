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

package com.facepos.poweronoff_test.fragment;

import android.app.Fragment;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facepos.poweronoff_test.R;

public class FragmentAlarm extends Fragment implements View.OnClickListener{
    private static final String TAG = "xzong FragmentWake";

    public static final int MSG_ALARM_TEST = 0;
    public static final int MSG_ALARM_STABLE = 1;
    public static final int MSG_ALARM_PING = 3;

    //UI
    private Button alarmbt_setting1;
    private TextView alarmtv_info;

    private Handler handler;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_alarm, null);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        initViewAndTest();
        handler = new MyHandler();
//        getActivity().getFragmentManager().beginTransaction().replace(R.id.fragment_alarmview,new PrefsFragmentAlarm()).commit();
    }

    private void initViewAndTest() {
        alarmbt_setting1 = (Button) getActivity().findViewById(R.id.alarmbt_setting1);
        alarmtv_info = (TextView) getActivity().findViewById(R.id.alarmtv_info);
        alarmbt_setting1.setOnClickListener(this);
        alarmtv_info.setText(R.string.alarm_summary);
        alarmtv_info.setVisibility(View.GONE);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.alarmbt_setting1:
                break;
        }
    }

    class MyHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case MSG_ALARM_TEST:
                    break;
                case MSG_ALARM_STABLE:
                    break;
                case MSG_ALARM_PING:
                    break;

            }
        }
    }

}
