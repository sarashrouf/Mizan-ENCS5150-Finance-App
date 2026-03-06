package birzeit.edu.a1220481_1220686_courseproject.ui.expense;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import birzeit.edu.a1220481_1220686_courseproject.MainActivity;
import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.adapters.ExpenseAdapter;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Budget;
import birzeit.edu.a1220481_1220686_courseproject.models.Expense;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;

public class ExpensesFragment extends Fragment {

    // Notification
    private static final String MY_CHANNEL_ID = "budget_channel";
    private static final String MY_CHANNEL_NAME = "Budget Alerts";
    private static final int NOTIFICATION_ID = 1001;

    // Add Expense UI
    private EditText etAmount, etDate, etDescription;
    private Spinner spCategory;
    private Button btnSave;

    // List UI
    private RecyclerView rvExpenses;

    public ExpensesFragment() {
        super(R.layout.fragment_expenses); // رح نعمل layout جديد
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ===== Add Expense =====
        etAmount = view.findViewById(R.id.etAmount);
        etDate = view.findViewById(R.id.etDate);
        etDescription = view.findViewById(R.id.etDescription);
        spCategory = view.findViewById(R.id.spCategory);
        btnSave = view.findViewById(R.id.btnSaveExpense);

        etDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveExpense());

        // ===== Expenses List =====
        rvExpenses = view.findViewById(R.id.rvExpenses);
        rvExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadCategories();
        loadExpensesList();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
        loadExpensesList();
    }

    // ---------------- Categories Spinner ----------------
    private void loadCategories() {
        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();

        DatabaseHelper db = new DatabaseHelper(requireContext());
        ArrayList<String> cats = db.getCategoryNames(email, "expense");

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

    // ---------------- Date Picker ----------------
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

    // ---------------- Save Expense + Budget Alert ----------------
    private void saveExpense() {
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

        Expense expense = new Expense(email, amount, date, category, desc);
        long id = db.addExpense(expense);

        if (id != -1) {
            Toast.makeText(requireContext(), "Expense added", Toast.LENGTH_SHORT).show();

            // Budget alert logic (زي SlideshowFragment)
            String month = date.substring(0, 7); // yyyy-MM
            Budget b = db.getBudget(email, category, month);

            if (b != null && b.getAlertEnabled() == 1) {
                double spent = db.getSpentForCategoryMonth(email, category, month);
                double threshold = b.getAlertLevel() * b.getLimitAmount();

                if (spent >= threshold) {
                    String title = "Budget Alert";
                    String body = category + " reached " +
                            (int) (b.getAlertLevel() * 100) + "% of its limit";
                    createBudgetNotification(title, body);
                }
            }

            clearFields();
            loadExpensesList(); // ✅ تحديث القائمة فوراً
        } else {
            Toast.makeText(requireContext(), "Failed to add expense", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etAmount.setText("");
        etDate.setText("");
        etDescription.setText("");
    }

    // ---------------- Load Expenses List ----------------
    private void loadExpensesList() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();

        ArrayList<Expense> list = db.getAllExpensesByUser(email);
        rvExpenses.setAdapter(new ExpenseAdapter(requireContext(), list));
    }

    // ---------------- Notifications ----------------
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel =
                    new NotificationChannel(MY_CHANNEL_ID, MY_CHANNEL_NAME, importance);

            NotificationManager nm =
                    requireContext().getSystemService(NotificationManager.class);

            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private void createBudgetNotification(String title, String body) {

        Intent intent = new Intent(requireContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                requireContext(),
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        createNotificationChannel();

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(requireContext(), MY_CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(requireContext()).notify(NOTIFICATION_ID, builder.build());
    }
}
