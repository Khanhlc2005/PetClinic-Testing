# Thiết kế kiểm thử hộp trắng — thêm và kiểm tra dữ liệu thú cưng

**Người phụ trách:** Nam Anh  
**Trạng thái:** Hoàn thành phân tích; 11 đường đã được viết và chạy bằng JUnit, xem [kết quả hộp trắng](05-whitebox-results.vi.md)  
**Phạm vi:** `PetController.processCreationForm` và `PetValidator.validate`  
**Mã nguồn đối chiếu:** `src/main/java/org/springframework/samples/petclinic/owner/PetController.java` (dòng 107–137) và `PetValidator.java` (dòng 38–59).

## 1. Quy ước phân tích

Theo kế hoạch nhóm, **V(G) = số điểm quyết định + 1**. Mỗi `if`, `else if`, vòng lặp, `catch` và `orElseThrow` được tính một điểm; các điều kiện ghép `&&` hoặc `||` được tính là một điểm. Trong tài liệu này, `D` là điểm quyết định, `S` là câu lệnh hoặc khối lệnh tuần tự, `B` là bắt đầu, `X` là kết thúc. `T` và `F` lần lượt là nhánh đúng và sai.

CFG tập trung vào **thân của hai hàm được giao**. Việc nạp `@ModelAttribute`, chuyển đổi dữ liệu HTTP, gọi `Owner.getPet`, `Owner.addPet`, và xử lý nội bộ của helper `isDuplicatePetNameViolation` thuộc các hàm hoặc cơ chế khác; chúng được xem là lời gọi, không cộng các quyết định nội bộ vào V(G) của hàm đang phân tích. Đường ngoại lệ không thuộc `DataIntegrityViolationException` được phép lan ra ngoài, nhưng không phải nhánh `catch` được giao để minh họa.

Các đường cơ sở dưới đây là đường đi **trong mã hiện tại**, nên kết quả JUnit dự kiến sẽ phản ánh hành vi mã. Kiểm thử hộp đen đối chiếu với SRS là bước riêng; ví dụ, việc `PetValidator` bỏ qua loại thú trống khi sửa là hành vi cần ghi nhận, không được đổi SRS để làm test đạt.

## 2. `PetController.processCreationForm`

### 2.1 Đánh số câu lệnh và điểm quyết định

| Nút | Dòng nguồn | Câu lệnh hoặc điều kiện |
| --- | --- | --- |
| B | 108–109 | Bắt đầu hàm với `owner`, `pet`, `result`, `redirectAttributes`. |
| D1 | 111 | `hasText(pet.name) && pet.isNew() && owner.getPet(pet.name, true) != null`? |
| S1 | 112 | `result.rejectValue("name", "duplicate", ...)`. |
| S2 | 115 | `currentDate = LocalDate.now()`. |
| D2 | 116 | `pet.birthDate != null && pet.birthDate.isAfter(currentDate)`? |
| S3 | 117 | `result.rejectValue("birthDate", "typeMismatch.birthDate")`. |
| D3 | 120 | `result.hasErrors()`? |
| S4 | 121 | Trả về giao diện `pets/createOrUpdatePetForm`. |
| S5 | 125 | `owner.addPet(pet)`. |
| S6 | 126 | `owners.saveAndFlush(owner)`. |
| D4 | 124–128 | Có đi vào `catch (DataIntegrityViolationException)` từ khối `try`? Đây là điểm quyết định ngoại lệ theo quy ước nhóm. |
| D5 | 129 | `!isDuplicatePetNameViolation(ex)`? |
| S7 | 130 | Ném lại `ex` vì không phải lỗi trùng tên thú. |
| S8 | 132 | `result.rejectValue("name", "duplicate", ...)` do lỗi ràng buộc tên trùng. |
| S9 | 133 | Trả về giao diện `pets/createOrUpdatePetForm`. |
| S10 | 135 | Thêm thông báo tạm thời `New Pet has been Added`. |
| S11 | 136 | Trả về `redirect:/owners/{ownerId}`. |
| X | 121, 130, 133, 136 | Kết thúc bằng `return` hoặc ném ngoại lệ. |

