package ru.natk.exammdk0103;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class HistoryActivity extends android.app.Activity {
    private BookDatabaseHelper database;
    private CheckBox orders;
    private CheckBox promos;
    private CheckBox news;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.fullScreen(this);
        setContentView(R.layout.activity_history);

        database = new BookDatabaseHelper(this);
        orders = findViewById(R.id.orders_checkbox);
        promos = findViewById(R.id.promos_checkbox);
        news = findViewById(R.id.news_checkbox);

        boolean[] settings = database.readSettings();
        orders.setChecked(settings[0]);
        promos.setChecked(settings[1]);
        news.setChecked(settings[2]);

        orders.setOnCheckedChangeListener((buttonView, isChecked) -> save());
        promos.setOnCheckedChangeListener((buttonView, isChecked) -> save());
        news.setOnCheckedChangeListener((buttonView, isChecked) -> save());

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
        findViewById(R.id.logout_button).setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthManagerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.reset_button).setOnClickListener(v -> resetSettings());
    }

    private void save() {
        database.saveSettings(orders.isChecked(), promos.isChecked(), news.isChecked());
    }

    private void resetSettings() {
        orders.setChecked(true);
        promos.setChecked(true);
        news.setChecked(false);
        database.saveSettings(true, true, false);
        showMockToast();
    }

    private void showMockToast() {
        Toast toast = new Toast(this);
        FrameLayout layout = new FrameLayout(this);
        layout.setBackgroundResource(R.drawable.bg_toast);
        ImageView logo = Ui.image(this, R.drawable.toast_logo, ImageView.ScaleType.CENTER_CROP);
        Ui.place(this, layout, logo, 12, 8, 40, 40);
        TextView text = Ui.text(this, getString(R.string.location_disabled), 11, Ui.TEXT, 0);
        Ui.place(this, layout, text, 60, 8, 210, 40);
        toast.setView(layout);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, Ui.dp(this, 20));
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.show();
    }
}
