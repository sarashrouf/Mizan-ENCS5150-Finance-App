package birzeit.edu.a1220481_1220686_courseproject.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Budget;

public class BudgetProgressAdapter extends RecyclerView.Adapter<BudgetProgressAdapter.BPVH> {
    private final Context context;
    private final ArrayList<Budget> list;
    private final DatabaseHelper db;

    public BudgetProgressAdapter(Context context, ArrayList<Budget> list) {
        this.context = context;
        this.list = list;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public BPVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_budget_progress, parent, false);
        return new BPVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BPVH holder, int position) {
        Budget b = list.get(position);

        // Get spent amount for this category this month
        double spent = db.getSpentForCategoryMonth(
                b.getUserEmail(), b.getCategory(), b.getMonth());
        double limit = b.getLimitAmount();
        double remaining = limit - spent;
        int percentage = limit > 0 ? (int)((spent / limit) * 100) : 0;

        // Set data
        holder.tvCategoryName.setText(b.getCategory());
        holder.tvPercentage.setText(percentage + "%");
        holder.tvSpent.setText("€" + String.format("%.2f", spent) + " spent");
        holder.tvLimit.setText("of €" + String.format("%.2f", limit));
        holder.tvRemaining.setText("€" + String.format("%.2f", remaining) + " remaining");

        // Set progress
        holder.progressIndicator.setProgress(percentage);

        // Change color based on percentage
        if (percentage >= 100) {
            holder.progressIndicator.setIndicatorColor(Color.parseColor("#D32F2F")); // Red
            holder.tvPercentage.setTextColor(Color.parseColor("#D32F2F"));
            holder.tvRemaining.setTextColor(Color.parseColor("#D32F2F"));
            holder.tvRemaining.setText("Budget exceeded!");
        } else if (percentage >= 75) {
            holder.progressIndicator.setIndicatorColor(Color.parseColor("#FF9800")); // Orange
            holder.tvPercentage.setTextColor(Color.parseColor("#FF9800"));
            holder.tvRemaining.setTextColor(Color.parseColor("#FF9800"));
        } else if (percentage >= 50) {
            holder.progressIndicator.setIndicatorColor(Color.parseColor("#FFC107")); // Yellow
            holder.tvPercentage.setTextColor(Color.parseColor("#FFC107"));
            holder.tvRemaining.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            holder.progressIndicator.setIndicatorColor(Color.parseColor("#4CAF50")); // Green
            holder.tvPercentage.setTextColor(Color.parseColor("#4CAF50"));
            holder.tvRemaining.setTextColor(Color.parseColor("#4CAF50"));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class BPVH extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvPercentage, tvSpent, tvLimit, tvRemaining;
        LinearProgressIndicator progressIndicator;

        public BPVH(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvLimit = itemView.findViewById(R.id.tvLimit);
            tvRemaining = itemView.findViewById(R.id.tvRemaining);
            progressIndicator = itemView.findViewById(R.id.progressIndicator);
        }
    }
}