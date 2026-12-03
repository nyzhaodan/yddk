package cn.yingda.poc;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.entity.pm.InstallResult;

public final class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<ApplicationInfo> apps = new ArrayList<>();
    private Spinner appList;
    private TextView status;
    private String lastMessage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(16);
        content.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText("英达引擎验证（不用于交付）\n选择应用后分别创建分身 1、2；登录请手工完成。");
        title.setTextSize(18);
        content.addView(title);

        appList = new Spinner(this);
        content.addView(appList, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        addButton(content, "创建 / 更新分身 1", () -> install(0));
        addButton(content, "创建 / 更新分身 2", () -> install(1));
        addButton(content, "启动分身 1", () -> launch(0));
        addButton(content, "启动分身 2", () -> launch(1));
        addButton(content, "清除分身 1 数据", () -> clear(0));
        addButton(content, "清除分身 2 数据", () -> clear(1));

        status = new TextView(this);
        status.setTextIsSelectable(true);
        status.setPadding(0, padding, 0, padding);
        content.addView(status);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
        loadApps();
    }

    private void addButton(LinearLayout parent, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(v -> action.run());
        parent.addView(button, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
    }

    private void loadApps() {
        worker.execute(() -> {
            PackageManager pm = getPackageManager();
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            Set<String> seen = new HashSet<>();
            List<ApplicationInfo> result = new ArrayList<>();
            for (ResolveInfo resolveInfo : pm.queryIntentActivities(query, 0)) {
                if (resolveInfo.activityInfo != null && seen.add(resolveInfo.activityInfo.packageName)) {
                    try {
                        result.add(pm.getApplicationInfo(resolveInfo.activityInfo.packageName, 0));
                    } catch (PackageManager.NameNotFoundException ignored) {
                        // 列表刷新期间应用可能被卸载。
                    }
                }
            }
            Collections.sort(result, (a, b) -> String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm))));
            runOnUiThread(() -> {
                apps.clear();
                apps.addAll(result);
                List<String> labels = new ArrayList<>();
                for (ApplicationInfo info : apps) {
                    labels.add(info.loadLabel(pm) + "\n" + info.packageName);
                }
                appList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
                refreshStatus();
            });
        });
    }

    private ApplicationInfo selected() {
        int position = appList.getSelectedItemPosition();
        return position >= 0 && position < apps.size() ? apps.get(position) : null;
    }

    private void install(int userId) {
        ApplicationInfo app = selected();
        if (app == null) return;
        worker.execute(() -> {
            try {
                BlackBoxCore core = BlackBoxCore.get();
                core.createUser(userId);
                InstallResult result = core.installPackageAsUser(app.packageName, userId);
                show((result.success ? "安装成功" : "安装失败：" + result.msg) + "\n" + app.packageName + " / 分身 " + (userId + 1));
            } catch (Throwable error) {
                show("安装异常：" + error.getClass().getSimpleName() + "：" + safeMessage(error));
            }
        });
    }

    private void launch(int userId) {
        ApplicationInfo app = selected();
        if (app == null) return;
        try {
            boolean launched = BlackBoxCore.get().launchApk(app.packageName, userId);
            show("启动" + (launched ? "请求已发送" : "失败") + " / 分身 " + (userId + 1));
        } catch (Throwable error) {
            show("启动异常：" + error.getClass().getSimpleName() + "：" + safeMessage(error));
        }
    }

    private void clear(int userId) {
        ApplicationInfo app = selected();
        if (app == null) return;
        worker.execute(() -> {
            try {
                BlackBoxCore.get().clearPackage(app.packageName, userId);
                show("已清除分身 " + (userId + 1) + " 数据");
            } catch (Throwable error) {
                show("清数据异常：" + error.getClass().getSimpleName() + "：" + safeMessage(error));
            }
        });
    }

    private void refreshStatus() {
        StringBuilder text = new StringBuilder(lastMessage);
        if (text.length() > 0) text.append("\n\n");
        text.append("系统：").append(android.os.Build.MANUFACTURER).append(' ')
                .append(android.os.Build.MODEL).append(" / API ").append(android.os.Build.VERSION.SDK_INT).append("\n");
        for (int userId = 0; userId < 2; userId++) {
            text.append("分身 ").append(userId + 1).append("：");
            try {
                text.append(BlackBoxCore.get().getInstalledApplications(0, userId).size()).append(" 个应用");
            } catch (Throwable error) {
                text.append("状态不可用（").append(error.getClass().getSimpleName()).append(')');
            }
            text.append('\n');
        }
        status.setText(text);
    }

    private void show(String message) {
        runOnUiThread(() -> {
            lastMessage = message;
            refreshStatus();
        });
    }

    private String safeMessage(Throwable error) {
        String message = error.getMessage();
        return message == null ? "无详细信息" : message.replaceAll("[0-9a-fA-F]{32,}", "<已脱敏>");
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        worker.shutdown();
        super.onDestroy();
    }
}
