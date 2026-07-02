package ru.natk.exammdk0103;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageButton;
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
        database = new BookDatabaseHelper(this);
        FrameLayout root = Ui.screen(this);
        build(root);
    }

    private void build(FrameLayout root) {
        ImageButton back = Ui.iconButton(this, R.drawable.ic_back);
        back.setOnClickListener(v -> finish());
        Ui.place(this, root, back, 7, 43, 38, 38);

        TextView title = Ui.text(this, "История", 22, Ui.TEXT, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        Ui.place(this, root, title, 119, 42, 122, 42);

        ImageButton logout = Ui.iconButton(this, R.drawable.ic_logout);
        logout.setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthManagerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        Ui.place(this, root, logout, 316, 43, 38, 38);

        boolean[] settings = database.readSettings();
        addLabel(root, "Сообщать о готовности заказов", 19, 118);
        orders = addBox(root, 318, 116, settings[0]);
        addLabel(root, "Показывать активные акции", 19, 160);
        promos = addBox(root, 318, 158, settings[1]);
        addLabel(root, "Сначала отображать новинки книг", 19, 203);
        news = addBox(root, 318, 201, settings[2]);

        orders.setOnCheckedChangeListener((buttonView, isChecked) -> save());
        promos.setOnCheckedChangeListener((buttonView, isChecked) -> save());
        news.setOnCheckedChangeListener((buttonView, isChecked) -> save());

        Button reset = new Button(this);
        reset.setText("Сбросить настройки");
        reset.setTextColor(android.graphics.Color.WHITE);
        reset.setTextSize(13);
        reset.setAllCaps(false);
        reset.setGravity(Gravity.CENTER);
        reset.setBackgroundResource(R.drawable.bg_button_magenta);
        reset.setOnClickListener(v -> {
            orders.setChecked(true);
            promos.setChecked(true);
            news.setChecked(false);
            database.saveSettings(true, true, false);
            showMockToast();
        });
        Ui.place(this, root, reset, 18, 455, 324, 60);
    }

    private void addLabel(FrameLayout root, String label, int x, int y) {
        TextView text = Ui.text(this, label, 12, Ui.TEXT, 0);
        Ui.place(this, root, text, x, y, 272, 28);
    }

    private CheckBox addBox(FrameLayout root, int x, int y, boolean checked) {
        CheckBox box = new CheckBox(this);
        box.setChecked(checked);
        box.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{Ui.MAGENTA, android.graphics.Color.rgb(201, 201, 201)}
        ));
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, 0, 0, 0);
        Ui.place(this, root, box, x, y, 34, 34);
        return box;
    }

    private void save() {
        database.saveSettings(orders.isChecked(), promos.isChecked(), news.isChecked());
    }

    private void showMockToast() {
        Toast toast = new Toast(this);
        FrameLayout layout = new FrameLayout(this);
        layout.setBackgroundResource(R.drawable.bg_toast);
        ImageView logo = Ui.image(this, R.drawable.toast_logo, ImageView.ScaleType.CENTER_CROP);
        Ui.place(this, layout, logo, 12, 8, 40, 40);
        TextView text = Ui.text(this, "Отключено отображение\nмоего местоположения", 11, Ui.TEXT, 0);
        Ui.place(this, layout, text, 60, 8, 210, 40);
        toast.setView(layout);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, Ui.dp(this, 20));
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.show();
    }
}
