package dao;

import model.Bus;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO = Data Access Object. All SQL related to the buses table is here. */
public class BusDAO {

    public boolean addBus(String name, String src, String dest, String date, String time,
                          int seats, double price) {
        String sql = "INSERT INTO buses (bus_name, source, destination, travel_date, departure_time, "
                   + "total_seats, available_seats, price) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, src);
            ps.setString(3, dest);
            ps.setDate(4, Date.valueOf(date));
            ps.setTime(5, Time.valueOf(time));
            ps.setInt(6, seats);
            ps.setInt(7, seats);
            ps.setDouble(8, price);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error adding bus: " + e.getMessage());
            return false;
        }
    }

    public List<Bus> getAllBuses() {
        List<Bus> list = new ArrayList<>();
        String sql = "SELECT * FROM buses ORDER BY travel_date, departure_time";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapBus(rs));
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    public List<Bus> searchBuses(String src, String dest, String date) {
        List<Bus> list = new ArrayList<>();
        String sql = "SELECT * FROM buses WHERE source=? AND destination=? AND travel_date=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, src);
            ps.setString(2, dest);
            ps.setDate(3, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapBus(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error searching buses: " + e.getMessage());
        }
        return list;
    }

    private Bus mapBus(ResultSet rs) throws SQLException {
        return new Bus(rs.getInt("bus_id"), rs.getString("bus_name"), rs.getString("source"),
                rs.getString("destination"), rs.getDate("travel_date").toString(),
                rs.getTime("departure_time").toString(), rs.getInt("total_seats"),
                rs.getInt("available_seats"), rs.getDouble("price"));
    }
}
