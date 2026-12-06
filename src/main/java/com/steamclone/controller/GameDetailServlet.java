package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.dao.LibraryDAO;
import com.steamclone.dao.ReviewDAO;
import com.steamclone.model.Game;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/game")
public class GameDetailServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Game game = new GameDAO().getGameById(id);
        if (game == null) {
            response.sendRedirect("home");
            return;
        }
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        boolean isOwned = (user != null) && new LibraryDAO().getOwnedGameIds(user.getId()).contains(id);

        request.setAttribute("game", game);
        request.setAttribute("isOwned", isOwned);
        request.setAttribute("reviews", new ReviewDAO().getReviewsByGameId(id));
        request.getRequestDispatcher("game-detail.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        int gameId = Integer.parseInt(request.getParameter("gameId"));

        if (user != null) {
            boolean recommended = "1".equals(request.getParameter("recommended"));
            String comment = request.getParameter("comment");
            if (comment != null && !comment.trim().isEmpty()) {
                new ReviewDAO().addReview(user.getId(), gameId, recommended, comment.trim());
            }
        }
        response.sendRedirect("game?id=" + gameId);
    }
}