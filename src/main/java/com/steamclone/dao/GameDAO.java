package com.steamclone.dao;

import com.steamclone.model.Category;
import com.steamclone.model.Game;
import com.steamclone.util.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDAO {

    private static final String BASE_SELECT =
        "SELECT g.*, c.name AS category_name, " +
        "ISNULL(r.pos_count, 0) AS positive_reviews, " +
        "ISNULL(r.tot_count, 0) AS total_reviews " +
        "FROM games g " +
        "LEFT JOIN categories c ON g.category_id = c.id " +
        "LEFT JOIN (SELECT game_id, SUM(CASE WHEN recommended = 1 THEN 1 ELSE 0 END) AS pos_count, COUNT(*) AS tot_count FROM reviews GROUP BY game_id) r " +
        "ON g.id = r.game_id ";

    private Game mapGame(ResultSet rs) throws SQLException {
        Game g = new Game();
        g.setId(rs.getInt("id"));
        g.setTitle(rs.getString("title"));
        g.setDescription(rs.getString("description"));
        g.setPrice(rs.getDouble("price"));
        g.setDiscount(rs.getInt("discount"));
        g.setImageUrl(rs.getString("image_url"));
        g.setDeveloper(rs.getString("developer"));
        g.setReleaseDate(rs.getString("release_date"));
        g.setCategoryId(rs.getInt("category_id"));
        g.setCategoryName(rs.getString("category_name"));
        g.setPositiveReviews(rs.getInt("positive_reviews"));
        g.setTotalReviews(rs.getInt("total_reviews"));
        return g;
    }

    public List<Game> getGames(String keyword, Integer categoryId) {
        List<Game> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND g.title LIKE ? ");
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND g.category_id = ? ");
        }
        sql.append("ORDER BY g.id DESC");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(idx++, "%" + keyword.trim() + "%");
            }
            if (categoryId != null && categoryId > 0) {
                ps.setInt(idx++, categoryId);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapGame(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Game> getTopRatedGames(int limit) {
        List<Game> list = new ArrayList<>();
        String sql = "SELECT TOP (?) g.*, c.name AS category_name, " +
                     "ISNULL(r.pos_count, 0) AS positive_reviews, ISNULL(r.tot_count, 0) AS total_reviews " +
                     "FROM games g LEFT JOIN categories c ON g.category_id = c.id " +
                     "LEFT JOIN (SELECT game_id, SUM(CASE WHEN recommended = 1 THEN 1 ELSE 0 END) AS pos_count, COUNT(*) AS tot_count FROM reviews GROUP BY game_id) r " +
                     "ON g.id = r.game_id " +
                     "ORDER BY positive_reviews DESC, total_reviews DESC, g.id ASC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapGame(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Game> getGamesByCategoryLimit(int categoryId, int limit) {
        List<Game> list = new ArrayList<>();
        String sql = "SELECT TOP (?) g.*, c.name AS category_name, " +
                     "ISNULL(r.pos_count, 0) AS positive_reviews, ISNULL(r.tot_count, 0) AS total_reviews " +
                     "FROM games g LEFT JOIN categories c ON g.category_id = c.id " +
                     "LEFT JOIN (SELECT game_id, SUM(CASE WHEN recommended = 1 THEN 1 ELSE 0 END) AS pos_count, COUNT(*) AS tot_count FROM reviews GROUP BY game_id) r " +
                     "ON g.id = r.game_id " +
                     "WHERE g.category_id = ? ORDER BY g.id DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapGame(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public Game getGameById(int id) {
        String sql = BASE_SELECT + "WHERE g.id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapGame(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM categories";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean addGame(Game g) {
        String sql = "INSERT INTO games (title, description, price, discount, image_url, developer, release_date, category_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getTitle());
            ps.setString(2, g.getDescription());
            ps.setDouble(3, g.getPrice());
            ps.setInt(4, g.getDiscount());
            ps.setString(5, g.getImageUrl());
            ps.setString(6, g.getDeveloper());
            ps.setString(7, g.getReleaseDate());
            ps.setInt(8, g.getCategoryId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteGame(int id) {
        String sql = "DELETE FROM games WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}