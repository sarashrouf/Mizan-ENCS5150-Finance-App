package birzeit.edu.a1220481_1220686_courseproject.models;

public class Budget {

    private long id;               // _id
    private String userEmail;
    private String category;       // category name
    private String month;          // yyyy-MM
    private double limitAmount;
    private int alertEnabled;      // 0 or 1
    private double alertLevel;     // e.g. 0.5

    public Budget() {
    }

    public Budget(long id, String userEmail, String category, String month,
                  double limitAmount, int alertEnabled, double alertLevel) {
        this.id = id;
        this.userEmail = userEmail;
        this.category = category;
        this.month = month;
        this.limitAmount = limitAmount;
        this.alertEnabled = alertEnabled;
        this.alertLevel = alertLevel;
    }

    public Budget(String userEmail, String category, String month,
                  double limitAmount, int alertEnabled, double alertLevel) {
        this.userEmail = userEmail;
        this.category = category;
        this.month = month;
        this.limitAmount = limitAmount;
        this.alertEnabled = alertEnabled;
        this.alertLevel = alertLevel;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(double limitAmount) {
        this.limitAmount = limitAmount;
    }

    public int getAlertEnabled() {
        return alertEnabled;
    }

    public void setAlertEnabled(int alertEnabled) {
        this.alertEnabled = alertEnabled;
    }

    public double getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(double alertLevel) {
        this.alertLevel = alertLevel;
    }
}
