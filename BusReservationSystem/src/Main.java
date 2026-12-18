import dao.BookingDAO;
import dao.BusDAO;
import dao.UserDAO;
import model.Booking;
import model.Bus;
import model.Passenger;
import model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Entry point - login, then shows an ADMIN menu or a USER menu depending on the role. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final BusDAO busDAO = new BusDAO();
    private static final BookingDAO bookingDAO = new BookingDAO();
    private static final UserDAO userDAO = new UserDAO();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("   BUS TICKET RESERVATION SYSTEM");
        System.out.println("=====================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Login");
            System.out.println("2. Register (new user)");
            System.out.println("3. Exit");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: login(); break;
                case 2: register(); break;
                case 3: running = false; System.out.println("Thank you! Have a safe journey."); break;
                default: System.out.println("Invalid choice, try again.");
            }
        }
    }

    // ======================= LOGIN / REGISTER =======================
    private static void login() {
        String username = readString("Username: ");
        String password = readString("Password: ");
        User user = userDAO.login(username, password);

        if (user == null) {
            System.out.println("Invalid username or password.");
        } else if (user.isAdmin()) {
            System.out.println("\nWelcome, Admin " + user.getName() + "!");
            adminMenu();
        } else {
            System.out.println("\nWelcome, " + user.getName() + "!");
            userMenu(user);
        }
    }

    private static void register() {
        String name = readString("Full name: ");
        String username = readString("Choose username: ");
        if (userDAO.usernameExists(username)) {
            System.out.println("Username already taken.");
            return;
        }
        String password = readString("Choose password: ");
        String phone = readString("Phone: ");
        if (userDAO.registerUser(name, username, password, phone)) {
            System.out.println("Registration successful! You can login now.");
        }
    }

    // ======================= ADMIN MENU (only manages buses) =======================
    private static void adminMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n----- ADMIN MENU -----");
            System.out.println("1. Add bus");
            System.out.println("2. View all buses");
            System.out.println("3. Logout");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: addBus(); break;
                case 2: showBuses(busDAO.getAllBuses()); break;
                case 3: loggedIn = false; System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice, try again.");
            }
        }
    }

    // ======================= USER MENU (search + booking only) =======================
    private static void userMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n----- USER MENU -----");
            System.out.println("1. View all buses");
            System.out.println("2. Search buses");
            System.out.println("3. Book ticket");
            System.out.println("4. My bookings");
            System.out.println("5. View ticket by ID");
            System.out.println("6. Cancel ticket");
            System.out.println("7. Logout");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: showBuses(busDAO.getAllBuses()); break;
                case 2: searchBuses(); break;
                case 3: bookTicket(user); break;
                case 4: myBookings(user); break;
                case 5: viewTicket(user); break;
                case 6: cancelTicket(user); break;
                case 7: loggedIn = false; System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice, try again.");
            }
        }
    }

    // ======================= FEATURES =======================
    private static void showBuses(List<Bus> buses) {
        if (buses.isEmpty()) {
            System.out.println("No buses found.");
            return;
        }
        System.out.println(String.format("\n%-4s %-16s %-11s    %-11s %-11s %-9s %-6s %s",
                "ID", "Bus Name", "From", "To", "Date", "Time", "Seats", "Fare"));
        for (Bus b : buses) System.out.println(b);
    }

    private static void searchBuses() {
        String src = readString("From: ");
        String dest = readString("To: ");
        String date = readDate("Date (yyyy-MM-dd): ");
        showBuses(busDAO.searchBuses(src, dest, date));
    }

    private static void bookTicket(User user) {
        showBuses(busDAO.getAllBuses());
        int busId = readInt("\nEnter Bus ID to book: ");
        String name = readString("Passenger name: ");
        int age = readInt("Age: ");
        String gender = readString("Gender (M/F/O): ");
        String phone = readString("Phone: ");
        int seats = readInt("Number of seats: ");
        if (seats <= 0) {
            System.out.println("Seats must be at least 1.");
            return;
        }

        Passenger p = new Passenger(name, age, gender, phone);
        int result = bookingDAO.bookTicket(user.getUserId(), busId, p, seats);

        if (result > 0) {
            System.out.println("Booking successful!");
            System.out.println(bookingDAO.getBooking(result, user.getUserId()));
        } else if (result == BookingDAO.BUS_NOT_FOUND) {
            System.out.println("Bus not found.");
        } else if (result == BookingDAO.NOT_ENOUGH_SEATS) {
            System.out.println("Not enough seats available.");
        } else {
            System.out.println("Booking failed. Try again.");
        }
    }

    private static void myBookings(User user) {
        List<Booking> list = bookingDAO.getBookingsByUser(user.getUserId());
        if (list.isEmpty()) {
            System.out.println("You have no bookings yet.");
            return;
        }
        for (Booking b : list) System.out.println(b);
    }

    private static void viewTicket(User user) {
        int id = readInt("Enter Booking ID: ");
        Booking b = bookingDAO.getBooking(id, user.getUserId());
        System.out.println(b == null ? "Booking not found." : b);
    }

    private static void cancelTicket(User user) {
        int id = readInt("Enter Booking ID to cancel: ");
        if (bookingDAO.cancelBooking(id, user.getUserId())) {
            System.out.println("Ticket cancelled. Seats released.");
        } else {
            System.out.println("Cannot cancel (not found, not yours, or already cancelled).");
        }
    }

    private static void addBus() {
        String name = readString("Bus name: ");
        String src = readString("From: ");
        String dest = readString("To: ");
        String date = readDate("Date (yyyy-MM-dd): ");
        String time = readTime("Departure time (HH:mm): ");
        int seats = readInt("Total seats: ");
        double price = readInt("Fare per seat: ");
        if (seats <= 0 || price <= 0) {
            System.out.println("Seats and fare must be greater than 0.");
            return;
        }
        if (busDAO.addBus(name, src, dest, date, time, seats, price)) {
            System.out.println("Bus added successfully.");
        }
    }

    // ---------- input helpers (so the program never crashes on bad input) ----------
    private static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String msg) {
        String s;
        do {
            System.out.print(msg);
            s = sc.nextLine().trim();
        } while (s.isEmpty());
        return s;
    }

    private static String readDate(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return LocalDate.parse(sc.nextLine().trim()).toString();
            } catch (DateTimeParseException e) {
                System.out.println("Use format yyyy-MM-dd, e.g. 2026-12-25");
            }
        }
    }

    private static String readTime(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return LocalTime.parse(sc.nextLine().trim()).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            } catch (DateTimeParseException e) {
                System.out.println("Use format HH:mm, e.g. 21:30");
            }
        }
    }
}
