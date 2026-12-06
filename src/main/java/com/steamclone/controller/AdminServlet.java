package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.model.Game;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private boolean isAdmin(HttpServletRequest req) {
        User u = (User) req.getSession().getAttribute("user");
        return u != null && "ADMIN".equals(u.getRole());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect("home");
            return;
        }
        GameDAO dao = new GameDAO();
        if ("delete".equals(request.getParameter("action"))) {
            int id = Integer.parseInt(request.getParameter("id"));
            dao.deleteGame(id);
            response.sendRedirect("admin");
            return;
        }
        request.setAttribute("games", dao.getGames(null, null));
        request.setAttribute("categories", dao.getAllCategories());
        request.getRequestDispatcher("admin.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!isAdmin(request)) {
            response.sendRedirect("home");
            return;
        }
        Game g = new Game();
        g.setTitle(request.getParameter("title"));
        g.setDescription(request.getParameter("description"));
        g.setPrice(Double.parseDouble(request.getParameter("price")));
        g.setDiscount(Integer.parseInt(request.getParameter("discount")));
        g.setImageUrl(request.getParameter("imageUrl"));
        g.setDeveloper(request.getParameter("developer"));
        g.setReleaseDate(request.getParameter("releaseDate"));
        g.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));

        new GameDAO().addGame(g);
        response.sendRedirect("admin");
    }
}