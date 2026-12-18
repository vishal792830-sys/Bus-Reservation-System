package model;

/** Logged-in account. The role decides which menu is shown (ADMIN or USER). */
public class User {
    private int userId;
    private String name;
    private String username;
    private String phone;
    private String role;

    public User(int userId, String name, String username, String phone, String role) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.phone = phone;
        this.role = role;
    }

    public int getUserId()      { return userId; }
    public String getName()     { return name; }
    public String getUsername() { return username; }
    public String getPhone()    { return phone; }
    public String getRole()     { return role; }
    public boolean isAdmin()    { return "ADMIN".equals(role); }
}
