package com.steamclone.controller;

import com.steamclone.dao.GameDAO;
import com.steamclone.dao.LibraryDAO;
import com.steamclone.model.Category;
import com.steamclone.model.Game;
import com.steamclone.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        GameDAO gameDAO = new GameDAO();
        
        String keyword = request.getParameter("q");
        String catParam = request.getParameter("cat");
        Integer categoryId = (catParam != null && !catParam.isEmpty()) ? Integer.parseInt(catParam) : null;

        List<Category> categories = gameDAO.getAllCategories();
        List<Game> games = gameDAO.getGames(keyword, categoryId);

        request.setAttribute("games", games);
        request.setAttribute("categories", categories);
        request.setAttribute("selectedCat", categoryId);
        request.setAttribute("keyword", keyword);

        // Nếu ở trang chủ mặc định (không lọc/tìm kiếm), tải thêm mục Đánh giá cao & các Section theo thể loại
        if (categoryId == null && (keyword == null || keyword.trim().isEmpty())) {
            request.setAttribute("topRatedGames", gameDAO.getTopRatedGames(3));

            Map<Category, List<Game>> categorySections = new LinkedHashMap<>();
            for (Category c : categories) {
                List<Game> catGames = gameDAO.getGamesByCategoryLimit(c.getId(), 3);
                if (!catGames.isEmpty()) {
                    categorySections.put(c, catGames);
                }
            }
            request.setAttribute("categorySections", categorySections);
        }

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        Set<Integer> ownedIds = (user != null) ? new LibraryDAO().getOwnedGameIds(user.getId()) : new HashSet<>();
        request.setAttribute("ownedIds", ownedIds);

        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}