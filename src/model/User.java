package model;

public class User {
    private int id;
    private String email;
    private int age;

    // Constructor
    public User(int id, String email, int age) {
        this.id = id;
        this.email = email;
        this.age = age;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public int getAge() { return age; }

    // Used when printing the user.
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', age=" + age + "}";
    }
}
