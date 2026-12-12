# BÁO CÁO KIỂM THỬ PHẦN MỀM — UC05 THÊM THÚ CƯNG, UC06 SỬA THÚ CƯNG

**Dự án:** Spring PetClinic Testing

**Người thực hiện:** Nam Anh

**Bản báo cáo cá nhân để ghép vào báo cáo nhóm**

**Ngày lập:** 11/12/2026

**Mã nguồn ứng dụng:** commit `2a22575`; mã test trong workspace chưa commit tại thời điểm chạy.

<!-- NGAT_TRANG -->

## Mục lục

| Mục | Nội dung |
| --- | --- |
| 1 | Giới thiệu và kết quả tổng quan |
| 2.1.5 | Công cụ kiểm thử và kỹ thuật hộp trắng |
| 2.2.4–2.2.5 | Môi trường Selenium và cấu trúc test |
| 2.3.7–2.3.8 | Đặc tả UC05–UC06 và sơ đồ UML |
| 2.4.3 | Thiết kế và kết quả kiểm thử hộp đen |
| 2.5.3 | CFG, đường cơ sở và độ phủ hai hàm |
| 2.6.3, 2.6.6–2.6.7 | Sáu kịch bản Selenium và Page Object |
| 2.7.1, 2.7.3 | Kết quả theo chức năng và JaCoCo |
| Phụ lục A–D | Quy tắc SRS, 27 ca, truy vết, cách chạy lại |

<!-- NGAT_TRANG -->

## 1. Giới thiệu

### 1.1 Mục đích và phạm vi

Báo cáo ghi thiết kế, thực thi và kết quả kiểm thử cho hai chức năng thêm và sửa thú cưng. **Kết quả mong đợi lấy từ SRS UC05–UC06; hành vi khác SRS được ghi là không đạt, không đổi kỳ vọng để test đạt.** Phạm vi gồm 27 ca hộp đen trên MySQL, 14 test JUnit/Mockito (11 đường cơ sở và 3 ca bổ sung), 6 kịch bản Selenium và độ phủ JaCoCo của hai hàm được giao. Xóa thú, chuyển chủ và lịch khám không thuộc phạm vi.

### 1.2 Kết quả tổng quan

| Bộ kiểm thử | Tổng | Đạt | Không đạt | Mã ca không đạt |
| --- | ---: | ---: | ---: | --- |
| Hộp trắng JUnit/Mockito | 14 | 14 | 0 | — |
| Hộp đen UC05–UC06 | 27 | 18 | 9 | BB-05-07, 08, 16, 17; BB-06-05, 07, 08, 09, 10 |
| Selenium giao diện | 6 | 6 | 0 | — |
| **Tổng** | **47** | **38** | **9** | 9 ca hộp đen |

Chín ca không đạt được gom thành năm nhóm lỗi tạm BUG-NA01–05. JUnit hộp trắng đạt theo hành vi mã hiện tại, nên không phủ định các lỗi hộp đen so với SRS.

### 1.3 Môi trường và điều kiện chạy

| Thành phần | Cấu hình thực tế |
| --- | --- |
| Hệ điều hành | Linux x86_64, kernel `7.0.0-44-generic` |
| Java và ứng dụng | OpenJDK `21.0.13.1`, Spring Boot `4.2.0`, Maven Wrapper; mã nguồn nền `2a22575` và test chưa commit |
| Cơ sở dữ liệu hộp đen/Selenium | MySQL container của dự án, cổng máy `3307`, schema `petclinic`, profile ứng dụng `mysql` |
| Website | `http://localhost:8081` trong lượt chạy hộp đen và Selenium |
| Trình duyệt | Chrome/Chromium 154, Selenium Java `4.54.0` |
| Test hộp trắng | JUnit 5, Mockito, `@WebMvcTest`, MockMvc; không cần MySQL hoặc web đang chạy |
| Độ phủ | JaCoCo Maven plugin `0.8.16`; chạy sạch ngày 11/12/2026 |
| Dữ liệu đầu | Reset MySQL trước từng ca hộp đen; bộ 6 ca Selenium chạy một lượt từ dữ liệu mẫu sạch |

### 1.4 Quy ước

`FR-05-*` và `FR-06-*` là yêu cầu SRS; `BB-05-*`/`BB-06-*` là ca hộp đen; `WB-<tên hàm>-P<n>` là đường cơ sở; `AT-05-*`/`AT-06-*` là kịch bản Selenium; `BUG-NA*` là mã lỗi **tạm**, chờ Trung gộp mã nhóm. `D` là ngày chạy; `D-1` và `D+1` lần lượt là hôm qua và ngày mai. Tên `NamAnhPet_*` dùng cho ca hộp đen; Selenium tạo tên duy nhất từ tiền tố `NamAnh`, `ThieuNgay`, `NgayTuongLai`, `TruocSua`, `SauSua`.

## 2.1.5 Công cụ kiểm thử và kỹ thuật hộp trắng

JUnit 5 tổ chức ca và xác nhận kết quả; Mockito tạo nhánh ngoại lệ tại `saveAndFlush`; MockMvc gửi POST vào controller không cần khởi động website. Selenium WebDriver điều khiển Chrome qua các Page Object, dùng chờ tường minh và chụp ảnh khi lỗi. JaCoCo đo dòng, lệnh và nhánh bytecode đã thực thi trong lượt test.

CFG biểu diễn các điểm rẽ nhánh trong từng hàm. Theo quy ước nhóm, mỗi `if`, `else if` hoặc nhánh `catch` là một điểm quyết định, cả biểu thức `&&` được tính là **một** điểm; `V(G) = số điểm quyết định + 1`. Đối chiếu bằng `E - N + 2` với một nút kết thúc chung. Kiểm thử đường cơ sở chọn các đường độc lập tuyến tính; đường không khả thi được ghi rõ. Hai hàm được giao không chứa vòng lặp, nên không có kiểm thử vòng lặp trong phạm vi này. JaCoCo tách điều kiện ngắn mạch thành nhiều nhánh bytecode và không đếm `catch` theo cùng quy ước; không đồng nhất độ phức tạp JaCoCo với V(G) của nhóm.

## 2.2.4 Quy trình cấu hình Selenium WebDriver

Module `selenium-tests` dùng Selenium Java `4.54.0`, JUnit Jupiter `5.14.5` và ChromeDriver được Selenium Manager tìm cho Chrome hiện có. `BaseSeleniumTest` mở Chrome, tạo `WebDriverWait` 10 giây, đóng trình duyệt sau ca và chụp ảnh khi test thất bại. Tham số `-Dheadless=false` hiển thị Chrome; `-DbaseUrl=http://localhost:8081` chọn website. Page Object chỉ chứa thao tác/đọc giao diện, còn lớp test chứa xác nhận kết quả.

## 2.2.5 Cấu trúc thư mục kiểm thử của phần Nam Anh

