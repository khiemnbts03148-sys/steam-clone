package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.dao.LibraryDAO;
import com.steamclone.dao.UserDAO;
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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;

    @Test
    @DisplayName("TC_CTL_09 - Thêm game vào giỏ hàng và kiểm tra chống trùng lặp")
    void testAddToCartNoDuplicate() throws Exception {
        Game g1 = new Game();
        g1.setId(1);
        g1.setPrice(29.99);

        List<Game> cart = new ArrayList<>();
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("cart")).thenReturn(cart);
        when(request.getParameter("action")).thenReturn("add");
        when(request.getParameter("id")).thenReturn("1");

        try (MockedConstruction<GameDAO> gameDao = mockConstruction(GameDAO.class, (mock, ctx) -> {
            when(mock.getGameById(1)).thenReturn(g1);
        })) {
            CartServlet servlet = new CartServlet();
            servlet.doGet(request, response);
            servlet.doGet(request, response);

            assertEquals(1, cart.size());
        }
    }

    @Test
    @DisplayName("TC_CTL_10 - Xóa sản phẩm khỏi giỏ hàng")
    void testRemoveFromCart() throws Exception {
        Game g1 = new Game();
        g1.setId(1);
        List<Game> cart = new ArrayList<>(List.of(g1));

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("cart")).thenReturn(cart);
        when(request.getParameter("action")).thenReturn("remove");
        when(request.getParameter("id")).thenReturn("1");

        new CartServlet().doGet(request, response);

        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("TC_CTL_11 - Thanh toán giỏ hàng khi chưa đăng nhập")
    void testCheckoutCartGuestRedirectAuth() throws Exception {
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(null);

        new CartServlet().doPost(request, response);

        verify(response).sendRedirect(contains("auth"));
    }

    @Test
    @DisplayName("TC_CTL_12 - Thanh toán giỏ hàng thành công khi đã đăng nhập và đủ tiền")
    void testCheckoutCartLoggedInSuccess() throws Exception {
        User user = new User();
        user.setId(2);
        user.setBalance(500.00);

        Game g1 = new Game();
        g1.setId(1);
        g1.setPrice(29.99);
        List<Game> cart = new ArrayList<>(List.of(g1));

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("cart")).thenReturn(cart);

        try (MockedConstruction<LibraryDAO> libDao = mockConstruction(LibraryDAO.class, (mock, ctx) -> {
                 when(mock.checkoutCart(eq(2), anyList(), eq(29.99))).thenReturn(true);
             });
             MockedConstruction<UserDAO> userDao = mockConstruction(UserDAO.class, (mock, ctx) -> {
                 user.setBalance(470.01);
                 lenient().when(mock.getUserById(2)).thenReturn(user);
             })) {

            new CartServlet().doPost(request, response);

            verify(response).sendRedirect(contains("library?purchased=1"));
        }
    }
}