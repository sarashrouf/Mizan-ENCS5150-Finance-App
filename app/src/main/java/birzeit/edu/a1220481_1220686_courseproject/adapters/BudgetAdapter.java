package birzeit.edu.a1220481_1220686_courseproject.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Budget;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BVH> {

    private final Context context;
    private final ArrayList<Budget> list;
    private final DatabaseHelper db;
    private final OnChangedListener listener;

    public interface OnChangedListener {
        void onChanged();
    }

    public BudgetAdapter(Context context, ArrayList<Budget> list, OnChangedListener listener) {
        this.context = context;
        this.list = list;
        this.db = new DatabaseHelper(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public BVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_budget, parent, false);
        return new BVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BVH h, int pos) {
        Budget b = list.get(pos);

        double spent = db.getSpentForCategoryMonth(
                b.getUserEmail(), b.getCategory(), b.getMonth());
        double remaining = b.getLimitAmount() - spent;

        h.tvTitle.setText(b.getCategory() + " - " + b.getMonth());
        h.tvProgress.setText("Spent: " + spent + " | Remaining: " + remaining);

        if (b.getAlertEnabled() == 1) {
            h.tvAlert.setText("Alert: ON (" + (int)(b.getAlertLevel() * 100) + "%)");
        } else {
            h.tvAlert.setText("Alert: OFF");
        }

        h.btnDelete.setOnClickListener(v -> {
            db.deleteBudget(b.getId());
            list.remove(pos);
            notifyItemRemoved(pos);
            if (listener != null) listener.onChanged();
        });

        h.btnEdit.setOnClickListener(v -> showEditDialog(b));
    }

    private void showEditDialog(Budget b) {
        View v = LayoutInflater.from(context).inflate(R.layout.dialog_budget, null);
        EditText etLimit = v.findViewById(R.id.etLimit);
        EditText etAlert = v.findViewById(R.id.etAlertLevel);
        Switch swAlert = v.findViewById(R.id.swAlert);

        etLimit.setText(String.valueOf(b.getLimitAmount()));
        etAlert.setText(String.valueOf(b.getAlertLevel()));
        swAlert.setChecked(b.getAlertEnabled() == 1);

        new AlertDialog.Builder(context)
                .setTitle("Edit Budget")
                .setView(v)
                .setPositiveButton("Save", (d, w) -> {
                    String limitStr = etLimit.getText().toString().trim();
                    String alertStr = etAlert.getText().toString().trim();

                    if (TextUtils.isEmpty(limitStr)) return;

                    b.setLimitAmount(Double.parseDouble(limitStr));
                    b.setAlertEnabled(swAlert.isChecked() ? 1 : 0);
                    if (!TextUtils.isEmpty(alertStr)) {
                        b.setAlertLevel(Double.parseDouble(alertStr));
                    }

                    db.updateBudget(b);
                    notifyDataSetChanged();
                    if (listener != null) listener.onChanged();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class BVH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvProgress, tvAlert;
        Button btnEdit, btnDelete;

        public BVH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            tvAlert = itemView.findViewById(R.id.tvAlert);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