| Vị trí | Vai trò |
| --- | --- |
| `src/test/java/.../owner/PetControllerWhiteBoxTests.java` | 8 test controller, gồm 6 đường cơ sở |
| `src/test/java/.../owner/PetValidatorWhiteBoxTests.java` | 6 test validator, gồm 5 đường cơ sở |
| `selenium-tests/src/test/java/.../selenium/common/BaseSeleniumTest.java` | Cấu hình trình duyệt và ảnh dùng chung |
| `selenium-tests/src/test/java/.../selenium/namanh/OwnerPetsPage.java`, `PetFormPage.java` | Page Object cho trang chủ nuôi và form thú |
| `selenium-tests/src/test/java/.../selenium/namanh/PetSeleniumTests.java` | 6 ca giao diện AT |
| `selenium-tests/src/test/java/.../selenium/namanh/Uc05PetBlackBoxTests.java`, `Uc06PetBlackBoxTests.java` | 27 ca hộp đen |
| `scripts/run-namanh-blackbox.sh` | Reset MySQL và chạy từng ca độc lập |
| `docs/namanh/` | SRS, bảng thiết kế, kết quả, ảnh và nhật ký nén |

## 2.3.7 Đặc tả UC05 — Thêm thú cưng

| Thuộc tính | Đặc tả |
| --- | --- |
| Tác nhân | Nhân viên phòng khám |
| Điều kiện trước | Chủ nuôi tồn tại; nhân viên đang ở trang chi tiết; có danh sách loại thú |
| Điều kiện sau khi đạt | Lưu đúng một thú thuộc chủ đã chọn; trang chủ hiển thị dữ liệu mới và thông báo |
| Điều kiện sau khi lỗi | Không thêm thú; form hiển thị lỗi trường hoặc trang 404 nếu mã chủ sai |
| Luồng chính | Mở form → nhập tên, ngày sinh, loại → kiểm tra → lưu → về trang chủ nuôi |
| Luồng thay thế | Tên sai/trùng, ngày sai, loại sai: ở form và không lưu; chủ không tồn tại: 404 |
| Quy tắc | Tên sau khi bỏ khoảng trắng dài 1–30 ký tự; không trùng trong cùng chủ nếu bỏ qua hoa/thường, có phân biệt dấu; ngày sinh không sau hôm nay |

| Mã yêu cầu | Nội dung rút gọn |
| --- | --- |
| FR-05-01 | Mở form thêm thú từ chủ nuôi hiện có |
| FR-05-02 | Tên, ngày sinh, loại bắt buộc; bỏ khoảng trắng tên, tối đa 30 ký tự |
| FR-05-03 | Từ chối tên trùng trong cùng chủ, không phân biệt hoa/thường nhưng phân biệt dấu |
| FR-05-04 | Từ chối ngày thiếu, sai định dạng hoặc sau hôm nay |
| FR-05-05 | Loại thú phải thuộc danh sách |
| FR-05-06 | Lưu đúng một thú và hiển thị thành công |
| FR-05-07 | Dữ liệu sai: báo lỗi theo trường, không lưu |
| FR-05-08 | Mã chủ nuôi sai: 404, không tạo thú |

**Hình 2.3.7a. Biểu đồ hoạt động UC05 — hai làn bơi Nhân viên/Hệ thống.**

![Sơ đồ 2.3.7a](report-diagrams/uc05-hoat-dong.png)

```plantuml
@startuml
|Staff|
start
:Select Add New Pet on owner page;
|System|
if (Owner exists?) then (Yes)
  :Show empty form and pet types;
else (No)
  :Show 404 error page;
  stop
endif
|Staff|
:Enter name, birth date and type; submit;
|System|
if (Valid fields and unique pet name?) then (Yes)
  :Attach pet to owner and save;
  if (Database constraint violation?) then (Yes)
    :Show name error on form;
    stop
  else (No)
    :Redirect to owner; show success;
    stop
  endif
else (No)
  :Show field errors on form;
  stop
endif
@enduml
```

**Hình 2.3.7b. Biểu đồ tuần tự UC05.**

![Sơ đồ 2.3.7b](report-diagrams/uc05-tuan-tu.png)

```plantuml
@startuml
actor "Staff" as Staff
participant ":Browser" as Browser
participant ":PetController" as Ctrl
participant ":OwnerRepository" as Repo
participant ":Database" as DB
Staff -> Browser: Select Add New Pet
activate Browser
Browser -> Ctrl: GET /owners/{ownerId}/pets/new
activate Ctrl
Ctrl -> Repo: findById(ownerId)
activate Repo
Repo -> DB: SELECT owner, pets
activate DB
DB --> Repo: Record / none
deactivate DB
Repo --> Ctrl: Owner / empty
deactivate Repo
alt Owner not found
  Ctrl --> Browser: 404 per SRS
else Owner found
  Ctrl --> Browser: Pet form
  deactivate Ctrl
  Staff -> Browser: Enter values and submit
  Browser -> Ctrl: POST /owners/{ownerId}/pets/new
  activate Ctrl
  Ctrl -> Ctrl: Validate name, date, type and duplicates
  alt Invalid input
    Ctrl --> Browser: Form + field errors
  else Valid input
    Ctrl -> Repo: saveAndFlush(owner + pet)
    activate Repo
    Repo -> DB: INSERT pet
    activate DB
    alt Constraint violation
      DB --> Repo: Exception
      Repo --> Ctrl: DataIntegrityViolationException
      Ctrl --> Browser: Form + name error (if recognized)
    else Save succeeds
      DB --> Repo: Saved
      Repo --> Ctrl: Updated owner
      Ctrl --> Browser: 302 /owners/{ownerId} + message
    end
    deactivate DB
    deactivate Repo
  end
end
deactivate Ctrl
deactivate Browser
@enduml
```

## 2.3.8 Đặc tả UC06 — Sửa thú cưng

| Thuộc tính | Đặc tả |
| --- | --- |
| Tác nhân | Nhân viên phòng khám |
| Điều kiện trước | Chủ và thú tồn tại; thú thuộc chủ trong URL |
| Điều kiện sau khi đạt | Cập nhật đúng thú, giữ chủ và mã thú; không thêm bản ghi mới |
| Điều kiện sau khi lỗi | Dữ liệu đã lưu không đổi; báo lỗi trường hoặc 404 |
| Luồng chính | Mở form có dữ liệu cũ → sửa hoặc giữ nguyên → kiểm tra → cập nhật → về chủ nuôi |
| Luồng thay thế | Tên trùng thú khác, trường sai: giữ form và không sửa; ID không hợp lệ/sai chủ: 404 |
| Quy tắc | Cùng quy tắc trường của UC05; được giữ tên của chính thú đang sửa |

| Mã yêu cầu | Nội dung rút gọn |
| --- | --- |
| FR-06-01 | Mở form sửa với giá trị cũ |
| FR-06-02 | Sửa tên/ngày/loại theo quy tắc bắt buộc và độ dài UC05 |
| FR-06-03 | Cho phép giữ tên cũ, từ chối tên thú khác cùng chủ |
| FR-06-04 | Cập nhật đúng thú, không thêm thú mới, báo thành công |
| FR-06-05 | Dữ liệu sai: không đổi dữ liệu đã lưu, báo lỗi |
| FR-06-06 | Chủ/thú sai hoặc sai quan hệ: 404, không sửa |

**Hình 2.3.8a. Biểu đồ hoạt động UC06 — hai làn bơi Nhân viên/Hệ thống.**

