package birzeit.edu.a1220481_1220686_courseproject.adapters;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Expense;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseVH> {

    private final Context context;
    private final ArrayList<Expense> list;
    private final DatabaseHelper db;

    public ExpenseAdapter(Context context, ArrayList<Expense> list) {
        this.context = context;
        this.list = list;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ExpenseVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseVH holder, int position) {
        Expense expense = list.get(position);

        holder.tvAmount.setText("Amount: " + expense.getAmount());
        holder.tvCategory.setText("Category: " + expense.getCategory());
        holder.tvDate.setText("Date: " + expense.getDate());

        // Delete
        holder.btnDelete.setOnClickListener(v -> {
            boolean ok = db.deleteExpense(expense.getId());
            if (ok) {
                list.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, list.size());
            }
        });

        // Edit
        holder.btnEdit.setOnClickListener(v -> showEditDialog(expense, position));
    }

    private void showEditDialog(Expense expense, int position) {

        View dialogView = LayoutInflater.from(context).inflate(R.layout.form_edit_transaction, null);

        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        EditText etDate = dialogView.findViewById(R.id.etDate);
        Spinner spCategory = dialogView.findViewById(R.id.spCategory);
        EditText etDescription = dialogView.findViewById(R.id.etDescription);

        // Fill old values (amount/date/description)
        etAmount.setText(String.valueOf(expense.getAmount()));
        etDate.setText(expense.getDate());
        etDescription.setText(expense.getDescription());

        // -------- Load categories into spinner (same as Add) --------
        ArrayList<String> cats = db.getCategoryNames(expense.getUserEmail(), "expense");
        if (cats == null) cats = new ArrayList<>();
        if (cats.size() == 0) cats.add("General");

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_item,
                cats
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        // Select current category
        int idx = cats.indexOf(expense.getCategory());
        if (idx >= 0) spCategory.setSelection(idx);

        // -------- DatePicker for date field --------
        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int y = cal.get(Calendar.YEAR);
            int m = cal.get(Calendar.MONTH);
            int d = cal.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(context, (view, year, month, dayOfMonth) -> {
                String newDate = String.format(Locale.getDefault(),
                        "%04d-%02d-%02d", year, (month + 1), dayOfMonth);
                etDate.setText(newDate);
            }, y, m, d).show();
        });

        new AlertDialog.Builder(context)
                .setTitle("Edit Expense")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {

                    String amountStr = etAmount.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    String desc = etDescription.getText().toString().trim();

                    String category = (spCategory.getSelectedItem() != null)
                            ? spCategory.getSelectedItem().toString()
                            : "";

                    if (TextUtils.isEmpty(amountStr)) return;
                    if (TextUtils.isEmpty(date)) return;
                    if (TextUtils.isEmpty(category)) return;

                    double amount;
                    try {
                        amount = Double.parseDouble(amountStr);
                    } catch (Exception e) {
                        return;
                    }

                    // Update object
                    expense.setAmount(amount);
                    expense.setDate(date);
                    expense.setCategory(category);
                    expense.setDescription(desc);

                    boolean ok = db.updateExpense(expense);
                    if (ok) {
                        list.set(position, expense);
                        notifyItemChanged(position);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ExpenseVH extends RecyclerView.ViewHolder {
        TextView tvAmount, tvCategory, tvDate;
        Button btnDelete, btnEdit;

        public ExpenseVH(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}
