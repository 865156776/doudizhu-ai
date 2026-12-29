package com.example.doudizhuxiaoshou;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);
        root.setGravity(Gravity.TOP);
        root.setBackgroundColor(Color.rgb(242, 246, 250));
        TextView title = new TextView(this);
        title.setText("斗地主助手"); title.setTextSize(26); title.setTextColor(Color.rgb(25, 45, 70));
        root.addView(title);
        status = new TextView(this);
        status.setText("开发版本 0.1.0\n\n第一阶段：安卓项目骨架已建立。\n下一步将加入牌局记录、概率分析、屏幕识别和悬浮提示。\n\n注意：本版本尚未连接游戏画面，不会自动操作游戏。");
        status.setTextSize(16); status.setTextColor(Color.DKGRAY); status.setPadding(0, 24, 0, 24);
        root.addView(status);
        Button test = new Button(this); test.setText("检查核心模块");
        test.setOnClickListener(v -> status.setText("核心模块入口正常。\n当前版本尚未完成牌面识别与出牌分析。"));
        root.addView(test);
        setContentView(root);
    }
}