![Sơ đồ 2.3.8a](report-diagrams/uc06-hoat-dong.png)

```plantuml
@startuml
|Staff|
start
:Select Edit Pet;
|System|
if (Owner and pet exist and match?) then (Yes)
  :Show form with current values;
else (No)
  :Show 404 error page;
  stop
endif
|Staff|
:Edit or keep values; submit;
|System|
if (Valid fields and no other pet has name?) then (Yes)
  :Update selected pet and save;
  if (Database constraint violation?) then (Yes)
    :Show name error on form;
    stop
  else (No)
    :Redirect to owner; show success;
    stop
  endif
else (No)
  :Show field errors on form;
  stop
endif
@enduml
```

**Hình 2.3.8b. Biểu đồ tuần tự UC06.**

![Sơ đồ 2.3.8b](report-diagrams/uc06-tuan-tu.png)

```plantuml
@startuml
actor "Staff" as Staff
participant ":Browser" as Browser
participant ":PetController" as Ctrl
participant ":OwnerRepository" as Repo
participant ":Database" as DB
Staff -> Browser: Select Edit Pet
activate Browser
Browser -> Ctrl: GET /owners/{ownerId}/pets/{petId}/edit
activate Ctrl
Ctrl -> Repo: findById(ownerId), getPet(petId)
activate Repo
Repo -> DB: SELECT owner, pets
activate DB
DB --> Repo: Record / none
deactivate DB
Repo --> Ctrl: Owner and pet / not found
deactivate Repo
alt Missing or wrong owner
  Ctrl --> Browser: 404 per SRS
else Pet belongs to owner
  Ctrl --> Browser: Form with current values
  deactivate Ctrl
  Staff -> Browser: Edit and submit
  Browser -> Ctrl: POST /owners/{ownerId}/pets/{petId}/edit
  activate Ctrl
  Ctrl -> Ctrl: Validate fields, other pet names and date
  alt Invalid input
    Ctrl --> Browser: Form + field errors
  else Valid input
    Ctrl -> Repo: saveAndFlush(owner)
    activate Repo
    Repo -> DB: UPDATE pet
    activate DB
    alt Constraint violation
      DB --> Repo: Exception
      Repo --> Ctrl: DataIntegrityViolationException
      Ctrl --> Browser: Form + name error (if recognized)
    else Save succeeds
      DB --> Repo: Updated
      Repo --> Ctrl: Updated owner
      Ctrl --> Browser: 302 /owners/{ownerId} + message
    end
    deactivate DB
    deactivate Repo
  end
end
deactivate Ctrl
deactivate Browser
@enduml
```

**Lưu ý:** hai sơ đồ trên mô tả hành vi theo SRS. Các nhánh 404 và kiểm tra trường khi sửa chưa được phiên bản ứng dụng hiện tại đáp ứng đầy đủ; kết quả tương ứng nằm ở Mục 2.4.3 và phần lỗi.

### Yêu cầu phi chức năng liên quan để Trung đối chiếu tại mục 2.3.11

| Mã tham chiếu | Chủ đề | Trạng thái trong phần này |
| --- | --- | --- |
| NFR-01 | Đa ngôn ngữ | Ngoài phạm vi 27 ca UC05–UC06; chưa đánh giá |
| NFR-02 | Trang lỗi rõ ràng | Có kiểm tra 404/500 ở BB-05-16, BB-06-08–10; cần Trung chốt mã NFR chung |
| NFR-03 | Tương thích trình duyệt | Chỉ đã chạy Chrome 154; chưa kết luận cho trình duyệt khác |
| NFR-04 | An toàn dữ liệu đầu vào | Đã kiểm tra trường thiếu/sai định dạng, chưa kiểm tra đầy đủ XSS/SQL injection |

Các mã NFR ở đây là **tham chiếu theo mẫu báo cáo**, chưa phải yêu cầu phi chức năng đã được nhóm phê duyệt. Bốn quy tắc chức năng D1–D4 ở Phụ lục A là bản cơ sở đã được coi là thống nhất theo chỉ dẫn của người dùng; chúng không phải câu hỏi còn mở trong lượt báo cáo này. NFR toàn hệ thống thuộc phần Trung.

## 2.4.3 Thiết kế và thực thi kiểm thử hộp đen UC05–UC06

Phân vùng tương đương (PVTĐ) chia tên thành rỗng, khoảng trắng, hợp lệ, quá dài và trùng; ngày sinh thành thiếu, sai định dạng, `D-1`, `D`, `D+1`; loại thú thành hợp lệ, thiếu hoặc không thuộc danh sách. Phân tích giá trị biên (GTB) dùng 30/31 ký tự và ba mốc ngày. Bảng quyết định (BDT) kết hợp trạng thái chủ/thú, trường hợp lệ và trùng tên. [Bảng thiết kế gốc](03-blackbox-design.vi.md) giữ đầy đủ điều kiện đầu và bước chạy.

**Quy mô:** 17 ca UC05 và 10 ca UC06, tất cả được mã hóa trong hai lớp JUnit thuộc module `selenium-tests`; không có ca thủ công được cộng vào tổng 27. Bộ chạy đặt lại MySQL trước **từng** ca, khởi động web, dùng Selenium hoặc HTTP trực tiếp rồi kiểm tra dữ liệu qua SQL chỉ đọc. Ca gửi trường thiếu dùng HTTP để bỏ hẳn trường khỏi POST. Kết quả: UC05 đạt 13/17, UC06 đạt 5/10.

| Ca tiêu biểu | Kỹ thuật | Dữ liệu | Kỳ vọng theo SRS | Thực tế |
| --- | --- | --- | --- | --- |
| BB-05-04/05 | GTB tên | 30/31 ký tự `A` | 30 được lưu; 31 bị từ chối | Cả hai đạt |
| BB-05-07 | PVTĐ dấu | `Léo` cạnh `Leo` | Lưu hai thú khác tên | HTTP 500; không đạt |
| BB-05-08/17 | Chuẩn hóa tên | ` Leo ` / `  NamAnhTrim  ` | Bỏ khoảng trắng trước so sánh và lưu | Không chuẩn hóa; cả hai không đạt |
| BB-05-09/10 | GTB ngày | `D` / `D+1` | Hôm nay được lưu, ngày mai bị từ chối | Cả hai đạt |
| BB-06-01 | Luồng sửa hợp lệ | `Rosy` → `Rosa`, `dog` → `cat` | Đúng pet ID 3, không thêm thú | Đạt |
| BB-06-05/07 | Trường bắt buộc | POST bỏ ngày / loại | Báo lỗi, không xác nhận thành công | HTTP 302; không đạt |
| BB-05-16, BB-06-08–10 | ID và quan hệ | Chủ/thú không tồn tại hoặc sai chủ | HTTP 404 | HTTP 500; không đạt |

Toàn bộ 27 hàng kỳ vọng, thực tế và trạng thái nằm ở Phụ lục B. Chín ca không đạt được giữ nguyên theo SRS và gắn mã BUG-NA01–05.

## 2.5.3 Thiết kế kiểm thử hộp trắng hai hàm thú cưng

