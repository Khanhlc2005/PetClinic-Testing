# Khung Selenium và cách chạy thử UC05–UC06

**Người phụ trách:** Nam Anh  
**Trạng thái:** Đủ 6 ca AT-05-01–04 và AT-06-01–02 đã chạy đạt trong một lượt trên dữ liệu mẫu sạch; xem [kết quả Selenium](07-selenium-results.vi.md).

## Mã đã có

- `selenium-tests/src/test/java/.../selenium/common/BaseSeleniumTest.java`: mở và đóng Chrome, chờ tường minh, lưu ảnh khi ca lỗi và cho phép chụp ảnh khi ca đạt. Các test của Khánh vẫn dùng thư mục ảnh riêng `docs/khanhbui/screenshots` qua `OwnerBaseTest`.
- `selenium-tests/src/test/java/.../selenium/namanh/OwnerPetsPage.java`: mở trang chi tiết chủ nuôi, chọn thêm/sửa thú và đọc danh sách thú.
- `selenium-tests/src/test/java/.../selenium/namanh/PetFormPage.java`: nhập tên, ngày sinh, chọn loại, gửi biểu mẫu và đọc lỗi trường. Giá trị ngày được đặt theo `yyyy-MM-dd` trong trình duyệt để tránh khác biệt định dạng ngày giữa các máy.
- `selenium-tests/src/test/java/.../selenium/namanh/PetSeleniumTests.java`: 6 ca **AT-05-01–04** và **AT-06-01–02**. Ca mẫu AT-05-01 mở chủ nuôi 1, xác nhận tên George Franklin trên biểu mẫu, thêm thú tên duy nhất với ngày sinh hôm qua và loại `cat`, kiểm tra thông báo cùng dữ liệu ở trang chi tiết.

Ca mẫu này gần với **BB-05-01** trong [thiết kế hộp đen](03-blackbox-design.vi.md). Sáu ca Selenium không thay thế toàn bộ 27 ca BB đã thiết kế; các ca BB vẫn được theo dõi riêng.

## Cơ sở dữ liệu dùng khi kiểm thử

Selenium gửi thao tác qua Chrome đến PetClinic; **ứng dụng** kết nối MySQL qua profile `mysql` và biến `MYSQL_URL`. Mã Selenium không cần tài khoản MySQL và không tự ghi SQL. Ở máy hiện tại, MySQL PetClinic chạy cổng `3307`, web chạy cổng `8081`. Đã đọc trực tiếp MySQL và xác nhận chủ nuôi 1 có `Leo`, chủ nuôi 3 có `Rosy` và `Jewel`; MySQL cũng có hai thú `NamAnh...` được tạo trong hai lượt thử AT-05-01 trước đó. Điều này xác nhận thao tác thêm thú trên web đã ghi vào đúng MySQL hiện dùng.

Có thể kiểm tra dữ liệu ngay tại terminal gốc dự án bằng lệnh **chỉ đọc**:

```bash
docker compose exec -T -e MYSQL_PWD=petclinic mysql mysql -u petclinic petclinic -e "SELECT id, first_name, last_name FROM owners WHERE id IN (1,3); SELECT id, name, birth_date, owner_id FROM pets WHERE owner_id IN (1,3) ORDER BY owner_id, id;"
```

Các ca AT-05-02–04 so sánh danh sách thú trước và sau khi gửi dữ liệu không hợp lệ. Hai ca AT-06 tự thêm một thú có tên duy nhất rồi sửa thú đó, nên không cần thay đổi thú mẫu `Rosy` hoặc `Jewel`. Chúng có thể chạy riêng hoặc cùng nhau trên MySQL đang mở, không phụ thuộc thứ tự chạy; tuy nhiên các ca thành công vẫn để lại dữ liệu thử trong MySQL.

Để lấy kết quả theo **điều kiện dữ liệu mẫu sạch** của bảng BB, dừng web, chạy `PETCLINIC_MYSQL_PORT=3307 ./scripts/reset-db.sh`, rồi khởi động lại web với `MYSQL_URL=jdbc:mysql://localhost:3307/petclinic` và profile `mysql`. Đặt lại database sẽ xóa dữ liệu thử cũ của PetClinic. Chỉ đánh dấu ca BB đạt sau khi đã chạy đúng điều kiện đầu và ghi kết quả thực tế.

## Lệnh chạy 5 ca mới

Giữ web ở `http://localhost:8081` đang chạy. Từ thư mục gốc dự án:

```bash
cd selenium-tests
../mvnw -f pom.xml test -Dtest='PetSeleniumTests#AT_05_02+AT_05_03+AT_05_04+AT_06_01+AT_06_02' -Dheadless=false -DbaseUrl=http://localhost:8081
```

Nếu muốn chạy riêng một ca để xem và chụp ảnh, dùng mẫu dưới đây và thay `AT_05_02` bằng mã ca cần chạy:

```bash
../mvnw -f pom.xml test -Dtest=PetSeleniumTests#AT_05_02 -Dheadless=false -DbaseUrl=http://localhost:8081
```

