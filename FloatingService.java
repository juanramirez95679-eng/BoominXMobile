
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

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.JsePlatform;

public class FloatingService extends Service {

    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;
    private EditText editor;
    private TextView output;
    private LinearLayout content;

    private float downX, downY;
    private int startX, startY;

    private int dp(float v) {
        return (int) (v * getResources()
                .getDisplayMetrics().density);
    }

    private Button action(String name) {
        Button b = new Button(this);
        b.setText(name);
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

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager)
            getSystemService(WINDOW_SERVICE);
        showPanel();
    }

    private void showPanel() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10), dp(8), dp(10), dp(10));
        root.setBackgroundColor(Color.rgb(22, 17, 31));

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("✦ BOOMIN X");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, 1);

        header.addView(title,
            new LinearLayout.LayoutParams(0, dp(42), 1));

        Button close = action("×");
        header.addView(close,
            new LinearLayout.LayoutParams(dp(42), dp(42)));

        root.addView(header);

        // EDITOR
        editor = new EditText(this);
        editor.setTextColor(Color.WHITE);
        editor.setHintTextColor(Color.GRAY);
        editor.setHint("-- Write Lua code here");
        editor.setTextSize(13);
        editor.setTypeface(
            android.graphics.Typeface.MONOSPACE);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setPadding(dp(10), dp(10), dp(10), dp(10));
        editor.setBackgroundColor(Color.rgb(13, 11, 19));

        root.addView(editor,
            new LinearLayout.LayoutParams(-1, dp(180)));

        // BUTTON ROW
        LinearLayout row = new LinearLayout(this);

        Button execute = action("EXECUTE");
        Button inject = action("INJECT");
        Button save = action("SAVE");
        Button open = action("OPEN");

        row.addView(execute,
            new LinearLayout.LayoutParams(0, dp(44), 1));
        row.addView(inject,
            new LinearLayout.LayoutParams(0, dp(44), 1));
        row.addView(save,
            new LinearLayout.LayoutParams(0, dp(44), 1));
        row.addView(open,
            new LinearLayout.LayoutParams(0, dp(44), 1));

        root.addView(row);

        // OUTPUT
        TextView outputTitle = new TextView(this);
        outputTitle.setText("OUTPUT");
        outputTitle.setTextColor(
            Color.rgb(190, 150, 255));
        outputTitle.setTextSize(13);
        outputTitle.setPadding(0, dp(8), 0, dp(4));
        root.addView(outputTitle);

        output = new TextView(this);
        output.setText("Ready.");
        output.setTextColor(Color.WHITE);
        output.setTextSize(12);
        output.setPadding(dp(8), dp(8), dp(8), dp(8));
        output.setBackgroundColor(Color.rgb(13, 11, 19));

        root.addView(output,
            new LinearLayout.LayoutParams(-1, dp(65)));

        // WINDOW
        params = new WindowManager.LayoutParams(
            dp(320),
            -2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(15);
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
                params.x = startX +
                    (int)(e.getRawX() - downX);
                params.y = startY +
                    (int)(e.getRawY() - downY);
                wm.updateViewLayout(panel, params);
                return true;
            }
            return true;
        });

        execute.setOnClickListener(v -> runLua());

        inject.setOnClickListener(v ->
            Toast.makeText(this,
                "Editor mode only",
                Toast.LENGTH_SHORT).show());

        save.setOnClickListener(v -> saveCode());
        open.setOnClickListener(v -> openCode());
        close.setOnClickListener(v -> stopSelf());

        panel = root;
        wm.addView(panel, params);
    }

    // SANDBOXED LUA EXECUTION
    private void runLua() {
        try {
            Globals globals = JsePlatform.standardGlobals();

            // Remove filesystem, process and Java access.
            globals.set("io", LuaValue.NIL);
            globals.set("os", LuaValue.NIL);
            globals.set("luajava", LuaValue.NIL);
            globals.set("package", LuaValue.NIL);
            globals.set("debug", LuaValue.NIL);
            globals.set("require", LuaValue.NIL);
            globals.set("dofile", LuaValue.NIL);
            globals.set("loadfile", LuaValue.NIL);

            String code = editor.getText().toString();

            LuaValue result = globals.load(code).call();

            output.setText("Success:\n" + result.tojstring());

        } catch (Exception e) {
            output.setText("Lua error:\n" + e.getMessage());
        }
    }

    private java.io.File getCodeFile() {
        return new java.io.File(
            getFilesDir(), "boominx.lua");
    }

    private void saveCode() {
        try {
            java.io.FileOutputStream out =
                new java.io.FileOutputStream(getCodeFile());
            out.write(editor.getText().toString()
                .getBytes("UTF-8"));
            out.close();
            Toast.makeText(this, "Saved",
                Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            output.setText("Save error: " + e.getMessage());
        }
    }

    private void openCode() {
        try {
            java.io.FileInputStream in =
                new java.io.FileInputStream(getCodeFile());
            byte[] data = new byte[in.available()];
            in.read(data);
            in.close();
            editor.setText(new String(data, "UTF-8"));
            Toast.makeText(this, "Opened",
                Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            output.setText("No saved script found.");
        }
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