`D4` là cách biểu diễn khái quát kết quả của khối `try`: nhánh `F` nghĩa là không có `DataIntegrityViolationException`, nhánh `T` nghĩa là ngoại lệ loại này được bắt. Nếu `S5` ném ngoại lệ thì `S6` không chạy; các đường cơ sở dùng Mockito cho `S6` ném ngoại lệ, nên đều đi qua `S5` và `S6` trước `D4(T)`.

### 2.2 CFG

```mermaid
flowchart TD
    B([Bắt đầu]) --> D1{D1: Tên trùng trong chủ?}
    D1 -- T --> S1[S1: Báo lỗi tên trùng]
    D1 -- F --> S2[S2: Lấy ngày hiện tại]
    S1 --> S2
    S2 --> D2{D2: Ngày sinh tương lai?}
    D2 -- T --> S3[S3: Báo lỗi ngày sinh]
    D2 -- F --> D3{D3: Có lỗi kiểm tra dữ liệu?}
    S3 --> D3
    D3 -- T --> S4[S4: Trả form]
    S4 --> X([Kết thúc])
    D3 -- F --> S5[S5: Gắn thú vào chủ]
    S5 --> S6[S6: Lưu và flush]
    S6 --> D4{D4: Bắt DataIntegrityViolationException?}
    D4 -- F --> S10[S10: Thông báo thành công]
    S10 --> S11[S11: Chuyển về chi tiết chủ]
    S11 --> X
    D4 -- T --> D5{D5: Không phải lỗi tên trùng?}
    D5 -- T --> S7[S7: Ném lại ngoại lệ]
    S7 --> X
    D5 -- F --> S8[S8: Báo lỗi tên trùng]
    S8 --> S9[S9: Trả form]
    S9 --> X
```

Ảnh PNG: [pet-process-creation-cfg.png](diagrams/pet-process-creation-cfg.png).

### 2.3 Độ phức tạp chu trình

| Điểm | Quyết định | Số điểm |
| --- | --- | ---: |
| D1 | `if` kiểm tra trùng tên, gồm ba điều kiện `&&` | 1 |
| D2 | `if` kiểm tra ngày tương lai, gồm hai điều kiện `&&` | 1 |
| D3 | `if (result.hasErrors())` | 1 |
| D4 | `catch (DataIntegrityViolationException)` | 1 |
| D5 | `if (!isDuplicatePetNameViolation(ex))` | 1 |
| **Tổng** | **5 điểm quyết định; V(G) = 5 + 1** | **6** |

JaCoCo có thể báo số nhánh bytecode khác vì tách các toán tử `&&` thành bước đánh giá ngắn mạch. Con số **6** là V(G) theo quy ước thống nhất của nhóm, không phải số branch của JaCoCo.

### 2.4 Sáu đường cơ sở cần test

| ID đường | Chuỗi nút chính (bỏ `B`, `X`) | Dữ liệu/thiết lập để đi qua | Kết quả mong đợi từ mã | Khả thi? |
| --- | --- | --- | --- | --- |
| WB-processCreationForm-P1 | D1(F), S2, D2(F), D3(F), S5, S6, D4(F), S10, S11 | Thú mới tên duy nhất, ngày `D-1`, loại hợp lệ; lớp lưu trữ hoạt động bình thường | Chuyển về chủ nuôi, có thông báo tạm thời; `saveAndFlush` được gọi | Có |
| WB-processCreationForm-P2 | D1(T), S1, S2, D2(F), D3(T), S4 | Chủ có thú đã lưu tên `Leo`; thú mới tên `leo`, ngày hợp lệ | Trả form, lỗi trường `name` mã `duplicate`; không lưu | Có |
| WB-processCreationForm-P3 | D1(F), S2, D2(T), S3, D3(T), S4 | Tên duy nhất, ngày `D+1`, loại hợp lệ | Trả form, lỗi trường `birthDate` mã `typeMismatch.birthDate`; không lưu | Có |
| WB-processCreationForm-P4 | D1(F), S2, D2(F), D3(T), S4 | Tên duy nhất và ngày hợp lệ, nhưng `BindingResult` đã có lỗi `type.required` trước khi vào hàm (do validator/binding) | Trả form, giữ lỗi có sẵn; không lưu | Có |
| WB-processCreationForm-P5 | D1(F), S2, D2(F), D3(F), S5, S6, D4(T), D5(F), S8, S9 | Mockito cho `saveAndFlush` ném `DataIntegrityViolationException` có thông điệp chứa `unique_owner_pet_name` | Trả form, lỗi `name.duplicate`, không hiển thị thành công | Có |
| WB-processCreationForm-P6 | D1(F), S2, D2(F), D3(F), S5, S6, D4(T), D5(T), S7 | Mockito cho `saveAndFlush` ném `DataIntegrityViolationException` với thông điệp không chứa `unique_owner_pet_name` | Ngoại lệ được ném lại, không biến thành lỗi tên trùng | Có |