Muốn chạy lại **đủ 6 ca** và có một báo cáo Maven chung:

```bash
../mvnw -f pom.xml test -Dtest=PetSeleniumTests -Dheadless=false -DbaseUrl=http://localhost:8081
```

| Ca | Bằng chứng do mã test lưu khi đạt |
| --- | --- |
| AT-05-02 | `docs/namanh/screenshots/AT_05_02_error.png` — lỗi tên trùng |
| AT-05-03 | `docs/namanh/screenshots/AT_05_03_error.png` — lỗi thiếu ngày sinh |
| AT-05-04 | `docs/namanh/screenshots/AT_05_04_error.png` — lỗi ngày tương lai |
| AT-06-01 | `docs/namanh/screenshots/AT_06_01_success.png` — thông báo thành công; `AT_06_01_data.png` — thú sau sửa |
| AT-06-02 | `docs/namanh/screenshots/AT_06_02_error.png` — lỗi tên trùng khi sửa |

Ảnh có tên chỉ được xem là bằng chứng **ca đạt** khi Maven báo ca đó không lỗi. Nếu một ca thất bại, khung Selenium còn chụp `docs/namanh/screenshots/<tên phương thức>.png` để phân tích.

## Chuẩn bị và chạy trên máy của bạn

Cần Java 17 trở lên, Docker đang chạy, Google Chrome và khả năng tải ChromeDriver qua Selenium Manager (thường cần mạng ở lần đầu). Mở terminal tại thư mục gốc dự án.

1. Đặt lại MySQL mẫu. Lệnh này xóa dữ liệu thử cũ trong cơ sở dữ liệu của dự án; chạy khi ứng dụng đã dừng:

   ```bash
   ./scripts/reset-db.sh
   ```

   Nếu tệp chưa có quyền thực thi, chạy `bash scripts/reset-db.sh`.

2. Trong terminal thứ nhất, khởi động lại ứng dụng với MySQL và chờ dòng báo đã chạy ở cổng 8080:

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

3. Tự mở `http://localhost:8080/owners/1` trên Chrome. Trang cần hiện chủ nuôi **George Franklin** và nút **Add New Pet**. Đây là kiểm tra nhanh rằng web đã nối với MySQL và nạp dữ liệu mẫu.

4. Trong terminal thứ hai, từ thư mục gốc dự án, chạy riêng ca mẫu với cửa sổ Chrome hiện ra:

   ```bash
   cd selenium-tests
   ../mvnw -f pom.xml test -Dtest=PetSeleniumTests#AT_05_01 -Dheadless=false
   ```

   Đợi Maven báo `BUILD SUCCESS`. Chrome có thể đóng nhanh sau khi ca hoàn tất; ảnh kết quả được mã test tự lưu. Tên thú được tạo tự động theo thời gian để tránh trùng khi chạy lại.

5. Xem ảnh tại `docs/namanh/screenshots/AT_05_01_success.png` (tính từ thư mục gốc). Ảnh cho thấy trang chi tiết và thông báo thêm thú. Mở lại `http://localhost:8080/owners/1` để đối chiếu tên, ngày và loại thú được lưu. Nếu ca lỗi, xem ảnh `docs/namanh/screenshots/AT_05_01.png` và thông báo lỗi trong terminal hoặc `selenium-tests/target/surefire-reports/`.

6. Để có minh chứng giống cách Khánh thực hiện, giữ ảnh Selenium đã tạo và nếu cần chụp thủ công màn hình terminal báo kết quả cùng trang `/owners/1`. Ghi ngày chạy, tên thú thực tế, kết quả quan sát và đường dẫn ảnh vào báo cáo thực thi sau khi bạn chạy. Chưa cập nhật các bảng kết quả kiểm thử trước khi có kết quả thực tế.

**Lưu ý:** Chạy lệnh Selenium từ thư mục `selenium-tests` để ảnh được lưu đúng dưới `docs/namanh/screenshots`. Sau mỗi lần đặt lại MySQL, dừng rồi khởi động lại ứng dụng để nạp dữ liệu mẫu. Có thể đổi địa chỉ web bằng `-DbaseUrl=http://localhost:8080` và đổi thư mục ảnh bằng `-Dscreenshots.dir=/duong/dan/anh`.

### Khi không dùng được cổng mặc định

Trên máy hiện tại, Docker vẫn báo cổng `3306` đã được cấp phát dù MySQL cài trên máy đã dừng. Cách chạy đã xác nhận hoạt động là dùng cổng `3307` cho MySQL và `8081` cho web:

```bash
PETCLINIC_MYSQL_PORT=3307 ./scripts/reset-db.sh
```

Sau khi lệnh trên báo `mysqld is alive`, chạy ứng dụng ở terminal thứ nhất:

```bash
MYSQL_URL=jdbc:mysql://localhost:3307/petclinic ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql -Dspring-boot.run.arguments=--server.port=8081
```

