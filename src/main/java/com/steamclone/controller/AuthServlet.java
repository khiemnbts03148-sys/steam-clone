package com.steamclone.controller;

import com.steamclone.dao.UserDAO;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        
        if ("logout".equals(action)) {
            session.invalidate();
            response.sendRedirect("home");
        } else if ("topup".equals(action)) {
            User u = (User) session.getAttribute("user");
            if (u != null) {
                UserDAO dao = new UserDAO();
                dao.addFunds(u.getId(), 100.00);
                session.setAttribute("user", dao.getUserById(u.getId()));
            }
            response.sendRedirect(request.getHeader("Referer") != null ? request.getHeader("Referer") : "home");
        } else {
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        UserDAO userDAO = new UserDAO();
        HttpSession session = request.getSession();

        if ("login".equals(action)) {
            String user = request.getParameter("username");
            String pass = request.getParameter("password");
            User loggedIn = userDAO.login(user, pass);
            if (loggedIn != null) {
                session.setAttribute("user", loggedIn);
                response.sendRedirect("home");
            } else {
                request.setAttribute("error", "Sai tên đăng nhập hoặc mật khẩu!");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }
        } else if ("register".equals(action)) {
            String user = request.getParameter("username");
            String pass = request.getParameter("password");
            String email = request.getParameter("email");
            String fullName = request.getParameter("fullName");
            if (userDAO.register(user, pass, email, fullName)) {
                request.setAttribute("success", "Đăng ký thành công! Bạn được tặng $500 vào ví. Hãy đăng nhập.");
            } else {
                request.setAttribute("error", "Tên đăng nhập đã tồn tại!");
            }
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}