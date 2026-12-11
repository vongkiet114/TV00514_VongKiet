package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import com.demo.repository.DataStore;
import com.demo.selenium.pages.BookPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LibraryMiniSeleniumTest {

    private static final int TEST_PORT = 8081;
    private static final String BASE_URL = "http://localhost:" + TEST_PORT;
    private static final String DYNAMIC_BOOK_CODE = "BK-" + String.valueOf(System.currentTimeMillis()).substring(7);
    private static Tomcat tomcat;
    private static WebDriver driver;
    private static ExtentReports extent;

    private LoginPage loginPage;
    private RegisterPage registerPage;
    private BookPage bookPage;

    @BeforeAll
    static void setUpAll() throws Exception {
        DataStore.getInstance().reset();
        tomcat = AppServer.createAndStart(TEST_PORT);

        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);

        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (System.getenv("CI") != null || Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        if (System.getenv("CI") == null && !Boolean.getBoolean("headless")) {
            driver.manage().window().maximize();
        }
    }

    @BeforeEach
    void setUp() {
        loginPage = new LoginPage(driver);
        registerPage = new RegisterPage(driver);
        bookPage = new BookPage(driver);
    }

    @AfterAll
    static void tearDownAll() {
        if (driver != null) {
            driver.quit();
        }
        if (extent != null) {
            extent.flush();
        }
        if (tomcat != null) {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (Exception ignored) {
            }
        }
    }

    private String takeScreenshot(String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            Files.copy(src.toPath(), dir.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
            return "../screenshots/" + name + ".png";
        } catch (Exception ignored) {
            return null;
        }
    }

    private void attachScreenshot(ExtentTest test, String name) {
        String path = takeScreenshot(name);
        if (path != null) {
            test.addScreenCaptureFromPath(path);
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC_SE_01: Dang ky tai khoan moi thanh cong")
    void testRegisterSuccess() {
        ExtentTest test = extent.createTest("TC_SE_01: Dang ky thanh cong");
        String user = "sv_" + (System.currentTimeMillis() % 100000);
        registerPage.open(BASE_URL);
        registerPage.register(user, user + "@fpt.edu.vn", "Pass123", "Pass123");

        attachScreenshot(test, "TC_SE_01_register_success");
        assertFalse(loginPage.getSuccessMessage().isEmpty(), "Phai hien thi thong bao dang ky thanh cong");
        test.pass("Dang ky thanh cong");
    }

    @Test
    @Order(2)
    @DisplayName("TC_SE_02: Dang ky that bai khi xac nhan mat khau khong khop")
    void testRegisterPasswordMismatch() {
        ExtentTest test = extent.createTest("TC_SE_02: Dang ky sai xac nhan mat khau");
        registerPage.open(BASE_URL);
        registerPage.register("user_fail", "fail@fpt.edu.vn", "Pass123", "Khac123");

        attachScreenshot(test, "TC_SE_02_register_fail");
        assertFalse(registerPage.getErrorMessage().isEmpty(), "Phai hien thi thong bao loi");
        test.pass("Chan dang ky khi confirmPassword khong khop");
    }

    @Test
    @Order(3)
    @DisplayName("TC_SE_04: Dang nhap that bai khi sai mat khau")
    void testLoginWrongPassword() {
        ExtentTest test = extent.createTest("TC_SE_04: Dang nhap sai mat khau");
        loginPage.open(BASE_URL);
        loginPage.login("admin", "SaiPass123");

        attachScreenshot(test, "TC_SE_04_login_fail");
        assertTrue(loginPage.waitUrlContains("/login"));
        assertFalse(loginPage.getErrorMessage().isEmpty());
        test.pass("Hien thi loi khi sai mat khau");
    }

    @Test
    @Order(4)
    @DisplayName("TC_SE_03: Dang nhap thanh cong voi tai khoan admin")
    void testLoginSuccess() {
        ExtentTest test = extent.createTest("TC_SE_03: Dang nhap thanh cong");
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        assertTrue(loginPage.waitUrlContains("/books"));
        assertTrue(bookPage.isLoaded());
        assertTrue(bookPage.getWelcomeText().contains("admin"));
        attachScreenshot(test, "TC_SE_03_login_success");
        test.pass("Dang nhap thanh cong vao trang /books");
    }

    @Test
    @Order(5)
    @DisplayName("TC_SE_05: Them sach moi thanh cong tren /books")
    void testCreateBookSuccess() {
        ExtentTest test = extent.createTest("TC_SE_05: Them sach moi");
        bookPage.saveBook(DYNAMIC_BOOK_CODE, "Testing With AI", "20000", "5", "Software");

        attachScreenshot(test, "TC_SE_05_create_book");
        assertFalse(bookPage.getSuccessMessage().isEmpty());
        assertTrue(bookPage.getTableText().contains(DYNAMIC_BOOK_CODE));
        test.pass("Them sach moi " + DYNAMIC_BOOK_CODE + " thanh cong");
    }

    @Test
    @Order(6)
    @DisplayName("TC_SE_06: Them sach that bai khi gia <= 0")
    void testCreateBookInvalidPrice() {
        ExtentTest test = extent.createTest("TC_SE_06: Them sach gia <= 0");
        String invalidCode = "BK-" + String.valueOf(System.currentTimeMillis() + 1).substring(7);
        bookPage.saveBook(invalidCode, "Sach Gia Loi", "0", "5", "Software");

        attachScreenshot(test, "TC_SE_06_create_invalid_price");
        assertFalse(bookPage.getErrorMessage().isEmpty());
        test.pass("Chan them sach khi gia <= 0");
    }

    @Test
    @Order(7)
    @DisplayName("TC_SE_07: Tim kiem sach theo tu khoa tren /books")
    void testSearchBook() {
        ExtentTest test = extent.createTest("TC_SE_07: Tim kiem sach");
        bookPage.search("BK-001");

        attachScreenshot(test, "TC_SE_07_search_book");
        assertTrue(bookPage.getTableText().contains("BK-001"));
        test.pass("Tim kiem BK-001 thanh cong");
    }

    @Test
    @Order(8)
    @DisplayName("TC_SE_08: Cap nhat sach tren /books (BR-BOOK-04)")
    void testUpdateBook() {
        ExtentTest test = extent.createTest("TC_SE_08: Cap nhat sach (BR-BOOK-04)");
        bookPage.open(BASE_URL);
        bookPage.clickEditByCode(DYNAMIC_BOOK_CODE);
        bookPage.updateTitleAndSave("Testing With AI Updated");

        attachScreenshot(test, "TC_SE_08_update_book");
        String success = bookPage.getSuccessMessage();
        if (success.isEmpty()) {
            test.fail("Bug DEV: Cap nhat that bai - " + bookPage.getErrorMessage());
        } else {
            test.pass("Cap nhat thanh cong");
        }
        assertFalse(success.isEmpty(),
                "Theo BR-BOOK-04, bam Sua va Luu phai cap nhat thanh cong (thuc te: " + bookPage.getErrorMessage() + ")");
    }

    @Test
    @Order(9)
    @DisplayName("TC_SE_09: Xoa sach vua tao khoi danh sach")
    void testDeleteBook() {
        ExtentTest test = extent.createTest("TC_SE_09: Xoa sach");
        bookPage.open(BASE_URL);
        bookPage.clickDeleteByCode(DYNAMIC_BOOK_CODE);

        attachScreenshot(test, "TC_SE_09_delete_book");
        assertFalse(bookPage.getSuccessMessage().isEmpty());
        assertFalse(bookPage.getTableText().contains(DYNAMIC_BOOK_CODE));
        test.pass("Xoa sach " + DYNAMIC_BOOK_CODE + " thanh cong");
    }
}
