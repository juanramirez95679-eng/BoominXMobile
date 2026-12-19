
package com.boominx.mobile;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class FloatingService extends Service {

    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;

    private float downX, downY;
    private int startX, startY;

    private EditText editor;
    private LinearLayout tools;
    private TextView footer;
    private Button min;

    private boolean minimized = false;

    private int dp(float v) {
        return (int) (v * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)
                getSystemService(WINDOW_SERVICE);

        showPanel();
    }

    private TextView label(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(size);
        return t;
    }

    private Button action(String text) {
        Button b = new Button(this);

        b.setText(text);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);

        b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(104, 62, 175)
                )
        );

        return b;
    }

    private void showPanel() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10), dp(8), dp(10), dp(10));
        root.setBackgroundColor(Color.rgb(22, 17, 31));

        // TOP BAR
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = label("✦ BOOMIN X", 20);
        title.setTypeface(null, 1);

        bar.addView(title,
                new LinearLayout.LayoutParams(
                        0, dp(42), 1
                ));

        min = action("-");
        Button close = action("×");

        bar.addView(min,
                new LinearLayout.LayoutParams(
                        dp(42), dp(40)
                ));

        bar.addView(close,
                new LinearLayout.LayoutParams(
                        dp(42), dp(40)
                ));

        root.addView(bar);

        // BUTTONS
        tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);

        Button save = action("Save");
        Button open = action("Open");
        Button roblox = action("Roblox");
        Button inject = action("INJECT");

        tools.addView(save,
                new LinearLayout.LayoutParams(
                        0, dp(42), 1
                ));

        tools.addView(open,
                new LinearLayout.LayoutParams(
                        0, dp(42), 1
                ));

        tools.addView(roblox,
                new LinearLayout.LayoutParams(
                        0, dp(42), 1
                ));

        tools.addView(inject,
                new LinearLayout.LayoutParams(
                        0, dp(42), 1
                ));

        root.addView(tools);

        // EDITOR
        editor = new EditText(this);

        editor.setGravity(
                Gravity.TOP | Gravity.START
        );

        editor.setTextColor(
                Color.rgb(235, 229, 245)
        );

        editor.setHintTextColor(Color.GRAY);

        editor.setHint(
                "-- Write your Lua notes here\n" +
                "-- Boomin X editor"
        );

        editor.setTextSize(13);
        editor.setTypeface(
                android.graphics.Typeface.MONOSPACE
        );

        editor.setPadding(
                dp(10), dp(10), dp(10), dp(10)
        );

        editor.setBackgroundColor(
                Color.rgb(13, 11, 19)
        );

        root.addView(editor,
                new LinearLayout.LayoutParams(
                        -1, dp(245)
                ));

        // FOOTER
        footer = label(
                "BOOMIN X • EDITOR MODE",
                14
        );

        footer.setTextColor(
                Color.rgb(184, 158, 225)
        );

        footer.setPadding(
                0, dp(8), 0, 0
        );

        root.addView(footer);

        // WINDOW SETTINGS
        params = new WindowManager.LayoutParams(
                dp(315),
                -2,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );

        params.gravity =
                Gravity.TOP | Gravity.START;

        params.x = dp(18);
        params.y = dp(110);

        // DRAG WINDOW
        bar.setOnTouchListener((v, e) -> {

            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = e.getRawX();
                downY = e.getRawY();

                startX = params.x;
                startY = params.y;

                return true;
            }

            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                params.x = startX +
                        (int) (e.getRawX() - downX);

                params.y = startY +
                        (int) (e.getRawY() - downY);

                wm.updateViewLayout(panel, params);
                return true;
            }

            return true;
        });

        // MINIMIZE
        min.setOnClickListener(v -> {

            if (!minimized) {
                editor.setVisibility(View.GONE);
                tools.setVisibility(View.GONE);
                footer.setVisibility(View.GONE);

                min.setText("+");
                minimized = true;

            } else {
                editor.setVisibility(View.VISIBLE);
                tools.setVisibility(View.VISIBLE);
                footer.setVisibility(View.VISIBLE);

                min.setText("-");
                minimized = false;
            }
        });

        // CLOSE
        close.setOnClickListener(v -> stopSelf());

        // SAVE
        save.setOnClickListener(v -> saveText());

        // OPEN
        open.setOnClickListener(v -> loadText());

        // ROBLOX SHORTCUT
        roblox.setOnClickListener(v -> {

            Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(
                            "com.roblox.client"
                    );

            if (launch != null) {
                launch.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                );

                startActivity(launch);

            } else {
                Toast.makeText(
                        this,
                        "Roblox app was not found.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // INJECT - EDITOR ONLY
        inject.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "Boomin X is in editor mode.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        panel = root;
        wm.addView(panel, params);
    }

    private File target() {
        return new File(
                getFilesDir(),
                "boominx_script.lua.txt"
        );
    }

    private void saveText() {

        try {
            FileOutputStream out =
                    new FileOutputStream(target());

            out.write(
                    editor.getText()
                            .toString()
                            .getBytes("UTF-8")
            );

            out.close();

            Toast.makeText(
                    this,
                    "Saved inside Boomin X.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Could not save file.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void loadText() {

        try {
            FileInputStream in =
                    new FileInputStream(target());

            byte[] data =
                    new byte[in.available()];

            in.read(data);
            in.close();

            editor.setText(
                    new String(data, "UTF-8")
            );

            Toast.makeText(
                    this,
                    "Loaded saved text.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "No saved text yet.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    public int onStartCommand(
            Intent intent,
            int flags,
            int startId
    ) {
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {

        if (panel != null && wm != null) {
            wm.removeView(panel);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
