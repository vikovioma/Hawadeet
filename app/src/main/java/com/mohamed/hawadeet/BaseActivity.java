package com.mohamed.hawadeet;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;

/**
 * Draws edge to edge (required on Android 15, e.g. Galaxy S25 Ultra) and keeps content
 * clear of the camera cut-out, the status bar and the navigation bar.
 */
public abstract class BaseActivity extends Activity {
    protected Theme t;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        t = Theme.get(this);
        build();
        justCreated = true;
    }

    private boolean justCreated;

    @Override
    protected void onResume() {
        super.onResume();
        if (justCreated) {
            justCreated = false;
            return;
        }
        Theme now = Theme.get(this);
        if (now != t) {
            t = now;
            build();
        } else if (refreshOnResume()) {
            build();
        }
    }

    protected boolean refreshOnResume() { return false; }

    /** Builds (or rebuilds) the whole screen with the current theme. */
    protected abstract void build();

    protected void setContentRoot(View content) {
        FrameLayout root = new FrameLayout(this);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(t.bg);
        root.addView(content, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        setContentView(root);
        root.requestApplyInsets();
        setupWindow();
    }

    @SuppressWarnings("deprecation")
    private void setupWindow() {
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        boolean oldPhone = Build.VERSION.SDK_INT < 23;
        w.setStatusBarColor(!t.dark && oldPhone ? 0x55000000 : Color.TRANSPARENT);
        w.setNavigationBarColor(Build.VERSION.SDK_INT < 26 && !t.dark ? 0x55000000 : Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setStatusBarContrastEnforced(false);
            w.setNavigationBarContrastEnforced(false);
        }
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!t.dark) {
            if (Build.VERSION.SDK_INT >= 23) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        w.getDecorView().setSystemUiVisibility(flags);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(t.dark ? 0 : light, light);
            }
        }
    }

    /** Back button: the arrow points right because the app reads right to left. */
    protected View backButton() {
        View b = Ui.smallButton(this, t, "→", "رجوع");
        b.setOnClickListener(v -> finish());
        return b;
    }

    protected View themeButton() {
        View b = Ui.smallButton(this, t, t.dark ? "☀️" : "🌙", t.dark ? "الوضع المبهج" : "الوضع الليلي");
        b.setOnClickListener(v -> {
            Theme.toggle(this);
            t = Theme.get(this);
            build();
        });
        return b;
    }
}
