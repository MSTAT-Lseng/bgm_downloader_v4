package m20.bgm.downloader.v4.component;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.TextView;
import java.util.List;
import m20.bgm.downloader.v4.R;

// 可折叠列表适配器：parentItems 为组标题，childItems 为每组对应的子项列表（按下标一一对应）
public class MyExpandableListAdapter extends BaseExpandableListAdapter {
    private List<List<String>> childItems;
    private Context context;
    private List<String> parentItems;

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

    public MyExpandableListAdapter(Context context, List<String> parentItems, List<List<String>> childItems) {
        this.context = context;
        this.parentItems = parentItems;
        this.childItems = childItems;
    }

    @Override
    public int getGroupCount() {
        return this.parentItems.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return this.childItems.get(groupPosition).size();
    }

    @Override
    public Object getGroup(int groupPosition) {
        return this.parentItems.get(groupPosition);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return this.childItems.get(groupPosition).get(childPosition);
    }

    // 布局 list_group/list_item 必须含 id 为 android.R.id.text1 的 TextView
    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = ((LayoutInflater) this.context.getSystemService("layout_inflater")).inflate(R.layout.list_group, (ViewGroup) null);
        }
        ((TextView) convertView.findViewById(android.R.id.text1)).setText(this.parentItems.get(groupPosition));
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = ((LayoutInflater) this.context.getSystemService("layout_inflater")).inflate(R.layout.list_item, (ViewGroup) null);
        }
        ((TextView) convertView.findViewById(android.R.id.text1)).setText(this.childItems.get(groupPosition).get(childPosition));
        return convertView;
    }
}