| Hàm | Quyết định theo nhóm | V(G) | Đường cơ sở | Đường không khả thi tiêu biểu |
| --- | ---: | ---: | ---: | --- |
| `PetController.processCreationForm` | 5: D1–D5 | 6 | P1–P6 | Báo lỗi tên rồi `hasErrors() == false`; vào `catch` sau khi đã trả form |
| `PetValidator.validate` | 4: D1–D4 | 5 | P1–P5 | Tên rỗng nhưng vẫn đánh giá nhánh `else if` độ dài; thú đã lưu đi vào nhánh `isNew()` đúng |

### 1. PetController.processCreationForm, V(G) = 6

| Nút | Dòng | Câu lệnh/điều kiện |
| --- | ---: | --- |
| B | 108 | Vào hàm |
| D1 | 111 | Tên có chữ, thú mới và trùng tên trong chủ? |
| S1, S2 | 112, 115 | Báo trùng tên; lấy ngày hiện tại |
| D2, S3 | 116–117 | Ngày sinh ở tương lai? Nếu đúng, báo lỗi ngày |
| D3, S4 | 120–121 | Có lỗi? Nếu đúng, trả form |
| S5, S6 | 125–126 | Gắn thú vào chủ; lưu và flush |
| D4 | 124–128 | Có `DataIntegrityViolationException` được bắt? |
| D5, S7 | 129–130 | Không phải lỗi tên trùng? Nếu đúng, ném lại ngoại lệ |
| S8, S9 | 132–133 | Báo trùng tên và trả form |
| S10, S11, X | 135–136 | Thông báo, chuyển trang, kết thúc |

**Hình 2.5.3a. CFG của `processCreationForm` (E = 22, N = 18, E − N + 2 = 6).** `D4` biểu diễn luồng thường/ngoại lệ của khối `try` theo quy ước nhóm.

![Sơ đồ 2.5.3a](report-diagrams/cfg-creation.png)

```plantuml
@startdot
digraph G {
  rankdir=TB; node [fontname="DejaVu Sans", shape=box, style=rounded];
  B [label="B: entry",shape=oval]; X [label="X: exit",shape=oval];
  D1 [label="D1: hasText(name) && isNew && duplicate?",shape=diamond];
  D2 [label="D2: birthDate != null && after today?",shape=diamond];
  D3 [label="D3: result.hasErrors()?",shape=diamond];
  D4 [label="D4: catch DataIntegrityViolationException?",shape=diamond];
  D5 [label="D5: not duplicate pet name?",shape=diamond];
  S1 [label="S1: rejectValue(name, duplicate)"];
  S2 [label="S2: currentDate = LocalDate.now()"];
  S3 [label="S3: rejectValue(birthDate)"];
  S4 [label="S4: return form"];
  S5 [label="S5: owner.addPet(pet)"];
  S6 [label="S6: owners.saveAndFlush(owner)"];
  S7 [label="S7: throw ex"];
  S8 [label="S8: rejectValue(name, duplicate)"];
  S9 [label="S9: return form"];
  S10 [label="S10: add flash message"];
  S11 [label="S11: redirect owner"];
  B -> D1; D1 -> S1 [label="T"]; D1 -> S2 [label="F"]; S1 -> S2;
  S2 -> D2; D2 -> S3 [label="T"]; D2 -> D3 [label="F"]; S3 -> D3;
  D3 -> S4 [label="T"]; D3 -> S5 [label="F"]; S4 -> X;
  S5 -> S6; S6 -> D4; D4 -> D5 [label="T"]; D4 -> S10 [label="F"];
  D5 -> S7 [label="T"]; D5 -> S8 [label="F"]; S7 -> X;
  S8 -> S9; S9 -> X; S10 -> S11; S11 -> X;
}
@enddot
```

| ID đường | Nhánh chính | Dữ liệu/kích thích | Kỳ vọng theo mã | Kết quả |
| --- | --- | --- | --- | --- |
| WB-processCreationForm-P1 | D1 F, D2 F, D3 F, D4 F | `Milo`, `D-1`, `cat` | Lưu và chuyển trang | Đạt |
| WB-processCreationForm-P2 | D1 T, D3 T | `leo` trùng `Leo` | Lỗi `name.duplicate` | Đạt |
| WB-processCreationForm-P3 | D2 T, D3 T | Ngày `D+1` | Lỗi ngày sinh | Đạt |
| WB-processCreationForm-P4 | D3 T | Thiếu loại, validator đã báo lỗi | Trả form, không lưu | Đạt |
| WB-processCreationForm-P5 | D4 T, D5 F | Mockito ném lỗi chứa `unique_owner_pet_name` | Báo trùng tên trên form | Đạt |
| WB-processCreationForm-P6 | D4 T, D5 T | Mockito ném lỗi toàn vẹn khác | Ném lại lỗi gốc | Đạt |

Các đường D1 T rồi D3 F, D2 T rồi D3 F và D3 T rồi vào `try` là không khả thi do lỗi đã ghi hoặc hàm đã trả về. Hai ca bổ sung kiểm tra tên trống và ngày sinh `null` tại các điều kiện ngắn mạch; cả hai đạt.

### 2. PetValidator.validate, V(G) = 5

| Nút | Dòng | Câu lệnh/điều kiện |
| --- | ---: | --- |
| B, S1, S2 | 39–41 | Vào hàm, ép kiểu `Pet`, lấy tên |
| D1, S3 | 43–44 | Tên rỗng/chỉ khoảng trắng? Báo `name.required` |
| D2, S4 | 46–47 | `else if` tên dài hơn 30? Báo `name.size` |
| D3, S5 | 51–52 | Thú mới và loại trống? Báo `type.required` |
| D4, S6, X | 56–59 | Ngày sinh trống? Báo `birthDate.required`; kết thúc |

**Hình 2.5.3b. CFG của `validate` (E = 15, N = 12, E − N + 2 = 5).**

![Sơ đồ 2.5.3b](report-diagrams/cfg-validate.png)

```plantuml
@startdot
digraph G {
  rankdir=TB; node [fontname="DejaVu Sans", shape=box, style=rounded];
  B [label="B: entry",shape=oval]; X [label="X: exit",shape=oval];
  S1 [label="S1: (Pet) obj"]; S2 [label="S2: name = pet.getName()"];
  D1 [label="D1: !hasText(name)?",shape=diamond];
  S3 [label="S3: rejectValue(name, required)"];
  D2 [label="D2: name.length() > 30?",shape=diamond];
  S4 [label="S4: rejectValue(name, size)"];
  D3 [label="D3: pet.isNew() && type == null?",shape=diamond];
  S5 [label="S5: rejectValue(type, required)"];
  D4 [label="D4: birthDate == null?",shape=diamond];
  S6 [label="S6: rejectValue(birthDate, required)"];
  B -> S1; S1 -> S2; S2 -> D1;
  D1 -> S3 [label="T"]; D1 -> D2 [label="F"]; S3 -> D3;
  D2 -> S4 [label="T"]; D2 -> D3 [label="F"]; S4 -> D3;
  D3 -> S5 [label="T"]; D3 -> D4 [label="F"]; S5 -> D4;
  D4 -> S6 [label="T"]; D4 -> X [label="F"]; S6 -> X;
}
@enddot
```

