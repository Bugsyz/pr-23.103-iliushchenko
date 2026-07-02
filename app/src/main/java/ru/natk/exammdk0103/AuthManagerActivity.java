package ru.natk.exammdk0103;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class AuthManagerActivity extends android.app.Activity {
    private EditText password;
    private boolean passwordVisible;
    private BookDatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.fullScreen(this);
        database = new BookDatabaseHelper(this);

        FrameLayout root = Ui.screen(this);
        build(root);
    }

    private void build(FrameLayout root) {
        Ui.place(this, root, Ui.image(this, R.drawable.auth_books, ImageView.ScaleType.FIT_CENTER), 31, 45, 300, 186);

        ImageView person = Ui.image(this, R.drawable.ic_person, ImageView.ScaleType.CENTER);
        Ui.place(this, root, person, 39, 250, 22, 22);
        EditText login = field("Логин", InputType.TYPE_CLASS_TEXT);
        Ui.place(this, root, login, 91, 242, 218, 38);
        View loginLine = new View(this);
        loginLine.setBackgroundColor(Ui.MAGENTA);
        Ui.place(this, root, loginLine, 35, 280, 288, 1);

        ImageView lock = Ui.image(this, R.drawable.ic_lock, ImageView.ScaleType.CENTER);
        Ui.place(this, root, lock, 39, 331, 22, 22);
        password = field("Пароль", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        Ui.place(this, root, password, 91, 323, 202, 38);
        ImageView eye = Ui.image(this, R.drawable.ic_eye, ImageView.ScaleType.CENTER);
        eye.setOnClickListener(v -> togglePassword());
        Ui.place(this, root, eye, 300, 331, 22, 22);
        View passwordLine = new View(this);
        passwordLine.setBackgroundColor(Ui.MAGENTA);
        Ui.place(this, root, passwordLine, 35, 361, 288, 1);

        TextView register = Ui.text(this, "Зарегистрироваться", 14, Ui.MAGENTA, android.graphics.Typeface.BOLD);
        register.setGravity(Gravity.CENTER);
        register.setOnClickListener(v -> registerUser(login.getText().toString(), password.getText().toString()));
        Ui.place(this, root, register, 67, 411, 226, 36);

        Button authorize = magentaButton("Авторизоваться", 13);
        authorize.setOnClickListener(v -> authorize(login.getText().toString(), password.getText().toString()));
        Ui.place(this, root, authorize, 18, 486, 324, 50);
    }

    private EditText field(String hint, int type) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setHintTextColor(Ui.GRAY);
        editText.setText("");
        editText.setTextSize(12);
        editText.setTextColor(Ui.TEXT);
        editText.setSingleLine(true);
        editText.setGravity(Gravity.CENTER_VERTICAL);
        editText.setPadding(0, 0, 0, 0);
        editText.setInputType(type);
        editText.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        return editText;
    }

    private Button magentaButton(String label, float size) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(android.graphics.Color.WHITE);
        button.setTextSize(size);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundResource(R.drawable.bg_button_magenta);
        return button;
    }

    private void togglePassword() {
        passwordVisible = !passwordVisible;
        int position = password.getSelectionStart();
        password.setInputType(InputType.TYPE_CLASS_TEXT | (passwordVisible
                ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_TEXT_VARIATION_PASSWORD));
        password.setSelection(Math.max(0, position));
    }

    private void authorize(String name, String pass) {
        String cleanName = name.trim();
        String cleanPassword = pass.trim();
        if (cleanName.isEmpty() || cleanPassword.isEmpty()) {
            Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = database.authenticateUser(cleanName, cleanPassword);
        if (userId == BookDatabaseHelper.AUTH_USER_NOT_FOUND) {
            Toast.makeText(this, "Профиль не зарегистрирован", Toast.LENGTH_SHORT).show();
            return;
        }
        if (userId == BookDatabaseHelper.AUTH_BAD_PASSWORD) {
            Toast.makeText(this, "Неверный пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, NewsFeedActivity.class);
        intent.putExtra("user_id", userId);
        intent.putExtra("user_name", cleanName);
        startActivity(intent);
    }

    private void registerUser(String name, String pass) {
        String cleanName = name.trim();
        String cleanPassword = pass.trim();
        if (cleanName.isEmpty() || cleanPassword.isEmpty()) {
            Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = database.registerUser(cleanName, cleanPassword);
        if (userId < 0) {
            Toast.makeText(this, "Такой логин уже зарегистрирован", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Профиль зарегистрирован", Toast.LENGTH_SHORT).show();
    }
}
