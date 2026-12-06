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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    @Test
    @DisplayName("TC_CTL_14 - Nạp tiền vào ví theo gói mệnh giá và phương thức thanh toán")
    void testAddWalletFundsSuccess() throws Exception {
        User user = new User();
        user.setId(2);
        user.setBalance(500.00);

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("amount")).thenReturn("100.00");
        lenient().when(request.getParameter("method")).thenReturn("Ví MoMo");
        lenient().when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        try (MockedConstruction<UserDAO> userDao = mockConstruction(UserDAO.class, (mock, ctx) -> {
            User updated = new User();
            updated.setId(2);
            updated.setBalance(600.00);
            lenient().when(mock.getUserById(2)).thenReturn(updated);
        })) {
            new WalletServlet().doPost(request, response);

            verify(userDao.constructed().get(0)).addFunds(2, 100.00);
        }
    }
}