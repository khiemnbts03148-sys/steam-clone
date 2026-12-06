package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.dao.LibraryDAO;
import com.steamclone.dao.ReviewDAO;
import com.steamclone.model.Game;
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

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameDetailServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    @Test
    @DisplayName("TC_CTL_07 - Xem chi tiết game hợp lệ và xử lý ID không tồn tại")
    void testGetGameDetailValidAndInvalidId() throws Exception {
        Game mockGame = new Game();
        mockGame.setId(2);
        lenient().when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher("game-detail.jsp")).thenReturn(dispatcher);

        try (MockedConstruction<GameDAO> gameDao = mockConstruction(GameDAO.class, (mock, ctx) -> {
                 when(mock.getGameById(2)).thenReturn(mockGame);
                 when(mock.getGameById(9999)).thenReturn(null);
             });
             MockedConstruction<ReviewDAO> reviewDao = mockConstruction(ReviewDAO.class, (mock, ctx) -> {
                 when(mock.getReviewsByGameId(2)).thenReturn(Collections.emptyList());
             });
             MockedConstruction<LibraryDAO> libDao = mockConstruction(LibraryDAO.class)) {

            GameDetailServlet servlet = new GameDetailServlet();

            // Trường hợp 1: id=2 tồn tại
            when(request.getParameter("id")).thenReturn("2");
            servlet.doGet(request, response);
            verify(dispatcher).forward(request, response);

            // Trường hợp 2: id=9999 không tồn tại
            when(request.getParameter("id")).thenReturn("9999");
            servlet.doGet(request, response);
            verify(response).sendRedirect(contains("home"));
        }
    }

    @Test
    @DisplayName("TC_CTL_08 - Gửi đánh giá sản phẩm khi đã đăng nhập")
    void testPostGameReviewLoggedIn() throws Exception {
        User user = new User();
        user.setId(2);
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("gameId")).thenReturn("2");
        when(request.getParameter("recommended")).thenReturn("1");
        when(request.getParameter("comment")).thenReturn("Tuyệt vời");

     // Sửa đoạn try ở dòng 74 - 80 thành:
        try (MockedConstruction<ReviewDAO> reviewDao = mockConstruction(ReviewDAO.class)) {
            new GameDetailServlet().doPost(request, response);

            verify(reviewDao.constructed().get(0)).addReview(2, 2, true, "Tuyệt vời");
            verify(response).sendRedirect(contains("game?id=2"));
        }    }
}