Đường P4 dùng lỗi có sẵn là cần thiết: nếu chỉ chạy P2/P3 thì chưa chứng minh được `D3(T)` xử lý lỗi do validator hoặc binding trước khi vào hàm. Hai đường P5/P6 tách nhánh `D5` và được tạo bằng Mockito, không cần MySQL.

### 2.5 Các tổ hợp đường không khả thi và giới hạn phạm vi

| Tổ hợp | Vì sao không khả thi |
| --- | --- |
| D1(T) rồi D3(F) | `S1` đã thêm lỗi vào `BindingResult`, nên `hasErrors()` phải đúng. |
| D2(T) rồi D3(F) | `S3` đã thêm lỗi ngày sinh vào `BindingResult`. |
| D3(T) rồi D4(T/F) | Hàm trả về ngay tại `S4`, không vào khối `try`. |
| D4(F) rồi D5 | `D5` chỉ được đánh giá trong `catch`. |
| D4(T), D5(T) rồi S8/S9 | Nhánh `D5(T)` ném lại ngoại lệ tại `S7`. |

Việc `D1` có ba toán hạng và `D2` có hai toán hạng không được mở rộng thành các điểm quyết định riêng trong V(G) của nhóm. Khi viết JUnit có thể bổ sung ca kiểm tra đánh giá ngắn mạch, nhưng sáu đường trên là bộ đường cơ sở được giao.

## 3. `PetValidator.validate`

### 3.1 Đánh số câu lệnh và điểm quyết định

| Nút | Dòng nguồn | Câu lệnh hoặc điều kiện |
| --- | --- | --- |
| B | 39 | Bắt đầu `validate(obj, errors)`. |
| S1 | 40 | Ép `obj` thành `Pet`. |
| S2 | 41 | Lấy `name = pet.getName()`. |
| D1 | 43 | `!StringUtils.hasText(name)`? |
| S3 | 44 | Báo lỗi `name.required`. |
| D2 | 46 | Nếu D1 sai: `name.length() > 30`? |
| S4 | 47 | Báo lỗi `name.size`. |
| D3 | 51 | `pet.isNew() && pet.getType() == null`? |
| S5 | 52 | Báo lỗi `type.required`. |
| D4 | 56 | `pet.getBirthDate() == null`? |
| S6 | 57 | Báo lỗi `birthDate.required`. |
| X | 59 | Kết thúc, không trả giá trị. |

`D2` là nhánh `else if` của D1: khi D1 đúng thì D2 **không được đánh giá**. D3 và D4 vẫn được đánh giá sau phần kiểm tra tên, nên một lần gọi có thể ghi nhiều lỗi trường.

### 3.2 CFG

```mermaid
flowchart TD
    B([Bắt đầu]) --> S1[S1: Ép kiểu Pet]
    S1 --> S2[S2: Lấy tên]
    S2 --> D1{D1: Tên rỗng / chỉ khoảng trắng?}
    D1 -- T --> S3[S3: Báo name.required]
    D1 -- F --> D2{D2: Tên dài hơn 30?}
    D2 -- T --> S4[S4: Báo name.size]
    S3 --> D3{D3: Thú mới và thiếu loại?}
    S4 --> D3
    D2 -- F --> D3
    D3 -- T --> S5[S5: Báo type.required]
    D3 -- F --> D4{D4: Thiếu ngày sinh?}
    S5 --> D4
    D4 -- T --> S6[S6: Báo birthDate.required]
    D4 -- F --> X([Kết thúc])
    S6 --> X
```

Ảnh PNG: [pet-validator-cfg.png](diagrams/pet-validator-cfg.png).

### 3.3 Độ phức tạp chu trình

