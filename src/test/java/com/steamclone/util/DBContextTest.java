package com.steamclone.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.quality.Strictness;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class DBContextTest {

    @Test
    @DisplayName("TC_UTIL_01 - Kết nối SQL Server thành công với cấu hình hợp lệ")
    void testGetConnectionSuccess() throws Exception {
        Connection mockConn = mock(Connection.class);
        when(mockConn.isClosed()).thenReturn(false);

        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class, withSettings().strictness(Strictness.LENIENT))) {
            mockedDriver.when(() -> DriverManager.getConnection(anyString())).thenReturn(mockConn);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString())).thenReturn(mockConn);

            Connection conn = DBContext.getConnection();
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @Test
    @DisplayName("TC_UTIL_02 - Xử lý ngoại lệ khi sai mật khẩu hoặc tên tài khoản SQL")
    void testGetConnectionWrongPassword() {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class, withSettings().strictness(Strictness.LENIENT))) {
            SQLException ex = new SQLException("Login failed for user 'sa'");
            mockedDriver.when(() -> DriverManager.getConnection(anyString())).thenThrow(ex);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString())).thenThrow(ex);

            assertNull(DBContext.getConnection());
        }
    }

    @Test
    @DisplayName("TC_UTIL_03 - Xử lý ngoại lệ khi sai tên Database hoặc chưa tạo DB")
    void testGetConnectionDatabaseNotFound() {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class, withSettings().strictness(Strictness.LENIENT))) {
            SQLException ex = new SQLException("Cannot open database \"steam_khong_ton_tai\"");
            mockedDriver.when(() -> DriverManager.getConnection(anyString())).thenThrow(ex);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString())).thenThrow(ex);

            assertNull(DBContext.getConnection());
        }
    }

    @Test
    @DisplayName("TC_UTIL_04 - Xử lý khi cổng TCP/IP 1433 chưa được bật hoặc SQL Server tắt")
    void testGetConnectionPortClosed() {
        try (MockedStatic<DriverManager> mockedDriver = mockStatic(DriverManager.class, withSettings().strictness(Strictness.LENIENT))) {
            SQLException ex = new SQLException("The TCP/IP connection to the host localhost, port 1433 has failed.");
            mockedDriver.when(() -> DriverManager.getConnection(anyString())).thenThrow(ex);
            mockedDriver.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString())).thenThrow(ex);

            assertNull(DBContext.getConnection());
        }
    }

    @Test
    @DisplayName("TC_UTIL_05 - Kiểm tra nạp Driver JDBC SQL Server")
    void testLoadJdbcDriver() {
        assertDoesNotThrow(() -> Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver"));
    }
}