package birzeit.edu.a1220481_1220686_courseproject.database;
import birzeit.edu.a1220481_1220686_courseproject.models.Budget;
import birzeit.edu.a1220481_1220686_courseproject.models.Category;
import birzeit.edu.a1220481_1220686_courseproject.models.User;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

import java.util.ArrayList;

import birzeit.edu.a1220481_1220686_courseproject.models.Income;
import birzeit.edu.a1220481_1220686_courseproject.models.Expense;

import birzeit.edu.a1220481_1220686_courseproject.models.Transaction;


public class DatabaseHelper extends SQLiteOpenHelper {

    //  (version)
    private static final String DATABASE_NAME = "finance_app.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // onCreate: أول مرة الداتابيس تنعمل -> بنعمل CREATE TABLE :contentReference[oaicite:4]{index=4}
    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1) USERS
        String SQL_CREATE_USERS =
                "CREATE TABLE " + DBContract.UsersTable.TABLE_NAME + " (" +
                        DBContract.UsersTable.COL_EMAIL + " TEXT PRIMARY KEY, " +
                        DBContract.UsersTable.COL_FIRST_NAME + " TEXT, " +
                        DBContract.UsersTable.COL_LAST_NAME + " TEXT, " +
                        DBContract.UsersTable.COL_PASSWORD + " TEXT, " +
                        DBContract.UsersTable.COL_PHOTO_URI + " TEXT" +
                        ");";


        // 2) INCOME
        String SQL_CREATE_INCOME =
                "CREATE TABLE " + DBContract.IncomeTable.TABLE_NAME + " (" +
                        DBContract.IncomeTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DBContract.IncomeTable.COL_USER_EMAIL + " TEXT, " +
                        DBContract.IncomeTable.COL_AMOUNT + " REAL, " +
                        DBContract.IncomeTable.COL_DATE + " TEXT, " +
                        DBContract.IncomeTable.COL_CATEGORY + " TEXT, " +
                        DBContract.IncomeTable.COL_DESCRIPTION + " TEXT" +
                        ");";

        // 3) EXPENSES
        String SQL_CREATE_EXPENSES =
                "CREATE TABLE " + DBContract.ExpensesTable.TABLE_NAME + " (" +
                        DBContract.ExpensesTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DBContract.ExpensesTable.COL_USER_EMAIL + " TEXT, " +
                        DBContract.ExpensesTable.COL_AMOUNT + " REAL, " +
                        DBContract.ExpensesTable.COL_DATE + " TEXT, " +
                        DBContract.ExpensesTable.COL_CATEGORY + " TEXT, " +
                        DBContract.ExpensesTable.COL_DESCRIPTION + " TEXT" +
                        ");";

        // 4) CATEGORIES
        String SQL_CREATE_CATEGORIES =
                "CREATE TABLE " + DBContract.CategoriesTable.TABLE_NAME + " (" +
                        DBContract.CategoriesTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DBContract.CategoriesTable.COL_USER_EMAIL + " TEXT, " +
                        DBContract.CategoriesTable.COL_TYPE + " TEXT, " +
                        DBContract.CategoriesTable.COL_NAME + " TEXT" +
                        ");";

        // 5) BUDGETS
        String SQL_CREATE_BUDGETS =
                "CREATE TABLE " + DBContract.BudgetsTable.TABLE_NAME + " (" +
                        DBContract.BudgetsTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DBContract.BudgetsTable.COL_USER_EMAIL + " TEXT, " +
                        DBContract.BudgetsTable.COL_CATEGORY + " TEXT, " +
                        DBContract.BudgetsTable.COL_MONTH + " TEXT, " +
                        DBContract.BudgetsTable.COL_LIMIT_AMOUNT + " REAL, " +
                        DBContract.BudgetsTable.COL_ALERT_ENABLED + " INTEGER, " +
                        DBContract.BudgetsTable.COL_ALERT_LEVEL + " REAL" +
                        ");";


        // تنفيذ أوامر إنشاء الجداول (زي execSQL في اللاب) :contentReference[oaicite:5]{index=5}
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_INCOME);
        db.execSQL(SQL_CREATE_EXPENSES);
        db.execSQL(SQL_CREATE_CATEGORIES);
        db.execSQL(SQL_CREATE_BUDGETS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // في المشروع كبداية: احذف الجداول واعملها من جديد
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.UsersTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.IncomeTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.ExpensesTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.CategoriesTable.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.BudgetsTable.TABLE_NAME);

        onCreate(db);
    }



    public boolean addUser(User user) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.UsersTable.COL_EMAIL, user.getEmail());
        values.put(DBContract.UsersTable.COL_FIRST_NAME, user.getFirstName());
        values.put(DBContract.UsersTable.COL_LAST_NAME, user.getLastName());
        values.put(DBContract.UsersTable.COL_PASSWORD, user.getPassword());

        // ✅ جديد للصورة
        values.put(DBContract.UsersTable.COL_PHOTO_URI, user.getPhotoUri()); // null عادي

        long result = db.insert(DBContract.UsersTable.TABLE_NAME, null, values);

        db.close();

        return (result != -1);
    }



    public boolean isEmailExists(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = { DBContract.UsersTable.COL_EMAIL };

        String selection = DBContract.UsersTable.COL_EMAIL + " = ?";
        String[] selectionArgs = { email };

        Cursor cursor = db.query(
                DBContract.UsersTable.TABLE_NAME, // table
                columns,                          // columns
                selection,                        // selection (WHERE ...)
                selectionArgs,                    // selection args
                null,                             // groupBy
                null,                             // having
                null                              // orderBy
        );

        boolean exists = (cursor != null && cursor.moveToFirst());

        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return exists;
    }


    public boolean checkUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = { DBContract.UsersTable.COL_EMAIL };

        String selection =
                DBContract.UsersTable.COL_EMAIL + " = ? AND " +
                        DBContract.UsersTable.COL_PASSWORD + " = ?";

        String[] selectionArgs = { email, password };

        Cursor cursor = db.query(
                DBContract.UsersTable.TABLE_NAME, // table
                columns,                          // columns
                selection,                        // selection (WHERE ...)
                selectionArgs,                    // selection args
                null,                             // groupBy
                null,                             // having
                null                              // orderBy
        );

        boolean valid = (cursor != null && cursor.moveToFirst());

        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return valid;
    }


    public boolean isPasswordCorrect(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = { DBContract.UsersTable.COL_EMAIL };

        String selection =
                DBContract.UsersTable.COL_EMAIL + " = ? AND " +
                        DBContract.UsersTable.COL_PASSWORD + " = ?";

        String[] selectionArgs = { email, password };

        Cursor cursor = db.query(
                DBContract.UsersTable.TABLE_NAME,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        boolean correct = (cursor != null && cursor.moveToFirst());

        if (cursor != null) cursor.close();
        db.close();

        return correct;
    }
    public long addIncome(Income income) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.IncomeTable.COL_USER_EMAIL, income.getUserEmail());
        values.put(DBContract.IncomeTable.COL_AMOUNT, income.getAmount());
        values.put(DBContract.IncomeTable.COL_DATE, income.getDate()); // yyyy-MM-dd
        values.put(DBContract.IncomeTable.COL_CATEGORY, income.getCategory());
        values.put(DBContract.IncomeTable.COL_DESCRIPTION, income.getDescription());

        long id = db.insert(DBContract.IncomeTable.TABLE_NAME, null, values);

        db.close();
        return id; // يرجّع _id أو -1 إذا فشل
    }
    public ArrayList<Income> getAllIncomeByUser(String userEmail) {

        ArrayList<Income> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = DBContract.IncomeTable.COL_USER_EMAIL + " = ?";
        String[] selectionArgs = { userEmail };

        Cursor cursor = db.query(
                DBContract.IncomeTable.TABLE_NAME,
                null,                    // كل الأعمدة
                selection,
                selectionArgs,
                null,
                null,
                DBContract.IncomeTable.COL_DATE + " DESC" // ترتيب حسب التاريخ
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {

                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DBContract.IncomeTable._ID));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DBContract.IncomeTable.COL_AMOUNT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.IncomeTable.COL_DATE));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.IncomeTable.COL_CATEGORY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.IncomeTable.COL_DESCRIPTION));

                Income income = new Income(id, userEmail, amount, date, category, description);
                list.add(income);
            }
            cursor.close();
        }

        db.close();
        return list;
    }
    public boolean updateIncome(Income income) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.IncomeTable.COL_AMOUNT, income.getAmount());
        values.put(DBContract.IncomeTable.COL_DATE, income.getDate());
        values.put(DBContract.IncomeTable.COL_CATEGORY, income.getCategory());
        values.put(DBContract.IncomeTable.COL_DESCRIPTION, income.getDescription());

        String where = DBContract.IncomeTable._ID + " = ?";
        String[] whereArgs = { String.valueOf(income.getId()) };

        int rows = db.update(
                DBContract.IncomeTable.TABLE_NAME,
                values,
                where,
                whereArgs
        );

        db.close();
        return rows > 0;
    }
    public boolean deleteIncome(long incomeId) {

        SQLiteDatabase db = this.getWritableDatabase();

        String where = DBContract.IncomeTable._ID + " = ?";
        String[] whereArgs = { String.valueOf(incomeId) };

        int rows = db.delete(
                DBContract.IncomeTable.TABLE_NAME,
                where,
                whereArgs
        );

        db.close();
        return rows > 0;
    }
    public long addExpense(Expense expense) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.ExpensesTable.COL_USER_EMAIL, expense.getUserEmail());
        values.put(DBContract.ExpensesTable.COL_AMOUNT, expense.getAmount());
        values.put(DBContract.ExpensesTable.COL_DATE, expense.getDate()); // yyyy-MM-dd
        values.put(DBContract.ExpensesTable.COL_CATEGORY, expense.getCategory());
        values.put(DBContract.ExpensesTable.COL_DESCRIPTION, expense.getDescription());

        long id = db.insert(DBContract.ExpensesTable.TABLE_NAME, null, values);

        db.close();
        return id; // _id أو -1
    }
    public ArrayList<Expense> getAllExpensesByUser(String userEmail) {

        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = DBContract.ExpensesTable.COL_USER_EMAIL + " = ?";
        String[] selectionArgs = { userEmail };

        Cursor cursor = db.query(
                DBContract.ExpensesTable.TABLE_NAME,
                null,                         // all columns
                selection,
                selectionArgs,
                null,
                null,
                DBContract.ExpensesTable.COL_DATE + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {

                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DBContract.ExpensesTable._ID));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DBContract.ExpensesTable.COL_AMOUNT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.ExpensesTable.COL_DATE));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.ExpensesTable.COL_CATEGORY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.ExpensesTable.COL_DESCRIPTION));

                Expense expense = new Expense(id, userEmail, amount, date, category, description);
                list.add(expense);
            }
            cursor.close();
        }

        db.close();
        return list;
    }
    public boolean updateExpense(Expense expense) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.ExpensesTable.COL_AMOUNT, expense.getAmount());
        values.put(DBContract.ExpensesTable.COL_DATE, expense.getDate());
        values.put(DBContract.ExpensesTable.COL_CATEGORY, expense.getCategory());
        values.put(DBContract.ExpensesTable.COL_DESCRIPTION, expense.getDescription());

        String where = DBContract.ExpensesTable._ID + " = ?";
        String[] whereArgs = { String.valueOf(expense.getId()) };

        int rows = db.update(
                DBContract.ExpensesTable.TABLE_NAME,
                values,
                where,
                whereArgs
        );

        db.close();
        return rows > 0;
    }
    public boolean deleteExpense(long expenseId) {

        SQLiteDatabase db = this.getWritableDatabase();

        String where = DBContract.ExpensesTable._ID + " = ?";
        String[] whereArgs = { String.valueOf(expenseId) };

        int rows = db.delete(
                DBContract.ExpensesTable.TABLE_NAME,
                where,
                whereArgs
        );

        db.close();
        return rows > 0;
    }

    public double getTotalIncomeByMonth(String userEmail, String monthPrefix) {
        SQLiteDatabase db = this.getReadableDatabase();

        // monthPrefix مثال: "2026-01"
        String sql = "SELECT SUM(" + DBContract.IncomeTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.IncomeTable.TABLE_NAME +
                " WHERE " + DBContract.IncomeTable.COL_USER_EMAIL + " = ? " +
                " AND " + DBContract.IncomeTable.COL_DATE + " LIKE ?";

        String[] args = { userEmail, monthPrefix + "%" };

        Cursor cursor = db.rawQuery(sql, args);

        double total = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                // SUM ممكن ترجع null إذا ما في بيانات → getDouble رح ترجع 0
                total = cursor.getDouble(0);
            }
            cursor.close();
        }

        db.close();
        return total;
    }
    public double getTotalExpensesByMonth(String userEmail, String monthPrefix) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT SUM(" + DBContract.ExpensesTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + " = ? " +
                " AND " + DBContract.ExpensesTable.COL_DATE + " LIKE ?";

        String[] args = { userEmail, monthPrefix + "%" };

        Cursor cursor = db.rawQuery(sql, args);

        double total = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }

        db.close();
        return total;
    }
    public double getTotalIncomeByRange(String userEmail, String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT SUM(" + DBContract.IncomeTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.IncomeTable.TABLE_NAME +
                " WHERE " + DBContract.IncomeTable.COL_USER_EMAIL + " = ? " +
                " AND " + DBContract.IncomeTable.COL_DATE + " BETWEEN ? AND ?";

        String[] args = { userEmail, startDate, endDate };

        Cursor cursor = db.rawQuery(sql, args);

        double total = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst()) total = cursor.getDouble(0);
            cursor.close();
        }

        db.close();
        return total;
    }
    public double getTotalExpensesByRange(String userEmail, String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT SUM(" + DBContract.ExpensesTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + " = ? " +
                " AND " + DBContract.ExpensesTable.COL_DATE + " BETWEEN ? AND ?";

        String[] args = { userEmail, startDate, endDate };

        Cursor cursor = db.rawQuery(sql, args);

        double total = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst()) total = cursor.getDouble(0);
            cursor.close();
        }

        db.close();
        return total;
    }

    public ArrayList<Transaction> getAllTransactionsByUser(String userEmail) {
        ArrayList<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT " +
                        DBContract.IncomeTable._ID + " AS tid, "
                        +
                        "'" + Transaction.TYPE_INCOME + "' AS ttype, " +
                        DBContract.IncomeTable.COL_USER_EMAIL + " AS uemail, " +
                        DBContract.IncomeTable.COL_AMOUNT + " AS amount, " +
                        DBContract.IncomeTable.COL_DATE + " AS tdate, " +
                        DBContract.IncomeTable.COL_CATEGORY + " AS category, " +
                        DBContract.IncomeTable.COL_DESCRIPTION + " AS descr " +
                        "FROM " + DBContract.IncomeTable.TABLE_NAME +
                        " WHERE " + DBContract.IncomeTable.COL_USER_EMAIL + " = ? " +

                        "UNION ALL " +

                        "SELECT " +
                        DBContract.ExpensesTable._ID + " AS tid, " +
                        "'" + Transaction.TYPE_EXPENSE + "' AS ttype, " +
                        DBContract.ExpensesTable.COL_USER_EMAIL + " AS uemail, " +
                        DBContract.ExpensesTable.COL_AMOUNT + " AS amount, " +
                        DBContract.ExpensesTable.COL_DATE + " AS tdate, " +
                        DBContract.ExpensesTable.COL_CATEGORY + " AS category, " +
                        DBContract.ExpensesTable.COL_DESCRIPTION + " AS descr " +
                        "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                        " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + " = ? " +

                        "ORDER BY tdate DESC";

        Cursor c = db.rawQuery(sql, new String[]{userEmail, userEmail});

        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("tid"));
                String type = c.getString(c.getColumnIndexOrThrow("ttype"));
                String email = c.getString(c.getColumnIndexOrThrow("uemail"));
                double amount = c.getDouble(c.getColumnIndexOrThrow("amount"));
                String date = c.getString(c.getColumnIndexOrThrow("tdate"));
                String category = c.getString(c.getColumnIndexOrThrow("category"));
                String desc = c.getString(c.getColumnIndexOrThrow("descr"));

                list.add(new Transaction(id, type, email, amount, date, category, desc));
            }
            c.close();
        }

        db.close();
        return list;
    }


    public long addCategory(Category cat) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.CategoriesTable.COL_USER_EMAIL, cat.getUserEmail());
        values.put(DBContract.CategoriesTable.COL_TYPE, cat.getType()); // "income" or "expense"
        values.put(DBContract.CategoriesTable.COL_NAME, cat.getName());

        long id = db.insert(DBContract.CategoriesTable.TABLE_NAME, null, values);
        db.close();
        return id;
    }

    public ArrayList<Category> getCategories(String userEmail, String type) {
        ArrayList<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = DBContract.CategoriesTable.COL_USER_EMAIL + "=? AND " +
                DBContract.CategoriesTable.COL_TYPE + "=?";
        String[] args = {userEmail, type};

        Cursor c = db.query(
                DBContract.CategoriesTable.TABLE_NAME,
                null,
                selection,
                args,
                null,
                null,
                DBContract.CategoriesTable.COL_NAME + " ASC"
        );

        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(DBContract.CategoriesTable._ID));
                String name = c.getString(c.getColumnIndexOrThrow(DBContract.CategoriesTable.COL_NAME));

                Category cat = new Category(id, userEmail, type, name);
                list.add(cat);
            }
            c.close();
        }

        db.close();
        return list;
    }
    public boolean updateCategory(long id, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DBContract.CategoriesTable.COL_NAME, newName);

        String where = DBContract.CategoriesTable._ID + "=?";
        String[] whereArgs = {String.valueOf(id)};

        int rows = db.update(DBContract.CategoriesTable.TABLE_NAME, values, where, whereArgs);
        db.close();
        return rows > 0;
    }

    public boolean deleteCategory(long id) {
        SQLiteDatabase db = this.getWritableDatabase();

        String where = DBContract.CategoriesTable._ID + "=?";
        String[] whereArgs = {String.valueOf(id)};

        int rows = db.delete(DBContract.CategoriesTable.TABLE_NAME, where, whereArgs);
        db.close();
        return rows > 0;
    }
    public ArrayList<String> getCategoryNames(String userEmail, String type) {
        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String[] cols = { DBContract.CategoriesTable.COL_NAME };

        String selection = DBContract.CategoriesTable.COL_USER_EMAIL + "=? AND " +
                DBContract.CategoriesTable.COL_TYPE + "=?";
        String[] args = { userEmail, type };

        Cursor c = db.query(
                DBContract.CategoriesTable.TABLE_NAME,
                cols,
                selection,
                args,
                null,
                null,
                DBContract.CategoriesTable.COL_NAME + " ASC"
        );

        if (c != null) {
            while (c.moveToNext()) {
                list.add(c.getString(0));
            }
            c.close();
        }

        db.close();
        return list;
    }
    public long addBudget(Budget b) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DBContract.BudgetsTable.COL_USER_EMAIL, b.getUserEmail());
        cv.put(DBContract.BudgetsTable.COL_CATEGORY, b.getCategory());
        cv.put(DBContract.BudgetsTable.COL_MONTH, b.getMonth());
        cv.put(DBContract.BudgetsTable.COL_LIMIT_AMOUNT, b.getLimitAmount());
        cv.put(DBContract.BudgetsTable.COL_ALERT_ENABLED, b.getAlertEnabled());
        cv.put(DBContract.BudgetsTable.COL_ALERT_LEVEL, b.getAlertLevel());

        long id = db.insert(DBContract.BudgetsTable.TABLE_NAME, null, cv);
        db.close();
        return id;
    }
    public ArrayList<Budget> getBudgetsByUserAndMonth(String email, String month) {
        ArrayList<Budget> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sel = DBContract.BudgetsTable.COL_USER_EMAIL + "=? AND " +
                DBContract.BudgetsTable.COL_MONTH + "=?";
        String[] args = {email, month};

        Cursor c = db.query(DBContract.BudgetsTable.TABLE_NAME, null, sel, args,
                null, null, DBContract.BudgetsTable.COL_CATEGORY + " ASC");

        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(DBContract.BudgetsTable._ID));
                String cat = c.getString(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_CATEGORY));
                String m = c.getString(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_MONTH));
                double limit = c.getDouble(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_LIMIT_AMOUNT));
                int enabled = c.getInt(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_ALERT_ENABLED));
                double level = c.getDouble(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_ALERT_LEVEL));

                list.add(new Budget(id, email, cat, m, limit, enabled, level));
            }
            c.close();
        }
        db.close();
        return list;
    }

    public boolean updateBudget(Budget b) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DBContract.BudgetsTable.COL_CATEGORY, b.getCategory());
        cv.put(DBContract.BudgetsTable.COL_MONTH, b.getMonth());
        cv.put(DBContract.BudgetsTable.COL_LIMIT_AMOUNT, b.getLimitAmount());
        cv.put(DBContract.BudgetsTable.COL_ALERT_ENABLED, b.getAlertEnabled());
        cv.put(DBContract.BudgetsTable.COL_ALERT_LEVEL, b.getAlertLevel());

        int rows = db.update(DBContract.BudgetsTable.TABLE_NAME, cv,
                DBContract.BudgetsTable._ID + "=?",
                new String[]{String.valueOf(b.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteBudget(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(DBContract.BudgetsTable.TABLE_NAME,
                DBContract.BudgetsTable._ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }
    public double getSpentForCategoryMonth(String email, String category, String month) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT SUM(" + DBContract.ExpensesTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + "=? " +
                " AND " + DBContract.ExpensesTable.COL_CATEGORY + "=? " +
                " AND " + DBContract.ExpensesTable.COL_DATE + " LIKE ?";

        Cursor c = db.rawQuery(sql, new String[]{email, category, month + "%"});
        double total = 0;
        if (c != null) {
            if (c.moveToFirst()) total = c.getDouble(0);
            c.close();
        }
        db.close();
        return total;
    }
    public Budget getBudget(String email, String category, String month) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sel = DBContract.BudgetsTable.COL_USER_EMAIL + "=? AND " +
                DBContract.BudgetsTable.COL_CATEGORY + "=? AND " +
                DBContract.BudgetsTable.COL_MONTH + "=?";
        String[] args = {email, category, month};

        Cursor c = db.query(DBContract.BudgetsTable.TABLE_NAME, null, sel, args,
                null, null, null);

        Budget b = null;
        if (c != null) {
            if (c.moveToFirst()) {
                long id = c.getLong(c.getColumnIndexOrThrow(DBContract.BudgetsTable._ID));
                double limit = c.getDouble(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_LIMIT_AMOUNT));
                int enabled = c.getInt(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_ALERT_ENABLED));
                double level = c.getDouble(c.getColumnIndexOrThrow(DBContract.BudgetsTable.COL_ALERT_LEVEL));
                b = new Budget(id, email, category, month, limit, enabled, level);
            }
            c.close();
        }
        db.close();
        return b;
    }
    public User getUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.query(
                DBContract.UsersTable.TABLE_NAME,
                null,
                DBContract.UsersTable.COL_EMAIL + "=?",
                new String[]{email},
                null, null, null
        );

        User u = null;
        if (c != null) {
            if (c.moveToFirst()) {
                u = new User(
                        c.getString(c.getColumnIndexOrThrow(DBContract.UsersTable.COL_EMAIL)),
                        c.getString(c.getColumnIndexOrThrow(DBContract.UsersTable.COL_FIRST_NAME)),
                        c.getString(c.getColumnIndexOrThrow(DBContract.UsersTable.COL_LAST_NAME)),
                        c.getString(c.getColumnIndexOrThrow(DBContract.UsersTable.COL_PASSWORD)),
                        c.getString(c.getColumnIndexOrThrow(DBContract.UsersTable.COL_PHOTO_URI))

                );
            }
            c.close();
        }
        db.close();
        return u;
    }

    public boolean updateUserProfile(String email, String fn, String ln) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DBContract.UsersTable.COL_FIRST_NAME, fn);
        cv.put(DBContract.UsersTable.COL_LAST_NAME, ln);

        int rows = db.update(
                DBContract.UsersTable.TABLE_NAME,
                cv,
                DBContract.UsersTable.COL_EMAIL + "=?",
                new String[]{email}
        );
        db.close();
        return rows > 0;
    }

    public boolean updatePassword(String email, String newPass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DBContract.UsersTable.COL_PASSWORD, newPass);

        int rows = db.update(
                DBContract.UsersTable.TABLE_NAME,
                cv,
                DBContract.UsersTable.COL_EMAIL + "=?",
                new String[]{email}
        );
        db.close();
        return rows > 0;
    }
    public boolean updateUserPhoto(String email, String photoUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DBContract.UsersTable.COL_PHOTO_URI, photoUri);

        int rows = db.update(
                DBContract.UsersTable.TABLE_NAME,
                cv,
                DBContract.UsersTable.COL_EMAIL + "=?",
                new String[]{email}
        );
        db.close();
        return rows > 0;
    }

    public double[] getMonthlyExpensesSums(String email, String year) {
        double[] sums = new double[12];
        SQLiteDatabase db = this.getReadableDatabase();

        // نجيب مجموع كل شهر داخل سنة معينة
        // date stored as yyyy-MM-dd
        String sql =
                "SELECT SUBSTR(" + DBContract.ExpensesTable.COL_DATE + ",1,7) AS ym, " +
                        "SUM(" + DBContract.ExpensesTable.COL_AMOUNT + ") AS total " +
                        "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                        " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + "=? " +
                        " AND SUBSTR(" + DBContract.ExpensesTable.COL_DATE + ",1,4)=? " +
                        " GROUP BY ym ORDER BY ym";

        Cursor c = db.rawQuery(sql, new String[]{email, year});

        if (c != null) {
            while (c.moveToNext()) {
                String ym = c.getString(c.getColumnIndexOrThrow("ym")); // yyyy-MM
                double total = c.getDouble(c.getColumnIndexOrThrow("total"));
                int month = Integer.parseInt(ym.substring(5, 7)); // 01..12
                sums[month - 1] = total;
            }
            c.close();
        }

        db.close();
        return sums;
    }
    public double getTotalIncomeByYear(String email, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT SUM(" + DBContract.IncomeTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.IncomeTable.TABLE_NAME +
                " WHERE " + DBContract.IncomeTable.COL_USER_EMAIL + "=? " +
                " AND SUBSTR(" + DBContract.IncomeTable.COL_DATE + ",1,4)=?";
        Cursor c = db.rawQuery(sql, new String[]{email, year});
        double total = 0;
        if (c != null) { if (c.moveToFirst()) total = c.getDouble(0); c.close(); }
        db.close();
        return total;
    }

    public double getTotalExpensesByYear(String email, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT SUM(" + DBContract.ExpensesTable.COL_AMOUNT + ") " +
                "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + "=? " +
                " AND SUBSTR(" + DBContract.ExpensesTable.COL_DATE + ",1,4)=?";
        Cursor c = db.rawQuery(sql, new String[]{email, year});
        double total = 0;
        if (c != null) { if (c.moveToFirst()) total = c.getDouble(0); c.close(); }
        db.close();
        return total;
    }
    public ArrayList<CategorySum> getExpenseSumsByCategoryRange(String email, String startDate, String endDate) {
        ArrayList<CategorySum> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT " + DBContract.ExpensesTable.COL_CATEGORY + " AS cat, " +
                        "IFNULL(SUM(" + DBContract.ExpensesTable.COL_AMOUNT + "),0) AS total " +
                        "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                        " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + "=? " +
                        " AND " + DBContract.ExpensesTable.COL_DATE + " BETWEEN ? AND ? " +
                        " GROUP BY cat ORDER BY total DESC";

        Cursor c = db.rawQuery(sql, new String[]{email, startDate, endDate});

        if (c != null) {
            while (c.moveToNext()) {
                String cat = c.getString(c.getColumnIndexOrThrow("cat"));
                double total = c.getDouble(c.getColumnIndexOrThrow("total"));
                list.add(new CategorySum(cat, total));
            }
            c.close();
        }
        db.close();
        return list;
    }
    public static class CategorySum {
        public String category;
        public double sum;
        public CategorySum(String category, double sum) {
            this.category = category;
            this.sum = sum;
        }
    }
    public ArrayList<DateSum> getExpenseSumsByDayRange(String email, String startDate, String endDate) {
        ArrayList<DateSum> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT " + DBContract.ExpensesTable.COL_DATE + " AS d, " +
                        "IFNULL(SUM(" + DBContract.ExpensesTable.COL_AMOUNT + "),0) AS total " +
                        "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                        " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + "=? " +
                        " AND " + DBContract.ExpensesTable.COL_DATE + " BETWEEN ? AND ? " +
                        " GROUP BY d ORDER BY d ASC";

        Cursor c = db.rawQuery(sql, new String[]{email, startDate, endDate});

        if (c != null) {
            while (c.moveToNext()) {
                String d = c.getString(c.getColumnIndexOrThrow("d"));
                double total = c.getDouble(c.getColumnIndexOrThrow("total"));
                list.add(new DateSum(d, total));
            }
            c.close();
        }
        db.close();
        return list;
    }

    public static class DateSum {
        public String date;
        public double sum;
        public DateSum(String date, double sum) {
            this.date = date;
            this.sum = sum;
        }
    }
    public double[] getWeeklyExpenseSumsForMonth(String email, String monthPrefix) {
        // monthPrefix مثال: "2026-03"
        double[] sums = new double[5]; // 1..5 أسابيع
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT ((CAST(SUBSTR(" + DBContract.ExpensesTable.COL_DATE + ",9,2) AS INTEGER)-1)/7)+1 AS wk, " +
                        "IFNULL(SUM(" + DBContract.ExpensesTable.COL_AMOUNT + "),0) AS total " +
                        "FROM " + DBContract.ExpensesTable.TABLE_NAME +
                        " WHERE " + DBContract.ExpensesTable.COL_USER_EMAIL + "=? " +
                        " AND SUBSTR(" + DBContract.ExpensesTable.COL_DATE + ",1,7)=? " +
                        " GROUP BY wk ORDER BY wk";

        Cursor c = db.rawQuery(sql, new String[]{email, monthPrefix});

        if (c != null) {
            while (c.moveToNext()) {
                int wk = c.getInt(c.getColumnIndexOrThrow("wk")); // 1..5
                double total = c.getDouble(c.getColumnIndexOrThrow("total"));
                if (wk >= 1 && wk <= 5) sums[wk - 1] = total;
            }
            c.close();
        }

        db.close();
        return sums;
    }


}
