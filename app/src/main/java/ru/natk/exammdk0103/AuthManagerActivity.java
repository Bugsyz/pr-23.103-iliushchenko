package ru.natk.exammdk0103;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

public class AuthManagerActivity extends android.app.Activity {
    private EditText login;
    private EditText password;
    private boolean passwordVisible;
    private BookDatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.fullScreen(this);
        setContentView(R.layout.activity_auth_manager);

        database = new BookDatabaseHelper(this);
        login = findViewById(R.id.login_input);
        password = findViewById(R.id.password_input);

        ImageButton visibilityButton = findViewById(R.id.password_visibility_button);
        visibilityButton.setOnClickListener(v -> togglePassword());

        TextView register = findViewById(R.id.register_button);
        register.setOnClickListener(v -> registerUser(login.getText().toString(), password.getText().toString()));

        findViewById(R.id.authorize_button)
                .setOnClickListener(v -> authorize(login.getText().toString(), password.getText().toString()));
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
            toast(R.string.enter_login_password);
            return;
        }

        long userId = database.authenticateUser(cleanName, cleanPassword);
        if (userId == BookDatabaseHelper.AUTH_USER_NOT_FOUND) {
            toast(R.string.profile_not_registered);
            return;
        }
        if (userId == BookDatabaseHelper.AUTH_BAD_PASSWORD) {
            toast(R.string.wrong_password);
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
            toast(R.string.enter_login_password);
            return;
        }

        long userId = database.registerUser(cleanName, cleanPassword);
        if (userId < 0) {
            toast(R.string.login_exists);
            return;
        }

        toast(R.string.profile_registered);
    }

    private void toast(int messageResId) {
        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }
}