| Điểm | Quyết định | Số điểm |
| --- | --- | ---: |
| D1 | `if` tên không có chữ | 1 |
| D2 | `else if` tên quá 30 ký tự | 1 |
| D3 | `if` thú mới và loại trống, gồm điều kiện `&&` | 1 |
| D4 | `if` ngày sinh trống | 1 |
| **Tổng** | **4 điểm quyết định; V(G) = 4 + 1** | **5** |

### 3.4 Năm đường cơ sở cần test

| ID đường | Chuỗi nút chính (bỏ `B`, `X`) | Dữ liệu/thiết lập để đi qua | Kết quả mong đợi từ mã | Khả thi? |
| --- | --- | --- | --- | --- |
| WB-validate-P1 | S1, S2, D1(F), D2(F), D3(F), D4(F) | Thú mới tên `Buddy`, loại `cat`, ngày sinh `D-1` | `Errors` không có lỗi | Có |
| WB-validate-P2 | S1, S2, D1(T), S3, D3(F), D4(F) | Thú mới có tên chỉ khoảng trắng; loại và ngày hợp lệ | Có lỗi `name.required`; D2 bị bỏ qua | Có |
| WB-validate-P3 | S1, S2, D1(F), D2(T), S4, D3(F), D4(F) | Tên `A` lặp 31 ký tự; loại và ngày hợp lệ | Có lỗi `name.size` | Có |
| WB-validate-P4 | S1, S2, D1(F), D2(F), D3(T), S5, D4(F) | Thú mới tên hợp lệ, không có loại, ngày hợp lệ | Có lỗi `type.required` | Có |
| WB-validate-P5 | S1, S2, D1(F), D2(F), D3(F), D4(T), S6 | Thú mới tên và loại hợp lệ, ngày sinh `null` | Có lỗi `birthDate.required` | Có |

Các đường có thể chạy bằng `PetValidator` và `MapBindingResult`, không cần Spring context, MySQL hoặc trình duyệt. Mỗi đường chỉ làm sai một trường để dễ xác định nhánh; có thể thêm một ca nhiều trường sai để xác nhận `D3` và `D4` vẫn chạy sau lỗi tên.

### 3.5 Các tổ hợp đường không khả thi và quan sát thêm

| Tổ hợp | Vì sao không khả thi hoặc ý nghĩa |
| --- | --- |
| D1(T) rồi D2(T/F) | `else if` chỉ chạy khi D1 sai; tên rỗng không được gọi `length()`. |
| D1(F), D2(T), rồi `name.required` | Nhánh quá dài chỉ báo `name.size`, không báo `required`. |
| Pet đã lưu (`isNew() == false`) và D3(T) | Điều kiện D3 luôn sai đối với thú đã lưu, kể cả khi `type == null`. |

**Quan sát bổ sung ngoài năm đường cơ sở:** tạo thú đã có ID nhưng `type == null`, với tên và ngày hợp lệ. Mã hiện tại đi qua D3(F) và không báo lỗi loại. Điều này liên quan đến yêu cầu SRS “loại thú bắt buộc khi sửa”, nên khi viết test có thể thêm một ca riêng để chứng minh hành vi hiện tại; nếu kiểm thử hộp đen tái hiện được trên web/MySQL, ghi thành lỗi. Ca bổ sung không làm thay đổi V(G) = 5.

## 4. Bàn giao cho bước viết JUnit

| Hàm | Số đường cơ sở khả thi | Cách dự kiến tạo dữ liệu | Điều cần khẳng định |
| --- | ---: | --- | --- |
| `processCreationForm` | 6 | `@WebMvcTest`, `MockMvc`, `@MockitoBean` cho lớp lưu trữ; dùng Mockito làm `saveAndFlush` ném `DataIntegrityViolationException` với hai loại thông điệp | Giao diện hoặc đường chuyển trang, mã lỗi trường, thông báo tạm thời, số lần lưu; P6 xác nhận ngoại lệ được ném lại |
| `PetValidator.validate` | 5 | Khởi tạo `Pet`, `PetType`, `MapBindingResult` trực tiếp | Mã lỗi theo trường và trường hợp hợp lệ không có lỗi |

Tổng số đường cơ sở được thiết kế: **11**. Hai file JUnit mới có đuôi `WhiteBoxTests` cùng gói `owner` đã được chạy riêng; kết quả thực tế ở [05-whitebox-results.vi.md](05-whitebox-results.vi.md). Tài liệu này không phải báo cáo độ phủ JaCoCo.
