package com.facepos.poweronoff;

import android.app.Application;
import android.content.Context;
import android.os.Build;

import androidx.multidex.MultiDex;
import com.facepos.poweronoff.utils.sdkinit.UMengInit;
import com.facepos.poweronoff.utils.sdkinit.XBasicLibInit;

/**
 * @author xzl
 * @since 2023-08-09
 */
public class MyApp extends Application {


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);

        //解决4.x运行崩溃的问题
        MultiDex.install(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        initLibs();

        //设置默认值
    }

    /**
     * 初始化基础库
     */
    private void initLibs() {
        XBasicLibInit.init(this);
        UMengInit.init(this);
    }


    /**
     * @return 当前app是否是调试开发模式
     */
    public static boolean isDebug() {
        return BuildConfig.LOG_DEBUG;
    }


}
