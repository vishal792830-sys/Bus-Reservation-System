package model;

/** Bus entity - private fields + getters (Encapsulation). */
public class Bus {
    private int busId;
    private String busName;
    private String source;
    private String destination;
    private String travelDate;
    private String departureTime;
    private int totalSeats;
    private int availableSeats;
    private double price;

    public Bus(int busId, String busName, String source, String destination, String travelDate,
               String departureTime, int totalSeats, int availableSeats, double price) {
        this.busId = busId;
        this.busName = busName;
        this.source = source;
        this.destination = destination;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.price = price;
    }

    public int getBusId()            { return busId; }
    public String getBusName()       { return busName; }
    public String getSource()        { return source; }
    public String getDestination()   { return destination; }
    public String getTravelDate()    { return travelDate; }
    public String getDepartureTime() { return departureTime; }
    public int getTotalSeats()       { return totalSeats; }
    public int getAvailableSeats()   { return availableSeats; }
    public double getPrice()         { return price; }

    @Override
    public String toString() {   // Method overriding (Polymorphism)
        return String.format("%-4d %-16s %-11s -> %-11s %-11s %-9s %-6d Rs.%.2f",
                busId, busName, source, destination, travelDate, departureTime, availableSeats, price);
    }
}