Kiểm tra `http://localhost:8081/owners/1`, rồi chạy ca mẫu ở terminal thứ hai:

```bash
cd selenium-tests
../mvnw -f pom.xml test -Dtest=PetSeleniumTests#AT_05_01 -Dheadless=false -DbaseUrl=http://localhost:8081
```

Nếu đặt lại dữ liệu lần nữa, tiếp tục đặt `PETCLINIC_MYSQL_PORT=3307` trong lệnh reset và khởi động lại ứng dụng. Khi chạy test trên cổng `8081`, luôn thêm `-DbaseUrl=http://localhost:8081`; mặc định mã Selenium dùng `8080`.

## Kiểm tra mã đã thực hiện

Từ thư mục gốc, `./mvnw -f selenium-tests/pom.xml test -DskipTests -q` đã thành công. Lệnh này chỉ biên dịch mã kiểm thử; nó không mở trình duyệt, không chạy ca AT-05-01 và không tạo ảnh minh chứng.

## Kết quả chạy ca mẫu

**Thời điểm:** 10/12/2026, 17:38 (giờ Việt Nam).  
**Môi trường:** MySQL của dự án trên cổng `3307`, ứng dụng ở `http://localhost:8081`, Chrome và Java 21.  
**Lệnh:** `../mvnw -f pom.xml test -Dtest=PetSeleniumTests#AT_05_01 -Dheadless=false -DbaseUrl=http://localhost:8081` từ thư mục `selenium-tests`.  
**Kết quả:** `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`; `BUILD SUCCESS`. Báo cáo Maven: `selenium-tests/target/surefire-reports/org.springframework.samples.petclinic.selenium.namanh.PetSeleniumTests.txt`.  
**Ảnh:** `docs/namanh/screenshots/AT_05_01_success.png` cho thấy thông báo `New Pet has been Added` và trang George Franklin. Các xác nhận tự động về tên, ngày sinh và loại thú đều đạt. Do chiều cao cửa sổ, thú vừa tạo ở dưới phần hiển thị của ảnh; báo cáo Maven là bằng chứng cho các xác nhận đó.

Lần chạy trước lúc 17:36 lỗi do mã test yêu cầu URL khớp chính xác, trong khi web thêm `;jsessionid=...`; ảnh `AT_05_01.png` thuộc lần lỗi đó. Mã test đã được sửa và ca đã đạt khi chạy lại. Đây là lỗi của điều kiện chờ trong mã kiểm thử, không ghi thành lỗi của ứng dụng.

Không chuyển trạng thái **BB-05-01** trong bảng thiết kế thành “Đạt” dựa trên lần chạy này: cơ sở dữ liệu chưa được đặt lại giữa hai lượt, nên không còn đúng điều kiện đầu `P1` của ca BB. Các ca BB khác vẫn chưa chạy.

**Lượt chạy 5 ca lúc 17:49:** AT-05-02, AT-05-03 và AT-05-04 qua kiểm tra; AT-06-01 và AT-06-02 lỗi `ElementClickIntercepted` tại liên kết **Edit Pet** vì thú thử nằm dưới phần đang hiển thị. Đây là lỗi thao tác của mã Selenium; lúc đó hai ca sửa chưa có kết quả kiểm thử chức năng. Đã thêm bước cuộn liên kết vào giữa màn hình trước khi bấm và biên dịch thành công. Lệnh chạy riêng hai ca sửa:

```bash
cd selenium-tests
../mvnw -f pom.xml test -Dtest='PetSeleniumTests#AT_06_01+AT_06_02' -Dheadless=false -DbaseUrl=http://localhost:8081
```

Lần chạy lỗi đã tạo thú thử có tên riêng trong MySQL. Hai ca sửa khi chạy lại sẽ tạo tên mới, nên không cần reset database chỉ để chạy lại chúng. Ảnh `AT_06_01.png`, `AT_06_02.png` từ lượt lỗi là ảnh chẩn đoán, chưa phải bằng chứng ca đạt.

**Lượt chạy lại lúc 17:52:** bước cuộn vẫn khiến ChromeDriver báo `ElementClickIntercepted` ở cả hai ca. Page Object đã được sửa lần nữa: thử bấm thông thường trước, nếu ChromeDriver báo lỗi điểm bấm thì kích hoạt chính liên kết **Edit Pet** đã tìm thấy trên trang bằng JavaScript. Mã đã biên dịch thành công trước lượt chạy tiếp theo.

**Lượt chạy lúc 18:00:** AT-06-01 và AT-06-02 đều đạt; Maven báo `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` và `BUILD SUCCESS`. Ảnh `AT_06_01_success.png`, `AT_06_01_data.png` và `AT_06_02_error.png` được lưu lúc 18:00. Cả 6 ca Selenium của Nam Anh đã có lượt chạy đạt: AT-05-01 lúc 17:38, AT-05-02–04 lúc 17:49 và AT-06-01–02 lúc 18:00. Các lượt lỗi do thao tác Selenium ở 17:49 và 17:52 không phải lỗi chức năng của PetClinic.
