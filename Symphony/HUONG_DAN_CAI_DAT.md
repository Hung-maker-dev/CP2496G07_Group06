# Hướng dẫn cài đặt và chạy Symphony IT Courses

Tài liệu này hướng dẫn từ lúc chuẩn bị máy đến khi chạy được dự án, kèm danh sách tài khoản mẫu và kịch bản thử hai quy trình chính.

---

## 1. Yêu cầu

| Thành phần                          | Phiên bản gợi ý                           | Ghi chú                                                    |
| ----------------------------------- | ----------------------------------------- | ---------------------------------------------------------- |
| JDK                                 | 21                                        | GlassFish 8 yêu cầu JDK 21                                 |
| GlassFish                           | 8.0                                       | Jakarta EE 11                                              |
| NetBeans                            | Bản có hỗ trợ GlassFish 8 / Jakarta EE 11 | Dự án Ant (không dùng Maven)                               |
| SQL Server                          | 2019 / 2022 (Developer hoặc Express)      | Bật TCP/IP, chế độ xác thực SQL Server and Windows         |
| SQL Server Management Studio (SSMS) | Mới nhất                                  | Để chạy file SQL                                           |
| Microsoft JDBC Driver               | `mssql-jdbc-12.x.jre11.jar`               | Tải từ trang Microsoft, bỏ vào thư mục `lib` của GlassFish |

Cổng mặc định: ứng dụng **8080**, trang quản trị GlassFish **4848**, SQL Server **1433**.

---

## 2. Bước 1: Tạo cơ sở dữ liệu

1. Mở SSMS, kết nối vào SQL Server.
2. Mở file `database/symphony_db.sql` và nhấn **Execute** (chạy cả file, **một lần duy nhất**).
3. File tự tạo database `cp2596g07_g06_symphony`, 40 bảng, index, ràng buộc và dữ liệu mẫu (hơn 1.400 dòng).
4. Kiểm tra: `SELECT COUNT(*) FROM AppUser;` phải ra 139.

Chạy lại từ đầu: xóa database rồi chạy lại file (`DROP DATABASE cp2596g07_g06_symphony;`, nếu báo đang dùng thì chạy `ALTER DATABASE cp2596g07_g06_symphony SET SINGLE_USER WITH ROLLBACK IMMEDIATE;` trước).

Chuẩn bị SQL Server nếu chưa kết nối được:

- Mở **SQL Server Configuration Manager** → _SQL Server Network Configuration_ → bật **TCP/IP**, cổng **1433**, khởi động lại dịch vụ SQL Server.
- Trong SSMS: chuột phải server → _Properties_ → _Security_ → chọn **SQL Server and Windows Authentication mode**, khởi động lại dịch vụ.
- Dùng tài khoản `sa` (đặt mật khẩu và Enable login) hoặc tạo login riêng có quyền `db_owner` trên database trên. Muốn dùng chức năng sao lưu / khôi phục thì login cần quyền tương ứng.

---

## 3. Bước 2: Cài driver JDBC cho GlassFish

1. Chép file `mssql-jdbc-12.x.jre11.jar` vào `<thư mục GlassFish>/glassfish/lib`.
2. Khởi động lại domain: `asadmin restart-domain` (hoặc dừng và chạy lại GlassFish trong NetBeans).

Nếu quên bước này, khi bấm _Ping_ ở bước 4 sẽ báo lỗi **"Class name is wrong or classpath is not set for ..."**.

---

## 4. Bước 3: Tạo dự án trong NetBeans theo guide

Làm đúng quy trình trong guide của nhóm:

1. **New Project** → _Java with Ant_ → _Java Enterprise_ → **Enterprise Application**.
2. Server: **GlassFish 8**, Jakarta EE **11**. Tích chọn tạo cả _EJB module_ và _Web application module_.
3. Đặt tên: dự án lớn `Symphony`, EJB module `Symphony-ejb`, web module `Symphony-war`.
4. Xóa các file mẫu NetBeans sinh ra nếu trùng (`index.xhtml` / `index.html` trong _Web Pages_, `persistence.xml` mặc định nếu có).

### 4.1 Chép mã nguồn vào module EJB (`Symphony-ejb`)

| Chép từ                                                                  | Vào                                                           |
| ------------------------------------------------------------------------ | ------------------------------------------------------------- |
| `Symphony-ejb/src/java/mypack/` (các package `ebeans`, `sbeans`, `util`) | _Source Packages_ của `Symphony-ejb`                          |
| `Symphony-ejb/src/conf/persistence.xml`                                  | _Configuration Files_ của `Symphony-ejb` (thư mục `META-INF`) |
| `Symphony-ejb/src/conf/glassfish-resources.xml`                          | Cùng chỗ, theo guide: `META-INF/glassfish-resources.xml`      |

