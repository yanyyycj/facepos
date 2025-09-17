package com.facepos.poweronoff.fragment;

import static com.facepos.poweronoff.utils.BroadcastUtils.reboot;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;

import com.facepos.poweronoff.utils.TimePickerHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import com.facepos.poweronoff.R;
import com.facepos.poweronoff.activity.MainActivity;
import com.facepos.poweronoff.core.BaseFragment;
import com.facepos.poweronoff.databinding.FragmentAlarm2Binding;
import com.facepos.poweronoff.utils.AlarmConstant;
import com.facepos.poweronoff.utils.BroadcastUtils;
import com.facepos.poweronoff.utils.DataAndLogUtil;
import com.facepos.poweronoff.utils.TimePickerUtils;
import com.xuexiang.xpage.annotation.Page;
import com.xuexiang.xpage.enums.CoreAnim;
import com.xuexiang.xui.widget.actionbar.TitleBar;
import com.xuexiang.xutil.XUtil;
import com.xuexiang.xutil.common.ClickUtils;

import java.util.TreeSet;

import kotlin.contracts.Returns;

/**
 * @author xzl
 * @since 2023-08-09
 */
@Page(anim = CoreAnim.none)
public class AlarmFragment extends BaseFragment<FragmentAlarm2Binding> implements ClickUtils.OnClick2ExitListener , View.OnClickListener {

    private static final String TAG = "AlarmFragment";

    private int[] weekImgResrouces = new int[]{R.id.ivWeek7 , R.id.ivWeek1 , R.id.ivWeek2 , R.id.ivWeek3 , R.id.ivWeek4 , R.id.ivWeek5 , R.id.ivWeek6};
    private int[] selectImgResrouces = new int[]{R.id.ivSelect7 , R.id.ivSelect1 , R.id.ivSelect2 , R.id.ivSelect3 , R.id.ivSelect4 , R.id.ivSelect5 , R.id.ivSelect6};
    private int[] weekTextResources = new int[]{R.id.tvWeek7 , R.id.tvWeek1 , R.id.tvWeek2 , R.id.tvWeek3 , R.id.tvWeek4 , R.id.tvWeek5 , R.id.tvWeek6};

    private int[] cycleColors = new int[]{R.color.c808080 , R.color.c1281FF};

    DataAndLogUtil dataUtil;

