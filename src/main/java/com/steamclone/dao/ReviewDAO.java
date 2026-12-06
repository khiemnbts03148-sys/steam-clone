package com.steamclone.dao;

import com.steamclone.model.Review;
import com.steamclone.util.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {
    public List<Review> getReviewsByGameId(int gameId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.*, u.username FROM reviews r JOIN users u ON r.user_id = u.id WHERE r.game_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Review r = new Review();
                r.setId(rs.getInt("id"));
                r.setUserId(rs.getInt("user_id"));
                r.setGameId(rs.getInt("game_id"));
                r.setUsername(rs.getString("username"));
                r.setRecommended(rs.getBoolean("recommended"));
                r.setComment(rs.getString("comment"));
                r.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(r);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public void addReview(int userId, int gameId, boolean recommended, String comment) {
        String sql = "INSERT INTO reviews (user_id, game_id, recommended, comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, gameId);
            ps.setBoolean(3, recommended);
            ps.setString(4, comment);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}