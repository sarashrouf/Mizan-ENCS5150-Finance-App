package birzeit.edu.a1220481_1220686_courseproject.ui.income;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.adapters.IncomeAdapter;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Income;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;

public class IncomeFragment extends Fragment {

    // Add Income UI (من GalleryFragment)
    private EditText etAmount, etDate, etDescription;
    private Spinner spCategory;
    private Button btnSave;

    // Income List UI
    private RecyclerView rvIncome;
    private IncomeAdapter adapter;
    private ArrayList<Income> list;

    public IncomeFragment() {
        super(R.layout.fragment_income); // رح نعمل layout جديد تحت
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ====== Add Income ======
        etAmount = view.findViewById(R.id.etAmount);
        etDate = view.findViewById(R.id.etDate);
        etDescription = view.findViewById(R.id.etDescription);
        spCategory = view.findViewById(R.id.spCategory);
        btnSave = view.findViewById(R.id.btnSaveIncome);

        etDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveIncome());

        // ====== Income List ======
        rvIncome = view.findViewById(R.id.rvIncome);
        rvIncome.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadCategories();
        loadIncomeList();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();   // لو categories تغيرت من settings
        loadIncomeList();   // لو صار add/edit/delete
    }

    // -------------------- Categories Spinner --------------------
    private void loadCategories() {
        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();
        DatabaseHelper db = new DatabaseHelper(requireContext());

        ArrayList<String> cats = db.getCategoryNames(email, "income");
        if (cats == null) cats = new ArrayList<>();
        if (cats.size() == 0) cats.add("General");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                cats
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    // -------------------- Date Picker --------------------
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dlg = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", year, (month + 1), dayOfMonth);
                    etDate.setText(date);
                }, y, m, d);

        dlg.show();
    }

    // -------------------- Save Income --------------------
    private void saveIncome() {
        String amountStr = etAmount.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        String category = (spCategory.getSelectedItem() != null)
                ? spCategory.getSelectedItem().toString()
                : "";

        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(date)) {
            etDate.setError("Pick a date");
            return;
        }
        if (TextUtils.isEmpty(category)) {
            Toast.makeText(requireContext(), "Select category", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (Exception e) {
            etAmount.setError("Invalid number");
            return;
        }

        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();
        DatabaseHelper db = new DatabaseHelper(requireContext());

        Income income = new Income(email, amount, date, category, desc);
        long id = db.addIncome(income);

        if (id != -1) {
            Toast.makeText(requireContext(), "Income added", Toast.LENGTH_SHORT).show();
            clearFields();
            loadIncomeList(); // ✅ يحدث القائمة فوراً
        } else {
            Toast.makeText(requireContext(), "Failed to add income", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etAmount.setText("");
        etDate.setText("");
        etDescription.setText("");
    }

    // -------------------- Load Income List --------------------
    private void loadIncomeList() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();

        list = db.getAllIncomeByUser(email);
        adapter = new IncomeAdapter(requireContext(), list);
        rvIncome.setAdapter(adapter);
    }
}
