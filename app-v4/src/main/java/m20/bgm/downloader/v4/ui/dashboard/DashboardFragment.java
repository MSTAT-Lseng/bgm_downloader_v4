package m20.bgm.downloader.v4.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.databinding.FragmentDashboardBinding;
import m20.bgm.downloader.v4.manager.SettingsManager;

/** 番剧来源聚合页：九宫格列出各站点，点击在内嵌浏览器中打开对应站点。 */
public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private GridAdapter gridAdapter;
    private RecyclerView gridRecyclerView;

    private interface OnItemClickListener {
        void onItemClick(int position);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FragmentDashboardBinding fragmentDashboardBindingInflate = FragmentDashboardBinding.inflate(inflater, container, false);
        this.binding = fragmentDashboardBindingInflate;
        return fragmentDashboardBindingInflate.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView recyclerView = (RecyclerView) view.findViewById(R.id.gridRecyclerView);
        this.gridRecyclerView = recyclerView;
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        // 固定 3 列；下列 7 个入口的 addItem 顺序即 position，需与 onItemClick 分支保持一致
        GridAdapter gridAdapter = new GridAdapter();
        this.gridAdapter = gridAdapter;
        this.gridRecyclerView.setAdapter(gridAdapter);
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_mikan, getResources().getString(R.string.mikan_project), getResources().getString(R.string.bt_download)));
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_agefans, getResources().getString(R.string.agefans), getResources().getString(R.string.online_video)));
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_acgrip, getResources().getString(R.string.acgrip), getResources().getString(R.string.bt_download)));
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_ysjdm, getResources().getString(R.string.ysjdm), getResources().getString(R.string.online_video)));
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_dmxq, getResources().getString(R.string.dmxq), getResources().getString(R.string.online_video)));
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_libvio, getResources().getString(R.string.libvio), getResources().getString(R.string.online_video)));
        this.gridAdapter.addItem(new GridItem(R.drawable.dashboard_qimiqimi, getResources().getString(R.string.qimiqimi), getResources().getString(R.string.online_video)));
        this.gridAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // position 与 addItem 顺序强耦合：0=mikan/1=agefans/2=acgrip/3=ysjdm/4=dmxq/5=libvio/6=qimiqimi
                if (position == 6) {
                    new SettingsManager(DashboardFragment.this.getActivity()).saveValue("use_dashboard", "qimiqimi");
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "http://www.qimiqimi.net/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.qimiqimi)));
                    return;
                }
                if (position == 0) {
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://mikanani.me/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.mikan_project)));
                    return;
                }
                if (position == 1) {
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://www.agedm.org/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.agefans)));
                    return;
                }
                if (position == 2) {
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://acg.rip/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.acgrip)));
                    return;
                }
                if (position == 3) {
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://www.lldm.net/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.ysjdm)));
                } else if (position == 4) {
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://dmflm.com/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.dmxq)));
                } else {
                    if (position != 5) {
                        return;
                    }
                    DashboardFragment.this.startActivity(new Intent(DashboardFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://www.libvio.me/").putExtra("title", DashboardFragment.this.getResources().getString(R.string.libvio)));
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        this.binding = null;
    }

    // 网格项数据：站点 logo、名称、副标题（BT下载 / 在线视频）
    private static class GridItem {
        private int logoResId;
        private String subtitle;
        private String title;

        public int getLogoResId() {
            return this.logoResId;
        }

        public String getSubtitle() {
            return this.subtitle;
        }

        public String getTitle() {
            return this.title;
        }

        public GridItem(int logoResId, String title, String subtitle) {
            this.logoResId = logoResId;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private class GridAdapter extends RecyclerView.Adapter<GridAdapter.GridViewHolder> {
        private OnItemClickListener itemClickListener;
        private List<GridItem> items;

        public void setOnItemClickListener(OnItemClickListener listener) {
            this.itemClickListener = listener;
        }

        private GridAdapter() {
            this.items = new ArrayList();
        }

        // 每次 addItem 都触发全量刷新；入口仅 7 个固定项，无性能问题
        public void addItem(GridItem item) {
            this.items.add(item);
            notifyDataSetChanged();
        }

        @Override
        public GridViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new GridViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.dashboard_item, parent, false));
        }

        @Override
        public void onBindViewHolder(GridViewHolder holder, final int position) {
            GridItem gridItem = this.items.get(position);
            holder.logoImageView.setImageResource(gridItem.getLogoResId());
            holder.titleTextView.setText(gridItem.getTitle());
            holder.subtitleTextView.setText(gridItem.getSubtitle());
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (GridAdapter.this.itemClickListener != null) {
                        GridAdapter.this.itemClickListener.onItemClick(position);
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return this.items.size();
        }

        public class GridViewHolder extends RecyclerView.ViewHolder {
            ImageView logoImageView;
            TextView subtitleTextView;
            TextView titleTextView;

            public GridViewHolder(View itemView) {
                super(itemView);
                this.logoImageView = (ImageView) itemView.findViewById(R.id.logoImageView);
                this.titleTextView = (TextView) itemView.findViewById(R.id.titleTextView);
                this.subtitleTextView = (TextView) itemView.findViewById(R.id.subtitleTextView);
            }
        }
    }
}
