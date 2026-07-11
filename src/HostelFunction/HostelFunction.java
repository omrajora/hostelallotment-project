package HostelFunction;

import DBconnection.DBConnection;

import java.sql.*;
import java.util.Vector;

public class HostelFunction {

    // Insert (backward compatible)
    public boolean insertStudent(String roll, String name, String room) {
        return allocateRoom(roll, name, room);
    }

    // Allocate room (checks room availability and inserts)
    public boolean allocateRoom(String roll, String name, String room) {
        String checkRoomSql = "SELECT 1 FROM hostel WHERE room = ?";
        String insertSql = "INSERT INTO hostel (roll, name, room) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement psCheck = con.prepareStatement(checkRoomSql)) {

            psCheck.setString(1, room.trim());
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    // room already occupied
                    System.out.println("DEBUG: Room " + room + " already occupied.");
                    return false;
                }
            }

            try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                psInsert.setInt(1, Integer.parseInt(roll.trim()));
                psInsert.setString(2, name.trim());
                psInsert.setString(3, room.trim());
                psInsert.executeUpdate();
                System.out.println("DEBUG: Allocated room " + room + " to " + name);
                return true;
            }

        } catch (SQLIntegrityConstraintViolationException icv) {
            System.out.println("DEBUG: Integrity violation (duplicate roll or room): " + icv.getMessage());
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all students
    public Vector<Vector<Object>> getAllStudents() {
        Vector<Vector<Object>> rows = new Vector<>();
        String sql = "SELECT roll, name, room FROM hostel ORDER BY roll";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("roll"));
                row.add(rs.getString("name"));
                row.add(rs.getString("room"));
                rows.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }

    // Check room availability (true if available)
    public boolean isRoomAvailable(String roomNo) {
        String sql = "SELECT 1 FROM hostel WHERE room = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, roomNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // on error, treat as not available (safer)
        }
    }

    // Search by roll or name (partial match)
    public Vector<Vector<Object>> searchStudent(String keyword) {
        Vector<Vector<Object>> data = new Vector<>();
        String sql = "SELECT roll, name, room FROM hostel WHERE CAST(roll AS CHAR) LIKE ? OR name LIKE ? ORDER BY roll";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String k = "%" + keyword.trim() + "%";
            ps.setString(1, k);
            ps.setString(2, k);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("roll"));
                    row.add(rs.getString("name"));
                    row.add(rs.getString("room"));
                    data.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    // Delete student by roll (returns true if deleted)
    public boolean deleteStudent(String roll) {
        String sql = "DELETE FROM hostel WHERE roll = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(roll.trim()));
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update student's room (checks new room availability) — returns true if updated
    public boolean updateStudentRoom(String roll, String newRoom) {
        // check new room availability
        if (!isRoomAvailable(newRoom)) return false;

        String sql = "UPDATE hostel SET room = ? WHERE roll = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newRoom.trim());
            ps.setInt(2, Integer.parseInt(roll.trim()));
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}