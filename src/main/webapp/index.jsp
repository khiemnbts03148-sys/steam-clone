<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.*, java.util.*" %>
<%
    List<Game> games = (List<Game>) request.getAttribute("games");
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    Integer selectedCat = (Integer) request.getAttribute("selectedCat");
    String keyword = (String) request.getAttribute("keyword");
    Set<Integer> ownedIds = (Set<Integer>) request.getAttribute("ownedIds");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Steam Clone - Cửa hàng Game bản quyền</title>
    <link rel="stylesheet" href="css/steam.css">
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container">
    <!-- Thanh phân loại & Tìm kiếm -->
    <div class="store-nav">
        <div class="cat-pills">
            <a href="home" class="cat-pill <%= (selectedCat == null) ? "active" : "" %>">Tất cả Game</a>
            <% if (categories != null) {
                for (Category c : categories) { %>
                <a href="home?cat=<%= c.getId() %>" class="cat-pill <%= (selectedCat != null && selectedCat == c.getId()) ? "active" : "" %>">
                    <%= c.getName() %>
                </a>
            <% } } %>
        </div>
        <form action="home" method="get" class="search-box">
            <input type="text" name="q" placeholder="Tìm kiếm trên cửa hàng..." value="<%= keyword != null ? keyword : "" %>">
            <button type="submit">Tìm</button>
        </form>
    </div>

    <!-- Section 1: Nổi bật & Đề xuất (Lấy game đầu tiên làm Spotlight) -->
    <% if (games != null && !games.isEmpty() && selectedCat == null && (keyword == null || keyword.isEmpty())) {
        Game featured = games.get(0);
    %>
    <div class="section-title">Nổi bật & Đề xuất</div>
    <a href="game?id=<%= featured.getId() %>" class="featured-box">
        <img src="<%= featured.getImageUrl() %>" onerror="this.src='https://placehold.co/600x320/1b2838/66c0f4?text=STEAM+GAME'">
        <div class="featured-info">
            <div>
                <h2><%= featured.getTitle() %></h2>
                <span class="card-tag"><%= featured.getCategoryName() %></span>
                <p class="featured-desc"><%= featured.getDescription() %></p>
            </div>
            <div style="display:flex; justify-content:space-between; align-items:center;">
                <span style="font-size:12px; color:#66c0f4;">Nhà phát triển: <%= featured.getDeveloper() %></span>
                <span class="btn-steam-green">Xem chi tiết</span>
            </div>
        </div>
    </a>
    <% } %>

    <!-- Section 2: Danh sách sản phẩm & Ưu đãi đặc biệt -->
    <div class="section-title">Danh mục trò chơi (<%= games != null ? games.size() : 0 %>)</div>
    <div class="game-grid">
        <% if (games != null) {
            for (Game g : games) {
                boolean isOwned = ownedIds != null && ownedIds.contains(g.getId());
        %>
        <div class="game-card">
            <a href="game?id=<%= g.getId() %>">
                <img src="<%= g.getImageUrl() %>" onerror="this.src='https://placehold.co/460x215/1b2838/66c0f4?text=GAME+COVER'">
                <div class="card-body">
                    <div class="card-title"><%= g.getTitle() %></div>
                    <span class="card-tag"><%= g.getCategoryName() != null ? g.getCategoryName() : "Game" %></span>
                </div>
            </a>
            <div class="card-footer">
                <% if (isOwned) { %>
                    <span class="owned-badge">✓ Đã có trong Thư viện</span>
                <% } else if (g.getPrice() == 0) { %>
                    <div class="price-box"><span class="free-badge">Chơi miễn phí</span></div>
                    <a href="cart?action=add&id=<%= g.getId() %>" class="btn-steam-green" style="padding:6px 12px;">+ Giỏ</a>
                <% } else { %>
                    <div class="price-box">
                        <% if (g.getDiscount() > 0) { %>
                            <span class="discount-badge">-<%= g.getDiscount() %>%</span>
                            <div class="price-stack">
                                <span class="old-price">$<%= String.format("%.2f", g.getPrice()) %></span>
                                <span class="final-price">$<%= String.format("%.2f", g.getFinalPrice()) %></span>
                            </div>
                        <% } else { %>
                            <div class="price-stack"><span class="final-price">$<%= String.format("%.2f", g.getPrice()) %></span></div>
                        <% } %>
                    </div>
                    <a href="cart?action=add&id=<%= g.getId() %>" class="btn-steam-green" style="padding:6px 12px;">+ Giỏ</a>
                <% } %>
            </div>
        </div>
        <% } } %>
    </div>
</div>
</body>
</html>