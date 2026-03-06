package birzeit.edu.a1220481_1220686_courseproject.ui.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.utils.SettingsManager;

public class SettingsFragment extends Fragment {

    private SwitchMaterial swDarkMode;
    private RadioGroup rgPeriod;
    private Button btnSave;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swDarkMode = view.findViewById(R.id.swDarkMode);
        rgPeriod = view.findViewById(R.id.rgPeriod);
        btnSave = view.findViewById(R.id.btnSaveSettings);

        SettingsManager settings = new SettingsManager(requireContext());

        // load saved values
        swDarkMode.setChecked(settings.isDarkMode());

        String period = settings.getDefaultPeriod();
        if (SettingsManager.PERIOD_DAILY.equals(period)) {
            ((RadioButton) view.findViewById(R.id.rbDaily)).setChecked(true);
        } else if (SettingsManager.PERIOD_WEEKLY.equals(period)) {
            ((RadioButton) view.findViewById(R.id.rbWeekly)).setChecked(true);
        } else {
            ((RadioButton) view.findViewById(R.id.rbMonthly)).setChecked(true);
        }

        btnSave.setOnClickListener(v -> {

            boolean darkBefore = settings.isDarkMode();   // القيمة القديمة
            boolean darkNow = swDarkMode.isChecked();     // القيمة الجديدة

            // save settings
            settings.setDarkMode(darkNow);

            String chosen = SettingsManager.PERIOD_MONTHLY;
            int checkedId = rgPeriod.getCheckedRadioButtonId();
            if (checkedId == R.id.rbDaily) chosen = SettingsManager.PERIOD_DAILY;
            else if (checkedId == R.id.rbWeekly) chosen = SettingsManager.PERIOD_WEEKLY;

            settings.setDefaultPeriod(chosen);

            // apply theme ONLY when save is pressed
            if (darkNow != darkBefore) {
                AppCompatDelegate.setDefaultNightMode(
                        darkNow ? AppCompatDelegate.MODE_NIGHT_YES
                                : AppCompatDelegate.MODE_NIGHT_NO
                );
                requireActivity().recreate(); // مهم جدًا عشان يبين فورًا
            }

            Toast.makeText(requireContext(), "Settings saved", Toast.LENGTH_SHORT).show();
        });

        if (savedInstanceState == null) {
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.categoriesContainer, new CategoriesFragment())
                    .commit();
        }
    }
}
