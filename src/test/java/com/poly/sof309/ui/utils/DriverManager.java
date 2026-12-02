package com.poly.sof309.ui.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Quản lý WebDriver singleton-style cho toàn bộ test suite.
 * Hỗ trợ Headless khi chạy trên CI (GitHub Actions).
 */
public class DriverManager {
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public static void initDriver() {
        if (driver.get() == null) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            // Bật headless khi chạy trên CI hoặc khi set biến HEADLESS=true
            if (Boolean.parseBoolean(System.getenv("CI")) || Boolean.parseBoolean(System.getenv("HEADLESS"))) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--window-size=1920,1080");
            }
            options.addArguments("--disable-notifications");
            WebDriver d = new ChromeDriver(options);
            d.manage().timeouts().implicitlyWait(Duration.ofSeconds(0)); // dùng explicit wait
            d.manage().window().maximize();
            driver.set(d);
        }
    }

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
    }
}
