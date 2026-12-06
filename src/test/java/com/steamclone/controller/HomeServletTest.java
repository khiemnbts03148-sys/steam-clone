package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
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

import java.util.Collections;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HomeServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @Test
    @DisplayName("TC01 - Tải trang chủ mặc định (khách chưa đăng nhập, không lọc)")
    void testDoGetDefaultHomeGuest() throws Exception {
        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher("index.jsp")).thenReturn(dispatcher);

        try (MockedConstruction<GameDAO> mockedGameDao = mockConstruction(GameDAO.class, (mock, context) -> {
            when(mock.getAllCategories()).thenReturn(Collections.emptyList());
            when(mock.getGames(null, null)).thenReturn(Collections.emptyList());
            when(mock.getTopRatedGames(3)).thenReturn(Collections.emptyList());
        })) {
            HomeServlet servlet = new HomeServlet();
            servlet.doGet(request, response);

            verify(request).setAttribute(eq("topRatedGames"), any());
            verify(request).setAttribute(eq("categorySections"), any());
            verify(dispatcher).forward(request, response);
        }
    }

    @Test
    @DisplayName("TC02 - Tìm kiếm và lọc game theo từ khóa và danh mục")
    void testDoGetSearchAndFilterCategory() throws Exception {
        when(request.getParameter("q")).thenReturn("Witcher");
        when(request.getParameter("cat")).thenReturn("2");
        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher("index.jsp")).thenReturn(dispatcher);

        try (MockedConstruction<GameDAO> mockedGameDao = mockConstruction(GameDAO.class, (mock, context) -> {
            when(mock.getAllCategories()).thenReturn(Collections.emptyList());
            when(mock.getGames("Witcher", 2)).thenReturn(Collections.emptyList());
        })) {
            HomeServlet servlet = new HomeServlet();
            servlet.doGet(request, response);

            verify(request).setAttribute("selectedCat", 2);
            verify(request).setAttribute("keyword", "Witcher");
            verify(request, never()).setAttribute(eq("topRatedGames"), any());
            verify(dispatcher).forward(request, response);
        }
    }

    @Test
    @DisplayName("TC03 - Tải trang chủ khi người dùng đã đăng nhập (lấy danh sách game đã sở hữu)")
    void testDoGetLoggedInUser() throws Exception {
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(10);
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(mockUser);
        when(request.getRequestDispatcher("index.jsp")).thenReturn(dispatcher);

        try (MockedConstruction<GameDAO> mockedGameDao = mockConstruction(GameDAO.class, (mock, context) -> {
                 when(mock.getAllCategories()).thenReturn(Collections.emptyList());
                 when(mock.getGames(null, null)).thenReturn(Collections.emptyList());
                 when(mock.getTopRatedGames(3)).thenReturn(Collections.emptyList());
             });
             MockedConstruction<LibraryDAO> mockedLibraryDao = mockConstruction(LibraryDAO.class, (mock, context) -> {
                 when(mock.getOwnedGameIds(10)).thenReturn(Set.of(1, 5));	
             })) {

            HomeServlet servlet = new HomeServlet();
            servlet.doGet(request, response);

            verify(request).setAttribute("ownedIds", Set.of(1, 5));
            verify(dispatcher).forward(request, response);
        }
    }
}