package com.steamclone.dao;

import com.steamclone.model.Game;
import com.steamclone.util.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LibraryDAO {

    public Set<Integer> getOwnedGameIds(int userId) {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT game_id FROM library WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) ids.add(rs.getInt("game_id"));
        } catch (Exception e) { e.printStackTrace(); }
        return ids;
    }

    public List<Game> getUserLibrary(int userId) {
        List<Game> list = new ArrayList<>();
        String sql = "SELECT g.*, c.name AS category_name FROM library l " +
                     "JOIN games g ON l.game_id = g.id " +
                     "LEFT JOIN categories c ON g.category_id = c.id " +
                     "WHERE l.user_id = ? ORDER BY l.purchased_at DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Game g = new Game();
                g.setId(rs.getInt("id"));
                g.setTitle(rs.getString("title"));
                g.setDescription(rs.getString("description"));
                g.setImageUrl(rs.getString("image_url"));
                g.setDeveloper(rs.getString("developer"));
                g.setReleaseDate(rs.getString("release_date"));
                g.setCategoryName(rs.getString("category_name"));
                list.add(g);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean checkoutCart(int userId, List<Game> cart, double totalCost) {
        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false);

            // 1. Trừ tiền trong ví
            String deductSql = "UPDATE users SET balance = balance - ? WHERE id = ? AND balance >= ?";
            try (PreparedStatement psDeduct = conn.prepareStatement(deductSql)) {
                psDeduct.setDouble(1, totalCost);
                psDeduct.setInt(2, userId);
                psDeduct.setDouble(3, totalCost);
                if (psDeduct.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // 2. Thêm từng game vào thư viện (chuẩn SQL Server, bỏ qua nếu đã sở hữu)
            String insertLib = "IF NOT EXISTS (SELECT 1 FROM library WHERE user_id = ? AND game_id = ?) " +
                               "INSERT INTO library (user_id, game_id) VALUES (?, ?)";
            try (PreparedStatement psLib = conn.prepareStatement(insertLib)) {
                for (Game g : cart) {
                    psLib.setInt(1, userId);
                    psLib.setInt(2, g.getId());
                    psLib.setInt(3, userId);
                    psLib.setInt(4, g.getId());
                    psLib.addBatch();
                }
                psLib.executeBatch();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ex) {}
        }
        return false;
    }
}