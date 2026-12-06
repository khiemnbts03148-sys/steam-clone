<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.*, java.util.*" %>
<%
    List<Game> games = (List<Game>) request.getAttribute("games");
    List<Category> categories = (List<Category>) request.getAttribute("categories");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Steamworks Admin - Quản lý Game</title>
    <link rel="stylesheet" href="css/steam.css">
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container">
    <h2 style="color:#beee11; margin-bottom:20px;">STEAMWORKS - QUẢN LÝ SẢN PHẨM GAME</h2>

    <!-- Form Thêm Game mới -->
    <div class="panel-box">
        <h3 style="color:#fff; margin-bottom:15px;">+ Thêm sản phẩm Game mới</h3>
        <form action="admin" method="post" style="display:grid; grid-template-columns: 1fr 1fr; gap:15px;">
            <div class="form-group">
                <label>Tên Game</label>
                <input type="text" name="title" class="form-control" required>
            </div>
            <div class="form-group">
                <label>Thể loại (Category)</label>
                <select name="categoryId" class="form-control">
                    <% if (categories != null) {
                        for (Category c : categories) { %>
                        <option value="<%= c.getId() %>"><%= c.getName() %></option>
                    <% } } %>
                </select>
            </div>
            <div class="form-group">
                <label>Giá gốc ($ USD)</label>
                <input type="number" step="0.01" name="price" class="form-control" value="29.99" required>
            </div>
            <div class="form-group">
                <label>Giảm giá (%)</label>
                <input type="number" min="0" max="100" name="discount" class="form-control" value="0" required>
            </div>
            <div class="form-group">
                <label>Nhà phát triển (Developer)</label>
                <input type="text" name="developer" class="form-control" value="Valve" required>
            </div>
            <div class="form-group">
                <label>Ngày phát hành</label>
                <input type="text" name="releaseDate" class="form-control" value="16 Nov, 2026" required>
            </div>
            <div class="form-group" style="grid-column: span 2;">
                <label>Link Ảnh Bìa (URL)</label>
                <input type="text" name="imageUrl" class="form-control" placeholder="https://..." required>
            </div>
            <div class="form-group" style="grid-column: span 2;">
                <label>Mô tả trò chơi</label>
                <textarea name="description" rows="3" class="form-control" required></textarea>
            </div>
            <div>
                <button type="submit" class="btn-steam-green">Thêm Game lên Cửa hàng</button>
            </div>
        </form>
    </div>

    <!-- Danh sách Game hiện có -->
    <div class="panel-box">
        <h3 style="color:#fff;">Danh sách Game trên hệ thống</h3>
        <table class="steam-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tên Game</th>
                    <th>Thể loại</th>
                    <th>Giá gốc</th>
                    <th>Giảm giá</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (games != null) {
                    for (Game g : games) { %>
                <tr>
                    <td>#<%= g.getId() %></td>
                    <td style="color:#fff; font-weight:bold;"><%= g.getTitle() %></td>
                    <td><%= g.getCategoryName() %></td>
                    <td>$<%= String.format("%.2f", g.getPrice()) %></td>
                    <td><%= g.getDiscount() %>%</td>
                    <td>
                        <a href="admin?action=delete&id=<%= g.getId() %>"
                           onclick="return confirm('Xóa game này khỏi hệ thống?');"
                           class="btn-danger">Xóa</a>
                    </td>
                </tr>
                <% } } %>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>