Persistence unit tên **`SymphonyPU`**, dùng JNDI **`cp2596g07_g06_datasource`**. Không đổi các tên này (code tham chiếu trực tiếp).

### 4.2 Chép mã nguồn vào module Web (`Symphony-war`)

| Chép từ                                                                                                                                                    | Vào                                  |
| ---------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------ |
| `Symphony-war/src/java/mypack/` (các package `mbeans`, `filter`, `servlet`, `util`)                                                                        | _Source Packages_ của `Symphony-war` |
| Toàn bộ nội dung `Symphony-war/web/` (gồm `WEB-INF/web.xml`, `resources`, `template.xhtml`, các thư mục `admin`, `advisor`, `faculty`, `student`, `staff`) | _Web Pages_ của `Symphony-war`       |

Package `util` của war chỉ có `AuditService`, `EntityLookup`, `AnalyticsService`... đã nằm sẵn trong bộ chép; nếu NetBeans báo trùng lớp giữa hai module thì giữ một bản.

### 4.3 Cho module Web thấy module EJB

_Chuột phải `Symphony-war`_ → _Properties_ → _Libraries_ → _Add Project..._ → chọn `Symphony-ejb`. (NetBeans thường đã tự thêm; kiểm tra lại cho chắc.)

Đặt _Java Platform_ của cả ba dự án là **JDK 21**.

---

## 5. Bước 4: Tạo JDBC resource trên GlassFish

1. Mở `Symphony-ejb/src/conf/glassfish-resources.xml`, sửa:
   - `User` và `Password` thành tài khoản SQL Server của bạn (mặc định `sa` / `CHANGE_ME`);
   - `serverName`, `portNumber` nếu SQL Server không ở `localhost:1433`.
2. Chạy GlassFish (NetBeans: tab _Services_ → _Servers_ → GlassFish 8 → _Start_).
3. Mở trang quản trị **http://localhost:4848**.
4. _Resources_ → _Add Resources..._ → chọn file `glassfish-resources.xml` → _OK_.
5. Kiểm tra:
   - _Resources → JDBC → JDBC Resources_: có `cp2596g07_g06_datasource`.
   - _Resources → JDBC → JDBC Connection Pools_ → `cp2596g07_g06_connection_pool` → **Ping**. Phải hiện **Ping Succeeded**.

Nếu Ping thất bại:

| Triệu chứng                                        | Cách xử lý                                                                                                        |
| -------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------- |
| `Class name is wrong or classpath is not set`      | Chưa cài driver (xem Bước 2), nhớ khởi động lại GlassFish                                                         |
| `Login failed for user`                            | Sai `User` / `Password` trong `glassfish-resources.xml` hoặc chưa bật chế độ xác thực SQL Server                  |
| `The TCP/IP connection to the host ... has failed` | Chưa bật TCP/IP / cổng 1433, hoặc firewall chặn                                                                   |
| Lỗi chứng chỉ SSL                                  | File đã có `encrypt=true` và `trustServerCertificate=true`; kiểm tra các thuộc tính trong _Additional Properties_ |
| `Cannot open database`                             | Chưa chạy `symphony_db.sql` hoặc sai tên database (`databaseName`)                                                |

Sửa thuộc tính trên giao diện: _JDBC Connection Pools → pool → Additional Properties_.

---

## 6. Bước 5: Build và chạy

1. Chuột phải dự án **`Symphony`** (Enterprise Application) → **Clean and Build**.
2. Chuột phải → **Run**. NetBeans triển khai lên GlassFish và mở trình duyệt.
3. Địa chỉ ứng dụng: **http://localhost:8080/Symphony-war/** (context path là tên web module; xem tab _Services → GlassFish → Applications_ nếu khác).

### Thiết lập tùy chọn

- **Thư mục lưu tệp tải lên** (tài liệu, bài tập): mặc định là thư mục tạm của hệ điều hành. Đặt thư mục cố định bằng JVM option của GlassFish: _Configurations → server-config → JVM Settings → JVM Options → Add_: `-Dsymphony.upload.dir=D:/symphony-uploads` (dùng dấu gạch chéo `/`), rồi khởi động lại GlassFish.
- **Thư mục sao lưu** (UC10.2): vào trang _Tham số hệ thống_ (Admin), thêm tham số `BackupDir` (ví dụ `D:\SymphonyBackup`). Thư mục phải tồn tại và tài khoản chạy dịch vụ SQL Server phải có quyền ghi.
- **Triển khai không qua NetBeans**: lấy file `.ear` trong thư mục `dist` của dự án `Symphony` rồi `asadmin deploy Symphony.ear`.

