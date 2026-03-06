package birzeit.edu.a1220481_1220686_courseproject.models;

public class User {

    private String email;
    private String firstName;
    private String lastName;
    private String password;
    private String photoUri;


    public User(String email, String firstName, String lastName,
                String password, String photoUri) {

        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.photoUri = photoUri;
    }

    //  Constructor بدون صورة (Sign Up)
    public User(String email, String firstName, String lastName, String password) {
        this(email, firstName, lastName, password, null);
    }

    // ======================
    // Getters & Setters
    // ======================
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public void setPhotoUri(String photoUri) {
        this.photoUri = photoUri;
    }
}
