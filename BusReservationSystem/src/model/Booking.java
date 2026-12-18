package model;

/** Booking entity - HAS-A Passenger (Composition), and belongs to a user. */
public class Booking {
    private int bookingId;
    private int userId;
    private int busId;
    private Passenger passenger;
    private int seatsBooked;
    private double totalAmount;
    private String status;
    private String bookingTime;

    public Booking(int bookingId, int userId, int busId, Passenger passenger, int seatsBooked,
                   double totalAmount, String status, String bookingTime) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.busId = busId;
        this.passenger = passenger;
        this.seatsBooked = seatsBooked;
        this.totalAmount = totalAmount;
        this.status = status;
        this.bookingTime = bookingTime;
    }

    public int getBookingId()      { return bookingId; }
    public int getUserId()         { return userId; }
    public int getBusId()          { return busId; }
    public Passenger getPassenger(){ return passenger; }
    public int getSeatsBooked()    { return seatsBooked; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus()      { return status; }

    @Override
    public String toString() {
        return "\n------------- TICKET -------------"
             + "\nBooking ID : " + bookingId
             + "\nBus ID     : " + busId
             + "\nPassenger  : " + passenger.getName() + " (" + passenger.getAge() + ", " + passenger.getGender() + ")"
             + "\nPhone      : " + passenger.getPhone()
             + "\nSeats      : " + seatsBooked
             + "\nAmount     : Rs." + totalAmount
             + "\nStatus     : " + status
             + "\nBooked at  : " + bookingTime
             + "\n----------------------------------";
    }
}
