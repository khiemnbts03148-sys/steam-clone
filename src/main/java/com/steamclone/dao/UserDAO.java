package com.steamclone.dao;

import com.steamclone.model.User;
import com.steamclone.util.DBContext;
import java.sql.*;

public class UserDAO {
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                    rs.getString("email"), rs.getString("full_name"),
                    rs.getString("role"), rs.getDouble("balance")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean register(String username, String password, String email, String fullName) {
        String sql = "INSERT INTO users (username, password, email, full_name, role, balance) VALUES (?, ?, ?, ?, 'USER', 500.00)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);
            ps.setString(4, fullName);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public void addFunds(int userId, double amount) {
        String sql = "UPDATE users SET balance = balance + ? WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                    rs.getString("email"), rs.getString("full_name"),
                    rs.getString("role"), rs.getDouble("balance")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}