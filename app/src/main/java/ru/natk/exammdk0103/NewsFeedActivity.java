package ru.natk.exammdk0103;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class NewsFeedActivity extends android.app.Activity {
    private BookDatabaseHelper database;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.fullScreen(this);
        database = new BookDatabaseHelper(this);
        long userId = getIntent().getLongExtra("user_id", -1);
        userName = userId > 0 ? database.userLogin(userId) : getIntent().getStringExtra("user_name");
        if (userName == null || userName.trim().isEmpty()) {
            userName = database.latestUserName();
        }
        FrameLayout root = Ui.screen(this);
        build(root);
    }

    private void build(FrameLayout root) {
        ImageView avatar = Ui.image(this, R.drawable.avatar_yana, ImageView.ScaleType.CENTER_CROP);
        avatar.setBackgroundResource(R.drawable.bg_avatar_circle);
        Ui.place(this, root, avatar, 14, 20, 62, 62);

        TextView hello = greetingText();
        Ui.place(this, root, hello, 116, 43, 186, 42);

        ImageButton settings = Ui.iconButton(this, R.drawable.ic_settings);
        settings.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        Ui.place(this, root, settings, 320, 34, 32, 32);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(HorizontalScrollView.OVER_SCROLL_NEVER);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scroll.addView(row, new HorizontalScrollView.LayoutParams(
                Ui.dp(this, 520),
                HorizontalScrollView.LayoutParams.MATCH_PARENT
        ));
        row.addView(bookCard(R.drawable.book_potter,
                "Гарри Поттер и философский\nкамень", "22 декабря, в 11:20", 222, 146));
        row.addView(bookCard(R.drawable.book_alice,
                "Алиса в стране чудес", "23 декабря, в 12:40", 160, 146));
        Ui.place(this, root, scroll, 8, 115, 344, 332);

        Button exit = smallButton("Выйти", R.drawable.ic_exit);
        exit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthManagerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        Ui.place(this, root, exit, 30, 546, 86, 48);

        Button online = smallButton("Онлайн", R.drawable.ic_globe);
        online.setOnClickListener(v -> openBrowser());
        Ui.place(this, root, online, 130, 546, 94, 48);

        Button photo = smallButton("Снимок", R.drawable.ic_camera);
        photo.setOnClickListener(v -> openCamera());
        Ui.place(this, root, photo, 238, 546, 94, 48);
    }

    private TextView greetingText() {
        String greeting = "Привет, " + userName + "!";
        SpannableString styled = new SpannableString(greeting);
        int start = "Привет, ".length();
        styled.setSpan(new ForegroundColorSpan(Ui.MAGENTA), start, greeting.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        TextView textView = Ui.text(this, "", 21, Ui.TEXT, Typeface.BOLD);
        textView.setText(styled);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setGravity(Gravity.CENTER_VERTICAL);
        return textView;
    }

    private FrameLayout bookCard(int image, String title, String date, int width, int imageWidth) {
        FrameLayout card = new FrameLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, width), Ui.dp(this, 332));
        card.setLayoutParams(lp);

        ImageView cover = Ui.image(this, image, ImageView.ScaleType.CENTER_CROP);
        FrameLayout.LayoutParams coverLp = new FrameLayout.LayoutParams(Ui.dp(this, imageWidth), Ui.dp(this, 228));
        coverLp.leftMargin = Ui.dp(this, 0);
        coverLp.topMargin = Ui.dp(this, 0);
        card.addView(cover, coverLp);

        TextView titleView = Ui.text(this, title, 11, android.graphics.Color.BLACK, Typeface.BOLD);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(Ui.dp(this, imageWidth), Ui.dp(this, 44));
        titleLp.leftMargin = Ui.dp(this, 0);
        titleLp.topMargin = Ui.dp(this, 233);
        card.addView(titleView, titleLp);

        TextView dateView = Ui.text(this, date, 9, Ui.GRAY, 0);
        dateView.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        FrameLayout.LayoutParams dateLp = new FrameLayout.LayoutParams(Ui.dp(this, imageWidth), Ui.dp(this, 24));
        dateLp.leftMargin = Ui.dp(this, 0);
        dateLp.topMargin = Ui.dp(this, 281);
        card.addView(dateView, dateLp);
        return card;
    }

    private Button smallButton(String label, int icon) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(android.graphics.Color.WHITE);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0);
        button.setCompoundDrawablePadding(Ui.dp(this, 3));
        button.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        button.setBackgroundResource(R.drawable.bg_button_magenta_small);
        return button;
    }

    private void openBrowser() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.chitai-gorod.ru/"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Браузер недоступен", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, "Камера недоступна", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Камера недоступна", Toast.LENGTH_SHORT).show();
        }
    }
}
