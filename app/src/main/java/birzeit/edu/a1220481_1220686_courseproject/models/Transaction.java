package birzeit.edu.a1220481_1220686_courseproject.models;

public class Transaction {

    public static final String TYPE_INCOME = "income";
    public static final String TYPE_EXPENSE = "expense";

    private int id;
    private String type; // income / expense
    private String userEmail;
    private double amount;
    private String date; // yyyy-MM-dd
    private String category;
    private String description;

    public Transaction(int id, String type, String userEmail, double amount,
                       String date, String category, String description) {
        this.id = id;
        this.type = type;
        this.userEmail = userEmail;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getUserEmail() { return userEmail; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }

    public void setAmount(double amount) { this.amount = amount; }
    public void setDate(String date) { this.date = date; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
}
