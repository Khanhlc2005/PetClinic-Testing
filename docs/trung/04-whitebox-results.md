# Kết quả kiểm thử hộp trắng (Trung)

Người chạy: Trung. Lệnh: `./mvnw test -DrunKnownBugs=true -Dtest='VisitControllerWhiteBoxTests,VetControllerWhiteBoxTests,PetTypeFormatterWhiteBoxTests'` (cờ `-DrunKnownBugs=true` bật `WB_processNewVisitForm_P1_nullDate`; không có cờ thì test này bị bỏ qua để CI không đỏ, còn lại 27 test chạy và đều đạt).
Kết quả: **28 test, 27 đạt, 1 không đạt** (WB-processNewVisitForm-P1_nullDate, lỗi BUG-T01). Kỳ vọng lấy từ SRS (`01-srs-uc07-uc08.md`), không sửa sau khi chạy.
Tên phương thức Java dùng gạch dưới (`WB_processNewVisitForm_P1`) tương ứng mã `WB-processNewVisitForm-P1`.

Cách tính V(G) = số điểm quyết định + 1. Mỗi `if`, vòng lặp, `catch`, `orElseThrow` là một điểm; điều kiện ghép `&&`, `||` tính là một. Kiểm tra lại bằng công thức E − N + 2 trên CFG.
Số V(G) đếm được trùng bảng phân công: 3, 3, 2, 3 (tổng 11).

## 1. `VisitController.processNewVisitForm`, V(G) = 3

File: `owner/VisitControllerWhiteBoxTests.java` (`@WebMvcTest(VisitController.class)`, `@MockitoBean OwnerRepository`, `MockMvc`).

Đánh số câu lệnh: S1 vào hàm (chủ nuôi và lịch khám đã được `loadPetWithVisit` và bộ gán dữ liệu chuẩn bị); S2 `result.rejectValue("date", "typeMismatch.visitDate")`; S3 `return "pets/createOrUpdateVisitForm"`; S4 `owner.addVisit(petId, visit)`; S5 `owners.save(owner)`; S6 `addFlashAttribute("message", ...)`; S7 `return "redirect:/owners/{ownerId}"`.
Điểm quyết định: D1 `visit.getDate() != null && !visit.getDate().isAfter(LocalDate.now())`; D2 `result.hasErrors()`.

```mermaid
flowchart TD
    S1([S1 vào hàm]) --> D1{D1 date khác null<br/>và không sau hôm nay?}
    D1 -- T --> S2[S2 rejectValue date]
    D1 -- F --> D2
    S2 --> D2{D2 hasErrors?}
    D2 -- T --> S3[S3 trả về form] --> X1([ra])
    D2 -- F --> S4[S4 addVisit] --> S5[S5 save] --> S6[S6 flash message] --> S7[S7 redirect] --> X2([ra])
```

E = 11, N = 10 (9 nút + nút ra), E − N + 2 = 3 = số điểm quyết định + 1.

Đường không khả thi (không thuộc tập cơ sở): S1, D1(T), S2, D2(F), S4..S7. Sau S2 luôn có lỗi nên D2 luôn đúng.

| ID | Đường đi | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|---|
| WB-processNewVisitForm-P1 | S1, D1(F), D2(F), S4, S5, S6, S7 | Ngày mai, mô tả hợp lệ | `date=ngày mai`, `description=Checkup` | redirect `/owners/1`, flash "Your visit has been booked", `save(owner)` được gọi, thú có 1 lịch khám mô tả `Checkup` | đúng như mong đợi | Đạt |
| WB-processNewVisitForm-P2 | S1, D1(F), D2(T), S3 | Mô tả trống | `date=ngày mai`, `description=` | view `pets/createOrUpdateVisitForm`, lỗi trường `description`, không gọi `save` | đúng như mong đợi | Đạt |
| WB-processNewVisitForm-P3 | S1, D1(T), S2, D2(T), S3 | Ngày hôm qua | `date=hôm qua`, `description=Checkup` | view form, lỗi trường `date` mã `typeMismatch.visitDate`, không `save` | đúng như mong đợi | Đạt |
| WB-processNewVisitForm-P3_today | như P3 | Biên của D1: hôm nay | `date=hôm nay` | như P3 (hôm nay không phải ngày sau hôm nay) | đúng như mong đợi | Đạt |
| WB-processNewVisitForm-P1_nullDate | S1, D1(F do `date == null`), ... | Phủ điều kiện `date != null` sai: ngày để trống | `date=` (rỗng), `description=Checkup` | Theo FR-07-02: view form, lỗi trường `date`, không `save` | Hàm vẫn lưu và trả redirect (mã 302), không có lỗi trường `date` | **Không đạt** (BUG-T01) |

## 2. `VisitController.loadPetWithVisit`, V(G) = 3

