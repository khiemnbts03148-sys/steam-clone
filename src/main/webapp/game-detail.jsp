<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.*, java.util.*" %>
<%
    Game game = (Game) request.getAttribute("game");
    boolean isOwned = (Boolean) request.getAttribute("isOwned");
    List<Review> reviews = (List<Review>) request.getAttribute("reviews");
    User user = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html>
<head>
    <title><%= game.getTitle() %> trên Steam Clone</title>
    <link rel="stylesheet" href="css/steam.css">
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container">
    <h1 style="color:#fff; margin-bottom:15px;"><%= game.getTitle() %></h1>

    <div class="featured-box" style="grid-template-columns: 1.5fr 1fr;">
        <img src="<%= game.getImageUrl() %>" style="height:340px;" onerror="this.src='https://placehold.co/600x340/1b2838/66c0f4?text=GAME'">
        <div class="featured-info">
            <div>
                <span class="card-tag"><%= game.getCategoryName() %></span>
                <p class="featured-desc" style="margin-top:10px; color:#c7d5e0;"><%= game.getDescription() %></p>
            </div>
            <div style="font-size:13px; color:#8f98a0; line-height:1.8;">
                <div><strong>Nhà phát triển:</strong> <span style="color:#66c0f4;"><%= game.getDeveloper() %></span></div>
                <div><strong>Ngày phát hành:</strong> <%= game.getReleaseDate() %></div>
            </div>
        </div>
    </div>

    <!-- Hộp Mua Game -->
    <div class="panel-box" style="display:flex; justify-content:space-between; align-items:center; background: linear-gradient(90deg, #2a475e 0%, #1b2838 100%);">
        <div>
            <h3 style="color:#fff;">Mua <%= game.getTitle() %></h3>
            <span style="font-size:12px; color:#a4d007;">Ưu đãi đặc biệt - Kích hoạt vĩnh viễn vào Thư viện Steam</span>
        </div>
        <div style="display:flex; align-items:center; gap:15px;">
            <% if (isOwned) { %>
                <a href="library" class="btn-steam-blue">✓ Đã sở hữu - Mở Thư viện</a>
            <% } else { %>
                <span style="font-size:20px; font-weight:bold; color:#beee11;">
                    <%= game.getFinalPrice() == 0 ? "Miễn phí" : "$" + String.format("%.2f", game.getFinalPrice()) %>
                </span>
                <a href="cart?action=add&id=<%= game.getId() %>" class="btn-steam-green">Thêm vào giỏ hàng</a>
            <% } %>
        </div>
    </div>

    <!-- Khu vực Đánh giá của người dùng -->
    <div class="section-title">Đánh giá của khách hàng (<%= reviews != null ? reviews.size() : 0 %>)</div>
    
    <% if (user != null) { %>
    <div class="panel-box">
        <h4 style="color:#66c0f4; margin-bottom:10px;">Viết đánh giá cho <%= game.getTitle() %></h4>
        <form action="game" method="post">
            <input type="hidden" name="gameId" value="<%= game.getId() %>">
            <div class="form-group">
                <label>Bạn có đề xuất trò chơi này không?</label>
                <select name="recommended" class="form-control" style="width:250px;">
                    <option value="1">👍 Có, tôi đề xuất (Recommended)</option>
                    <option value="0">👎 Không đề xuất (Not Recommended)</option>
                </select>
            </div>
            <div class="form-group">
                <textarea name="comment" rows="3" class="form-control" placeholder="Chia sẻ cảm nhận của bạn về đồ họa, lối chơi..." required></textarea>
            </div>
            <button type="submit" class="btn-steam-blue">Đăng đánh giá</button>
        </form>
    </div>
    <% } else { %>
        <p style="margin-bottom:20px; color:#8f98a0;">Vui lòng <a href="auth" style="color:#66c0f4; text-decoration:underline;">đăng nhập</a> để gửi đánh giá.</p>
    <% } %>

    <% if (reviews != null) {
        for (Review r : reviews) { %>
        <div class="panel-box" style="padding:15px; border-left: 4px solid <%= r.isRecommended() ? "#66c0f4" : "#a83232" %>;">
            <div style="display:flex; justify-content:space-between; margin-bottom:8px;">
                <strong style="color:#fff;"><%= r.getUsername() %></strong>
                <span style="font-weight:bold; color:<%= r.isRecommended() ? "#66c0f4" : "#e05a5a" %>;">
                    <%= r.isRecommended() ? "👍 Đề xuất" : "👎 Không đề xuất" %>
                </span>
            </div>
            <p style="font-size:14px; line-height:1.5;"><%= r.getComment() %></p>
            <small style="color:#627280; display:block; margin-top:8px;">Đăng lúc: <%= r.getCreatedAt() %></small>
        </div>
    <% } } %>
</div>
</body>
</html>