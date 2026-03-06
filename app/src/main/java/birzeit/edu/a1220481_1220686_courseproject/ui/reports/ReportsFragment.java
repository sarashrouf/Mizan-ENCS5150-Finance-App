package birzeit.edu.a1220481_1220686_courseproject.ui.reports;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;


public class ReportsFragment extends Fragment {

    private Spinner spPeriod;
    private EditText etDate;
    private Button btnGenerate;
    private PieChart pieReport;
    private BarChart barReport;

    private TextView tvReportTitle, tvReportIncome, tvReportExpenses, tvReportBalance;

    private DatabaseHelper db;
    private SessionManager session;

    public ReportsFragment() {
        super(R.layout.fragment_reports);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spPeriod = view.findViewById(R.id.spPeriod);
        etDate = view.findViewById(R.id.etDate);
        btnGenerate = view.findViewById(R.id.btnGenerate);
        pieReport = view.findViewById(R.id.pieReport);
        barReport = view.findViewById(R.id.barReport);


        tvReportTitle = view.findViewById(R.id.tvReportTitle);
        tvReportIncome = view.findViewById(R.id.tvReportIncome);
        tvReportExpenses = view.findViewById(R.id.tvReportExpenses);
        tvReportBalance = view.findViewById(R.id.tvReportBalance);

        db = new DatabaseHelper(requireContext());
        session = SessionManager.getInstance(requireContext());

        // Period options
        String[] periods = {"Daily", "Weekly", "Monthly", "Yearly"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                periods
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPeriod.setAdapter(adapter);

        // default date = today
        etDate.setText(getTodayDate());

        etDate.setOnClickListener(v -> showDatePicker());
        btnGenerate.setOnClickListener(v -> generateReport());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dlg = new DatePickerDialog(
                requireContext(),
                (picker, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(),
                            "%04d-%02d-%02d", year, (month + 1), dayOfMonth);
                    etDate.setText(date);
                },
                y, m, d
        );
        dlg.show();
    }

    private void generateReport() {
        String email = session.getLoggedInEmail();
        String period = spPeriod.getSelectedItem().toString(); // Daily/Weekly/Monthly/Yearly
        String selectedDate = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(selectedDate) || selectedDate.length() < 10) {
            Toast.makeText(requireContext(), "Pick a valid date", Toast.LENGTH_SHORT).show();
            return;
        }


        double income = 0.0, expenses = 0.0;

        if (period.equals("Daily")) {
            // use selected date as the day
            income = db.getTotalIncomeByRange(email, selectedDate, selectedDate);
            expenses = db.getTotalExpensesByRange(email, selectedDate, selectedDate);

            tvReportTitle.setText("Daily Report (" + selectedDate + ")");

        } else if (period.equals("Weekly")) {
            // week ending at selectedDate (last 7 days)
            String end = selectedDate;
            String start = getDateDaysBefore(selectedDate, 6);
            income = db.getTotalIncomeByRange(email, start, end);
            expenses = db.getTotalExpensesByRange(email, start, end);

            tvReportTitle.setText("Weekly Report (" + start + " to " + end + ")");

        } else if (period.equals("Monthly")) {
            // month of selectedDate -> yyyy-MM
            String monthPrefix = selectedDate.substring(0, 7);
            income = db.getTotalIncomeByMonth(email, monthPrefix);
            expenses = db.getTotalExpensesByMonth(email, monthPrefix);

            tvReportTitle.setText("Monthly Report (" + monthPrefix + ")");

        } else { // Yearly
            String year = selectedDate.substring(0, 4);
            income = db.getTotalIncomeByYear(email, year);
            expenses = db.getTotalExpensesByYear(email, year);

            tvReportTitle.setText("Yearly Report (" + year + ")");
        }

        double balance = income - expenses;

        tvReportIncome.setText("Total Income: " + income);
        tvReportExpenses.setText("Total Expenses: " + expenses);
        tvReportBalance.setText("Balance: " + balance);
        drawPieReport(income, expenses);

// BarChart: بدنا مصروفات الشهور للسنة (من تاريخ المختار)
        drawPieReport(income, expenses);

