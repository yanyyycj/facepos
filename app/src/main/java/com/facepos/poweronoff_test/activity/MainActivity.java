package com.facepos.poweronoff_test.activity;

import static com.facepos.poweronoff_test.utils.AlarmConstant.KEY_POWER_OFF_TIME;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;

import com.facepos.poweronoff_test.R;
import com.facepos.poweronoff_test.core.BaseActivity;
import com.facepos.poweronoff_test.fragment.AlarmFragment;


/**
 * 程序入口，空壳容器
 *
 * @author xzl
 * @since 2023-08-09
 */
public class MainActivity extends BaseActivity  {
    //根view对象，全屏使用
    protected View actRoot = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        actRoot = findViewById(R.id.clRoot);
        openPage(AlarmFragment.class);

    }


    public static void toastShow(Context context, String message) {
        Toast toast = new Toast(context);
        toast.setDuration(Toast.LENGTH_SHORT);
        TextView textView = new TextView(context);
        textView.setText(message);
        textView.setTextSize(30f);
        textView.setTextColor(Color.parseColor("#383838"));
        toast.setView(textView);
        textView.setBackgroundResource(R.drawable.bg_later);
        textView.setPadding(15 , 10 , 15 , 10);
        toast.show();


    }

    public static void toastShowDown(Context context, String message) {
       toastShow(context , message);
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        fullScreen();
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        fullScreen();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        fullScreen();
    }

    private void fullScreen() {
        if (actRoot != null) {
            actRoot.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LOW_PROFILE |
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }


}
