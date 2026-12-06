package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.model.Game;
import com.steamclone.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;

    @Test
    @DisplayName("TC_CTL_15 - Kiểm tra phân quyền bảo mật trang Quản trị (Chặn USER thường)")
    void testAdminAccessDeniedForNormalUser() throws Exception {
        User normalUser = new User();
        normalUser.setRole("USER");

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(normalUser);

        new AdminServlet().doGet(request, response);

        verify(response).sendRedirect(contains("home"));
    }

    @Test
    @DisplayName("TC_CTL_16 - Thêm sản phẩm game mới từ trang Quản trị Admin")
    void testAdminAddGameSuccess() throws Exception {
        User admin = new User();
        admin.setRole("ADMIN");

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(admin);
        when(request.getParameter("title")).thenReturn("Black Myth: Wukong");
        when(request.getParameter("price")).thenReturn("59.99");
        when(request.getParameter("imageUrl")).thenReturn("wukong.jpg");
        when(request.getParameter("developer")).thenReturn("Game Science");
        when(request.getParameter("releaseDate")).thenReturn("2024-08-20");
        when(request.getParameter("categoryId")).thenReturn("1");
        lenient().when(request.getParameter("discount")).thenReturn("0");
        lenient().when(request.getParameter("imageUrl")).thenReturn("wukong.jpg");
        lenient().when(request.getParameter("description")).thenReturn("Action RPG");

try (MockedConstruction<GameDAO> gameDao = mockConstruction(GameDAO.class, (mock, ctx) -> {
    when(mock.addGame(any(Game.class))).thenReturn(true);
})) {
    new AdminServlet().doPost(request, response);

    verify(gameDao.constructed().get(0)).addGame(any(Game.class)); // thêm: xác nhận có gọi lưu game
    verify(response).sendRedirect(contains("admin"));
}
    }

    @Test
    @DisplayName("TC_CTL_17 - Xóa sản phẩm game khỏi hệ thống bằng quyền Admin")
    void testAdminDeleteGameSuccess() throws Exception {
        User admin = new User();
        admin.setRole("ADMIN");

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(admin);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("18");

        try (MockedConstruction<GameDAO> gameDao = mockConstruction(GameDAO.class, (mock, ctx) -> {
            when(mock.deleteGame(18)).thenReturn(true);
        })) {
            new AdminServlet().doGet(request, response);

            verify(response).sendRedirect(contains("admin"));
        }
    }
}