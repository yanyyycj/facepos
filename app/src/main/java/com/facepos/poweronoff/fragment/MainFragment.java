package com.facepos.poweronoff.fragment;

import android.view.KeyEvent;
import android.view.View;

import com.facepos.poweronoff.R;
import com.facepos.poweronoff.core.BaseContainerFragment;
import com.xuexiang.xpage.PageConfig;
import com.xuexiang.xpage.annotation.Page;
import com.xuexiang.xpage.enums.CoreAnim;
import com.xuexiang.xpage.utils.TitleUtils;
import com.xuexiang.xui.utils.XToastUtils;
import com.xuexiang.xui.widget.actionbar.TitleBar;
import com.xuexiang.xutil.XUtil;
import com.xuexiang.xutil.common.ClickUtils;

/**
 * @author xzl
 * @since 2023-08-09
 */
@Page(name = "SchedulePowerOnOff", anim = CoreAnim.none)
public class MainFragment extends BaseContainerFragment implements ClickUtils.OnClick2ExitListener {

    @Override
    protected Class<?>[] getPagesClasses() {
        return new Class[] {
                //此处填写fragment
//                EmptyFragment.class
        };
    }

    @Override
    protected void initViews() {
        super.initViews();
    }

    @Override
    protected void initPage() {
        setTitle(getString(R.string.app_name));
        super.initPage();
    }


    @Override
    protected TitleBar initTitle() {
        return super.initTitle().setLeftClickListener(view -> ClickUtils.exitBy2Click(2000, this));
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
        XToastUtils.toast(R.string.app_exit_title);
    }

    @Override
    public void onExit() {
        XUtil.exitApp();
    }
}
