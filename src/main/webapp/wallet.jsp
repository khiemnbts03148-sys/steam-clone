<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.User" %>
<%
    User user = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Nạp tiền vào Ví Steam - Steam Clone</title>
    <link rel="stylesheet" href="css/steam.css">
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container" style="max-width: 900px;">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px;">
        <div>
            <h2 style="color:#fff;">NẠP TIỀN VÀO VÍ STEAM (STEAM WALLET)</h2>
            <p style="color:#8f98a0; font-size:13px; margin-top:4px;">Số dư trong ví có thể dùng để mua mọi trò chơi trên cửa hàng.</p>
        </div>
        <div class="panel-box" style="margin:0; padding:12px 20px; text-align:right; border:1px solid #66c0f4;">
            <div style="font-size:11px; color:#8f98a0; text-transform:uppercase;">Số dư hiện tại</div>
            <div style="font-size:22px; font-weight:bold; color:#a4d007;">$<%= String.format("%.2f", user.getBalance()) %></div>
        </div>
    </div>

    <% if (request.getAttribute("success") != null) { %>
        <div class="alert-success">🎉 <%= request.getAttribute("success") %></div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert-error">⚠️ <%= request.getAttribute("error") %></div>
    <% } %>

    <!-- Chọn phương thức thanh toán -->
    <div class="panel-box">
        <h4 style="color:#66c0f4; margin-bottom:12px;">1. Chọn phương thức thanh toán</h4>
        <div style="display:flex; gap:12px; flex-wrap:wrap;">
            <label class="pay-method"><input type="radio" name="payRadio" value="Ví MoMo" checked onchange="syncMethod(this.value)"> Ví MoMo</label>
            <label class="pay-method"><input type="radio" name="payRadio" value="VNPay QR" onchange="syncMethod(this.value)"> VNPay QR</label>
            <label class="pay-method"><input type="radio" name="payRadio" value="Thẻ Visa / Mastercard" onchange="syncMethod(this.value)"> Visa / Mastercard</label>
            <label class="pay-method"><input type="radio" name="payRadio" value="Steam Gift Card" onchange="syncMethod(this.value)"> Steam Gift Card</label>
        </div>
    </div>

    <!-- Danh sách các gói nạp -->
    <h4 style="color:#66c0f4; margin-bottom:15px;">2. Chọn gói nạp tiền</h4>
    <div class="wallet-grid">
        <%
            double[] amounts = {10.00, 25.00, 50.00, 100.00, 250.00, 500.00};
            String[] labels = {"Gói Khởi Đầu", "Gói Phổ Thông", "Gói Game Thủ", "Gói Cao Cấp (Khuyên dùng)", "Gói Đại Gia", "Gói VIP Steam"};
            for (int i = 0; i < amounts.length; i++) {
        %>
        <div class="wallet-card">
            <div>
                <span class="card-tag"><%= labels[i] %></span>
                <div class="wallet-amount">Nạp $<%= String.format("%.2f", amounts[i]) %></div>
                <p style="font-size:12px; color:#8f98a0; margin-top:6px;">Cộng trực tiếp vào tài khoản <b><%= user.getUsername() %></b></p>
            </div>
            <form action="wallet" method="post" style="margin-top:18px;">
                <input type="hidden" name="amount" value="<%= amounts[i] %>">
                <input type="hidden" name="method" class="method-input" value="Ví MoMo">
                <button type="submit" class="btn-steam-green" style="width:100%;">Nạp ngay ($<%= String.format("%.0f", amounts[i]) %>)</button>
            </form>
        </div>
        <% } %>
    </div>
</div>

<script>
    function syncMethod(val) {
        document.querySelectorAll('.method-input').forEach(inp => inp.value = val);
    }
</script>
</body>
</html>