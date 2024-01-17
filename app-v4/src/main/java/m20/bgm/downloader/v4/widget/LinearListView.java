package m20.bgm.downloader.v4.widget;

import android.content.Context;
import android.database.DataSetObserver;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.View;
import android.widget.Adapter;
import android.widget.LinearLayout;

// 用垂直 LinearLayout 模拟 ListView：一次性为所有数据项创建 View 并加入布局，不复用/回收
public class LinearListView extends LinearLayout {
    private Adapter mAdapter;
    private AdapterDataSetObserver mDataSetObserver;
    private SparseArray<View> mViewHolders;

    public Adapter getAdapter() {
        return this.mAdapter;
    }

    public LinearListView(Context context) {
        super(context);
    }

    public LinearListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public LinearListView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    // 垂直排列；按数据项数量一次性 getView 创建全部 View 并加入布局（宽度 MATCH_PARENT、高度 WRAP_CONTENT）
    private void bindView() {
        setOrientation(1);
        int count = this.mAdapter.getCount();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        this.mViewHolders = new SparseArray<>(count);
        for (int i = 0; i < count; i++) {
            View view = this.mAdapter.getView(i, null, null);
            this.mViewHolders.put(i, view);
            addView(view, layoutParams);
        }
    }

    public void setAdapter(Adapter adapter) {
        this.mAdapter = adapter;
        bindView();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        // 挂载时惰性注册数据观察者，避免重复注册
        if (this.mAdapter == null || this.mDataSetObserver != null) {
            return;
        }
        AdapterDataSetObserver adapterDataSetObserver = new AdapterDataSetObserver();
        this.mDataSetObserver = adapterDataSetObserver;
        this.mAdapter.registerDataSetObserver(adapterDataSetObserver);
    }

    @Override
    protected void onDetachedFromWindow() {
        AdapterDataSetObserver adapterDataSetObserver;
        super.onDetachedFromWindow();
        Adapter adapter = this.mAdapter;
        if (adapter == null || (adapterDataSetObserver = this.mDataSetObserver) == null) {
            return;
        }
        adapter.unregisterDataSetObserver(adapterDataSetObserver);
    }

    private class AdapterDataSetObserver extends DataSetObserver {
        private AdapterDataSetObserver() {
        }

        @Override
        public void onChanged() {
            // 数据变化时仅对已有下标的 View 重新 getView（不增删 View），然后触发重新布局
            int count = LinearListView.this.mAdapter.getCount();
            for (int i = 0; i < count; i++) {
                LinearListView.this.mAdapter.getView(i, (View) LinearListView.this.mViewHolders.get(i, null), null);
            }
            LinearListView.this.requestLayout();
        }
    }
}