| ID đường | Nhánh chính | Dữ liệu | Kỳ vọng theo mã | Kết quả |
| --- | --- | --- | --- | --- |
| WB-validate-P1 | D1 F, D2 F, D3 F, D4 F | `Buddy`, `cat`, `D-1` | Không lỗi | Đạt |
| WB-validate-P2 | D1 T | Tên chỉ có khoảng trắng | `name.required` | Đạt |
| WB-validate-P3 | D2 T | Tên 31 ký tự | `name.size` | Đạt |
| WB-validate-P4 | D3 T | Thú mới thiếu loại | `type.required` | Đạt |
| WB-validate-P5 | D4 T | Thiếu ngày sinh | `birthDate.required` | Đạt |

`D1(T)` rồi vẫn đánh giá `D2` là không khả thi vì `else if`. Ca bổ sung `WB_validate_thuDaLuuThieuLoai` tạo thú có ID và loại `null`: validator **không** báo lỗi, qua đó ghi nhận nhánh ngắn mạch hiện tại và liên hệ BUG-NA04. Không diễn giải việc test này đạt thành việc SRS được đáp ứng.

### Tổng hợp hộp trắng và độ phủ của đúng hai hàm

| Hàm | Test đạt/tổng | Dòng | Nhánh | Lệnh | Độ phức tạp JaCoCo / V(G) nhóm |
| --- | ---: | ---: | ---: | ---: | ---: |
| `processCreationForm` | 8/8 (6 cơ sở + 2 bổ sung) | 17/17 | 13/14 | 67/67 | 8 / 6 |
| `validate` | 6/6 (5 cơ sở + 1 bổ sung) | 11/11 | 10/10 | 44/44 | 6 / 5 |

JaCoCo lấy từ `target/site/jacoco/jacoco.xml` sau `./mvnw clean verify -Dtest='PetControllerWhiteBoxTests,PetValidatorWhiteBoxTests'` ngày 11/12/2026. `processCreationForm` còn một nhánh của điều kiện `pet.isNew() == false` tại dòng 111. Endpoint thêm thú luôn tạo `Pet` mới và binder không nhận `id`, nên nhánh này không đi qua luồng HTTP `/pets/new`; không thêm ca gọi trực tiếp phi thực tế chỉ để đạt 100%. Độ phức tạp JaCoCo khác V(G) nhóm vì JaCoCo tách `&&` theo bytecode và xử lý ngoại lệ khác cách CFG khái quát.

## 2.6.3 Kịch bản Selenium: thêm và sửa thú cưng

Selenium mô phỏng thao tác trên trang chủ nuôi và form thú cưng. `OwnerPetsPage` chọn Add New Pet/Edit Pet và đọc danh sách thú; `PetFormPage` nhập tên, ngày, loại, gửi và đọc lỗi trường. `BaseSeleniumTest` chờ tường minh, đóng trình duyệt sau từng ca, lưu ảnh khi thất bại. Ca tạo dữ liệu dùng tên duy nhất nhờ `uniqueName(...)`, không dùng lại tên do ca trước tạo.

| Mã | Kịch bản | Xác nhận chính | Kết quả | Ảnh |
| --- | --- | --- | --- | --- |
| AT-05-01 | Thêm thú hợp lệ | Thông báo và tên/ngày/loại trên trang chủ | Đạt | [ảnh](screenshots/AT_05_01_success.png) |
| AT-05-02 | Thêm tên trùng `Leo` | Lỗi trường tên; danh sách thú không đổi | Đạt | [ảnh](screenshots/AT_05_02_error.png) |
| AT-05-03 | Thiếu ngày sinh | Lỗi trường ngày; danh sách không đổi | Đạt | [ảnh](screenshots/AT_05_03_error.png) |
| AT-05-04 | Ngày sinh ngày mai | Lỗi trường ngày; danh sách không đổi | Đạt | [ảnh](screenshots/AT_05_04_error.png) |
| AT-06-01 | Sửa thú hợp lệ | Tên/loại mới, mã thú không đổi, không thêm thú | Đạt | [thành công](screenshots/AT_06_01_success.png), [dữ liệu](screenshots/AT_06_01_data.png) |
| AT-06-02 | Sửa thành tên trùng `Leo` | Lỗi trường tên; dữ liệu trước đó không đổi | Đạt | [ảnh](screenshots/AT_06_02_error.png) |

### 2.6.6–2.6.7 Khung Page Object và mã kiểm thử giao diện

Sáu phương thức `AT_05_01`–`AT_05_04`, `AT_06_01`–`AT_06_02` nằm trong `PetSeleniumTests.java`. Khung `BaseSeleniumTest` đặt thư mục ảnh mặc định và cho phép thay bằng `-Dscreenshots.dir=...`. Các ca hộp đen dùng cùng Page Object khi thao tác giao diện, còn ca cần bỏ hẳn trường dùng HTTP. [Hướng dẫn chạy và chụp ảnh](06-selenium-huong-dan.vi.md) trình bày thao tác tái hiện. Lượt Selenium ngày 10/12/2026: **6 đạt, 0 không đạt** trên MySQL mẫu sạch.

## 2.7.1 Kết quả thực thi theo nhóm chức năng UC05–UC06

| Nhóm | Tổng | Đạt | Không đạt | Nhận xét |
| --- | ---: | ---: | ---: | --- |
| UC05 hộp đen | 17 | 13 | 4 | Lỗi khác dấu, chuẩn hóa tên, mã chủ sai |
| UC06 hộp đen | 10 | 5 | 5 | Lỗi trường thiếu, mã thú/chủ sai |
| Hai hàm hộp trắng | 14 | 14 | 0 | Theo hành vi mã hiện tại |
| Selenium UC05–UC06 | 6 | 6 | 0 | Sáu luồng giao diện được giao |
| **Cộng cá nhân** | **47** | **38** | **9** | Chưa phải số liệu cả nhóm |

### Đầu vào cho mục 2.7.2 của Trung

Bảng trên là số liệu **cá nhân**, không thay cho bảng toàn nhóm do Trung phụ trách. `./mvnw clean verify -Dtest='PetControllerWhiteBoxTests,PetValidatorWhiteBoxTests'` kết thúc thành công với 14/14 test. Bộ hộp đen chạy đủ 27 ca; script trả mã thoát khác 0 do 9 ca phát hiện sai khác SRS, không phải thiếu test. Selenium đã chạy một lượt 6/6 đạt. Không gộp lượt lỗi mã test ban đầu của BB-06-03 vào lỗi sản phẩm.

## 2.7.3 Độ phủ mã nguồn của hai hàm được giao

Lượt đo mới ngày 11/12/2026 chỉ chạy hai lớp `PetControllerWhiteBoxTests` và `PetValidatorWhiteBoxTests` sau `clean`, tránh cộng dữ liệu `jacoco.exec` cũ. Nguồn số liệu là `target/site/jacoco/jacoco.xml`; báo cáo HTML nằm ở `target/site/jacoco/index.html`.

