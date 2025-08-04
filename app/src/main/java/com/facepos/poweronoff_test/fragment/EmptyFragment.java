package com.facepos.poweronoff_test.fragment;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.facepos.poweronoff_test.core.BaseFragment;
import com.facepos.poweronoff_test.databinding.FragmentEmptyBinding;
import com.xuexiang.xpage.annotation.Page;

/**
 * 这个只是一个空壳Fragment，只是用于演示而已
 *
 * @author xzl
 * @since 2023-08-09
 */
@Page(name = "空页面")
public class EmptyFragment extends BaseFragment<FragmentEmptyBinding> {

    @NonNull
    @Override
    protected FragmentEmptyBinding viewBindingInflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, boolean attachToRoot) {
        return FragmentEmptyBinding.inflate(inflater, container, attachToRoot);
    }

    /**
     * 初始化控件
     */
    @Override
    protected void initViews() {

    }


}
