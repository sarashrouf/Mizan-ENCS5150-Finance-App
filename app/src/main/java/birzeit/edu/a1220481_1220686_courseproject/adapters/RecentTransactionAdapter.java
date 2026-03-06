package birzeit.edu.a1220481_1220686_courseproject.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.models.Transaction;

public class RecentTransactionAdapter extends RecyclerView.Adapter<RecentTransactionAdapter.TVH> {
    private final Context context;
    private final ArrayList<Transaction> list;

    public RecentTransactionAdapter(Context context, ArrayList<Transaction> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public TVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_recent_transaction, parent, false);
        return new TVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TVH holder, int position) {
        Transaction t = list.get(position);
        holder.tvCategory.setText(t.getCategory());
        holder.tvDate.setText(t.getDate());
        holder.tvAmount.setText(String.format("€%.2f", t.getAmount()));

        // لون مختلف للدخل والمصروف
        if (t.getType().equals(Transaction.TYPE_INCOME)) {
            holder.tvAmount.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            holder.tvAmount.setTextColor(Color.parseColor("#D32F2F"));
        }
    }

    @Override
    public int getItemCount() {
        return Math.min(list.size(), 5); // أظهر آخر 5 معاملات فقط
    }

    static class TVH extends RecyclerView.ViewHolder {
        TextView tvCategory, tvDate, tvAmount;
        public TVH(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}