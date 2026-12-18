package model;

/** Child class of Person - adds phone number. */
public class Passenger extends Person {
    private String phone;

    public Passenger(String name, int age, String gender, String phone) {
        super(name, age, gender);
        this.phone = phone;
    }

    public String getPhone() { return phone; }
}
