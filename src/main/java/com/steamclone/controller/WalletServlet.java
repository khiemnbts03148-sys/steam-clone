package com.steamclone.controller;

import com.steamclone.dao.UserDAO;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/wallet")
public class WalletServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("auth");
            return;
        }
        request.getRequestDispatcher("wallet.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("auth");
            return;
        }

        try {
            double amount = Double.parseDouble(request.getParameter("amount"));
            String method = request.getParameter("method");
            if (amount > 0) {
                UserDAO dao = new UserDAO();
                dao.addFunds(user.getId(), amount);
                session.setAttribute("user", dao.getUserById(user.getId()));
                request.setAttribute("success", "Nạp thành công $" + String.format("%.2f", amount) + " vào Ví Steam qua " + method + "!");
            }
        } catch (Exception e) {
            request.setAttribute("error", "Gói nạp không hợp lệ, vui lòng chọn lại!");
        }
        request.getRequestDispatcher("wallet.jsp").forward(request, response);
    }
}