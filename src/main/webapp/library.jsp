<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.steamclone.model.*, java.util.*" %>
<%
    List<Game> myGames = (List<Game>) request.getAttribute("myGames");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Thư viện Game - Steam Clone</title>
    <link rel="stylesheet" href="css/steam.css">
    <style>
        .library-layout { display: grid; grid-template-columns: 280px 1fr; background: #171d25; border-radius: 4px; min-height: 500px; overflow: hidden; box-shadow: 0 5px 20px rgba(0,0,0,0.6); }
        .lib-sidebar { background: #1e2329; border-right: 1px solid #000; padding: 15px 0; }
        .lib-item { padding: 10px 18px; cursor: pointer; display: flex; align-items: center; gap: 10px; font-size: 14px; color: #b8b6b4; }
        .lib-item:hover, .lib-item.active { background: #3d4450; color: #fff; }
        .lib-main { padding: 25px; background: linear-gradient(180deg, #2a3f5a 0%, #171d25 50%); }
    </style>
</head>
<body>
<jsp:include page="includes/header.jsp"/>

<div class="container">
    <% if ("1".equals(request.getParameter("purchased"))) { %>
        <div style="background:#4c6b22; color:#beee11; padding:12px; border-radius:4px; margin-bottom:15px; font-weight:bold;">
            🎉 Thanh toán thành công! Các trò chơi mới đã được thêm vào Thư viện của bạn.
        </div>
    <% } %>

    <div class="library-layout">
        <div class="lib-sidebar">
            <div style="padding:0 18px 12px; font-size:12px; text-transform:uppercase; color:#66c0f4; font-weight:bold;">
                Tất cả trò chơi (<%= myGames != null ? myGames.size() : 0 %>)
            </div>
            <% if (myGames != null) {
                for (int i = 0; i < myGames.size(); i++) {
                    Game g = myGames.get(i);
            %>
                <div class="lib-item <%= i == 0 ? "active" : "" %>"
                     onclick="selectGame(this, '<%= g.getTitle().replace("'", "\\'") %>', '<%= g.getImageUrl() %>', '<%= g.getDeveloper() %>', '<%= g.getDescription().replace("'", "\\'") %>')">
                    <img src="<%= g.getImageUrl() %>" width="28" height="28" style="object-fit:cover; border-radius:2px;">
                    <span><%= g.getTitle() %></span>
                </div>
            <% } } %>
        </div>

        <div class="lib-main">
            <% if (myGames == null || myGames.isEmpty()) { %>
                <div style="text-align:center; padding-top:120px;">
                    <h3>Thư viện của bạn chưa có trò chơi nào</h3>
                    <br>
                    <a href="home" class="btn-steam-blue">Khám phá Cửa hàng ngay</a>
                </div>
            <% } else {
                Game first = myGames.get(0);
            %>
                <img id="libBanner" src="<%= first.getImageUrl() %>" style="width:100%; height:260px; object-fit:cover; border-radius:4px; margin-bottom:20px;">
                <div style="display:flex; justify-content:space-between; align-items:center; background:rgba(0,0,0,0.4); padding:18px; border-radius:4px;">
                    <div>
                        <h2 id="libTitle" style="color:#fff;"><%= first.getTitle() %></h2>
                        <small id="libDev" style="color:#66c0f4;">Phát triển bởi: <%= first.getDeveloper() %></small>
                    </div>
                    <button id="playBtn" onclick="launchGame()" class="btn-steam-green" style="font-size:16px; padding:12px 32px;">
                        ▶ CHƠI NGAY (PLAY)
                    </button>
                </div>
                <p id="libDesc" style="margin-top:20px; line-height:1.6; color:#c7d5e0;"><%= first.getDescription() %></p>
            <% } %>
        </div>
    </div>
</div>

<script>
    function selectGame(el, title, img, dev, desc) {
        document.querySelectorAll('.lib-item').forEach(item => item.classList.remove('active'));
        el.classList.add('active');
        document.getElementById('libTitle').innerText = title;
        document.getElementById('libBanner').src = img;
        document.getElementById('libDev').innerText = 'Phát triển bởi: ' + dev;
        document.getElementById('libDesc').innerText = desc;
        const btn = document.getElementById('playBtn');
        btn.innerText = '▶ CHƠI NGAY (PLAY)';
        btn.style.background = '';
    }
    function launchGame() {
        const title = document.getElementById('libTitle').innerText;
        const btn = document.getElementById('playBtn');
        btn.innerText = '⏳ Đang khởi chạy ' + title + '...';
        setTimeout(() => {
            alert('Steam Client: Đang chạy ' + title + '!');
            btn.innerText = '● ĐANG CHƠI (RUNNING)';
        }, 600);
    }
</script>
</body>
</html>