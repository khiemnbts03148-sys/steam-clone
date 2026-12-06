package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.dao.LibraryDAO;
import com.steamclone.dao.UserDAO;
import com.steamclone.model.Game;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<Game> cart = (List<Game>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }

        String action = request.getParameter("action");
        if ("add".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            boolean exists = cart.stream().anyMatch(g -> g.getId() == id);
            if (!exists) {
                Game g = new GameDAO().getGameById(id);
                if (g != null) cart.add(g);
            }
            response.sendRedirect("cart");
            return;
        } else if ("remove".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            cart.removeIf(g -> g.getId() == id);
            response.sendRedirect("cart");
            return;
        }

        request.getRequestDispatcher("cart.jsp").forward(request, response);
    }

    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("auth");
            return;
        }

        List<Game> cart = (List<Game>) session.getAttribute("cart");
        if (cart != null && !cart.isEmpty()) {
            double total = cart.stream().mapToDouble(Game::getFinalPrice).sum();
            LibraryDAO libDAO = new LibraryDAO();
            if (libDAO.checkoutCart(user.getId(), cart, total)) {
                cart.clear();
                session.setAttribute("user", new UserDAO().getUserById(user.getId()));
                response.sendRedirect("library?purchased=1");
                return;
            } else {
                request.setAttribute("error", "Số dư ví Steam không đủ! Hãy bấm '+ $100' trên thanh menu để nạp thêm.");
            }
        }
        request.getRequestDispatcher("cart.jsp").forward(request, response);
    }
}