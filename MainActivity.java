package com.boominx.mobile;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(32), dp(22), dp(22));
        page.setBackgroundColor(Color.rgb(13, 10, 20));

        TextView title = new TextView(this);
        title.setText("BOOMIN X");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(20), 0, dp(10));
        page.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Purple floating script editor");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(14);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, dp(28));
        page.addView(sub);

        Button permission = button("1. Allow display over other apps");
        permission.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        page.addView(permission);

        Button start = button("2. Start floating editor");
        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startService(new Intent(this, FloatingService.class));
                finish();
            } else {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });
        page.addView(start);

        TextView note = new TextView(this);
        note.setText("\nThis is an independent editor overlay. It does not inject code into Roblox or modify Roblox.");
        note.setTextColor(Color.rgb(180, 170, 195));
        note.setTextSize(13);
        note.setPadding(dp(4), dp(18), dp(4), 0);
        page.addView(note);

        setContentView(page);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(112, 65, 190)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(54));
        lp.bottomMargin = dp(12);
        b.setLayoutParams(lp);
        return b;
    }
}
