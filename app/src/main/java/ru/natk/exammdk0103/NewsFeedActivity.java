package ru.natk.exammdk0103;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

public class NewsFeedActivity extends android.app.Activity {
    private BookDatabaseHelper database;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.fullScreen(this);
        setContentView(R.layout.activity_news_feed);

        database = new BookDatabaseHelper(this);
        long userId = getIntent().getLongExtra("user_id", -1);
        userName = userId > 0 ? database.userLogin(userId) : getIntent().getStringExtra("user_name");
        if (userName == null || userName.trim().isEmpty()) {
            userName = database.latestUserName();
        }

        TextView greeting = findViewById(R.id.greeting_text);
        styleGreeting(greeting);

        findViewById(R.id.settings_button).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.exit_button).setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthManagerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.online_button).setOnClickListener(v -> openBrowser());
        findViewById(R.id.photo_button).setOnClickListener(v -> openCamera());
    }

    private void styleGreeting(TextView textView) {
        String prefix = "Привет, ";
        String greeting = prefix + userName + "!";
        SpannableString styled = new SpannableString(greeting);
        styled.setSpan(new ForegroundColorSpan(Ui.MAGENTA), prefix.length(), greeting.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        textView.setText(styled);
        textView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setGravity(Gravity.CENTER_VERTICAL);
    }

    private void openBrowser() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.chitai-gorod.ru/"));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, R.string.browser_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, R.string.camera_unavailable, Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, R.string.camera_unavailable, Toast.LENGTH_SHORT).show();
        }
    }
}
