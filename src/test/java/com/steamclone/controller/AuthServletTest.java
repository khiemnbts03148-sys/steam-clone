package com.steamclone.controller;

import com.steamclone.dao.UserDAO;
import com.steamclone.model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    @Test
    @DisplayName("TC_CTL_04 - Xử lý đăng nhập thành công và lưu thông tin vào Session")
    void testLoginSuccess() throws Exception {
        User validUser = new User();
        validUser.setUsername("gamer1");
        validUser.setBalance(500.00);

        when(request.getParameter("action")).thenReturn("login");
        when(request.getParameter("username")).thenReturn("gamer1");
        when(request.getParameter("password")).thenReturn("123456");
        when(request.getSession()).thenReturn(session);

        try (MockedConstruction<UserDAO> mockedDao = mockConstruction(UserDAO.class, (mock, ctx) -> {
            when(mock.login("gamer1", "123456")).thenReturn(validUser);
        })) {
            new AuthServlet().doPost(request, response);

            verify(session).setAttribute("user", validUser);
            verify(response).sendRedirect(contains("home"));
        }
    }

    @Test
    @DisplayName("TC_CTL_05 - Xử lý đăng nhập thất bại khi nhập sai thông tin")
    void testLoginFail() throws Exception {
        when(request.getParameter("action")).thenReturn("login");
        when(request.getParameter("username")).thenReturn("gamer1");
        when(request.getParameter("password")).thenReturn("999");
        when(request.getRequestDispatcher("login.jsp")).thenReturn(dispatcher);

        try (MockedConstruction<UserDAO> mockedDao = mockConstruction(UserDAO.class, (mock, ctx) -> {
            when(mock.login("gamer1", "999")).thenReturn(null);
        })) {
            new AuthServlet().doPost(request, response);

            verify(session, never()).setAttribute(eq("user"), any());
            verify(request).setAttribute(anyString(), contains("Sai tên đăng nhập hoặc mật khẩu"));
            verify(dispatcher).forward(request, response);
        }
    }

    @Test
    @DisplayName("TC_CTL_06 - Đăng xuất tài khoản và xóa phiên làm việc")
    void testLogout() throws Exception {
        lenient().when(request.getParameter("action")).thenReturn("logout");
        lenient().when(request.getSession(false)).thenReturn(session);
        lenient().when(request.getSession()).thenReturn(session);

        new AuthServlet().doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect(contains("home"));
    }
}