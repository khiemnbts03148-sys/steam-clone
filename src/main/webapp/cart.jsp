<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.*, java.util.*" %>
<%
    List<Game> cart = (List<Game>) session.getAttribute("cart");
    User user = (User) session.getAttribute("user");
    double total = 0;
    if (cart != null) {
        for (Game g : cart) total += g.getFinalPrice();
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Giỏ hàng của bạn - Steam Clone</title>
    <link rel="stylesheet" href="css/steam.css">
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container">
    <h2 style="color:#fff; margin-bottom:20px;">GIỎ HÀNG CỦA BẠN</h2>

    <% if (request.getAttribute("error") != null) { %>
        <div style="background:#a83232; color:#fff; padding:12px; border-radius:4px; margin-bottom:15px;">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>

    <div class="panel-box">
        <% if (cart == null || cart.isEmpty()) { %>
            <p>Giỏ hàng của bạn đang trống. <a href="home" style="color:#66c0f4;">Quay lại Cửa hàng</a></p>
        <% } else { %>
            <table class="steam-table">
                <thead>
                    <tr>
                        <th>Sản phẩm</th>
                        <th>Thể loại</th>
                        <th>Giá thanh toán</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Game g : cart) { %>
                    <tr>
                        <td style="display:flex; align-items:center; gap:12px;">
                            <img src="<%= g.getImageUrl() %>" width="90" height="45" style="object-fit:cover;">
                            <strong style="color:#fff;"><%= g.getTitle() %></strong>
                        </td>
                        <td><%= g.getCategoryName() %></td>
                        <td style="color:#beee11; font-weight:bold;">$<%= String.format("%.2f", g.getFinalPrice()) %></td>
                        <td><a href="cart?action=remove&id=<%= g.getId() %>" style="color:#8f98a0;">Xóa</a></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>

            <div style="margin-top:25px; padding-top:20px; border-top:1px solid #2a475e; display:flex; justify-content:space-between; align-items:center;">
                <div>
                    <div style="font-size:14px;">Tổng thanh toán ước tính:</div>
                    <div style="font-size:24px; font-weight:bold; color:#beee11;">$<%= String.format("%.2f", total) %></div>
                </div>
                <form action="cart" method="post">
                    <button type="submit" class="btn-steam-green" style="font-size:16px; padding:12px 24px;">
                        Thanh toán bằng Ví Steam
                    </button>
                </form>
            </div>
        <% } %>
    </div>
</div>
</body>
</html>