---

## 7. Tài khoản mẫu

**Mật khẩu của mọi tài khoản mẫu: `Symphony@123`**

Đăng nhập tại `/login.xhtml`. Quy ước email: `<vai trò><số>@symphony.edu.vn`, số là mã người dùng.

| Vai trò | Số lượng | Email                      | Ví dụ tên                                         |
| ------- | -------- | -------------------------- | ------------------------------------------------- |
| Admin   | 2        | `admin1` … `admin2`        | admin1: Huỳnh Ngọc Hân; admin2: Lê Gia Duy        |
| Advisor | 5        | `advisor3` … `advisor7`    | advisor3: Phạm Gia Chi; advisor4: Trần Minh Khoa  |
| Faculty | 12       | `faculty8` … `faculty19`   | faculty8: Đặng Ngọc Quân; faculty9: Bùi Hoàng Nam |
| Student | 120      | `student20` … `student139` | student20: Bùi Minh An; student26: Huỳnh Gia Hân  |

Mỗi email đầy đủ có dạng `admin1@symphony.edu.vn`.

Quy ước dữ liệu mẫu:

- 5 chi nhánh: Cần Thơ, Vĩnh Long, Long Xuyên, Sóc Trăng, Cà Mau; 12 môn học; 12 lớp `C01` … `C12` (mỗi lớp một môn, cấp độ Basic, đang mở đăng ký, khai giảng 11/01/2027).
- Giảng viên `faculty{7+k}` dạy môn thứ `k` và phụ trách lớp `C0k` (ví dụ `faculty8` dạy Java SE, lớp `C01`; `faculty14` dạy lớp `C07`).
- Mỗi môn có kỳ thi đầu vào Online (thi thích ứng) và ngân hàng 8 câu hỏi.
- Sinh viên mã `k` (email `student{19+k}`) có đơn thi đã được chấp nhận. Đơn 1-100 có kết quả mẫu đã công bố (điểm từ 40, ≥ 65 đề xuất Advanced, còn lại Basic). Đơn 101-120 (sinh viên `student120` … `student139`) chưa thi, dùng để thử thi thích ứng.
- Lớp mẫu đều là Basic, nên sinh viên được đề xuất **Basic** mới thấy lớp để ghi danh. Ví dụ sinh viên được đề xuất Basic: `student26`, `student30`, `student31`, `student32`.
- Mẫu có 120 buổi học (10 buổi mỗi lớp, mỗi tuần một buổi từ ngày khai giảng).

Chức năng nằm ở mục nào: sau khi đăng nhập, **menu bên trái** chỉ hiện chức năng của đúng vai trò.

---

## 8. Kịch bản thử nhanh

### 8.1 Thi thích ứng (nhanh nhất)

1. Đăng nhập `student120@symphony.edu.vn`.
2. Menu **Bài thi trực tuyến** → _Bắt đầu thi_. Câu đầu có độ khó trung bình; trả lời đúng thì câu sau khó hơn, sai thì dễ hơn. Bài dừng khi đủ điều kiện (4 đến 8 câu theo cấu hình mẫu).
3. Đăng nhập `faculty8@symphony.edu.vn` → **Giám sát thi** để xem thí sinh đã nộp, **Xem lại bài làm** để xem từng câu và θ.

Nếu kỳ thi báo ngoài thời gian đăng ký, kéo dài thời gian trong SSMS:

```sql
UPDATE Exam SET RegistrationStart = DATEADD(DAY, -1, GETDATE()), RegistrationEnd = DATEADD(DAY, 60, GETDATE());
```

### 8.2 Quy trình thi đầy đủ

1. `advisor3` → **Kỳ thi**: tạo kỳ thi (chọn loại bài thi, đề, hình thức, thời gian đăng ký), gắn lớp, **Mở đăng ký**. Với kỳ thi Offline: thêm **Phiên thi** (phòng, giám thị) trước.
2. Một sinh viên chưa có đơn → **Đăng ký thi** → nộp đơn → nộp lệ phí.
3. `advisor3` → **Xác nhận thanh toán** → **Đơn đăng ký thi** → _Chấp nhận_ (cấp số báo danh).
4. Sinh viên → **Bài thi trực tuyến** (Online) hoặc `advisor3` → **Xếp chỗ và điểm danh thi** (Offline), sau đó **Nhập kết quả thi** (có thể nhập từ Excel/CSV).
5. `advisor3` → **Kỳ thi** → đóng đăng ký → **Công bố kết quả**. Sinh viên thấy kết quả và có thể **Yêu cầu phúc khảo**; Advisor xử lý ở mục **Phúc khảo**.

