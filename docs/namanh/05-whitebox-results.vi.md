# Kết quả kiểm thử hộp trắng — UC05, UC06 (Nam Anh)

**Ngày chạy gần nhất:** 11/12/2026  
**Môi trường:** JDK 21.0.13.1, Maven Wrapper, Spring Boot 4.2.0; dùng `@WebMvcTest` và Mockito, không khởi động web hay MySQL  
**Tài liệu thiết kế:** [04-whitebox-design.vi.md](04-whitebox-design.vi.md)  
**Mã test:** `src/test/java/org/springframework/samples/petclinic/owner/PetControllerWhiteBoxTests.java` và `PetValidatorWhiteBoxTests.java`

Lệnh chạy:

```bash
./mvnw test -Dtest='PetControllerWhiteBoxTests,PetValidatorWhiteBoxTests' -q
```

Báo cáo Maven Surefire tại `target/surefire-reports/` ghi **14 ca, 14 đạt, 0 lỗi, 0 thất bại, 0 bỏ qua**: 11 ca cho các đường cơ sở và 3 ca bổ sung để kiểm tra điều kiện ngắn mạch. Trước khi chạy, mã test đã được định dạng bằng `./mvnw spring-javaformat:apply` theo quy ước dự án.

## 1. `PetController.processCreationForm` — 6/6 đường cơ sở đạt

| ID | Đường chính | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- |
| WB-processCreationForm-P1 | Không lỗi → lưu → chuyển trang | Gọi `saveAndFlush`, thêm thú vào chủ, có thông báo và chuyển tới `/owners/1` | Đúng; chủ có thêm thú `Milo`, lệnh lưu được gọi | Đạt |
| WB-processCreationForm-P2 | Tên trùng → trả form | Lỗi `name.duplicate`, không lưu | Đúng; số thú không đổi, lệnh lưu không được gọi | Đạt |
| WB-processCreationForm-P3 | Ngày tương lai → trả form | Lỗi `birthDate.typeMismatch.birthDate`, không lưu | Đúng; số thú không đổi, lệnh lưu không được gọi | Đạt |
| WB-processCreationForm-P4 | Lỗi validator đã có → trả form | Giữ lỗi `type.required`, không lưu | Đúng; lỗi trường loại thú còn trên form, lệnh lưu không được gọi | Đạt |
| WB-processCreationForm-P5 | Ngoại lệ ràng buộc tên trùng → trả form | Chuyển ngoại lệ thành lỗi `name.duplicate` | Đúng; Mockito tạo ngoại lệ, form báo lỗi tên | Đạt |
| WB-processCreationForm-P6 | Ngoại lệ toàn vẹn dữ liệu khác → ném lại | Không đổi ngoại lệ khác thành lỗi tên trùng | Đúng; ngoại lệ gốc do Mockito tạo được ném ra | Đạt |

Lớp test sử dụng `MockMvc` để gửi yêu cầu tới controller, `@MockitoBean` cho repository, và kiểm tra giao diện trả về, mã lỗi theo trường, thông báo, số lần lưu hoặc ngoại lệ. P5/P6 tạo hai thông điệp `DataIntegrityViolationException` khác nhau để đi qua cả hai nhánh của điều kiện trong `catch`.

## 2. `PetValidator.validate` — 5/5 đường cơ sở đạt

| ID | Đường chính | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- |
| WB-validate-P1 | Tất cả trường hợp lệ | Không có lỗi | Đúng; `Errors` rỗng | Đạt |
| WB-validate-P2 | Tên chỉ có khoảng trắng | Chỉ có lỗi `name.required` | Đúng; một lỗi tại tên | Đạt |
| WB-validate-P3 | Tên dài 31 ký tự | Chỉ có lỗi `name.size` | Đúng; một lỗi tại tên | Đạt |
| WB-validate-P4 | Thú mới thiếu loại | Chỉ có lỗi `type.required` | Đúng; một lỗi tại loại thú | Đạt |
| WB-validate-P5 | Thiếu ngày sinh | Chỉ có lỗi `birthDate.required` | Đúng; một lỗi tại ngày sinh | Đạt |

Lớp này gọi validator trực tiếp với `MapBindingResult`. Mỗi ca lỗi chỉ làm sai một trường và khẳng định chính xác mã lỗi cùng tổng số lỗi.

## 3. Ca bổ sung khi đối chiếu JaCoCo

| Ca | Điều kiện bổ sung | Kết quả |
| --- | --- | --- |
| `WB_processCreationForm_tenTrong` | `hasText(name)` sai; lỗi tên do validator | Đạt, không lưu |
| `WB_processCreationForm_thieuNgaySinh` | `birthDate == null`; lỗi ngày do validator | Đạt, không lưu |
| `WB_validate_thuDaLuuThieuLoai` | Thú có ID và thiếu loại; quan sát hành vi mã hiện tại | Đạt; validator không báo lỗi loại, khác quy tắc SRS khi sửa |

## 4. Giới hạn của kết quả

- Kết quả trên chứng minh 11 đường cơ sở và 3 ca bổ sung chạy đúng theo **mã hiện tại** trong môi trường JUnit giả lập. Nó chưa chứng minh ứng dụng đáp ứng toàn bộ SRS hoặc hoạt động đúng với MySQL.
- Đã chạy JaCoCo riêng cho hai lớp test ngày 11/12/2026; mục báo cáo độ phủ 2.7.3 chưa được viết.
- Cảnh báo về việc Mockito tự gắn Java agent xuất hiện khi chạy với JDK 21; báo cáo Surefire không ghi lỗi hay ca thất bại.