| Phương thức | Dòng được phủ | Lệnh được phủ | Nhánh được phủ | Độ phức tạp JaCoCo | V(G) nhóm |
| --- | ---: | ---: | ---: | ---: | ---: |
| `PetController.processCreationForm` | 17/17 (100%) | 67/67 (100%) | 13/14 (92,9%) | 8 | 6 |
| `PetValidator.validate` | 11/11 (100%) | 44/44 (100%) | 10/10 (100%) | 6 | 5 |

Nhánh chưa phủ ở dòng 111 của `processCreationForm` là `pet.isNew() == false`. Đường POST thêm thú tạo đối tượng mới, và binder cho phép `name`, `birthDate`, `type` nhưng không cho `id`, nên nhánh này không đi qua kịch bản thêm thú thực tế. Các nhánh còn thiếu trước khi bổ sung đã được kiểm tra bằng ba ca tên trống, ngày sinh thiếu và thú đã có ID thiếu loại. Độ phủ 100% dòng/lệnh không chứng minh đáp ứng SRS: 9 ca hộp đen vẫn không đạt. V(G) nhóm tính điều kiện `&&` như một điểm quyết định và mô hình hóa `catch`; JaCoCo tính nhánh theo bytecode, vì vậy các con số khác nhau.

## Phần lỗi UC05–UC06 gửi Trung ghép vào mục 2.7.4

**Mức độ dưới đây là đề xuất của Nam Anh**, chưa phải mức độ cuối cùng của danh sách lỗi nhóm. Mỗi lỗi được tái hiện từ MySQL mẫu sạch. Lệnh `curl` dùng `D-1` dưới dạng `$(date -d yesterday +%F)` khi chạy trên Linux.

| Mã tạm | Tóm tắt | Mức độ đề xuất | Ca liên quan |
| --- | --- | --- | --- |
| BUG-NA01 | `Léo` bị MySQL coi trùng `Leo`, trả 500 | Cao | BB-05-07 |
| BUG-NA02 | Không bỏ khoảng trắng đầu/cuối tên | Trung bình | BB-05-08, 17 |
| BUG-NA03 | Chủ nuôi không tồn tại trả 500 thay 404 | Trung bình | BB-05-16, BB-06-10 |
| BUG-NA04 | Sửa thú thiếu ngày hoặc loại vẫn báo thành công | Cao | BB-06-05, 07 |
| BUG-NA05 | Thú không tồn tại hoặc sai chủ trả 500 thay 404 | Trung bình | BB-06-08, 09 |

### BUG-NA01 — tên có dấu dẫn đến lỗi máy chủ

Điều kiện: chủ 1 có `Leo`. Gửi thêm `Léo` với ngày hợp lệ và loại `cat`; ví dụ `curl -i -X POST http://localhost:8081/owners/1/pets/new --data-urlencode 'name=Léo' --data-urlencode "birthDate=$(date -d yesterday +%F)" --data-urlencode 'type=cat'`. **Mong đợi:** lưu `Léo` như tên khác `Leo`. **Thực tế:** HTTP 500, không lưu. [Ảnh trang lỗi](screenshots/BB_05_07.png), [log ứng dụng](blackbox-evidence/BB_05_07_app.log), [trạng thái MySQL](blackbox-evidence/BB_05_07_db.tsv). Nguyên nhân có khả năng: đối chiếu tên ở ứng dụng và quy tắc so sánh/ràng buộc tên của MySQL không thống nhất; cần xác minh collation và thông điệp ngoại lệ trước khi sửa.

### BUG-NA02 — tên không được chuẩn hóa khoảng trắng

Với chủ 1 đã có `Leo`, gửi `name= Leo `; hoặc gửi `name=  NamAnhTrim  ` khi chưa có tên đó. **Mong đợi:** trường hợp đầu báo trùng, trường hợp sau lưu `NamAnhTrim`. **Thực tế:** trường hợp đầu thêm thú thứ hai, trường hợp sau lưu cả khoảng trắng. Ví dụ `curl -i -X POST http://localhost:8081/owners/1/pets/new --data-urlencode 'name= Leo ' --data-urlencode "birthDate=$(date -d yesterday +%F)" --data-urlencode 'type=cat'`. [Ảnh hai tên Leo](screenshots/BB_05_08.png), [dữ liệu sau BB-05-17](blackbox-evidence/BB_05_17_db.tsv). Nguyên nhân có khả năng: mã kiểm tra `hasText` và tên trùng nhưng không `trim/strip` trước khi so sánh/lưu.

### BUG-NA03 — mã chủ nuôi không tồn tại

Sau reset, thử `curl -i http://localhost:8081/owners/9999/pets/new`, rồi POST cùng URL với tên/ngày/loại hợp lệ; BB-06-10 dùng URL sửa `/owners/9999/pets/3/edit`. **Mong đợi:** 404 rõ ràng, không đổi DB. **Thực tế:** GET/POST đều 500. [GET BB-05-16](blackbox-evidence/BB_05_16_GET.txt), [POST BB-05-16](blackbox-evidence/BB_05_16_POST.txt). Nguyên nhân có khả năng: `findOwner` ném `IllegalArgumentException` cho `Optional.empty()` nhưng chưa ánh xạ thành 404.

### BUG-NA04 — trường bắt buộc khi sửa bị bỏ qua

Với pet ID 3 của chủ 3, POST `/owners/3/pets/3/edit` gồm `name=Rosy`, `type=dog` nhưng **không gửi** `birthDate`; chạy tương tự khi không gửi `type`. Ví dụ `curl -i -X POST http://localhost:8081/owners/3/pets/3/edit --data-urlencode 'name=Rosy' --data-urlencode 'type=dog'`. **Mong đợi:** form báo trường bắt buộc, không báo thành công. **Thực tế:** HTTP 302 và giữ giá trị cũ. [POST thiếu ngày](blackbox-evidence/BB_06_05_POST.txt), [POST thiếu loại](blackbox-evidence/BB_06_07_POST.txt), [MySQL sau ca](blackbox-evidence/BB_06_05_db.tsv). Nguyên nhân có khả năng: `findPet` nạp thú đã lưu, validator chỉ bắt `type == null` khi `pet.isNew()` và binder không biến trường bị bỏ thành `null`; cần kiểm tra riêng quy tắc cập nhật.

### BUG-NA05 — mã thú sai hoặc thú thuộc chủ khác

Thử `curl -i http://localhost:8081/owners/3/pets/9999/edit` hoặc `curl -i http://localhost:8081/owners/1/pets/3/edit`; pet 3 thuộc chủ 3. **Mong đợi:** 404, không sửa/thêm thú. **Thực tế:** GET/POST trả 500. [GET pet sai](blackbox-evidence/BB_06_08_GET.txt), [POST pet sai chủ](blackbox-evidence/BB_06_09_POST.txt). Nguyên nhân có khả năng: `findPet` trả `null` khi `Owner.getPet(id)` không tìm thấy mà không chuyển tình huống đó thành 404.

**Phân tích:** lỗi thuộc ba nhóm cơ chế: đối chiếu tên khác giữa ứng dụng/DB (NA01–02), ánh xạ ID sai sang lỗi máy chủ (NA03, NA05), và xác thực trường bắt buộc khi sửa (NA04). Các ca ngày tương lai và tên trùng hoa/thường đạt, cho thấy các đường kiểm tra này hoạt động trong dữ liệu mẫu; chúng không chứng minh những đường lỗi còn lại đã đúng. Không có bằng chứng để kết luận các lỗi đã được sửa trong phiên bản hiện tại.

