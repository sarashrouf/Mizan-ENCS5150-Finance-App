package birzeit.edu.a1220481_1220686_courseproject.ui.settings;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.adapters.CategoryAdapter;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.Category;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;

public class CategoriesFragment extends Fragment {

    private RadioGroup rgType;
    private Button btnAdd;
    private RecyclerView rv;

    private DatabaseHelper db;
    private SessionManager session;

    private String currentType = "income"; // default

    public CategoriesFragment() {
        super(R.layout.fragment_categories);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rgType = view.findViewById(R.id.rgType);
        btnAdd = view.findViewById(R.id.btnAddCategory);
        rv = view.findViewById(R.id.rvCategories);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        db = new DatabaseHelper(requireContext());
        session = SessionManager.getInstance(requireContext());

        // default checked income
        ((RadioButton) view.findViewById(R.id.rbIncome)).setChecked(true);

        loadList();

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbIncome) currentType = "income";
            else currentType = "expense";
            loadList();
        });

        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void loadList() {
        String email = session.getLoggedInEmail();
        ArrayList<Category> list = db.getCategories(email, currentType);

        rv.setAdapter(new CategoryAdapter(requireContext(), list, this::loadList));
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_category, null);
        EditText et = dialogView.findViewById(R.id.etCategoryName);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Category")
                .setView(dialogView)
                .setPositiveButton("Add", (d, w) -> {
                    String name = et.getText().toString().trim();
                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(requireContext(), "Name required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String email = session.getLoggedInEmail();
                    long id = db.addCategory(new Category(email, currentType, name));
                    if (id != -1) {
                        loadList();
                    } else {
                        Toast.makeText(requireContext(), "Category exists or error", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
