package birzeit.edu.a1220481_1220686_courseproject.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {

    private static final String PREF = "app_settings";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_PERIOD = "default_period";

    // values: daily / weekly / monthly
    public static final String PERIOD_DAILY = "daily";
    public static final String PERIOD_WEEKLY = "weekly";
    public static final String PERIOD_MONTHLY = "monthly";

    private final SharedPreferences sp;

    public SettingsManager(Context context) {
        sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void setDarkMode(boolean enabled) {
        sp.edit().putBoolean(KEY_DARK, enabled).apply();
    }

    public boolean isDarkMode() {
        return sp.getBoolean(KEY_DARK, false);
    }

    public void setDefaultPeriod(String period) {
        sp.edit().putString(KEY_PERIOD, period).apply();
    }

    public String getDefaultPeriod() {
        return sp.getString(KEY_PERIOD, PERIOD_MONTHLY); // default: monthly
    }
}