File cùng lớp ở trên; gọi thẳng phương thức với `OwnerRepository` giả.

Đánh số: S1 `owners.findById(ownerId)`; S2 ném `IllegalArgumentException("Owner not found ...")` (nhánh của `orElseThrow`); S3 `owner.getPet(petId)`; S4 ném `IllegalArgumentException("Pet with id ... not found ...")`; S5 `model.put("pet", ...)`, `model.put("owner", ...)`; S6 `new Visit()` và `pet.addVisit(visit)`; S7 `return visit`.
Điểm quyết định: D1 `orElseThrow` (không có chủ nuôi); D2 `pet == null`.

```mermaid
flowchart TD
    S1([S1 findById]) --> D1{D1 không có chủ nuôi?}
    D1 -- T --> S2[S2 ném IllegalArgumentException] --> X1([ra])
    D1 -- F --> S3[S3 owner.getPet] --> D2{D2 pet == null?}
    D2 -- T --> S4[S4 ném IllegalArgumentException] --> X2([ra])
    D2 -- F --> S5[S5 đưa pet, owner vào model] --> S6[S6 tạo Visit, addVisit] --> S7[S7 return visit] --> X3([ra])
```

E − N + 2 = 3. Không có đường không khả thi. Ghi chú: JaCoCo coi `orElseThrow` không phải nhánh bytecode (lambda tính riêng), nên độ phức tạp JaCoCo là 2; theo quy ước nhóm V(G) = 3.

| ID | Đường đi | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|---|
| WB-loadPetWithVisit-P1 | S1, D1(F), S3, D2(F), S5, S6, S7 | Chủ nuôi và thú đều có | owner 1, pet 1 | model có `owner`, `pet`; trả `Visit` mới với ngày = ngày mai; lịch khám đã gắn vào thú | đúng như mong đợi | Đạt |
| WB-loadPetWithVisit-P2 | S1, D1(T), S2 | Không có chủ nuôi | owner 9999 | ném `IllegalArgumentException` (thông báo chứa 9999), model rỗng | đúng như mong đợi | Đạt |
| WB-loadPetWithVisit-P3 | S1, D1(F), S3, D2(T), S4 | Thú không thuộc chủ nuôi | owner 1, pet 77 | ném `IllegalArgumentException` (thông báo chứa 77), model rỗng | đúng như mong đợi | Đạt |
| WB-loadPetWithVisit-noSave | như P1 | Hàm chỉ đọc, không ghi | owner 1, pet 1 | `save` không được gọi | đúng như mong đợi | Đạt |

Ghi chú thiết kế: hàm ném `IllegalArgumentException` (P2, P3). Theo SRS (FR-07-09) người dùng phải nhận 404; ở mức hàm kỳ vọng "ném ngoại lệ" là mô tả đúng hành vi hiện có của hàm, còn việc ngoại lệ này thành 500 thay vì 404 được kiểm ở hộp đen (BB-07-13..16, BUG-T02).

## 3. `VetController.showVetList`, V(G) = 2

File: `vet/VetControllerWhiteBoxTests.java` (gọi thẳng phương thức, `VetRepository` giả cắt theo trang 5 bác sĩ như JPA thật).

Đánh số: S1 `findPaginated(page)`; S2 `addAttribute("page", 1)` và `return "redirect:/vets.html"`; S3 `return addPaginationModel(...)` (view `vets/vetList`).
Điểm quyết định: D1 `page < 1 || page > Math.max(totalPages, 1)`.

```mermaid
flowchart TD
    S1([S1 findPaginated]) --> D1{D1 page < 1<br/>hoặc page > max totalPages, 1}
    D1 -- T --> S2[S2 redirect trang 1] --> X1([ra])
    D1 -- F --> S3[S3 đưa dữ liệu vào model, trả view] --> X2([ra])
```

E − N + 2 = 2. Không có đường không khả thi.

| ID | Đường đi | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|---|
| WB-showVetList-P1 | S1, D1(F), S3 | Trang hợp lệ | 6 bác sĩ, `page=1` | `vets/vetList`; `currentPage=1`, `totalPages=2`, `totalItems=6`, 5 bác sĩ; không có thuộc tính redirect | đúng như mong đợi | Đạt |
| WB-showVetList-P2 | S1, D1(T), S2 | Vượt trang cuối | 6 bác sĩ, `page=99` | `redirect:/vets.html`, `page=1`, không có `listVets` | đúng như mong đợi | Đạt |

Giá trị biên bổ sung (phủ điều kiện ghép của D1; cùng đường P1 hoặc P2):

