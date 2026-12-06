package com.steamclone.dao;

import com.steamclone.model.Game;
import com.steamclone.model.Review;
import com.steamclone.model.User;
import com.steamclone.util.DBContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DAOLayerTest {

    @Mock
    private Connection mockConn;

    @Mock
    private PreparedStatement mockPs;

    @Mock
    private ResultSet mockRs;

    @BeforeEach
    void setupJdbcMocks() throws Exception {
        lenient().when(mockConn.prepareStatement(anyString())).thenReturn(mockPs);
        lenient().when(mockPs.executeQuery()).thenReturn(mockRs);
        lenient().when(mockPs.executeUpdate()).thenReturn(1);
    }

    @Test
    @DisplayName("TC_DAO_01 - Đăng nhập thành công với tài khoản và mật khẩu đúng")
    void testUserLoginSuccess() throws Exception {
        when(mockRs.next()).thenReturn(true);
        lenient().when(mockRs.getInt("id")).thenReturn(1);
        lenient().when(mockRs.getString("username")).thenReturn("admin");
        lenient().when(mockRs.getString("role")).thenReturn("ADMIN");
        lenient().when(mockRs.getDouble("balance")).thenReturn(9999.00);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            User user = new UserDAO().login("admin", "123456");

            assertNotNull(user);
            assertEquals("admin", user.getUsername());
            assertEquals("ADMIN", user.getRole());
            assertEquals(9999.00, user.getBalance(), 0.01);
        }
    }

    @Test
    @DisplayName("TC_DAO_02 - Đăng nhập thất bại khi sai mật khẩu hoặc sai tên đăng nhập")
    void testUserLoginFail() throws Exception {
        when(mockRs.next()).thenReturn(false);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            UserDAO dao = new UserDAO();

            assertNull(dao.login("admin", "sai_mat_khau"));
            assertNull(dao.login("user_ao", "123456"));
        }
    }

    @Test
    @DisplayName("TC_DAO_03 - Kiểm tra bảo mật chống tấn công SQL Injection")
    void testUserLoginSqlInjectionBlocked() throws Exception {
        when(mockRs.next()).thenReturn(false);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            User user = new UserDAO().login("' OR '1'='1", "123");

            assertNull(user);
            verify(mockPs).setString(1, "' OR '1'='1");
        }
    }

    @Test
    @DisplayName("TC_DAO_04 - Đăng ký tài khoản người dùng mới hợp lệ")
    void testUserRegisterSuccess() throws Exception {
        when(mockPs.executeUpdate()).thenReturn(1);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            boolean created = new UserDAO().register("newgamer99", "123456", "new@gmail.com", "Nguyễn Văn Mới");

            assertTrue(created);
        }
    }

    @Test
    @DisplayName("TC_DAO_05 - Đăng ký thất bại khi trùng tên đăng nhập (UNIQUE constraint)")
    void testUserRegisterDuplicateUsername() throws Exception {
        when(mockPs.executeUpdate()).thenThrow(new SQLException("Violation of UNIQUE KEY constraint"));

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            boolean created = new UserDAO().register("gamer1", "123456", "test@gmail.com", "Test");

            assertFalse(created);
        }
    }

    @Test
    @DisplayName("TC_DAO_06 - Cập nhật cộng tiền vào số dư ví người dùng")
    void testUserAddFunds() throws Exception {
        when(mockPs.executeUpdate()).thenReturn(1);
        when(mockRs.next()).thenReturn(true);
        lenient().when(mockRs.getInt("id")).thenReturn(2);
        lenient().when(mockRs.getDouble("balance")).thenReturn(600.00);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            UserDAO dao = new UserDAO();
            assertDoesNotThrow(() -> dao.addFunds(2, 100.00));
            User user = dao.getUserById(2);

            assertNotNull(user);
            assertEquals(600.00, user.getBalance(), 0.01);
        }
    }

    @Test
    @DisplayName("TC_DAO_07 - Lấy toàn bộ danh sách game kèm tên thể loại và thống kê đánh giá")
    void testGetAllGames() throws Exception {
        when(mockRs.next()).thenReturn(true, true, false);
        lenient().when(mockRs.getString("category_name")).thenReturn("Action", "RPG");
        lenient().when(mockRs.getInt("positive_reviews")).thenReturn(10, 8);
        lenient().when(mockRs.getInt("total_reviews")).thenReturn(12, 10);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            List<Game> games = new GameDAO().getGames(null, null);

            assertEquals(2, games.size());
        }
    }

    @Test
    @DisplayName("TC_DAO_08 - Tìm kiếm game theo từ khóa tiêu đề (LIKE)")
    void testSearchGamesByKeyword() throws Exception {
        when(mockRs.next()).thenReturn(true, false);
        lenient().when(mockRs.getString("title")).thenReturn("Cyberpunk 2077");

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            List<Game> games = new GameDAO().getGames("Cyber", null);

            assertEquals(1, games.size());
            assertEquals("Cyberpunk 2077", games.get(0).getTitle());
        }
    }

    @Test
    @DisplayName("TC_DAO_09 - Lọc danh sách game theo ID thể loại")
    void testFilterGamesByCategory() throws Exception {
        when(mockRs.next()).thenReturn(true, true, true, false);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            List<Game> games = new GameDAO().getGames(null, 6);

            assertEquals(3, games.size());
        }
    }

    @Test
    @DisplayName("TC_DAO_10 - Lấy top 3 game được đánh giá cao nhất")
    void testGetTopRatedGames() throws Exception {
        when(mockRs.next()).thenReturn(true, true, true, false);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            List<Game> topGames = new GameDAO().getTopRatedGames(3);

            assertEquals(3, topGames.size());
        }
    }

    @Test
    @DisplayName("TC_DAO_11 - Lấy giới hạn 3 game đại diện cho từng section trên trang chủ")
    void testGetGamesByCategoryLimit() throws Exception {
        when(mockRs.next()).thenReturn(true, true, true, false);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            List<Game> catGames = new GameDAO().getGamesByCategoryLimit(1, 3);

            assertEquals(3, catGames.size());
        }
    }

    @Test
    @DisplayName("TC_DAO_12 - Thêm game mới có tiếng Việt và xóa game khỏi hệ thống")
    void testAddAndDeleteGame() throws Exception {
        Game newGame = new Game();
        newGame.setTitle("Hắc Thần Thoại: Ngộ Không");
        newGame.setPrice(59.99);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            GameDAO dao = new GameDAO();

            assertTrue(dao.addGame(newGame));
            assertTrue(dao.deleteGame(18));
        }
    }

    @Test
    @DisplayName("TC_DAO_13 - Thanh toán giỏ hàng thành công (Transaction trừ tiền + thêm thư viện)")
    void testCheckoutCartSuccess() throws Exception {
        Game g = new Game();
        g.setId(1);
        g.setPrice(30.00);
        lenient().when(mockRs.next()).thenReturn(true);
        lenient().when(mockRs.getDouble("balance")).thenReturn(500.00);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            boolean success = new LibraryDAO().checkoutCart(2, List.of(g), 30.00);

            assertTrue(success);
        }
    }

    @Test
    @DisplayName("TC_DAO_14 - Rollback giao dịch khi số dư ví không đủ thanh toán")
    void testCheckoutCartInsufficientBalanceRollback() throws Exception {
        Game g = new Game();
        g.setId(1);
        g.setPrice(59.99);
        lenient().when(mockRs.next()).thenReturn(true);
        lenient().when(mockRs.getDouble("balance")).thenReturn(20.00);
        lenient().when(mockPs.executeUpdate()).thenReturn(0);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            boolean success = new LibraryDAO().checkoutCart(2, List.of(g), 59.99);

            assertFalse(success);
        }
    }
    @Test
    @DisplayName("TC_DAO_15 - Thanh toán game đã sở hữu trước đó không gây lỗi trùng khóa")
    void testCheckoutCartAlreadyOwnedGame() throws Exception {
        Game ownedGame = new Game();
        ownedGame.setId(4);
        ownedGame.setPrice(19.99);
        lenient().when(mockRs.next()).thenReturn(true);
        lenient().when(mockRs.getDouble("balance")).thenReturn(500.00);

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            boolean success = new LibraryDAO().checkoutCart(2, List.of(ownedGame), 19.99);

            assertTrue(success);
        }
    }

    @Test
    @DisplayName("TC_DAO_16 - Thêm đánh giá mới và truy xuất danh sách đánh giá theo game")
    void testAddAndGetReviewsByGameId() throws Exception {
        when(mockRs.next()).thenReturn(true, false);
        lenient().when(mockRs.getString("comment")).thenReturn("Game đồ họa đẹp!");
        lenient().when(mockRs.getBoolean("recommended")).thenReturn(true);
        lenient().when(mockRs.getTimestamp("created_at")).thenReturn(new Timestamp(System.currentTimeMillis()));

        try (MockedStatic<DBContext> db = mockStatic(DBContext.class)) {
            db.when(DBContext::getConnection).thenReturn(mockConn);
            ReviewDAO dao = new ReviewDAO();

            assertDoesNotThrow(() -> dao.addReview(2, 1, true, "Game đồ họa đẹp!"));
            List<Review> reviews = dao.getReviewsByGameId(1);
            assertEquals(1, reviews.size());
        }
        }
    }
