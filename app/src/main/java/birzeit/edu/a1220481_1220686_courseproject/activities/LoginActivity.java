package birzeit.edu.a1220481_1220686_courseproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private CheckBox cbRemember;
    private Button btnSignIn, btnGoSignUp;

    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Init
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnGoSignUp = findViewById(R.id.btnGoSignUp);

        dbHelper = new DatabaseHelper(this);
        session = SessionManager.getInstance(this);

        // إذا المستخدم مسجل دخول مسبقًا
        if (session.isLoggedIn()) {
            goToMain();
            return;
        }

        // تعبئة الإيميل إذا كان Remember Me محفوظ
        String savedEmail = session.getRememberEmail();
        String savedPass = session.getRememberPassword();

        if (!TextUtils.isEmpty(savedEmail)) {
            etEmail.setText(savedEmail);
            cbRemember.setChecked(true);
        }

        if (!TextUtils.isEmpty(savedPass)) {
            etPassword.setText(savedPass);
        }


        btnSignIn.setOnClickListener(v -> signIn());
        btnGoSignUp.setOnClickListener(v -> {
            Intent i = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(i);
        });
    }

    private void signIn() {

        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            etPassword.setError("Required");
            return;
        }

        // 1) الإيميل مش موجود
        if (!dbHelper.isEmailExists(email)) {
            etEmail.setError("Email not registered");
            Toast.makeText(this,
                    "Email not registered. Please sign up first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // 2) الباسورد غلط
        if (!dbHelper.isPasswordCorrect(email, pass)) {
            etPassword.setError("Wrong password");
            Toast.makeText(this,
                    "Wrong password. Try again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // 3) Login success
        session.setLoggedInEmail(email);


        if (cbRemember.isChecked()) {
            session.setRememberEmail(email);
            session.setRememberPassword(pass);
        } else {
            session.clearRememberEmail();
            session.clearRememberPassword();
        }


        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
        goToMain();
    }

    private void goToMain() {
        // MainActivity موجودة عندك (Navigation Drawer)
        Intent i = new Intent(LoginActivity.this,
                birzeit.edu.a1220481_1220686_courseproject.MainActivity.class);

        // عشان ما يرجع بالـ back لصفحة login
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
