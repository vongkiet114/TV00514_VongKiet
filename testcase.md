# Danh sách Test Case — Library Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 14 | Service & Phân vùng/Giá trị biên (`AuthService`, `BookService`, `BorrowFeeService`) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 9 (4 `smoke`) | Servlet + Mockito (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet`) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 9 | E2E UI (`register.jsp`, `login.jsp`, `books.jsp`) + Screenshot + ExtentReport |
| **Tổng cộng** | **≥ 28** | **32** | Bám sát đặc tả chuẩn `BUSINESS_RULES.md` |

---

## 2. JUnit 5 Test Cases (`AuthService`, `BookService`, `BorrowFeeService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ | `username="admin", password="Admin123"` | Trả về đối tượng `User` có `role="ADMIN"`, `active=true` | Trả về `User` role `ADMIN`, `active=true` | Pass |
| TC_JU_02 | Đăng nhập thất bại trả về `null` khi rỗng hoặc sai mật khẩu | `("", "Admin123")`, `("admin", "")`, `("admin", "SaiPass")`, `("khongco", "Admin123")` | Trả về `null` (`BR-AUTH-01`) | Đều trả về `null` | Pass |
| TC_JU_03 | Đăng nhập tài khoản bị khóa ném ngoại lệ | `username="locked", password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | Pass |
| TC_JU_04 | Kiểm tra chính sách mật khẩu `isValidPassword` theo giá trị biên | `"Abc12"` (5), `"Abc123"` (6), `"Abc 123"` (khoảng trắng), `"abcdef"` (thiếu số), `"123456"` (thiếu chữ), chuỗi 32 & 33 ký tự | `6–32` ký tự có chữ + số, không space → `true`; còn lại → `false` (`BR-AUTH-02`) | Khớp 7/7 bộ giá trị biên | Pass |
| TC_JU_05 | Đăng ký tài khoản mới thành công | `username="user_01", email="u01@fpt.edu.vn", pass="Pass123", confirm="Pass123"` | Tạo `User` với `role="USER"`, `active=true` (`BR-AUTH-03`) | Tạo thành công `User` role `USER`, `active=true` | Pass |
| TC_JU_06 | Đăng ký thất bại khi vi phạm ràng buộc hoặc trùng username/email | `username="ab"` (<3), `email="sai-email"`, `confirm="Khac123"`, trùng `"admin"` / `"admin@library.local"` | Ném `IllegalArgumentException` (`BR-AUTH-03`) | Đều ném `IllegalArgumentException` | Pass |
| TC_JU_07 | Thêm sách mới thành công và chuẩn hóa mã viết hoa (biên `copies=0`) | `code="bk-009", title="Clean Architecture", price=25000, copies=0, category="Software"` | Tạo `Book` với `code="BK-009"`, `copies=0` (`BR-BOOK-02`) | Tạo thành công `BK-009`, `copies=0` | Pass |
| TC_JU_08 | Thêm sách thất bại khi vi phạm giá trị biên hoặc trùng mã sách | `code="AB"` (<3), `title="A"` (<2), `price=0`, `price=1000001`, `copies=-1`, `copies=1001`, `category="X"`, trùng `"BK-001"` | Ném `IllegalArgumentException` (`BR-BOOK-02`) | Khớp 8/8 ca vi phạm biên | Pass |
| TC_JU_09 | Cập nhật sách thành công và báo lỗi khi ID không tồn tại | `update(1, ...)` hợp lệ; `update(9999, ...)` không tồn tại | ID=1 cập nhật đúng thông tin; ID=9999 ném `IllegalArgumentException` | Cập nhật ID=1 thành công; ID=9999 ném `IllegalArgumentException` | Pass |
| TC_JU_10 | Tìm kiếm sách không phân biệt hoa/thường và xóa sách | `search("")`, `search("bk-001")`, `delete(1)` | `search("")` trả đủ 5 sách; `search("bk-001")` trả `BK-001`; `delete(1)` xóa thành công | Tìm kiếm & xóa hoạt động đúng | Pass |
| TC_JU_11 | Tính phí mượn ném ngoại lệ khi đầu vào ngoài biên | `dailyRate=0`, `dailyRate=1000001`, `days=0`, `days=366` | Ném `IllegalArgumentException` (`BR-FEE-01`) | Khớp 4/4 ca đầu vào lỗi | Pass |
| TC_JU_12 | Tính phí mượn giảm giá theo thời lượng (0%, 5%, 10%, 15%) | `rate=10000`, `days=6 / 7 / 14 / 30`, `memberCode=""` | `60000` (0%) / `66500` (5%) / `126000` (10%) / `255000` (15%) (`BR-FEE-02`) | Khớp 4/4 mức giảm theo ngày | Pass |
| TC_JU_13 | Tính phí mượn áp mã `STUDENT10` (trần 30k), `VIP20` (trần 80k) và mã sai | `(100000, 5, "STUDENT10")`, `(100000, 5, "VIP20")`, `(10000, 5, "INVALID")` | `470000` (giảm 30k), `420000` (giảm 80k), mã sai ném `IllegalArgumentException` (`BR-FEE-03`) | Đạt đúng `470000`, `420000` và ném lỗi khi mã sai | Pass |
| TC_JU_14 | Kiểm tra biên điều kiện `afterDuration >= 100_000` cho mã `STUDENT10` | `dailyRate=10000, days=10, memberCode="STUDENT10"` (`subtotal=100000`, `afterDuration=95000 < 100000`) | Theo `BR-FEE-03`: không đủ điều kiện `afterDuration >= 100000`, kết quả = `95000` | Trả về `85500` (do `BorrowFeeService` check `subtotal` thay vì `afterDuration`) | **Fail (Bug DEV)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward về `/WEB-INF/views/login.jsp` (`BR-AUTH-01`) | Forward đúng `login.jsp` | Pass |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | `session` có `currentUser` | Redirect về `/books` (`BR-AUTH-01`) | Redirect đúng `/books` | Pass |
| TC_NG_03 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập hợp lệ | `username="admin", password="Admin123"` | Lưu `currentUser` vào session và redirect `/books` | Lưu session & redirect `/books` | Pass |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai mật khẩu | `username="admin", password="WrongPass"` | Gán `error` và forward `/WEB-INF/views/login.jsp` | Gán `error` & forward `login.jsp` | Pass |
| TC_NG_05 | `smoke`, `regression` | `RegisterServlet.doPost` đăng ký hợp lệ | `user_ng1`, `ng1@fpt.edu.vn`, `Pass123`, `Pass123` | Gán `success` và forward `/WEB-INF/views/login.jsp` (`BR-AUTH-03`) | Gán `success` & forward `login.jsp` | Pass |
| TC_NG_06 | `regression` | `RegisterServlet.doPost` dữ liệu không hợp lệ | `username="ab"`, `email="sai"`, `pass="123"` | Gán `error`, giữ `username`/`email` và forward `/WEB-INF/views/register.jsp` | Gán `error` & forward `register.jsp` | Pass |
| TC_NG_07 | `regression` | `LogoutServlet.doGet` hủy phiên làm việc | `session != null` | Gọi `session.invalidate()` và redirect `/login` (`BR-AUTH-04`) | Hủy session & redirect `/login` | Pass |
| TC_NG_08 | `smoke`, `regression` | `BookServlet.doGet` khi chưa đăng nhập | `session == null` | Redirect về `/login`, không forward `books.jsp` (`BR-BOOK-01`) | Redirect đúng `/login` | Pass |
| TC_NG_09 | `regression` | `BookServlet.doPost` khi chưa đăng nhập (`BR-BOOK-01`) | `session == null`, `action="save"` | Theo `BR-BOOK-01`: redirect về `/login` và không tạo/sửa/xóa sách | Không gọi `sendRedirect("/login")` (do `doPost` thiếu `isAuthenticated`) | **Fail (Bug DEV)** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `books.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công | Mở `/register` → nhập `username` động (`sv_<timestamp>`), email, `Pass123`, `Pass123` → bấm `#btn-register` | Hiển thị trang đăng nhập kèm `#success-msg` | Hiển thị `#success-msg` thành công | Pass |
| TC_SE_02 | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Mở `/register` → nhập `confirmPassword` khác `password` → bấm `#btn-register` | Ở lại trang đăng ký và hiển thị `#error-msg` | Hiển thị `#error-msg` | Pass |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt | Mở `/login` → nhập `admin` / `Admin123` → bấm `#btn-login` | Chuyển hướng `/books`, hiển thị `#welcome-user` chứa `admin` | Chuyển `/books`, hiển thị `Xin chào, admin` | Pass |
| TC_SE_04 | Đăng nhập thất bại khi sai mật khẩu | Mở `/login` → nhập `admin` / `SaiPass123` → bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` | Ở lại `/login`, hiển thị `#error-msg` | Pass |
| TC_SE_05 | Thêm sách mới thành công trên `/books` | Đăng nhập → nhập mã động `BK-<6 số cuối timestamp>`, tên, giá `20000`, SL `5`, thể loại → bấm `#btn-save` | Hiển thị `#success-msg`, bảng `#book-table` có mã sách vừa tạo | Thêm thành công, bảng có mã mới | Pass |
| TC_SE_06 | Thêm sách thất bại khi giá <= 0 | Nhập mã mới hợp lệ nhưng `price="0"` → bấm `#btn-save` | Hiển thị `#error-msg`, không lưu bản ghi lỗi | Hiển thị `#error-msg` | Pass |
| TC_SE_07 | Tìm kiếm sách theo từ khóa trên `/books` | Nhập `BK-001` vào `#search-input` → bấm `#btn-search` | Bảng `#book-table` hiển thị sách `BK-001` | Hiển thị đúng dòng `BK-001` | Pass |
| TC_SE_08 | Cập nhật thông tin sách trên `/books` (`BR-BOOK-04`) | Bấm `#btn-edit-{id}` của sách vừa tạo → đổi `#title` → bấm `#btn-save` | Theo `BR-BOOK-04`: cập nhật đúng bản ghi có `id` đó và hiển thị `#success-msg` | Báo lỗi `"Mã sách đã tồn tại"` (do `books.jsp` đặt `name="bookId"` nhưng `BookServlet` đọc `id`) | **Fail (Bug DEV)** |
| TC_SE_09 | Xóa sách khỏi danh sách trên `/books` | Bấm `#btn-delete-{id}` của sách vừa tạo | Hiển thị `#success-msg` và sách biến mất khỏi `#book-table` | Xóa thành công khỏi bảng | Pass |
