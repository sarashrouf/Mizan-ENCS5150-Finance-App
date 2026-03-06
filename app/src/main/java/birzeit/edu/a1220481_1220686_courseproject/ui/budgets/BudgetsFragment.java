package birzeit.edu.a1220481_1220686_courseproject.ui.budgets;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.android.material.switchmaterial.SwitchMaterial;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.adapters.BudgetAdapter;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Budget;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;

public class BudgetsFragment extends Fragment {

    private RecyclerView rv;
    private Button btnAdd;
    private EditText etMonth;

    private DatabaseHelper db;
    private SessionManager session;

    private String month; // yyyy-MM

    public BudgetsFragment() {
        super(R.layout.fragment_budgets);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rv = view.findViewById(R.id.rvBudgets);
        btnAdd = view.findViewById(R.id.btnAddBudget);
        etMonth = view.findViewById(R.id.etMonth);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        db = new DatabaseHelper(requireContext());
        session = SessionManager.getInstance(requireContext());

        month = LocalDate.now().toString().substring(0, 7); // yyyy-MM
        etMonth.setText(month);
        etMonth.setOnClickListener(v -> showMonthPicker());


        loadBudgets();

        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void loadBudgets() {
        String m = etMonth.getText().toString().trim();
        if (!TextUtils.isEmpty(m)) month = m;

        ArrayList<Budget> list = db.getBudgetsByUserAndMonth(
                session.getLoggedInEmail(), month);

        rv.setAdapter(new BudgetAdapter(requireContext(), list, this::loadBudgets));
    }


    private void showAddDialog() {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_budget, null);

        Spinner spCategory = v.findViewById(R.id.spCategory);
        EditText etLimit = v.findViewById(R.id.etLimit);
        EditText etAlert = v.findViewById(R.id.etAlertLevel);
        SwitchMaterial swAlert = v.findViewById(R.id.swAlert);
        ArrayList<String> cats = db.getCategoryNames(
                session.getLoggedInEmail(), "expense");

        if (cats == null) cats = new ArrayList<>();
        if (cats.size() == 0) cats.add("General");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                cats
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Budget")
                .setView(v)
                .setPositiveButton("Add", (d, w) -> {

                    String m = etMonth.getText().toString().trim();
                    if (TextUtils.isEmpty(m)) {
                        Toast.makeText(requireContext(), "Month is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String limitStr = etLimit.getText().toString().trim();
                    if (TextUtils.isEmpty(limitStr)) {
                        Toast.makeText(requireContext(), "Limit is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String category = (spCategory.getSelectedItem() != null)
                            ? spCategory.getSelectedItem().toString()
                            : "General";

                    double limit;
                    try {
                        limit = Double.parseDouble(limitStr);
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Invalid limit", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // alert level default = 0.5
                    double level = 0.5;
                    String alertStr = etAlert.getText().toString().trim();
                    if (!TextUtils.isEmpty(alertStr)) {
                        try {
                            level = Double.parseDouble(alertStr);
                        } catch (Exception ignored) {
                            level = 0.5;
                        }
                    }

                    // clamp to [0, 1]
                    if (level <= 0) level = 0.5;
                    if (level > 1) level = 1.0;

                    int enabled = swAlert.isChecked() ? 1 : 0;


                    Budget existing = db.getBudget(session.getLoggedInEmail(), category, m);
                    if (existing != null) {
                        existing.setLimitAmount(limit);
                        existing.setAlertEnabled(enabled);
                        existing.setAlertLevel(level);
                        db.updateBudget(existing);
                        Toast.makeText(requireContext(), "Budget updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Budget b = new Budget(
                                session.getLoggedInEmail(),
                                category,
                                m,
                                limit,
                                enabled,
                                level
                        );
                        db.addBudget(b);
                        Toast.makeText(requireContext(), "Budget added", Toast.LENGTH_SHORT).show();
                    }

                    month = m;
                    loadBudgets();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void showMonthPicker() {
        Calendar cal = Calendar.getInstance();
        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH); // 0..11

        DatePickerDialog dlg = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String selected = String.format(Locale.getDefault(),
                            "%04d-%02d", year, (month + 1));

                    etMonth.setText(selected);
                    this.month = selected;
                    loadBudgets();
                },
                y, m, 1
        );


        try {
            int dayId = getResources().getIdentifier("day", "id", "android");
            if (dayId != 0) {
                View daySpinner = dlg.getDatePicker().findViewById(dayId);
                if (daySpinner != null) daySpinner.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {}

        dlg.show();
    }

}
