package com.steamclone.selenium;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class SteamCloneSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // Đường dẫn gốc của dự án khi chạy trên Tomcat
    private static final String BASE_URL = "http://localhost:8080/steam";

    // Tạo dữ liệu động theo thời gian để chạy lại nhiều lần không bị trùng UNIQUE trong SQL Server
    private final String suffix = String.valueOf(System.currentTimeMillis() % 100000);
    private final String testUsername = "auto_gamer_" + suffix;
    private final String testPassword = "123456";
    private final String testGameTitle = "Selenium Auto Game " + suffix;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        // Hỗ trợ chạy ngầm khi tích hợp CI/CD ở Y5 (-Dheadless=true)
        if ("true".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test(priority = 1, groups = {"smoke"}, description = "SE_01 - Tự động kiểm thử Đăng ký tài khoản mới")
    public void test01_RegisterNewUser() {
        driver.get(BASE_URL + "/auth?action=register");

        // Nếu trang /auth gộp chung tab Đăng nhập & Đăng ký, bấm chuyển sang tab Đăng ký (nếu có)
        try {
            WebElement registerTab = driver.findElement(By.xpath("//*[contains(text(),'Đăng ký') or contains(text(),'Register')]"));
            if (registerTab.isDisplayed() && registerTab.getTagName().matches("a|button|span|div")) {
                registerTab.click();
            }
        } catch (Exception ignored) {
        }

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        usernameInput.clear();
        usernameInput.sendKeys(testUsername);

        WebElement passwordInput = driver.findElement(By.name("password"));
        passwordInput.clear();
        passwordInput.sendKeys(testPassword);

        // Điền email và fullName nếu form đăng ký có các trường này
        try {
            driver.findElement(By.name("email")).sendKeys(testUsername + "@gmail.com");
            driver.findElement(By.name("fullName")).sendKeys("Auto Test User " + suffix);
        } catch (Exception ignored) {
        }

        driver.findElement(By.cssSelector("button[type='submit'], input[type='submit']")).click();

        // Xác nhận đăng ký thành công (chuyển về trang đăng nhập hoặc tự đăng nhập vào trang chủ)
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("auth"),
                ExpectedConditions.urlContains("home")
        ));
        Assert.assertFalse(driver.getPageSource().contains("đã tồn tại"), "Đăng ký thất bại do trùng tài khoản!");
    }

    @Test(priority = 2, groups = {"smoke"}, description = "SE_02 - Tự động kiểm thử Đăng nhập với tài khoản vừa tạo")
    public void test02_LoginSuccess() {
        driver.get(BASE_URL + "/auth");

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        usernameInput.clear();
        usernameInput.sendKeys(testUsername);

        WebElement passwordInput = driver.findElement(By.name("password"));
        passwordInput.clear();
        passwordInput.sendKeys(testPassword);

        driver.findElement(By.cssSelector("button[type='submit'], input[type='submit']")).click();

        wait.until(ExpectedConditions.urlContains("home"));
        Assert.assertTrue(driver.getPageSource().contains(testUsername),
                "Không tìm thấy tên người dùng trên thanh Header sau khi đăng nhập!");
    }

    @Test(priority = 3, groups = {"smoke"}, description = "SE_03 - CRUD (Create & Read): Admin thêm game mới và kiểm tra hiển thị")
    public void test03_AdminCreateAndReadGame() {
        // Đăng xuất tài khoản thường và đăng nhập bằng quyền ADMIN
        driver.get(BASE_URL + "/auth?action=logout");
        driver.get(BASE_URL + "/auth");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("123456");
        driver.findElement(By.cssSelector("button[type='submit'], input[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("home"));

        // Mở trang quản trị Admin
        driver.get(BASE_URL + "/admin");

        // CREATE: Nhập thông tin game mới vào form
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("title"))).sendKeys(testGameTitle);

        WebElement categorySelect = driver.findElement(By.name("categoryId"));
        new Select(categorySelect).selectByIndex(1);

        driver.findElement(By.name("price")).sendKeys("49.99");

        try {
            WebElement discountInput = driver.findElement(By.name("discount"));
            discountInput.clear();
            discountInput.sendKeys("10");
            driver.findElement(By.name("imageUrl")).sendKeys("https://placehold.co/600x400?text=Selenium");
            driver.findElement(By.name("description")).sendKeys("Game tạo tự động bởi Selenium WebDriver");
        } catch (Exception ignored) {
        }

        driver.findElement(By.cssSelector("form button[type='submit'], form input[type='submit']")).click();

        // READ: Kiểm tra game vừa thêm xuất hiện trong bảng danh sách quản lý Admin
        wait.until(ExpectedConditions.urlContains("admin"));
        Assert.assertTrue(driver.getPageSource().contains(testGameTitle),
                "Game mới tạo không hiển thị trong danh sách Admin (Create/Read thất bại)!");
    }

    @Test(priority = 4, groups = {"smoke"}, description = "SE_04 - CRUD (Delete): Admin xóa game vừa tạo khỏi hệ thống")
    public void test04_AdminDeleteGame() {
        driver.get(BASE_URL + "/admin");

        // Tìm đúng dòng <tr> chứa tên game vừa tạo ở Bước 3 và bấm nút Xóa
        WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//tr[contains(., '" + testGameTitle + "')]//a[contains(@href, 'delete')]")
        ));
        deleteBtn.click();

        // Xác nhận hộp thoại cảnh báo JavaScript confirm() nếu có
        try {
            Alert alert = driver.switchTo().alert();
            alert.accept();
        } catch (NoAlertPresentException ignored) {
        }

        // Kiểm tra game đã bị xóa khỏi danh sách trên trang Admin
        wait.until(ExpectedConditions.urlContains("admin"));
        Assert.assertFalse(driver.getPageSource().contains(testGameTitle),
                "Game vẫn còn tồn tại trên trang Admin sau khi thực hiện thao tác Xóa!");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}