## Phụ lục A. Quyết định và giới hạn của yêu cầu

| Mã | Quy tắc dùng để chấm test | Trạng thái cần nhóm xác nhận |
| --- | --- | --- |
| D1 | Bỏ khoảng trắng đầu/cuối tên trước khi kiểm tra và lưu | Bản cơ sở đã được coi là thống nhất |
| D2 | `Leo` và `Léo` khác nhau; trùng hoa/thường trong cùng chủ bị từ chối | Bản cơ sở đã được coi là thống nhất; cấu hình MySQL cần đáp ứng quy tắc này |
| D3 | Chủ/thú không tồn tại hoặc sai quan hệ trả 404 thay vì 500 | Bản cơ sở đã được coi là thống nhất |
| D4 | Loại thú và ngày sinh bắt buộc cả khi sửa | Bản cơ sở đã được coi là thống nhất |

## Phụ lục B. Toàn bộ 27 ca hộp đen và kết quả

Bảng sau trích từ [thiết kế đã ghi kết quả thực tế](03-blackbox-design.vi.md). `D` là ngày chạy; dữ liệu mẫu được reset trước từng ca.

| ID | Nội dung | Dữ liệu vào | Kết quả mong đợi | Thực tế | Trạng thái | Lỗi |
| --- | --- | --- | --- | --- | --- | --- |
| BB-05-01 | Thêm thú hợp lệ với ngày sinh hôm qua | Tên mặc định; `D-1`; `cat` | Form ghi George Franklin; lưu đúng 1 thú dưới chủ 1, hiện tên/ngày/loại, thông báo thành công | Lưu 1 thú tên NamAnhPet_0501, ngày D-1, loại cat; thông báo thành công. | Đạt | — |
| BB-05-02 | Tên rỗng | `name=`; `D-1`; `cat` | Lỗi tại tên; không có thú mới; các giá trị hợp lệ còn trên form | HTTP 200, lỗi tên rỗng; MySQL không đổi. | Đạt | — |
| BB-05-03 | Tên chỉ gồm khoảng trắng | `name="   "`; `D-1`; `cat` | Lỗi tại tên sau chuẩn hóa; không có thú mới | Báo lỗi tên chỉ có khoảng trắng; MySQL không đổi. | Đạt | — |
| BB-05-04 | Tên đúng 30 ký tự | `name="A"×30`; `D-1`; `cat` | Lưu thành công, tên được lưu đủ 30 ký tự, đúng 1 thú mới | Lưu đủ 30 ký tự A; đúng 1 thú mới. | Đạt | — |
| BB-05-05 | Tên vượt giới hạn | `name="A"×31`; `D-1`; `cat` | Lỗi độ dài tại tên; không lưu thú | Báo lỗi tên 31 ký tự; MySQL không đổi. | Đạt | — |
| BB-05-06 | Tên trùng khác hoa/thường | `leo`; `D-1`; `cat` | Báo trùng tên tại trường tên; chủ 1 vẫn chỉ có một thú tên Leo | Báo trùng tên leo với Leo; MySQL không đổi. | Đạt | — |
| BB-05-07 | Tên chỉ khác dấu được chấp nhận | `Léo`; `D-1`; `cat` | Lưu thành công thú `Léo` bên cạnh `Leo`; không báo trùng | Trang lỗi 500 do MySQL coi Léo trùng Leo; không lưu. | Không đạt | BUG-NA01 |
| BB-05-08 | Khoảng trắng quanh tên trùng | `name=" Leo "`; `D-1`; `cat` | Bỏ khoảng trắng hai đầu; báo trùng `Leo`; không tạo thú mới | Lưu thêm tên có khoảng trắng hai đầu; trang hiển thị hai Leo. | Không đạt | BUG-NA02 |
| BB-05-09 | Ngày sinh đúng hôm nay | Tên mặc định; `D`; `cat` | Lưu thành công, ngày sinh đúng `D` | Lưu ngày sinh D; đúng 1 thú mới. | Đạt | — |
| BB-05-10 | Ngày sinh ngày mai | Tên mặc định; `D+1`; `cat` | Lỗi tại ngày sinh; không lưu thú | Báo lỗi ngày D+1; MySQL không đổi. | Đạt | — |
| BB-05-11 | Không gửi ngày sinh | Tên mặc định; không gửi `birthDate`; `cat` | Lỗi bắt buộc tại ngày sinh; không lưu thú | HTTP 200, lỗi thiếu ngày sinh; MySQL không đổi. | Đạt | — |
| BB-05-12 | Ngày sinh sai định dạng | Tên mặc định; `birthDate=2026/12/10`; `cat` | Lỗi định dạng tại ngày sinh; không lưu thú, không trả lỗi 500 | HTTP 200, lỗi sai định dạng ngày; MySQL không đổi. | Đạt | — |
| BB-05-13 | Không gửi loại thú | Tên mặc định; `D-1`; không gửi `type` | Lỗi bắt buộc tại loại thú; không lưu | HTTP 200, lỗi thiếu loại thú; MySQL không đổi. | Đạt | — |
| BB-05-14 | Loại thú không có trong danh sách | Tên mặc định; `D-1`; `type=dragon` | Lỗi tại loại thú; không lưu, không trả lỗi 500 | HTTP 200, lỗi loại dragon; MySQL không đổi. | Đạt | — |
| BB-05-15 | Tên giống thú của chủ khác | `Leo`; `D-1`; `cat` | Chấp nhận và lưu `Leo` cho chủ 2; thú `Leo` của chủ 1 không đổi | Lưu Leo cho chủ 2; Leo của chủ 1 không đổi. | Đạt | — |
| BB-05-16 | Chủ nuôi không tồn tại | Mã chủ `9999`; dữ liệu khác hợp lệ | Cả mở form và gửi dữ liệu đều trả 404 rõ ràng; không tạo thú | GET và POST chủ 9999 đều trả 500; không tạo thú. | Không đạt | BUG-NA03 |
| BB-05-17 | Bỏ khoảng trắng rồi lưu tên | `name="  NamAnhTrim  "`; `D-1`; `cat` | Lưu đúng một thú với tên `NamAnhTrim`; không lưu khoảng trắng ở hai đầu | MySQL lưu nguyên hai khoảng trắng đầu/cuối tên NamAnhTrim. | Không đạt | BUG-NA02 |
| BB-06-01 | Sửa hợp lệ một thú | `Rosy` → `Rosa`; ngày cũ; `dog` → `cat` | Form có dữ liệu cũ; chỉ pet ID 3 thành `Rosa`/`cat`; `Jewel` giữ nguyên; không tạo thú thứ ba; báo thành công | Pet ID 3 thành Rosa/cat; Jewel giữ nguyên; không thêm thú. | Đạt | — |
| BB-06-02 | Gửi lại dữ liệu không đổi | `Rosy`; `2001-04-17`; `dog` | Chấp nhận; pet ID 3 vẫn là `Rosy` với dữ liệu cũ; không tạo thú mới | Giữ Rosy/dog, pet ID 3; không thêm thú. | Đạt | — |
| BB-06-03 | Đổi tên sang thú khác, khác hoa/thường | `Rosy` → `jEwEl`; ngày/loại cũ | Báo trùng tên tại trường tên; pet ID 3 vẫn là `Rosy`; `Jewel` không đổi | Báo trùng jEwEl; Rosy và Jewel không đổi. | Đạt | — |
| BB-06-04 | Sửa tên thành rỗng | `name=`; ngày/loại cũ | Báo lỗi bắt buộc tại tên; pet ID 3 vẫn là `Rosy` | Báo lỗi tên rỗng; Rosy không đổi. | Đạt | — |
| BB-06-05 | Sửa nhưng bỏ ngày sinh | `Rosy`; không gửi `birthDate`; `dog` | Báo lỗi bắt buộc tại ngày sinh; pet ID 3 giữ ngày cũ, không tạo thú | POST thiếu birthDate trả 302, không báo lỗi; dữ liệu cũ giữ nguyên. | Không đạt | BUG-NA04 |
| BB-06-06 | Sửa ngày sinh thành ngày mai | `Rosy`; `D+1`; `dog` | Báo lỗi tại ngày sinh; pet ID 3 giữ ngày cũ | Báo lỗi ngày D+1; Rosy không đổi. | Đạt | — |
| BB-06-07 | Sửa thú với loại để trống | `Rosy`; ngày cũ; không gửi `type` | Báo lỗi tại loại thú; pet ID 3 giữ loại `dog`, không trả 500 | POST thiếu type trả 302, không báo lỗi; dữ liệu cũ giữ nguyên. | Không đạt | BUG-NA04 |
| BB-06-08 | ID thú không tồn tại | Pet ID `9999`; dữ liệu còn lại hợp lệ | Cả mở form và gửi dữ liệu trả 404 rõ ràng; không sửa hoặc thêm thú | GET và POST pet 9999 đều trả 500; dữ liệu không đổi. | Không đạt | BUG-NA05 |
| BB-06-09 | ID thú có thật nhưng thuộc chủ khác | Owner ID `1`, pet ID `3`; dữ liệu còn lại hợp lệ | Cả mở form và gửi dữ liệu trả 404 rõ ràng; không sửa pet ID 3 hoặc thêm thú cho chủ 1 | GET và POST pet 3 dưới chủ 1 đều trả 500; dữ liệu không đổi. | Không đạt | BUG-NA05 |
| BB-06-10 | ID chủ nuôi không tồn tại khi sửa thú | Owner ID `9999`, pet ID `3`; dữ liệu còn lại hợp lệ | Cả mở form và gửi dữ liệu trả 404 rõ ràng; pet ID 3 không đổi | GET và POST chủ 9999 đều trả 500; dữ liệu không đổi. | Không đạt | BUG-NA03 |

