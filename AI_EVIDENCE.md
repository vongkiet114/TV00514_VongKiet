# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

- **Sinh viên thực hiện:** Vòng Kiệt (`TV00514` – Lớp `SD21307`)
- **Đề tài kiểm thử:** Library Mini (Servlet – JSP + Embedded Tomcat + CSV)

---

## Phần 1: Test Plan Ngắn gọn (Y2)

- **Mục tiêu:** Kiểm chứng tính đúng đắn của ứng dụng **Library Mini** đối chiếu 100% theo đặc tả `BUSINESS_RULES.md` (tuyệt đối không sửa `src/main/`), phát hiện và báo cáo trung thực các lỗi nghiệp vụ/bảo mật/giao diện.
- **Phạm vi kiểm thử:**
  - **Tầng Service (JUnit 5):** `AuthService`, `BookService`, `BorrowFeeService` (14 TC — 39 lần chạy gồm `@ParameterizedTest`).
  - **Tầng Servlet (TestNG + Mockito):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet` (9 TC, trong đó có 4 TC thuộc group `smoke`).
  - **Tầng Giao diện E2E (Selenium POM):** `register.jsp`, `login.jsp`, `books.jsp` (9 TC phủ đủ Đăng ký, Đăng nhập, Thêm/Sửa/Xóa/Tìm kiếm sách).
- **Công cụ & Môi trường:** Java 17, Apache Maven 3.9+, Embedded Tomcat 10.1, JUnit 5, TestNG 7.10, Mockito 5, Selenium WebDriver 4 (Chrome / `--headless=new`), ExtentReports 5, GitHub Actions (`ubuntu-latest`).
- **Chiến lược dữ liệu test:**
  - Gọi `DataStore.getInstance().reset()` trong `@BeforeEach` / `@BeforeMethod` để mỗi ca test độc lập hoàn toàn.
  - Dữ liệu Selenium dùng giá trị động gắn timestamp (`sv_<5 số cuối>`, `BK-<6 số cuối>` khớp `^[A-Z0-9-]{3,15}$`) để chạy lặp lại nhiều lần không lỗi trùng dữ liệu trên RAM.
- **Tiêu chí Pass / Fail:**
  - Đạt $\ge 28$ Test Cases (thực hiện **32 TC**), nhóm `smoke` Pass 100% (4/4), xuất đầy đủ Surefire Report, TestNG `emailable-report.html`, `extent-report.html` và 9 ảnh chụp màn hình trong `screenshots/`.
  - Các ca test Fail do hành vi `src/main/` sai lệch `BUSINESS_RULES.md` được ghi nhận trung thực là **Fail (Bug DEV)**.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > *"Nạp file BUSINESS_RULES.md của dự án Library Mini làm nguồn chân lý duy nhất. Áp dụng Phân vùng tương đương, Phân tích giá trị biên (BVA) và Negative Test để thiết kế tối thiểu 28 Test Cases chia rõ 3 phần: JUnit 5 (Service), TestNG (Servlet + group smoke), Selenium POM (UI)."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh ra 32 Test Cases bao phủ đầy đủ các biên (`password` 5/6/32/33 ký tự, `price` 0/1.000.000/1.000.001, `copies` -1/0/1000/1001, `days` 6/7/14/30).
  - Sinh viên đối chiếu kỹ mục `BR-FEE-03`, `BR-BOOK-01`, `BR-BOOK-04` và bổ sung thêm 3 ca biên trọng điểm (`TC_JU_14`, `TC_NG_09`, `TC_SE_08`) để kiểm tra các điểm dễ sai giữa đặc tả và code DEV.

### Giai đoạn 2: Sinh Page Object & Test Script (JUnit 5, TestNG, Selenium POM)
- **Prompt đã dùng:**
  > *"Viết code kiểm thử đơn giản, dễ hiểu chuẩn Slide SOF309 cho 3 profile Maven: (1) JUnit 5 cho AuthService, BookService, BorrowFeeService dùng @BeforeEach reset DataStore và @ParameterizedTest; (2) TestNG + Mockito mock HttpServletRequest/Response/Session/Dispatcher cho 4 Servlet với groups smoke/regression; (3) Selenium POM gồm BasePage, LoginPage, RegisterPage, BookPage và LibraryMiniSeleniumTest có ExtentReports và TakesScreenshot."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh khung code rõ ràng, tách biệt hoàn toàn locator trong `pages/` và kịch bản trong `tests/`.
  - Sinh viên chỉnh sửa thêm `@BeforeMethod(alwaysRun = true)` trong các class TestNG để không bị `NullPointerException` khi lọc chạy riêng `-Dgroups=smoke`, và dùng `test.addScreenCaptureFromPath(...)` để nhúng ảnh trực tiếp vào `target/extent-report.html`.

### Giai đoạn 3: Debug Stack Trace & Lỗi thực tế
- **Lỗi 1 (`java.lang.ClassNotFoundException: org.apache.jasper.servlet.JspServlet`):**
  - *Hiện tượng:* Khi chạy `mvn compile exec:java`, Tomcat khởi động nhưng mọi trang `.jsp` báo `Servlet [jsp] is currently unavailable`, làm Selenium timeout chờ `#username`.
  - *Phân tích cùng AI & Cách sửa:* Do `exec:java` dùng PluginClassLoader của Maven không thấy `tomcat-embed-jasper`. Thay vì sửa `src/main/`, sinh viên gọi trực tiếp `AppServer.createAndStart(8081)` ngay trong `@BeforeAll` của `LibraryMiniSeleniumTest` (và dừng ở `@AfterAll`) để chạy trong JVM của Surefire có đủ classpath JSP và chạy gọn bằng 1 lệnh duy nhất.
