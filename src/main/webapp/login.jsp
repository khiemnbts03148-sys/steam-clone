<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Đăng nhập - Steam Clone</title>
    <link rel="stylesheet" href="css/steam.css">
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container" style="max-width: 850px;">
    <% if (request.getAttribute("error") != null) { %>
        <div style="background:#a83232; color:#fff; padding:12px; border-radius:4px; margin-bottom:15px;">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>
    <% if (request.getAttribute("success") != null) { %>
        <div style="background:#4c6b22; color:#beee11; padding:12px; border-radius:4px; margin-bottom:15px;">
            <%= request.getAttribute("success") %>
        </div>
    <% } %>

    <div style="display:grid; grid-template-columns: 1fr 1fr; gap:25px;">
        <!-- Form Đăng nhập -->
        <div class="panel-box">
            <h2 style="color:#fff; margin-bottom:20px;">ĐĂNG NHẬP</h2>
            <form action="auth" method="post">
                <input type="hidden" name="action" value="login">
                <div class="form-group">
                    <label>Tên tài khoản Steam</label>
                    <input type="text" name="username" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Mật khẩu</label>
                    <input type="password" name="password" class="form-control" required>
                </div>
                <button type="submit" class="btn-steam-green" style="width:100%;">Đăng nhập</button>
            </form>
            <div style="margin-top:15px; font-size:12px; color:#8f98a0;">
                <div>Tài khoản Admin test: <b>admin</b> / <b>123456</b></div>
                <div>Tài khoản User test: <b>gamer1</b> / <b>123456</b></div>
            </div>
        </div>

        <!-- Form Đăng ký -->
        <div class="panel-box">
            <h2 style="color:#fff; margin-bottom:20px;">TẠO TÀI KHOẢN MỚI</h2>
            <form action="auth" method="post">
                <input type="hidden" name="action" value="register">
                <div class="form-group">
                    <label>Tên đăng nhập</label>
                    <input type="text" name="username" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Họ và tên</label>
                    <input type="text" name="fullName" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" name="email" class="form-control" required>
                </div>
                <div class="form-group">
                    <label>Mật khẩu</label>
                    <input type="password" name="password" class="form-control" required>
                </div>
                <button type="submit" class="btn-steam-blue" style="width:100%;">Đăng ký (Tặng ngay $500)</button>
            </form>
        </div>
    </div>
</div>
</body>
</html>