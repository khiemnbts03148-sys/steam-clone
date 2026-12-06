package com.steamclone.controller;

import com.steamclone.dao.LibraryDAO;
import com.steamclone.model.Game;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/library")
public class LibraryServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("auth");
            return;
        }
        List<Game> myGames = new LibraryDAO().getUserLibrary(user.getId());
        request.setAttribute("myGames", myGames);
        request.getRequestDispatcher("library.jsp").forward(request, response);
    }
}