package m20.bgm.downloader.v4.ui.notifications;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import m20.bgm.downloader.v4.BrowserActivity;
import m20.bgm.downloader.v4.R;
import m20.bgm.downloader.v4.SearchHistoryActivity;
import m20.bgm.downloader.v4.component.UpdateChecker;
import m20.bgm.downloader.v4.databinding.FragmentNotificationsBinding;
import m20.bgm.downloader.v4.update.UpdateInfo;

/** 公告/设置聚合页：版本信息、更新日志、使用指南、隐私政策等跳转入口。 */
public class NotificationsFragment extends Fragment {
    private FragmentNotificationsBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FragmentNotificationsBinding fragmentNotificationsBindingInflate = FragmentNotificationsBinding.inflate(inflater, container, false);
        this.binding = fragmentNotificationsBindingInflate;
        return fragmentNotificationsBindingInflate.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // 版本号取自 PackageManager；取不到包名时仅打栈，页面其余入口仍可用
        try {
            PackageInfo packageInfo = getActivity().getPackageManager().getPackageInfo(getActivity().getPackageName(), 0);
            final String str = packageInfo.versionName;
            int i = packageInfo.versionCode;
            ((TextView) view.findViewById(R.id.app_version)).setText("Version " + str);
            ((TextView) view.findViewById(R.id.update_log)).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NotificationsFragment notificationsFragment = NotificationsFragment.this;
                    notificationsFragment.showUpdateLog(notificationsFragment.getActivity(), str);
                }
            });
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        ((TextView) view.findViewById(R.id.use_guide)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationsFragment.this.startActivity(new Intent(NotificationsFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://b.mstat.top/index.php/archives/32/").putExtra("title", NotificationsFragment.this.getResources().getString(R.string.use_guide)));
            }
        });
        ((TextView) view.findViewById(R.id.search_history)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationsFragment.this.getActivity().startActivity(new Intent(NotificationsFragment.this.getActivity(), (Class<?>) SearchHistoryActivity.class));
            }
        });
        ((TextView) view.findViewById(R.id.privacy)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationsFragment.this.startActivity(new Intent(NotificationsFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://b.mstat.top/bgm_downloader/private/").putExtra("title", NotificationsFragment.this.getResources().getString(R.string.privacy)));
            }
        });
        ((TextView) view.findViewById(R.id.blog)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationsFragment.this.startActivity(new Intent(NotificationsFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://b.mstat.top/").putExtra("title", NotificationsFragment.this.getResources().getString(R.string.blog)));
            }
        });
        ((TextView) view.findViewById(R.id.bilibili)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationsFragment.this.startActivity(new Intent(NotificationsFragment.this.getActivity(), (Class<?>) BrowserActivity.class).putExtra("url", "https://space.bilibili.com/110941471").putExtra("title", NotificationsFragment.this.getResources().getString(R.string.bilibili)));
            }
        });
        ((LinearLayout) view.findViewById(R.id.check_update)).setOnClickListener(new CheckUpdateClickListener());
    }

    // 检查更新：强制更新时弹窗不可取消（setCancelable(false)），下载走系统浏览器打开链接
    class CheckUpdateClickListener implements View.OnClickListener {
        CheckUpdateClickListener() {
        }

        @Override
        public void onClick(View v) {
            Toast.makeText(NotificationsFragment.this.getActivity(), NotificationsFragment.this.getResources().getText(R.string.checking_update), 0).show();
            new UpdateChecker(NotificationsFragment.this.getActivity(), new UpdateChecker.UpdateListener() {
                @Override
                public void onUpdateAvailable(UpdateInfo updateInfo) {
                    String version = updateInfo.getVersion();
                    String changelog = updateInfo.getChangelog();
                    final String downloadUrl = updateInfo.getDownloadUrl();
                    AlertDialog.Builder cancelable = new AlertDialog.Builder(NotificationsFragment.this.getActivity()).setCancelable(!updateInfo.isForceUpdate());
                    cancelable.setTitle(((Object) NotificationsFragment.this.getResources().getText(R.string.find_new_version)) + " " + version);
                    cancelable.setMessage(changelog);
                    cancelable.setPositiveButton(NotificationsFragment.this.getResources().getText(R.string.download_current), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            NotificationsFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(downloadUrl)));
                        }
                    });
                    cancelable.create().show();
                }

                @Override
                public void onNoUpdateAvailable() {
                    Toast.makeText(NotificationsFragment.this.getActivity(), NotificationsFragment.this.getResources().getText(R.string.already_latest_version), 0).show();
                }

                @Override
                public void onCheckError() {
                    Toast.makeText(NotificationsFragment.this.getActivity(), NotificationsFragment.this.getResources().getText(R.string.check_update_error), 0).show();
                }
            }).checkForUpdates();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        this.binding = null;
    }

    // 更新日志为硬编码文案，仅随版本名展示，无网络请求
    public void showUpdateLog(Context context, String version) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(version + " Update Log").setMessage("\n1. 应用重新设计，新版界面更轻盈。\n2. 优化搜索步骤，更易用、更便捷。\n3. 重新设计搜索源，体验更统一。\n");
        builder.setPositiveButton(getResources().getText(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.create().show();
    }
}
