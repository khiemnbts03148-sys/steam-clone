package com.steamclone.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ModelLogicTest {

    @Test
    @DisplayName("TC_MOD_01 - Tính giá bán cuối cùng khi game không giảm giá (discount = 0%)")
    void testGetFinalPriceNoDiscount() {
        Game game = new Game();
        game.setPrice(59.99);
        game.setDiscount(0);
        assertEquals(59.99, game.getFinalPrice(), 0.01);
    }

    @Test
    @DisplayName("TC_MOD_02 - Tính giá bán cuối cùng khi có phần trăm giảm giá hợp lệ (50%)")
    void testGetFinalPriceWithDiscount() {
        Game game = new Game();
        game.setPrice(59.99);
        game.setDiscount(50);
        assertEquals(30.00, game.getFinalPrice(), 0.01);
    }

    @Test
    @DisplayName("TC_MOD_03 - Tính giá bán khi game giảm giá 100% hoặc game miễn phí")
    void testGetFinalPriceFreeOrFullDiscount() {
        Game fullDiscountGame = new Game();
        fullDiscountGame.setPrice(19.99);
        fullDiscountGame.setDiscount(100);
        assertEquals(0.0, fullDiscountGame.getFinalPrice(), 0.01);

        Game freeGame = new Game();
        freeGame.setPrice(0.0);
        freeGame.setDiscount(0);
        assertEquals(0.0, freeGame.getFinalPrice(), 0.01);
    }

    @Test
    @DisplayName("TC_MOD_04 - Hiển thị nhãn đánh giá khi game chưa có lượt đánh giá nào")
    void testGetRatingLabelNoReviews() {
        Game game = new Game();
        game.setPositiveReviews(0);
        game.setTotalReviews(0);
        assertEquals("Chưa có đánh giá", game.getRatingLabel());
    }

    @Test
    @DisplayName("TC_MOD_05 - Hiển thị nhãn 'Cực kỳ tích cực' khi tỷ lệ đề xuất >= 80%")
    void testGetRatingLabelOverwhelminglyPositive() {
        Game game = new Game();
        game.setPositiveReviews(9);
        game.setTotalReviews(10);
        assertEquals("Cực kỳ tích cực (9)", game.getRatingLabel());
    }

    @Test
    @DisplayName("TC_MOD_06 - Hiển thị nhãn 'Rất tích cực' khi tỷ lệ đề xuất từ 50% đến < 80%")
    void testGetRatingLabelVeryPositive() {
        Game game = new Game();
        game.setPositiveReviews(3);
        game.setTotalReviews(5);
        assertEquals("Rất tích cực (3)", game.getRatingLabel());
    }

    @Test
    @DisplayName("TC_MOD_07 - Hiển thị nhãn 'Trái chiều' khi tỷ lệ đề xuất < 50%")
    void testGetRatingLabelMixed() {
        Game game = new Game();
        game.setPositiveReviews(1);
        game.setTotalReviews(4);
        assertEquals("Trái chiều (1/4)", game.getRatingLabel());
    }

    @Test
    @DisplayName("TC_MOD_08 - Kiểm thử khởi tạo và Getter/Setter của đối tượng User")
    void testUserGettersSetters() {
        User user = new User();
        user.setId(1);
        user.setUsername("admin");
        user.setRole("ADMIN");
        user.setBalance(9999.00);

        assertEquals(1, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertEquals(9999.00, user.getBalance(), 0.01);
    }

    @Test
    @DisplayName("TC_MOD_09 - Kiểm thử thuộc tính của Category và Review")
    void testCategoryAndReviewModel() {
        Category category = new Category();
        category.setId(1);
        category.setName("Action");

        Review review = new Review();
        review.setRecommended(true);
        review.setComment("Hay");

        assertEquals(1, category.getId());
        assertEquals("Action", category.getName());
        assertTrue(review.isRecommended());
        assertEquals("Hay", review.getComment());
    }
}