package birzeit.edu.a1220481_1220686_courseproject.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.User;

public class SignupActivity extends AppCompatActivity {

    private EditText etEmail, etFirst, etLast, etPass, etConfirm;
    private Button btnRegister, btnBack;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etEmail = findViewById(R.id.etEmail);
        etFirst = findViewById(R.id.etFirst);
        etLast = findViewById(R.id.etLast);
        etPass = findViewById(R.id.etPass);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);

        btnRegister.setOnClickListener(v -> register());
        btnBack.setOnClickListener(v -> finish()); // يرجع لLoginActivity
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String first = etFirst.getText().toString().trim();
        String last = etLast.getText().toString().trim();
        String pass = etPass.getText().toString();
        String confirm = etConfirm.getText().toString();

        // 1) Email
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email");
            return;
        }

        // 2) First/Last name length
        if (first.length() < 3 || first.length() > 10) {
            etFirst.setError("First name must be 3-10 characters");
            return;
        }
        if (last.length() < 3 || last.length() > 10) {
            etLast.setError("Last name must be 3-10 characters");
            return;
        }

        // 3) Password rules
        if (!isValidPassword(pass)) {
            etPass.setError("6-12 chars, 1 upper, 1 lower, 1 number");
            return;
        }

        // 4) Confirm password
        if (!pass.equals(confirm)) {
            etConfirm.setError("Passwords do not match");
            return;
        }

        // 5) Email already exists
        if (dbHelper.isEmailExists(email)) {
            etEmail.setError("Email already registered");
            return;
        }

        // 6) Insert user
        User user = new User(email, first, last, pass);
        boolean ok = dbHelper.addUser(user);

        if (ok) {
            Toast.makeText(this, "Registered successfully. Please login.", Toast.LENGTH_SHORT).show();
            finish(); // يرجع لLogin
        } else {
            Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidPassword(String pass) {
        if (pass == null) return false;
        if (pass.length() < 6 || pass.length() > 12) return false;

        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (int i = 0; i < pass.length(); i++) {
            char c = pass.charAt(i);
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }
}
