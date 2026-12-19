package com.boominx.mobile;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.*;

public class FloatingService extends Service {

    WindowManager wm;
    LinearLayout panel;
    WindowManager.LayoutParams params;
    EditText editor;

    float downX, downY;
    int startX, startY;

    int dp(int v) {
        return (int)(v * getResources()
            .getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), dp(10), dp(10), dp(10));
        panel.setBackgroundColor(Color.rgb(25, 18, 38));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("✦ BOOMIN X");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);

        header.addView(title,
            new LinearLayout.LayoutParams(0, dp(45), 1));

        Button close = new Button(this);
        close.setText("×");
        header.addView(close);

        panel.addView(header);

        editor = new EditText(this);
        editor.setHint("-- Write your Luau notes here");
        editor.setTextColor(Color.WHITE);
        editor.setHintTextColor(Color.GRAY);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setGravity(Gravity.TOP);
        editor.setBackgroundColor(Color.rgb(12, 10, 18));

        panel.addView(editor,
            new LinearLayout.LayoutParams(-1, dp(220)));

        TextView status = new TextView(this);
        status.setText("BOOMIN X • EDITOR MODE");
        status.setTextColor(Color.rgb(190, 140, 255));
        panel.addView(status);

        params = new WindowManager.LayoutParams(
            dp(310),
            -2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            0,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(20);
        params.y = dp(100);

        header.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = e.getRawX();
                downY = e.getRawY();
                startX = params.x;
                startY = params.y;
                return true;
            }

            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                params.x = startX + (int)(e.getRawX() - downX);
                params.y = startY + (int)(e.getRawY() - downY);
                wm.updateViewLayout(panel, params);
                return true;
            }

            return true;
        });

        close.setOnClickListener(v -> stopSelf());

        wm.addView(panel, params);
    }

    @Override
    public void onDestroy() {
        if (panel != null) wm.removeView(panel);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