    private AlarmData alarmData = new AlarmData(); //设置的闹钟时间
    @NonNull
    @Override
    protected FragmentAlarm2Binding viewBindingInflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, boolean attachToRoot) {
        return FragmentAlarm2Binding.inflate(inflater, container, attachToRoot);
    }

    //保存设置
    private void saveSet(){

        String keyTimerSetttins = AlarmConstant.KEY_TIMER_SETTTINS;
        String keyPowerCycle = AlarmConstant.KEY_POWER_CYCLE;
        String keyPowerOnTime = AlarmConstant.KEY_POWER_ON_TIME;
        String keyPowerOffTime = AlarmConstant.KEY_POWER_OFF_TIME;

        dataUtil.setBoolean(keyTimerSetttins, alarmData.isSetted());
        dataUtil.setIntFromSet(keyPowerCycle , alarmData.getCycleSet());
        dataUtil.setInt(keyPowerOnTime , alarmData.getBootTime());

        dataUtil.setInt(keyPowerOffTime , alarmData.getShutdownTime());

        toast(getString(R.string.timer_changed));
    }

    //发送设置请求
    private void sendAllRequest() {
        requestPowerOff();
        requestPowerOn();

        send2AppStore();
    }

    //发送给应用市场
    private void send2AppStore() {
        Context context = requireContext();
        //发送给应用市场进行上报
        context.sendBroadcast(new Intent("com.tzh.appstore.action.ACTION_SET_TIMER")
                .setPackage("com.tzh.appstore")
                .putExtra(AlarmConstant.KEY_TIMER_SETTTINS , alarmData.isSetted()) //定时关机状态
                .putExtra(AlarmConstant.KEY_POWER_CYCLE , alarmData.getCycle()) //关机重复次数
                .putExtra(AlarmConstant.KEY_POWER_ON_TIME ,alarmData.getBootTime())//开机时间
                .putExtra(AlarmConstant.KEY_POWER_OFF_TIME ,alarmData.getShutdownTime())//关机时间
        );
    }

    //设置检查
    private boolean settingCheck() {
        if(alarmData.getCycleSet().isEmpty()){
            toast(getString(R.string.set_week_cycle));
            return false;
        }
//        if(alarmData.getBootTime() == -1){
//            toast(getString(R.string.set_boot_summary));
//            return false;
//        }
        if(alarmData.getShutdownTime() == -1){
            toast(getString(R.string.set_st_time));
            return false;
        }

        if (spaceTimeShort()) return false;

        return true;
    }

    private boolean spaceTimeShort() {
        int spaceTime = alarmData.getBootTime() - alarmData.getShutdownTime();
        Log.i(TAG , "spaceTime = " + spaceTime);
        if(spaceTime >= 0 && spaceTime < 3){
            toast(getString(R.string.scheduled_warn));
            return true;
        }
        return false;
    }

    //刷新设置按钮 和 启动按钮
    private void freshSetUI(){
//        ((TextView)findViewById(R.id.ivSet)).setText(getString(R.string.cancel));
        TextView tvStarted = (TextView) findViewById(R.id.tvStarted);
        if(alarmData.isSetted()){
            tvStarted.setText(R.string.started);
            tvStarted.setTextColor(getResources().getColor(R.color.cF58711));
        } else if(dataUtil.getBoolean(AlarmConstant.KEY_TIMER_CLOSE , false)) {
            tvStarted.setText(R.string.closed);
            tvStarted.setTextColor(getResources().getColor(R.color.c808080));
        }else{
            tvStarted.setText(R.string.not_start);
            tvStarted.setTextColor(getResources().getColor(R.color.c808080));
        }
    }

    private void toast(String msg){
        MainActivity.toastShow(requireContext() , msg);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.ivSet:
                //测试关机提醒60倒计时
                showShutdownCountdownDialog();
                if(!alarmData.isSetted()){//设置启用
                    if(settingCheck()) {
                        alarmData.setSetted(true);
                        saveSet();
                        freshSetUI();
                        sendAllRequest();
                    }
                }else {
                }
                break;
            case R.id.clBootTime:
                int time = alarmData.getBootTime();
                int tempHour = time / 100;
                int tempMinute = time % 100;
//                AlertDialog.THEME_HOLO_LIGHT Theme_Material_Light_Dialog_Alert.
                TimePickerDialog timePickerDialog = new TimePickerDialog(getContext(), AlertDialog.THEME_HOLO_LIGHT , (TimePickerDialog.OnTimeSetListener) (view, hourOfDay, minute) -> {
                    alarmData.setBootTime(hourOfDay * 100 + minute);
                    if(spaceTimeShort()){
                        alarmData.setBootTime(time);
                        return;
                    }
                    setBootTimeUI();
                    if(alarmData.isSetted()) {
                        saveSet();
                        requestPowerOn();
                        send2AppStore();
                    }
                }, tempHour, tempMinute, true);
                timePickerDialog.setButton(TimePickerDialog.BUTTON_NEUTRAL, getString(R.string.cancel_setting), (dialog, which) -> { //取消开机设置
                    if(alarmData.getBootTime() >= 0 ) {
                        alarmData.setBootTime(-1);
                        setBootTimeUI();
                        if (alarmData.isSetted()) {
                            saveSet();
                            requestPowerOn();
                        }
                    }
                });
                timePickerDialog.show();
                setTimerPickDialog(timePickerDialog , getString(R.string.open_machine_time));

                break;
            case R.id.clStTime:
                time = alarmData.getShutdownTime();
                tempHour = time / 100;
                tempMinute = time % 100;
                timePickerDialog = new TimePickerDialog(getContext(), AlertDialog.THEME_HOLO_LIGHT, (TimePickerDialog.OnTimeSetListener) (view, hourOfDay, minute) -> {
                    alarmData.setShutdownTime(hourOfDay * 100 + minute);
                    if(spaceTimeShort()){
                        alarmData.setShutdownTime(time);
                        return;
                    }
                    setShutdownTimeUI();
                    if(alarmData.isSetted()) {
                        saveSet();
                        requestPowerOff();
                        send2AppStore();
                    }
                }, tempHour, tempMinute, true);
                timePickerDialog.show();
                setTimerPickDialog(timePickerDialog , getString(R.string.close_machine_time));
                break;
            default:
                Object tag = v.getTag();
                if(tag != null){
                    v.setSelected(!v.isSelected());
                    String weekTag = tag.toString();
                    int index = Integer.parseInt(weekTag);
                    TreeSet<String> cycleSet = alarmData.getCycleSet();
                    if(v.isSelected()){
                        cycleSet.add(weekTag);
                        ((TextView)findViewById(weekTextResources[index])).setTextColor(getResources().getColor(cycleColors[1]));
                        ((ImageView)findViewById(selectImgResrouces[index])).setVisibility(View.VISIBLE);
                    } else {
                        cycleSet.remove(weekTag);
                        ((TextView)findViewById(weekTextResources[index])).setTextColor(getResources().getColor(cycleColors[0]));
                        ((ImageView)findViewById(selectImgResrouces[index])).setVisibility(View.INVISIBLE);
                    }
                    freshWorkDays();

                    if(alarmData.isSetted()){
                        saveSet();
                        //更新保存对象
                        alarmData.setCycle(dataUtil.getInt(AlarmConstant.KEY_POWER_CYCLE , 127));

                        sendAllRequest();
                    }
                }
                break;
        }
    }


    CountDownTimer cdt = null;

    //获取sn
    private String getsn(){
        String SN;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
           SN = Build.getSerial();
        } else {
            // 低版本直接获取
            SN =  Build.SERIAL;
        }
        return SN;
    }

    //  测试关机倒计时60s 提醒弹窗
    private void showShutdownCountdownDialog() {
        int delayMillis = 60000;


        // 使用 ContextThemeWrapper 包装 Context，确保使用 AppCompat 主题
//        Context themedContext = new android.view.ContextThemeWrapper(context, R.style.RebootDialogTheme);
//        View root = LayoutInflater.from(themedContext).inflate(R.layout.layout_shutdown_tip1, null);

        View root = LayoutInflater.from(requireContext()).inflate(R.layout.layout_shutdown_tip, null);
        TextView tvTitle = root.findViewById(R.id.tvTitle);
        tvTitle.setText(String.format(requireContext().getString(R.string.second_reboot), delayMillis/1000));
        TextView cancle =  root.findViewById(R.id.tvSetting);
        cancle.setText("取消");
        TextView rightNow = root.findViewById(R.id.tvNow);
        rightNow.setText("立即重启");
        rightNow.setVisibility(View.VISIBLE);
        TextView deley = root.findViewById(R.id.tvDelay);
        deley.setVisibility(View.GONE);

//        // 加载自定义标题布局
//        TextView customTitle = (TextView) LayoutInflater.from(requireContext())
//                .inflate(R.layout.dialog_title, null);
//        // 设置标题文本
//        customTitle.setText(R.string.reboot_timer_alarm);

        AlertDialog mDialog = new android.app.AlertDialog.Builder(requireContext())
//                .setCustomTitle(customTitle)    //设置自定义
                .setTitle(getsn())
                .setCancelable(false)
                .setView(root)
                .create();

        root.findViewById(R.id.tvNow).setOnClickListener(v -> { //立即重启
            if (cdt != null) {
                Log.i(TAG, "取消关机倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
            reboot(requireContext());
        });

        root.findViewById(R.id.tvSetting).setOnClickListener(v -> { //取消
            if (cdt != null) {
                Log.i(TAG, "取消重启倒计时");
                cdt.cancel();
            }
            mDialog.dismiss();
        });

        //增加倒计时
        cdt = new CountDownTimer(delayMillis , 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTitle.setText(String.format(requireContext().getString(R.string.second_reboot) ,millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() { //倒计时结束,关机
                mDialog.dismiss();
                reboot(requireContext());
            }
        };

        cdt.start();
       // mDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
        mDialog.show();
        Window window = mDialog.getWindow();
        //window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        WindowManager.LayoutParams p = window.getAttributes();
        p.width = 660;
        window.setAttributes(p);

    }

    //设置关机时间
    private void setShutdownTimeUI(){
        TextView tvBootTime = findViewById(R.id.tvStTime);
        int time = alarmData.getShutdownTime();
        if(time >= 0) {
            int tempHour = time / 100;
            int tempMinute = time % 100;
            tvBootTime.setText(String.format("%02d:%02d", tempHour, tempMinute));
        }
    }

    //设置开机时间
    private void setBootTimeUI(){
        TextView tvBootTime = findViewById(R.id.tvBootTime);
        int time = alarmData.getBootTime();
        if(time >= 0) {
            int tempHour = time / 100;
            int tempMinute = time % 100;
            tvBootTime.setText(String.format("%02d:%02d", tempHour, tempMinute));
        } else {
            tvBootTime.setText(null);
        }
    }

    //设置周期重启
    private void setWeeksUI(){
        int cycle = alarmData.getCycle();
        int count = 0;
        for(int i = 0; i < 7; i++) {
            if (((cycle >> i) & 1) == 1) { //设置周期
                count++;
                findViewById(weekImgResrouces[i]).setSelected(true);
                ((TextView)findViewById(weekTextResources[i])).setTextColor(getResources().getColor(cycleColors[1]));
                ((ImageView)findViewById(selectImgResrouces[i])).setVisibility(View.VISIBLE);
            }
        }
    }

    //变更设置按钮
    private void switchSetBtn(){
//        View ivSet = findViewById(R.id.ivSet);
    }
    
    //刷新天数
    private void freshWorkDays() {
        TextView workDays = (TextView) findViewById(R.id.tvTitle3);
        workDays.setText(String.format(getString(R.string.work_days) , alarmData.getCycleSet().size()) +"（"+getString(R.string.days_work_tip)+"）");
    }

    //初始化alarm
    private void initAlarmData() {
        String keyTimerSetttins = AlarmConstant.KEY_TIMER_SETTTINS;
        String keyPowerCycle = AlarmConstant.KEY_POWER_CYCLE;
        String keyPowerOnTime = AlarmConstant.KEY_POWER_ON_TIME;
        String keyPowerOffTime = AlarmConstant.KEY_POWER_OFF_TIME;

        alarmData.setSetted(dataUtil.getBoolean(keyTimerSetttins, false));

        int cycle = dataUtil.getInt(keyPowerCycle, 127); //默认全设置
        TreeSet<String> cycleSet = new TreeSet<>();
        for(int i = 0; i < 7; i++) { //设置周一-周日默认全选
            if (((cycle >> i) & 1) == 1) {
                cycleSet.add(String.valueOf(i));
            }
        }
        alarmData.setCycle(cycle);
        alarmData.setCycleSet(cycleSet);

        int powerOnTime = dataUtil.getInt(keyPowerOnTime, -1); //默认8:20
        alarmData.setBootTime(powerOnTime);

        int powerOffTime = dataUtil.getInt(keyPowerOffTime, -1); //默认23:10
        alarmData.setShutdownTime(powerOffTime);
    }

    private void initData(){
        initAlarmData();
        setWeeksUI();
        setBootTimeUI();
        setShutdownTimeUI();
        freshSetUI();
        freshWorkDays();
        switchSetBtn();
    }

    /**
     * 初始化控件
     */
    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void initViews() {
        dataUtil = new DataAndLogUtil(requireContext());

        for (int imgResrouce : weekImgResrouces) {
            findViewById(imgResrouce).setOnClickListener(this);
        }

//        for (int textResrouce : weekTextResources) {
//            findViewById(textResrouce).setOnClickListener(this);
//        }

        findViewById(R.id.clBootTime).setOnClickListener(this);
        findViewById(R.id.clStTime).setOnClickListener(this);

//        findViewById(R.id.ivSet).setOnTouchListener(new View.OnTouchListener() {
//            long pressTimeStamp = 0L; //按下时间戳
//            @Override
//            public boolean onTouch(View v, MotionEvent event) {
//                if(MotionEvent.ACTION_DOWN == event.getAction()){
//                    pressTimeStamp = System.currentTimeMillis();
//                } else if(MotionEvent.ACTION_UP == event.getAction()){
//                    if(System.currentTimeMillis() - pressTimeStamp >= 10000){//大于10秒，表示是停止设置
//                        if(alarmData.isSetted()){
//                            alarmData.setSetted(false); //取消设置
//                            saveSet();
//                            freshSetUI();
//                            sendAllRequest();
//                            return true;
//                        }
//                    }
//                }
//                return false;
//            }
//        });
        findViewById(R.id.tvStarted).setOnTouchListener(new View.OnTouchListener() {
            long pressTimeStamp = 0L; //按下时间戳
            int pressCount = 0; //按下计数
//            private Handler handler = new Handler();
//            Runnable pressTimeRunn = new Runnable() {
//                @Override
//                public void run() {
//                    if(System.currentTimeMillis() - pressTimeStamp >= 8000){//大于10秒，表示是停止设置
//                        if(alarmData.isSetted()){
//                            alarmData.setSetted(false); //取消设置
//                            saveSet();
//                            freshSetUI();
//                            sendAllRequest();
//                            return;
//                        }
//                    }
//                    handler.postDelayed(this , 1000);
//                }
//            };
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(MotionEvent.ACTION_DOWN == event.getAction()){
                    Log.i("started" , "onTouch ACTION_DOWN : " + pressTimeStamp);
                    if(System.currentTimeMillis() - pressTimeStamp >= 8000) {//大于6秒，重置计数
                        pressCount = 0 ;
                    }
//                    if(pressCount == 0){
//                        //更新时间
//                        handler.removeCallbacks(pressTimeRunn);
//                        handler.postDelayed(pressTimeRunn , 1000);
//                    }

                    pressCount++;
                    pressTimeStamp = System.currentTimeMillis();
                    if(pressCount == 10){ //点击10次取消
                        pressTimeStamp = 0;
                        if(alarmData.isSetted()){
                            alarmData.setSetted(false); //取消设置
                            dataUtil.setBoolean(AlarmConstant.KEY_TIMER_CLOSE , true); //保持为true,关闭过就不再提示
                            saveSet();
                            freshSetUI();
                            sendAllRequest();
                            return true;
                        }
                    }


                }/* else if(MotionEvent.ACTION_UP == event.getAction()){
                    handler.removeCallbacks(pressTimeRunn);
                }*/
                return false;
            }
        });
        findViewById(R.id.ivSet).setOnClickListener(this);

        initData();
//        if(BuildConfig.DEBUG){
//            dataUtil.setBoolean(AlarmConstant.KEY_CLIENT_DIALOGED , false); //重置标志
//            Intent requestPowerOffIntent = new Intent(AlarmConstant.ACTION_SET_CHECK);
//            requestPowerOffIntent.setPackage("com.facepos.poweronoff");
//            requireContext().sendBroadcast(requestPowerOffIntent);
//        }
    }

    @SuppressLint("ResourceType")
    private void setTimerPickDialog(TimePickerDialog timePickerDialog , String title){
        Button button = timePickerDialog.getButton(TimePickerDialog.BUTTON_POSITIVE);
        button.setPadding(10 , 20 , 10 , 20);
        button.setTextSize(30);
        button.setTextColor(getResources().getColor(R.color.c383838));

        button = timePickerDialog.getButton(TimePickerDialog.BUTTON_NEGATIVE);
        button.setPadding(10 , 20 , 10 , 20);
        button.setTextSize(30);
        button.setTextColor(getResources().getColor(R.color.c383838));

        button = timePickerDialog.getButton(TimePickerDialog.BUTTON_NEUTRAL);
        if(button != null){
            button.setPadding(10 , 20 , 10 , 20);
            button.setTextSize(30);
            button.setTextColor(getResources().getColor(R.color.c383838));
        }
        timePickerDialog.setTitle(title);

        timePickerDialog.setCancelable(false);

        WindowManager.LayoutParams p = timePickerDialog.getWindow().getAttributes(); //改变对话框大小
        p.width = 600;
        p.height = 400;
        timePickerDialog.getWindow().setAttributes(p);

        //不用反射获取TimePicker对象和对应方法
        TimePicker timePicker = TimePickerHelper.getTimePicker(timePickerDialog);
        if (timePicker != null) {
            new TimePickerUtils().resizePicker(timePicker);
        }

        //源码反射操作抛出异常没有getTimePicker方法
//        try {
//            System.out.println("-----------");
//            System.out.println(timePickerDialog.getClass());
//            System.out.println("-------------");
//            Method method = timePickerDialog.getClass().getMethod("getTimePicker");
//            TimePicker timePicker = (TimePicker) method.invoke(timePickerDialog);
//            new TimePickerUtils().resizePicker(timePicker);
//        }catch (NoSuchMethodException e) {
//            e.printStackTrace();  // 方法不存在
//        } catch (IllegalAccessException e) {
//            e.printStackTrace();  // 权限不足
//        } catch (InvocationTargetException e) {
//            e.printStackTrace();  // 方法内部抛异常
//        } catch (ClassCastException e) {
//            e.printStackTrace();  // 类型转换失败
//        }


    }

    @SuppressLint("LongLogTag")
    private void requestPowerOff() {
        BroadcastUtils.sendOffBroadcast(requireContext() , true);
    }

    @SuppressLint("LongLogTag")
    private void requestPowerOn() {
        BroadcastUtils.sendOnBroadcast(requireContext() , true);
    }

    @Override
    protected TitleBar initTitle() {
        TitleBar titleBar = super.initTitle();
        titleBar.setLeftClickListener(view -> ClickUtils.exitBy2Click(2000, this));
        titleBar.setTitle(getString(R.string.app_name));
        titleBar.setTitleSize(25);


//        TitleBar.Action action = new TitleBar.Action() {
//            @Override
//            public String getText() {
//                return null;
//            }
//
//            @Override
//            public int getDrawable() {
//                return R.drawable.set_level;
//            }
//
//            @Override
//            public void performAction(View view) {
//            }
//
//            @Override
//            public int leftPadding() {
//                return 0;
//            }
//
//            @Override
//            public int rightPadding() {
//                return 0;
//            }
//        };
//        titleBar.addAction(action);

//        ImageView startImg = new ImageView(this.getContext());
//        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(50 , 50);
//        startImg.setImageResource(R.drawable.set_level);
//        titleBar.addView(startImg , params);
        return titleBar;
    }


    /**
     * 菜单、返回键响应
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            ClickUtils.exitBy2Click(2000, this);
        }
        return true;
    }

    @Override
    public void onRetry() {
        if(!alarmData.isSetted()){
            toast(getString(R.string.please_set_poweroff_ondevice));
        } else  {
            toast(getString(R.string.app_exit_title));
        }
    }

    @Override
    public void onExit() {
        XUtil.exitApp();
    }

    private static class AlarmData{

        //是否开启设置
        private boolean setted = false;

        //周期集合
        private TreeSet<String> cycleSet;

        //最终周期值
        private int cycle;

        //关机时间
        private int shutdownTime;

        //开机时间
        private int bootTime;

        public AlarmData() {
        }

        public AlarmData(int cycle, int shutdownTime, int bootTime) {
            this.cycle = cycle;
            this.shutdownTime = shutdownTime;
            this.bootTime = bootTime;
        }

        public boolean isSetted() {
            return setted;
        }

        public void setSetted(boolean setted) {
            this.setted = setted;
        }

        public TreeSet<String> getCycleSet() {
            return cycleSet;
        }

        public void setCycleSet(TreeSet<String> cycleSet) {
            this.cycleSet = cycleSet;
        }

        public int getCycle() {
            return cycle;
        }

        public void setCycle(int cycle) {
            this.cycle = cycle;
        }

        public int getShutdownTime() {
            return shutdownTime;
        }

        public void setShutdownTime(int shutdownTime) {
            this.shutdownTime = shutdownTime;
        }

        public int getBootTime() {
            return bootTime;
        }

        public void setBootTime(int bootTime) {
            this.bootTime = bootTime;
        }

    }
}
