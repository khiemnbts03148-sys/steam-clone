package com.steamclone.smoke;

import com.steamclone.model.Game;
import com.steamclone.model.User;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SmokeTest {

    @Test(groups = {"smoke"}, description = "SM_01 - Kiểm tra tính giá sau giảm giá của sản phẩm")
    public void testGameDiscountCalculation() {
        Game game = new Game();
        game.setPrice(59.99);
        game.setDiscount(50);
        Assert.assertEquals(game.getFinalPrice(), 30.00, 0.01);
    }

    @Test(groups = {"smoke"}, description = "SM_02 - Kiểm tra phân loại nhãn đánh giá người dùng")
    public void testGameRatingLabel() {
        Game game = new Game();
        game.setPositiveReviews(9);
        game.setTotalReviews(10);
        Assert.assertEquals(game.getRatingLabel(), "Cực kỳ tích cực (9)");
    }

    @Test(groups = {"smoke"}, description = "SM_03 - Kiểm tra khởi tạo thông tin tài khoản và số dư ví")
    public void testUserAccountModel() {
        User user = new User();
        user.setUsername("gamer1");
        user.setRole("USER");
        user.setBalance(500.00);

        Assert.assertEquals(user.getUsername(), "gamer1");
        Assert.assertEquals(user.getBalance(), 500.00, 0.01);
    }

    @Test(groups = {"smoke"}, description = "SM_04 - Kiểm tra nạp thư viện Driver SQL Server JDBC")
    public void testSqlServerDriverAvailable() throws Exception {
        Class<?> driver = Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        Assert.assertNotNull(driver);
    }
}