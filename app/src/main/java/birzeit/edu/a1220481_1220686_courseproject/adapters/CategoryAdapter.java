package birzeit.edu.a1220481_1220686_courseproject.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Category;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CVH> {

    public interface OnChangedListener {
        void onChanged();
    }

    private final Context context;
    private final ArrayList<Category> list;
    private final DatabaseHelper db;
    private final OnChangedListener listener;

    public CategoryAdapter(Context context, ArrayList<Category> list, OnChangedListener listener) {
        this.context = context;
        this.list = list;
        this.db = new DatabaseHelper(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CVH holder, int position) {
        Category cat = list.get(position);
        holder.tvName.setText(cat.getName());

        holder.btnDelete.setOnClickListener(v -> {
            boolean ok = db.deleteCategory(cat.getId());
            if (ok) {
                list.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, list.size());
                if (listener != null) listener.onChanged();
            }
        });

        holder.btnEdit.setOnClickListener(v -> showEditDialog(cat));
    }

    private void showEditDialog(Category cat) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_category, null);
        EditText et = dialogView.findViewById(R.id.etCategoryName);
        et.setText(cat.getName());

        new AlertDialog.Builder(context)
                .setTitle("Edit Category")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = et.getText().toString().trim();
                    if (TextUtils.isEmpty(newName)) return;

                    boolean ok = db.updateCategory(cat.getId(), newName);
                    if (ok) {
                        cat.setName(newName);
                        notifyDataSetChanged();
                        if (listener != null) listener.onChanged();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CVH extends RecyclerView.ViewHolder {
        TextView tvName;
        Button btnEdit, btnDelete;

        public CVH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
