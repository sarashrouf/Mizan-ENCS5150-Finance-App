package birzeit.edu.a1220481_1220686_courseproject.ui.home;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.adapters.BudgetProgressAdapter;
import birzeit.edu.a1220481_1220686_courseproject.adapters.RecentTransactionAdapter;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Budget;
import birzeit.edu.a1220481_1220686_courseproject.models.Category;
import birzeit.edu.a1220481_1220686_courseproject.models.Transaction;
import birzeit.edu.a1220481_1220686_courseproject.models.User;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;
import birzeit.edu.a1220481_1220686_courseproject.utils.SettingsManager;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.components.XAxis;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvAccountBalance, tvBalanceChange;
    private TextView tvTotalIncome, tvTotalExpenses;
    private PieChart pieIncomeExpense;
    private BarChart barMonthlyExpenses;
    private RecyclerView  rvRecentTransactions;
    private TextView tvViewAllTransactions;
    private ImageView imgProfile;

    private RecentTransactionAdapter transactionAdapter;
    private ArrayList<Category> pocketsList;
    private ArrayList<Transaction> transactionsList;
    private RecyclerView rvBudgetProgress;
    private TextView tvViewAllBudgets, tvNoBudgets;
    private BudgetProgressAdapter budgetProgressAdapter;
    private ArrayList<Budget> budgetList;
    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvAccountBalance = view.findViewById(R.id.tvAccountBalance);
        tvBalanceChange = view.findViewById(R.id.tvBalanceChange);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpenses = view.findViewById(R.id.tvTotalExpenses);
        pieIncomeExpense = view.findViewById(R.id.pieIncomeExpense);
        barMonthlyExpenses = view.findViewById(R.id.barMonthlyExpenses);
        // In onViewCreated

        rvRecentTransactions = view.findViewById(R.id.rvRecentTransactions);
        tvViewAllTransactions = view.findViewById(R.id.tvViewAllTransactions);
        imgProfile = view.findViewById(R.id.imgProfile);


        rvBudgetProgress = view.findViewById(R.id.rvBudgetProgress);
        tvViewAllBudgets = view.findViewById(R.id.tvViewAllBudgets);
        tvNoBudgets = view.findViewById(R.id.tvNoBudgets);

        rvBudgetProgress.setLayoutManager(new LinearLayoutManager(requireContext()));

        // View All Budgets click
        tvViewAllBudgets.setOnClickListener(v -> {
            // Navigate to Budgets fragment
            NavController navController = Navigation.findNavController(v);
            navController.navigate(R.id.nav_budgets);
        });
        // Setup RecyclerViews
        rvRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));

        // Load profile image
        loadProfileImage();
        loadPockets();
        loadRecentTransactions();
        loadSummary();
        loadBudgetProgress();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSummary();
        loadBudgetProgress();
    }

    private void loadSummary() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        SessionManager session = SessionManager.getInstance(requireContext());
        SettingsManager settings = new SettingsManager(requireContext());

        String email = session.getLoggedInEmail();
        String period = settings.getDefaultPeriod();

        // Update Greeting
        String firstName = getFirstNameFromEmail(db, email);
        tvGreeting.setText("Hello, " + firstName + "!");

        double totalIncome = 0.0;
        double totalExpenses = 0.0;

        if (SettingsManager.PERIOD_DAILY.equals(period)) {
            String today = getTodayDate();
            totalIncome = db.getTotalIncomeByRange(email, today, today);
            totalExpenses = db.getTotalExpensesByRange(email, today, today);
        } else if (SettingsManager.PERIOD_WEEKLY.equals(period)) {
            String end = getTodayDate();
            String start = getDateDaysAgo(6);
            totalIncome = db.getTotalIncomeByRange(email, start, end);
            totalExpenses = db.getTotalExpensesByRange(email, start, end);
        } else { // monthly
            String monthPrefix = getCurrentMonthPrefix();
            totalIncome = db.getTotalIncomeByMonth(email, monthPrefix);
            totalExpenses = db.getTotalExpensesByMonth(email, monthPrefix);
        }

        double balance = totalIncome - totalExpenses;

        // Update UI
        tvTotalIncome.setText(String.format("€%.2f", totalIncome));
        tvTotalExpenses.setText(String.format("€%.2f", totalExpenses));
        tvAccountBalance.setText(String.format("€%.2f", balance));

        // Balance change vs last month
        double lastMonthBalance = getLastMonthBalance(db, email);
        if (lastMonthBalance != 0) {
            double changePercent = ((balance - lastMonthBalance) / lastMonthBalance) * 100;
            String sign = changePercent >= 0 ? "+" : "";
            tvBalanceChange.setText(sign + String.format("%.1f%% this month", changePercent));
        } else {
            tvBalanceChange.setText("+0.0% this month");
        }

        drawPie(totalIncome, totalExpenses);
        String year = new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date());
        drawMonthlyExpensesBar(db, email, year);

        debugPrintDb(db, email);
    }

    private String getFirstNameFromEmail(DatabaseHelper db, String email) {
        SQLiteDatabase sqlDb = db.getReadableDatabase();
        Cursor c = sqlDb.rawQuery("SELECT first_name FROM users WHERE email=?", new String[]{email});
        if (c.moveToFirst()) {
            String fn = c.getString(0);
            c.close();
            return fn;
        }
        c.close();
        return "User";
    }

    private double getLastMonthBalance(DatabaseHelper db, String email) {
        String lastMonth = getLastMonthPrefix();
        double income = db.getTotalIncomeByMonth(email, lastMonth);
        double expenses = db.getTotalExpensesByMonth(email, lastMonth);
        return income - expenses;
    }

    private String getLastMonthPrefix() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        return sdf.format(cal.getTime());
    }

    private String getCurrentMonthPrefix() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getDateDaysAgo(int daysAgo) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -daysAgo);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(cal.getTime());
    }

    private void drawPie(double income, double expense) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        if (income > 0) entries.add(new PieEntry((float) income, "Income"));
        if (expense > 0) entries.add(new PieEntry((float) expense, "Expenses"));

        PieDataSet set = new PieDataSet(entries, "");
        set.setSliceSpace(2f);
        set.setValueTextSize(12f);
        set.setColors(new int[]{Color.parseColor("#3F51B5"), Color.parseColor("#D32F2F")});

        PieData data = new PieData(set);
        pieIncomeExpense.setData(data);
        pieIncomeExpense.getDescription().setEnabled(false);
        pieIncomeExpense.setCenterText("Income vs Expenses");
        pieIncomeExpense.setCenterTextColor(Color.BLACK);
        pieIncomeExpense.setCenterTextSize(14f);
        pieIncomeExpense.animateY(700);
        pieIncomeExpense.invalidate();
    }

    private void drawMonthlyExpensesBar(DatabaseHelper db, String email, String year) {
        double[] sums = db.getMonthlyExpensesSums(email, year);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            entries.add(new BarEntry(i, (float) sums[i]));
            labels.add(getMonthName(i + 1));
        }

        BarDataSet set = new BarDataSet(entries, "Monthly Expenses (" + year + ")");
        set.setColor(Color.parseColor("#FF9800")); // Orange
        set.setValueTextColor(Color.BLACK);
        set.setValueTextSize(10f);

        BarData data = new BarData(set);
        data.setBarWidth(0.7f);

        barMonthlyExpenses.setData(data);
        barMonthlyExpenses.getDescription().setEnabled(false);

        XAxis x = barMonthlyExpenses.getXAxis();
        x.setGranularity(1f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setLabelRotationAngle(-45);

        barMonthlyExpenses.getAxisRight().setEnabled(false);
        barMonthlyExpenses.getAxisLeft().setDrawGridLines(true);
        barMonthlyExpenses.animateY(700);
        barMonthlyExpenses.invalidate();
    }

    private String getMonthName(int month) {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return months[month - 1];
    }

    private void debugPrintDb(DatabaseHelper db, String email) {
        SQLiteDatabase sqlDb = db.getReadableDatabase();

        Log.d("DB_DEBUG", "DB Path: " + sqlDb.getPath());
        Log.d("DB_DEBUG", "DB Open? " + sqlDb.isOpen());
        Log.d("DB_DEBUG", "Logged email: " + email);

        // ===== USERS =====
        Cursor u = sqlDb.rawQuery("SELECT email, first_name, last_name FROM users", null);
        Log.d("DB_USERS", "users count = " + u.getCount());
        while (u.moveToNext()) {
            String e = u.getString(0);
            String fn = u.getString(1);
            String ln = u.getString(2);
            Log.d("DB_USERS", e + " | " + fn + " | " + ln);
        }
        u.close();

        // ===== INCOME =====
        Cursor in = sqlDb.rawQuery(
                "SELECT amount, date, category, description FROM income WHERE user_email=? ORDER BY date DESC",
                new String[]{email}
        );
        Log.d("DB_INCOME", "income count = " + in.getCount());
        while (in.moveToNext()) {
            double amount = in.getDouble(0);
            String date = in.getString(1);
            String cat = in.getString(2);
            String desc = in.getString(3);
            Log.d("DB_INCOME", amount + " | " + date + " | " + cat + " | " + desc);
        }
        in.close();

        // ===== EXPENSES =====
        Cursor ex = sqlDb.rawQuery(
                "SELECT amount, date, category, description FROM expenses WHERE user_email=? ORDER BY date DESC",
                new String[]{email}
        );
        Log.d("DB_EXP", "expenses count = " + ex.getCount());
        while (ex.moveToNext()) {
            double amount = ex.getDouble(0);
            String date = ex.getString(1);
            String cat = ex.getString(2);
            String desc = ex.getString(3);
            Log.d("DB_EXP", amount + " | " + date + " | " + cat + " | " + desc);
        }
        ex.close();
    }
    private void loadProfileImage() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        SessionManager session = SessionManager.getInstance(requireContext());
        String email = session.getLoggedInEmail();

        User user = db.getUser(email);
        if (user != null && user.getPhotoUri() != null && !user.getPhotoUri().isEmpty()) {
            try {
                imgProfile.setImageURI(Uri.parse(user.getPhotoUri()));
            } catch (Exception e) {
                imgProfile.setImageResource(android.R.drawable.sym_def_app_icon);
            }
        } else {
            imgProfile.setImageResource(android.R.drawable.sym_def_app_icon);
        }
    }
    private void loadPockets() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();

        // جلب categories للمصروفات والدخل
        ArrayList<Category> expenseCats = db.getCategories(email, "expense");
        ArrayList<Category> incomeCats = db.getCategories(email, "income");




    }

    private void loadRecentTransactions() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        String email = SessionManager.getInstance(requireContext()).getLoggedInEmail();

        transactionsList = db.getAllTransactionsByUser(email);
        transactionAdapter = new RecentTransactionAdapter(requireContext(), transactionsList);
        rvRecentTransactions.setAdapter(transactionAdapter);
    }
    private void loadBudgetProgress() {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        SessionManager session = SessionManager.getInstance(requireContext());
        String email = session.getLoggedInEmail();
        String currentMonth = getCurrentMonthPrefix(); // yyyy-MM

        // Get budgets for current month
        budgetList = db.getBudgetsByUserAndMonth(email, currentMonth);

        if (budgetList == null || budgetList.size() == 0) {
            rvBudgetProgress.setVisibility(View.GONE);
            tvNoBudgets.setVisibility(View.VISIBLE);
        } else {
            rvBudgetProgress.setVisibility(View.VISIBLE);
            tvNoBudgets.setVisibility(View.GONE);

            // Show only first 3-4 budgets
            if (budgetList.size() > 4) {
                budgetList = new ArrayList<>(budgetList.subList(0, 4));
            }

            budgetProgressAdapter = new BudgetProgressAdapter(requireContext(), budgetList);
            rvBudgetProgress.setAdapter(budgetProgressAdapter);
        }
    }
}