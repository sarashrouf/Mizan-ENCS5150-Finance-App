package birzeit.edu.a1220481_1220686_courseproject.models;

public class Expense {

    private long id;              // _id في SQLite
    private String userEmail;
    private double amount;
    private String date;          // yyyy-MM-dd
    private String category;
    private String description;

    public Expense() {
    }

    public Expense(long id, String userEmail, double amount, String date, String category, String description) {
        this.id = id;
        this.userEmail = userEmail;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
    }

    public Expense(String userEmail, double amount, String date, String category, String description) {
        this.userEmail = userEmail;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
