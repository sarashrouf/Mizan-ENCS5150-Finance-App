package birzeit.edu.a1220481_1220686_courseproject.database;

import android.provider.BaseColumns;

public final class DBContract {


    private DBContract() {}

    // =========================
    // USERS TABLE
    // =========================
    public static class UsersTable implements BaseColumns {
        public static final String TABLE_NAME = "users";

        // Columns
        public static final String COL_EMAIL = "email";           // PRIMARY KEY
        public static final String COL_FIRST_NAME = "first_name";
        public static final String COL_LAST_NAME = "last_name";
        public static final String COL_PASSWORD = "password";
        public static final String COL_PHOTO_URI = "photo_uri";

    }

    // =========================
    // INCOME TABLE
    // =========================
    public static class IncomeTable implements BaseColumns {
        public static final String TABLE_NAME = "income";

        // Columns
        public static final String COL_USER_EMAIL = "user_email";
        public static final String COL_AMOUNT = "amount";
        public static final String COL_DATE = "date";             // yyyy-MM-dd
        public static final String COL_CATEGORY = "category";
        public static final String COL_DESCRIPTION = "description";
    }

    // =========================
    // EXPENSES TABLE
    // =========================
    public static class ExpensesTable implements BaseColumns {
        public static final String TABLE_NAME = "expenses";

        // Columns
        public static final String COL_USER_EMAIL = "user_email";
        public static final String COL_AMOUNT = "amount";
        public static final String COL_DATE = "date";             // yyyy-MM-dd
        public static final String COL_CATEGORY = "category";
        public static final String COL_DESCRIPTION = "description";
    }

    // =========================
    // CATEGORIES TABLE
    // =========================
    public static class CategoriesTable implements BaseColumns {
        public static final String TABLE_NAME = "categories";

        // Columns
        public static final String COL_USER_EMAIL = "user_email";
        public static final String COL_TYPE = "type";             // "income" or "expense"
        public static final String COL_NAME = "name";
    }

    // =========================
    // BUDGETS TABLE
    // =========================
    public static class BudgetsTable implements BaseColumns {
        public static final String TABLE_NAME = "budgets";

        // Columns
        public static final String COL_USER_EMAIL = "user_email";
        public static final String COL_CATEGORY = "category";
        public static final String COL_MONTH = "month";           // yyyy-MM
        public static final String COL_LIMIT_AMOUNT = "limit_amount";
        public static final String COL_ALERT_ENABLED = "alert_enabled"; // 0/1
        public static final String COL_ALERT_LEVEL = "alert_level";     // e.g., 0.5
    }

}
