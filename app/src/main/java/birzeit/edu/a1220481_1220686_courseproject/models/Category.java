package birzeit.edu.a1220481_1220686_courseproject.models;

public class Category {

    private long id;           // _id
    private String userEmail;
    private String type;       // "income" or "expense"
    private String name;

    public Category() {
    }

    public Category(long id, String userEmail, String type, String name) {
        this.id = id;
        this.userEmail = userEmail;
        this.type = type;
        this.name = name;
    }

    public Category(String userEmail, String type, String name) {
        this.userEmail = userEmail;
        this.type = type;
        this.name = name;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