**Lệnh HTTP tương đương để kiểm tra trường bỏ trống:** đặt `BASE=http://localhost:8081`, `DAY=$(date -d yesterday +%F)`. Gửi thiếu ngày: `curl -i -X POST "$BASE/owners/1/pets/new" --data-urlencode 'name=NamAnhPet_0511' --data-urlencode 'type=cat'`. Gửi thiếu loại khi sửa: `curl -i -X POST "$BASE/owners/3/pets/3/edit" --data-urlencode 'name=Rosy' --data-urlencode "birthDate=$DAY"`. Gửi ID sai: `curl -i "$BASE/owners/3/pets/9999/edit"`. Các lệnh là minh họa tương đương, không thay thế log của lượt tự động đã chạy.

## Phụ lục C. Truy vết yêu cầu và ca kiểm thử

| Yêu cầu | Ca hộp đen | Ca Selenium/hộp trắng liên quan |
| --- | --- | --- |
| FR-05-01 | BB-05-01 | AT-05-01 |
| FR-05-02 | BB-05-01–05, 08, 17 | WB-validate-P2/P3; AT-05-03 |
| FR-05-03 | BB-05-06–08, 15 | WB-processCreationForm-P2; AT-05-02 |
| FR-05-04 | BB-05-01, 09–12 | WB-processCreationForm-P3; WB-validate-P5; AT-05-03/04 |
| FR-05-05 | BB-05-01, 13–14 | WB-validate-P4 |
| FR-05-06 | BB-05-01, 04, 07, 09, 15, 17 | WB-processCreationForm-P1/P5; AT-05-01 |
| FR-05-07 | BB-05-02, 03, 05, 06, 08, 10–14 | WB-processCreationForm-P2–P4; AT-05-02–04 |
| FR-05-08 | BB-05-16 | — |
| FR-06-01 | BB-06-01, 02 | AT-06-01 |
| FR-06-02 | BB-06-01, 02, 04–07 | `WB_validate_thuDaLuuThieuLoai`; AT-06-01 |
| FR-06-03 | BB-06-02, 03 | AT-06-02 |
| FR-06-04 | BB-06-01, 02 | AT-06-01 |
| FR-06-05 | BB-06-03–07 | AT-06-02 |
| FR-06-06 | BB-06-08–10 | — |
| NFR-02 (tham chiếu, chờ Trung chốt) | BB-05-16, BB-06-08–10 | — |
| NFR-01/03/04 (tham chiếu) | Chưa có bộ test chuyên biệt | Không kết luận độ phủ NFR |

## Phụ lục D. Cách chạy lại và vị trí bằng chứng

| Mục đích | Lệnh từ thư mục gốc dự án | Kết quả/bằng chứng |
| --- | --- | --- |
| Test hộp trắng và JaCoCo sạch | `./mvnw clean verify -Dtest='PetControllerWhiteBoxTests,PetValidatorWhiteBoxTests'` | `target/surefire-reports/`, `target/site/jacoco/` |
| Reset MySQL mẫu | `PETCLINIC_MYSQL_PORT=3307 ./scripts/reset-db.sh` | Dữ liệu mẫu; thao tác này xóa dữ liệu thử cũ |
| Chạy đủ 27 ca hộp đen | `./scripts/run-namanh-blackbox.sh` | [bảng tổng hợp](blackbox-runs/tong-hop-27-ca.tsv), [nhật ký nén](blackbox-runs/nhat-ky-27-ca.tar.gz) |
| Chạy lại một ca hộp đen | `SKIP_BUILD=true ./scripts/run-namanh-blackbox.sh BB_05_07` | Reset DB và cập nhật nhật ký ca đã chọn |
| Chạy 6 ca Selenium | `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=PetSeleniumTests -Dheadless=false -DbaseUrl=http://localhost:8081` | Ảnh trong `docs/namanh/screenshots/` |

Trước khi chạy bộ hộp đen, dừng web đang dùng cổng `8081`; script sẽ tự khởi động ứng dụng theo profile MySQL. Trước khi chạy Selenium, tự khởi động web bằng `MYSQL_URL=jdbc:mysql://localhost:3307/petclinic ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql -Dspring-boot.run.arguments=--server.port=8081` sau khi reset MySQL. Báo cáo cá nhân này cần được review chéo theo kế hoạch, và Trung gộp mã lỗi trước khi dùng làm số liệu cuối của nhóm.
