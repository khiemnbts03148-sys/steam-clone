package com.steamclone.controller;

import com.steamclone.dao.LibraryDAO;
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

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LibraryServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    @Test
    @DisplayName("TC_CTL_13 - Kiểm tra phân quyền và hiển thị Thư viện game của người dùng")
    void testLibraryAccessControlAndView() throws Exception {
        LibraryServlet servlet = new LibraryServlet();
        when(request.getSession()).thenReturn(session);

        // 1. Chưa đăng nhập -> redirect /auth
        when(session.getAttribute("user")).thenReturn(null);
        servlet.doGet(request, response);
        verify(response).sendRedirect(contains("auth"));

        clearInvocations(dispatcher, response);

        // 2. Đã đăng nhập -> forward library.jsp
        User user = new User();
        user.setId(2);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getRequestDispatcher("library.jsp")).thenReturn(dispatcher);

        try (MockedConstruction<LibraryDAO> libDao = mockConstruction(LibraryDAO.class)) {
            servlet.doGet(request, response);
            verify(dispatcher).forward(request, response);
        }
    }
}