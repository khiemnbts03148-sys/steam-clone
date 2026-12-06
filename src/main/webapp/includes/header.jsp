<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.User, com.steamclone.model.Game, java.util.List" %>
<%
    User currentUser = (User) session.getAttribute("user");
    List<Game> headerCart = (List<Game>) session.getAttribute("cart");
    int cartCount = (headerCart != null) ? headerCart.size() : 0;
%>
<header class="steam-header">
    <div class="header-container">
        <a href="home" class="logo">STEAM <span>CLONE</span></a>
        <nav class="nav-links">
            <a href="home">Cửa Hàng</a>
            <a href="library">Thư Viện</a>
            <% if (currentUser != null) { %>
                <a href="wallet">Nạp Tiền</a>
            <% } %>
            <% if (currentUser != null && "ADMIN".equals(currentUser.getRole())) { %>
                <a href="admin" style="color: #beee11;">Quản Trị (Admin)</a>
            <% } %>
        </nav>
        <div class="user-actions">
            <a href="cart" class="btn-cart">Giỏ hàng (<%= cartCount %>)</a>
            <% if (currentUser != null) { %>
                <a href="wallet" class="wallet-badge" title="Bấm để nạp thêm tiền">$<%= String.format("%.2f", currentUser.getBalance()) %></a>
                <a href="wallet" class="btn-topup">+ Nạp tiền</a>
                <span>Xin chào, <strong><%= currentUser.getUsername() %></strong></span>
                <a href="auth?action=logout" style="color: #8f98a0;">Đăng xuất</a>
            <% } else { %>
                <a href="auth" class="btn-steam-green" style="padding: 6px 14px;">Đăng nhập</a>
            <% } %>
        </div>
    </div>
</header>