- **Lỗi 2 (`emailable-report.html` bị ghi đè trống sau khi chạy `-Pselenium`):**
  - *Hiện tượng:* Profile `selenium` khai báo cả `surefire-testng`, nên chạy sau sẽ ghi đè `emailable-report.html` còn 0 test.
  - *Cách sửa:* Chạy `mvn test -Ptestng` sau bước Selenium trong CI để luôn giữ bản `emailable-report.html` đầy đủ 9 ca `LibraryMiniSuite`.

### Giai đoạn 4: Sinh & Giải thích file YAML GitHub Actions (`.github/workflows/ci.yml`)
- **Prompt đã dùng:**
  > *"Viết file .github/workflows/ci.yml chạy tự động khi push/pull_request trên ubuntu-latest JDK 17: chạy riêng group smoke (bắt buộc xanh), chạy JUnit 5, chạy Selenium Headless Chrome (--headless=new), chạy TestNG full suite và upload target/surefire-reports/, target/extent-report.html, screenshots/ lên Artifacts với if: always()."*
- **Giải thích các cấu hình chính:**
  - `actions/setup-java@v4` cài JDK 17 (`temurin`) kèm `cache: maven` giúp tăng tốc tải thư viện.
  - Bước `mvn test -Ptestng -Dgroups=smoke` kiểm soát chất lượng cốt lõi (4/4 Pass).
  - Các bước JUnit/TestNG Full/Selenium dùng `continue-on-error: true` vì có 3 test case bắt đúng 3 bug thật trong `src/main/`, giúp pipeline vẫn chạy đủ hết các tầng và luôn upload trọn bộ bằng chứng bằng `actions/upload-artifact@v4` (`if: always()`).

### Giai đoạn 5: AI Code Review & Đối soát 3 Bug DEV phát hiện được
- **Quyết định tiếp thu sau AI Code Review:**
  - Dùng `PageLoadStrategy.EAGER` và `WebDriverWait` trong `BasePage` (không dùng `Thread.sleep`).
  - Dùng mã sách động `BK-<6 số cuối timestamp>` và tự khởi chạy/đóng `AppServer` trong `@BeforeAll`/`@AfterAll` để chạy ổn định trên cả local lẫn CI.
- **3 Bug thực tế phát hiện được so với `BUSINESS_RULES.md` (giữ nguyên `src/main/`):**
  1. **Bug 1 (`TC_JU_14` — `BorrowFeeService.java` dòng 31, 35 vs `BR-FEE-03`):** Code kiểm tra `subtotal >= 100_000` (và `200_000`) thay vì `afterDuration`. Với `dailyRate=10_000, days=10, memberCode="STUDENT10"`, `afterDuration = 95_000 < 100_000` nhưng hệ thống vẫn giảm thêm 10% còn `85_500`.
  2. **Bug 2 (`TC_NG_09` — `BookServlet.java` dòng 46 vs `BR-BOOK-01`):** `doPost` thiếu kiểm tra `isAuthenticated(req)`, cho phép request `POST /books` chưa đăng nhập vẫn thực hiện lưu/xóa sách thay vì redirect về `/login`.
  3. **Bug 3 (`TC_SE_08` — `books.jsp` dòng 52 vs `BookServlet.java` dòng 57 — `BR-BOOK-04`):** Form trong `books.jsp` đặt `<input type="hidden" id="book-id" name="bookId"/>` nhưng `BookServlet.doPost` lại đọc `req.getParameter("id")`, khiến chức năng Sửa trên UI luôn hiểu nhầm là Thêm mới và báo lỗi `"Mã sách đã tồn tại"`.
