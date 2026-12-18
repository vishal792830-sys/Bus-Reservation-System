package dao;

import model.Booking;
import model.Passenger;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All SQL related to bookings. Booking and cancelling use TRANSACTIONS. */
public class BookingDAO {

    public static final int BUS_NOT_FOUND = -1;
    public static final int NOT_ENOUGH_SEATS = -2;
    public static final int DB_ERROR = 0;

    /** Returns booking id (>0) on success, or one of the negative/zero codes above. */
    public int bookTicket(int userId, int busId, Passenger p, int seats) {
        String lockSql = "SELECT available_seats, price FROM buses WHERE bus_id=? FOR UPDATE";
        String updateSql = "UPDATE buses SET available_seats = available_seats - ? WHERE bus_id=?";
        String insertSql = "INSERT INTO bookings (user_id, bus_id, passenger_name, age, gender, phone, "
                         + "seats_booked, total_amount, status) VALUES (?,?,?,?,?,?,?,?,'CONFIRMED')";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);                       // start transaction

            int available;
            double price;
            try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                ps.setInt(1, busId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return BUS_NOT_FOUND; }
                    available = rs.getInt("available_seats");
                    price = rs.getDouble("price");
                }
            }
            if (available < seats) { con.rollback(); return NOT_ENOUGH_SEATS; }

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, seats);
                ps.setInt(2, busId);
                ps.executeUpdate();
            }

            int bookingId = DB_ERROR;
            try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setInt(2, busId);
                ps.setString(3, p.getName());
                ps.setInt(4, p.getAge());
                ps.setString(5, p.getGender());
                ps.setString(6, p.getPhone());
                ps.setInt(7, seats);
                ps.setDouble(8, price * seats);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) bookingId = keys.getInt(1);
                }
            }
            con.commit();                                   // both steps succeeded
            return bookingId;
        } catch (SQLException e) {
            System.out.println("Booking failed: " + e.getMessage());
            rollbackQuietly(con);
            return DB_ERROR;
        } finally {
            closeQuietly(con);
        }
    }

    /** Returns the booking only if it belongs to this user, otherwise null. */
    public Booking getBooking(int bookingId, int userId) {
        String sql = "SELECT * FROM bookings WHERE booking_id=? AND user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapBooking(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    /** All bookings of one user. */
    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id=? ORDER BY booking_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    /** Cancels a CONFIRMED booking owned by this user and gives the seats back to the bus. */
    public boolean cancelBooking(int bookingId, int userId) {
        Booking b = getBooking(bookingId, userId);
        if (b == null || !b.getStatus().equals("CONFIRMED")) return false;

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE bookings SET status='CANCELLED' WHERE booking_id=?")) {
                ps.setInt(1, bookingId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE buses SET available_seats = available_seats + ? WHERE bus_id=?")) {
                ps.setInt(1, b.getSeatsBooked());
                ps.setInt(2, b.getBusId());
                ps.executeUpdate();
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            System.out.println("Cancel failed: " + e.getMessage());
            rollbackQuietly(con);
            return false;
        } finally {
            closeQuietly(con);
        }
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Passenger p = new Passenger(rs.getString("passenger_name"), rs.getInt("age"),
                rs.getString("gender"), rs.getString("phone"));
        return new Booking(rs.getInt("booking_id"), rs.getInt("user_id"), rs.getInt("bus_id"), p,
                rs.getInt("seats_booked"), rs.getDouble("total_amount"),
                rs.getString("status"), rs.getTimestamp("booking_time").toString());
    }

    private void rollbackQuietly(Connection con) {
        try { if (con != null) con.rollback(); } catch (SQLException ignored) { }
    }

    private void closeQuietly(Connection con) {
        try { if (con != null) con.close(); } catch (SQLException ignored) { }
    }
}