| ID | Điều kiện của D1 | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|
| WB-showVetList-B0 | `page < 1` đúng (biên 0) | `page=0`, 6 bác sĩ | redirect trang 1 | đúng | Đạt |
| WB-showVetList-BNegative | `page < 1` đúng | `page=-1` | redirect trang 1 | đúng | Đạt |
| WB-showVetList-BLast | cả hai vế sai (biên trang cuối) | `page=2` (trang cuối), 6 bác sĩ | view, 1 bác sĩ | đúng | Đạt |
| WB-showVetList-BLastPlus1 | vế `page > ...` đúng (trang cuối + 1) | `page=3` | redirect trang 1 | đúng | Đạt |
| WB-showVetList-Exactly5 | biên 5 bác sĩ | 5 bác sĩ, `page=1` rồi `page=2` | trang 1 hợp lệ, `totalPages=1`; trang 2 redirect | đúng | Đạt |
| WB-showVetList-EmptyPage1 | `Math.max(0, 1) = 1` | 0 bác sĩ, `page=1` | view với danh sách rỗng, `totalPages=0` | đúng | Đạt |
| WB-showVetList-EmptyPage2 | `page > 1` đúng khi rỗng | 0 bác sĩ, `page=2` | redirect trang 1 | đúng | Đạt |

## 4. `PetTypeFormatter.parse`, V(G) = 3 (kiểm thử vòng lặp)

File: `owner/PetTypeFormatterWhiteBoxTests.java` (không dùng Spring; `PetTypeRepository` giả).

Đánh số: S1 `types.findPetTypes()`; S2 lấy phần tử tiếp theo của vòng lặp (`type`); S3 `return type`; S4 `throw new ParseException("type not found: " + text, 0)`.
Điểm quyết định: D1 vòng `for` (còn phần tử?); D2 `Objects.equals(type.getName(), text)`.

```mermaid
flowchart TD
    S1([S1 findPetTypes]) --> D1{D1 còn loại thú?}
    D1 -- T --> S2[S2 type = phần tử tiếp] --> D2{D2 tên bằng text?}
    D2 -- T --> S3[S3 return type] --> X1([ra])
    D2 -- F --> D1
    D1 -- F --> S4[S4 ném ParseException] --> X2([ra])
```

E − N + 2 = 3. Không có đường không khả thi.

| ID | Đường đi | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|---|
| WB-parse-P1 | S1, D1(F), S4 | Không có loại thú | danh sách rỗng, `"cat"` | `ParseException` "type not found: cat" | đúng | Đạt |
| WB-parse-P2 | S1, D1(T), S2, D2(T), S3 | Loại đầu khớp | `[cat, dog]`, `"cat"` | trả đúng đối tượng `cat` | đúng | Đạt |
| WB-parse-P3 | S1, D1(T), S2, D2(F), D1(F), S4 | Một loại, không khớp | `[cat]`, `"dog"` | `ParseException` "type not found: dog" | đúng | Đạt |

Kiểm thử vòng lặp (0, 1, 2 lần lặp, khớp ở lần thứ 2, lần cuối):

| ID | Số lần lặp | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|
| WB-parse-L0 | 0 | rỗng, `"lizard"` | `ParseException` | đúng | Đạt |
| WB-parse-L1 | 1 (khớp ngay) | `[cat]`, `"cat"` | trả `cat` | đúng | Đạt |
| WB-parse-L2 | 2 (không khớp cả hai) | `[cat, dog]`, `"bird"` | `ParseException` | đúng | Đạt |
| WB-parse-Lmatch2 | 2 (khớp ở lần thứ 2) | `[cat, dog]`, `"dog"` | trả `dog` | đúng | Đạt |
| WB-parse-LmatchLast | n = 6 (khớp ở lần cuối) | 6 loại, `"snake"` | trả `snake` | đúng | Đạt |
| WB-parse-NullText | 1, `text` null | `[cat]`, `null` | `ParseException`, không NPE | đúng | Đạt |
| WB-parse-NullTypeName | 1, tên loại null | `[(null)]`, `"cat"` | `ParseException`, không NPE | đúng | Đạt |

Ghi chú: P1 và L0 cùng dữ liệu, P3 là trường hợp 1 lần lặp không khớp; giữ riêng để đối chiếu đường cơ sở và kiểm thử vòng lặp (giống cách của Khánh với `getPet`). Chưa kiểm tra vòng lặp "n − 1, n, n + 1" lớn vì số loại thú thực tế là 6.

## Tổng hợp

| Hàm | V(G) | Số đường cơ sở khả thi | Số test | Đạt | Không đạt |
|---|---|---|---|---|---|
| `processNewVisitForm` | 3 | 3 | 5 | 4 | 1 |
| `loadPetWithVisit` | 3 | 3 | 4 | 4 | 0 |
| `showVetList` | 2 | 2 | 9 | 9 | 0 |
| `PetTypeFormatter.parse` | 3 | 3 | 10 | 10 | 0 |
| **Cộng** | **11** | **11** | **28** | **27** | **1** |