        if (period.equals("Daily")) {
            drawBarExpensesByCategory(selectedDate, selectedDate); // نفس اليوم
        } else if (period.equals("Weekly")) {
            String end = selectedDate;
            String start = getDateDaysBefore(selectedDate, 6);
            drawBarExpensesByDay(start, end); // 7 أيام
        } else if (period.equals("Monthly")) {
            String monthPrefix = selectedDate.substring(0, 7);
            drawBarExpensesByWeek(monthPrefix); // أسابيع الشهر
        } else { // Yearly
            String year = selectedDate.substring(0, 4);
            drawBarMonthlyExpenses(year); // الموجود عندك
        }

    }


    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getDateDaysBefore(String date, int daysBefore) {
        // date format yyyy-MM-dd
        Calendar cal = Calendar.getInstance();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            cal.setTime(sdf.parse(date));
        } catch (Exception ignored) {}

        cal.add(Calendar.DAY_OF_MONTH, -daysBefore);

        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf2.format(cal.getTime());
    }
    private void drawPieReport(double income, double expenses) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry((float) income, "Income"));
        entries.add(new PieEntry((float) expenses, "Expenses"));

        PieDataSet set = new PieDataSet(entries, "");
        set.setSliceSpace(2f);
        set.setValueTextSize(12f);

        PieData data = new PieData(set);
        pieReport.setData(data);

        pieReport.getDescription().setEnabled(false);
        pieReport.setCenterText("Income vs Expenses");
        pieReport.animateY(700);
        pieReport.invalidate();
    }

    private void drawBarMonthlyExpenses(String year) {
        String email = session.getLoggedInEmail();

        double[] sums = db.getMonthlyExpensesSums(email, year);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            entries.add(new BarEntry(i, (float) sums[i]));
            labels.add(String.format(Locale.getDefault(), "%02d", (i + 1)));
        }

        BarDataSet set = new BarDataSet(entries, "Monthly Expenses (" + year + ")");
        BarData data = new BarData(set);
        data.setBarWidth(0.8f);

        barReport.setData(data);
        barReport.getDescription().setEnabled(false);

        XAxis x = barReport.getXAxis();
        x.setGranularity(1f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);

        barReport.getAxisRight().setEnabled(false);
        barReport.animateY(700);
        barReport.invalidate();
    }
    private void drawBarExpensesByCategory(String start, String end) {
        String email = session.getLoggedInEmail();
        ArrayList<DatabaseHelper.CategorySum> rows = db.getExpenseSumsByCategoryRange(email, start, end);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            entries.add(new BarEntry(i, (float) rows.get(i).sum));
            labels.add(rows.get(i).category);
        }

        BarDataSet set = new BarDataSet(entries, "Expenses by Category");
        BarData data = new BarData(set);
        data.setBarWidth(0.8f);

        barReport.setData(data);
        barReport.getDescription().setEnabled(false);

        XAxis x = barReport.getXAxis();
        x.setGranularity(1f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setLabelRotationAngle(-30);

        barReport.getAxisRight().setEnabled(false);
        barReport.animateY(700);
        barReport.invalidate();
    }
    private void drawBarExpensesByDay(String start, String end) {
        String email = session.getLoggedInEmail();
        ArrayList<DatabaseHelper.DateSum> rows = db.getExpenseSumsByDayRange(email, start, end);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            entries.add(new BarEntry(i, (float) rows.get(i).sum));
            labels.add(rows.get(i).date.substring(5)); // MM-dd (اختياري)
        }

        BarDataSet set = new BarDataSet(entries, "Daily Expenses (" + start + " to " + end + ")");
        BarData data = new BarData(set);
        data.setBarWidth(0.8f);

        barReport.setData(data);
        barReport.getDescription().setEnabled(false);

        XAxis x = barReport.getXAxis();
        x.setGranularity(1f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);

        barReport.getAxisRight().setEnabled(false);
        barReport.animateY(700);
        barReport.invalidate();
    }
    private void drawBarExpensesByWeek(String monthPrefix) {
        String email = session.getLoggedInEmail();
        double[] sums = db.getWeeklyExpenseSumsForMonth(email, monthPrefix);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            entries.add(new BarEntry(i, (float) sums[i]));
            labels.add("W" + (i + 1));
        }

        BarDataSet set = new BarDataSet(entries, "Weekly Expenses (" + monthPrefix + ")");
        BarData data = new BarData(set);
        data.setBarWidth(0.8f);

        barReport.setData(data);
        barReport.getDescription().setEnabled(false);

        XAxis x = barReport.getXAxis();
        x.setGranularity(1f);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);

        barReport.getAxisRight().setEnabled(false);
        barReport.animateY(700);
        barReport.invalidate();
    }
}