### 8.3 Quy trình khóa học

1. Đăng nhập một sinh viên được đề xuất Basic (ví dụ `student26`) → **Ghi danh** → chọn lớp → _Đăng ký_. Sinh viên sẽ ở trạng thái giữ chỗ.
2. Sinh viên → **Thanh toán học phí** → gửi thanh toán. `advisor3` → **Xác nhận thanh toán** → _Xác nhận_. Ghi danh chuyển thành _Enrolled_ và có biên lai.
3. `admin1` → **Thời khóa biểu** xem hoặc điều chỉnh lịch lớp (đã có sẵn 10 buổi).
4. Để thử điểm danh, đẩy các buổi học của lớp về quá khứ (chỉ điểm danh được buổi đã diễn ra), ví dụ lớp `C07`:

```sql
UPDATE ClassSession SET SessionDate = DATEADD(DAY, -60, SessionDate) WHERE ClassID = 7;
```

Rồi đăng nhập giảng viên của lớp (`faculty14` cho `C07`) → **Điểm danh**, **Tài liệu** (chọn tệp từ máy để tải lên), **Bài tập**. Sinh viên → **Bài tập** để nộp bài bằng tệp từ máy. 5. Thi cuối khóa: tạo kỳ thi loại **Final** cho môn đó, cho sinh viên đăng ký, nhập điểm (Faculty), rồi Faculty viết **Nhận xét cuối khóa**, sinh viên **Đánh giá khóa học**, `admin1` → **Chứng chỉ** → _Cấp chứng chỉ_. 6. Bất kỳ ai (kể cả khách) vào **/verify.xhtml** nhập mã chứng chỉ để xác minh.

Nếu hệ thống báo "quá hạn đăng ký lớp" (do ngày hiện tại đã quá ngày khai giảng mẫu), dời ngày lớp:

```sql
DECLARE @shift INT = DATEDIFF(DAY, '2027-01-11', DATEADD(DAY, 60, CAST(GETDATE() AS DATE)));
UPDATE Class SET StartDate = DATEADD(DAY, @shift, StartDate), EndDate = DATEADD(DAY, @shift, EndDate);
UPDATE ClassSession SET SessionDate = DATEADD(DAY, @shift, SessionDate);
```

(Hoặc đăng nhập `admin1` → **Lớp học** và **Thời khóa biểu** để sửa ngày bằng giao diện.)

---

## 9. Xử lý sự cố thường gặp

| Triệu chứng                                                    | Nguyên nhân và cách xử lý                                                                               |
| -------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| Trang trắng hoặc lỗi 404                                       | Sai context path; xem địa chỉ đúng ở _Applications_ trong trang quản trị GlassFish                      |
| `Persistence unit SymphonyPU` không tìm thấy                   | `persistence.xml` chưa nằm trong `META-INF` của module EJB                                              |
| `NameNotFoundException: cp2596g07_g06_datasource`              | Chưa add `glassfish-resources.xml` ở Bước 4, hoặc pool Ping thất bại                                    |
| Báo lỗi biên dịch `package mypack.ebeans does not exist` ở war | Chưa thêm `Symphony-ejb` vào Libraries của `Symphony-war`                                               |
| Đăng nhập báo sai mật khẩu                                     | Dùng đúng `Symphony@123`; tài khoản sai quá 5 lần bị khóa 10 phút, khởi động lại ứng dụng để xóa bộ đếm |
| Tải tệp báo lỗi                                                | Tệp tối đa 10 MB và chỉ nhận các định dạng được liệt kê trên trang; kiểm tra quyền ghi thư mục tải lên  |
| Không thấy mã QR                                               | Mã QR lấy từ `api.qrserver.com`, cần có Internet                                                        |
| Mã xác nhận email / quên mật khẩu không thấy mail              | Chưa có máy chủ mail; xem cột `VerifyCode` / `ResetToken` trong bảng `AppUser`                          |
| Thay đổi dữ liệu mẫu bị lỗi khóa ngoại                         | Xóa bản ghi cha khi còn bản ghi con bị chặn có chủ đích; xử lý bản ghi con trước                        |

Nếu gặp lỗi biên dịch hoặc lỗi chạy khác, sao chép nguyên văn thông báo (và dòng `Caused by` cuối cùng trong `server.log` của GlassFish) để xử lý.
