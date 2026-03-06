package birzeit.edu.a1220481_1220686_courseproject.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String SHARED_PREF_NAME = "FinanceAppPrefs";
    private static final int SHARED_PREF_PRIVATE = Context.MODE_PRIVATE;

    private static final String KEY_REMEMBER_EMAIL = "remember_email";
    private static final String KEY_REMEMBER_PASSWORD = "remember_password";

    private static final String KEY_LOGGED_IN_EMAIL = "logged_in_email";

    private static SessionManager ourInstance = null;

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public static SessionManager getInstance(Context context) {
        if (ourInstance == null) {
            ourInstance = new SessionManager(context.getApplicationContext());
        }
        return ourInstance;
    }

    private SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, SHARED_PREF_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // =========================
    // Remember Me Email
    // =========================
    public boolean setRememberEmail(String email) {
        editor.putString(KEY_REMEMBER_EMAIL, email);
        return editor.commit();
    }

    public String getRememberEmail() {
        return sharedPreferences.getString(KEY_REMEMBER_EMAIL, "");
    }

    public boolean clearRememberEmail() {
        editor.remove(KEY_REMEMBER_EMAIL);
        return editor.commit();
    }

    // =========================
    // Remember Me Password
    // =========================
    public boolean setRememberPassword(String password) {
        editor.putString(KEY_REMEMBER_PASSWORD, password);
        return editor.commit();
    }

    public String getRememberPassword() {
        return sharedPreferences.getString(KEY_REMEMBER_PASSWORD, "");
    }

    public boolean clearRememberPassword() {
        editor.remove(KEY_REMEMBER_PASSWORD);
        return editor.commit();
    }

    // =========================
    // Logged In User
    // =========================
    public boolean setLoggedInEmail(String email) {
        editor.putString(KEY_LOGGED_IN_EMAIL, email);
        return editor.commit();
    }

    public String getLoggedInEmail() {
        return sharedPreferences.getString(KEY_LOGGED_IN_EMAIL, "");
    }


    public boolean isLoggedIn() {
        return !getLoggedInEmail().isEmpty();
    }

    public boolean logout() {
        editor.remove(KEY_LOGGED_IN_EMAIL);
        return editor.commit();
    }
    public class SettingsManager {

        private static final String PREF = "app_settings";
        private static final String KEY_DARK = "dark_mode";

        private final SharedPreferences sp;

        public SettingsManager(Context context) {
            sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        }

        public void setDarkMode(boolean enabled) {
            sp.edit().putBoolean(KEY_DARK, enabled).apply();
        }

        public boolean isDarkMode() {
            return sp.getBoolean(KEY_DARK, false); // default = light
        }
    }

}
