package ru.natk.exammdk0103;

import android.app.Activity;
import android.os.Build;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

final class Ui {
    static final int W = 360;
    static final int H = 640;
    static final int MAGENTA = Color.rgb(217, 68, 239);
    static final int TEXT = Color.rgb(46, 46, 46);
    static final int GRAY = Color.rgb(126, 126, 143);

    private Ui() {
    }

    static void fullScreen(Activity activity) {
        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
        activity.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        activity.getWindow().setStatusBarColor(Color.WHITE);
        activity.getWindow().setNavigationBarColor(Color.WHITE);
        activity.getWindow().getDecorView().setBackgroundColor(Color.WHITE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            activity.getWindow().setAttributes(attributes);
        }
    }

    static FrameLayout screen(Activity activity) {
        FrameLayout outer = new FrameLayout(activity);
        outer.setBackgroundColor(Color.WHITE);
        FrameLayout root = new FrameLayout(activity);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(activity, W), dp(activity, H));
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        outer.addView(root, lp);
        activity.setContentView(outer);
        return root;
    }

    static int dp(Activity activity, float value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    static void place(Activity activity, FrameLayout root, View view, int x, int y, int w, int h) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(activity, w), dp(activity, h));
        lp.leftMargin = dp(activity, x);
        lp.topMargin = dp(activity, y);
        root.addView(view, lp);
    }

    static TextView text(Activity activity, String value, float sp, int color, int style) {
        TextView textView = new TextView(activity);
        textView.setText(value);
        textView.setTextSize(sp);
        textView.setTextColor(color);
        textView.setIncludeFontPadding(true);
        textView.setGravity(Gravity.CENTER_VERTICAL);
        if (style != 0) {
            textView.setTypeface(Typeface.DEFAULT, style);
        }
        return textView;
    }

    static ImageView image(Activity activity, int resId, ImageView.ScaleType scaleType) {
        ImageView imageView = new ImageView(activity);
        imageView.setImageResource(resId);
        imageView.setScaleType(scaleType);
        return imageView;
    }

    static ImageButton iconButton(Activity activity, int resId) {
        ImageButton button = new ImageButton(activity);
        button.setImageResource(resId);
        button.setBackgroundColor(Color.TRANSPARENT);
        button.setScaleType(ImageView.ScaleType.CENTER);
        return button;
    }
}
