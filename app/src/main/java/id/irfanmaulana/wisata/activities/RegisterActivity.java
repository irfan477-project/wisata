package id.irfanmaulana.wisata.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;
import id.irfanmaulana.wisata.models.User;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etNama, etEmail, etPassword, etConfirm;
    private TextInputLayout tilNama, tilEmail, tilPassword, tilConfirm;
    private MaterialButton btnRegister;
    private TextView tvLinkLogin;
    private ProgressBar progressBar;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseHelper = FirebaseHelper.getInstance(this);

        // Bind views
        etNama = findViewById(R.id.et_nama);
        etEmail = findViewById(R.id.et_email_reg);
        etPassword = findViewById(R.id.et_password_reg);
        etConfirm = findViewById(R.id.et_confirm_password);

        tilNama = findViewById(R.id.til_nama);
        tilEmail = findViewById(R.id.til_email_reg);
        tilPassword = findViewById(R.id.til_password_reg);
        tilConfirm = findViewById(R.id.til_confirm_password);

        btnRegister = findViewById(R.id.btn_do_register);
        tvLinkLogin = findViewById(R.id.tv_link_login);
        progressBar = findViewById(R.id.progress_register);

        btnRegister.setOnClickListener(v -> performRegister());

        tvLinkLogin.setOnClickListener(v -> finish());
    }

    private void performRegister() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        // Validate
        boolean isValid = true;

        if (nama.isEmpty()) {
            tilNama.setError(getString(R.string.err_empty_name));
            isValid = false;
        } else {
            tilNama.setError(null);
        }

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_empty_email));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            isValid = false;
        } else {
            tilEmail.setError(null);
        }

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_empty_password));
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_short));
            isValid = false;
        } else {
            tilPassword.setError(null);
        }

        if (confirm.isEmpty()) {
            tilConfirm.setError("Konfirmasi sandi tidak boleh kosong");
            isValid = false;
        } else if (!confirm.equals(password)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            isValid = false;
        } else {
            tilConfirm.setError(null);
        }

        if (!isValid) return;

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        firebaseHelper.register(nama, email, password, new FirebaseHelper.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, getString(R.string.msg_register_success), Toast.LENGTH_LONG).show();
                finish(); // Go back to login screen
            }

            @Override
            public void onFailure(String message) {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, "Registrasi gagal: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
