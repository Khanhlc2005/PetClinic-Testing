# Kết quả kiểm thử hộp trắng (Khánh Bùi)

Người chạy: Khánh Bùi. Lệnh: `./mvnw test -Dtest='*WhiteBoxTests'`.
Kết quả: **15/15 đạt, 0 lỗi**. Tên phương thức Java dùng dấu gạch dưới (`WB_processFindForm_P1`) tương ứng mã `WB-processFindForm-P1`.

Cách tính V(G) = số điểm quyết định + 1. Điều kiện ghép `&&`, `||` tính là một điểm.

## 1. `OwnerController.processFindForm`, V(G) = 6

File: `OwnerControllerWhiteBoxTests.java` (`@WebMvcTest`, `@MockitoBean OwnerRepository`, `MockMvc`).
Điểm quyết định: D1 `lastName == null`, D2 `page < 1 || page > max(totalPages,1)`, D3 `!lastName.isEmpty()`, D4 `ownersResults.isEmpty()`, D5 `getTotalElements() == 1`.

| ID | Đường đi | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|---|
| WB-processFindForm-P1 | S1, D1(F), S3, S4, D2(F), D4(F), D5(F), S12 | Tìm theo họ, nhiều kết quả | `lastName=Davis`, repo trả 2 chủ nuôi | view `owners/ownersList`, `totalItems=2` | đúng như mong đợi | Đạt |
| WB-processFindForm-P2 | S1, D1(T), S2, S4, D2(F), D4(F), D5(F), S12 | Không gửi họ, tìm bằng chuỗi rỗng | không có `lastName`, repo trả 3 chủ nuôi | view `owners/ownersList`, repo được gọi với `""` | đúng như mong đợi | Đạt |
| WB-processFindForm-P3 | S1, D1(F), S3, S4, D2(T), S5, D3(T), S6, S7 | Trang vượt quá, giữ họ | `lastName=Davis`, `page=99` | redirect `/owners?page=1&lastName=Davis` | đúng như mong đợi | Đạt |
| WB-processFindForm-P4 | S1, D1(T), S2, S4, D2(T), S5, D3(F), S7 | Trang 0, không có họ | `page=0` | redirect `/owners?page=1` | đúng như mong đợi | Đạt |
| WB-processFindForm-P5 | S1, D1(F), S3, S4, D2(F), D4(T), S8, S9 | Không tìm thấy | `lastName=Zzzz`, repo trả trang rỗng | view `owners/findOwners`, lỗi trường `lastName` (mã `notFound`) | đúng như mong đợi | Đạt |
| WB-processFindForm-P6 | S1, D1(F), S3, S4, D2(F), D4(F), D5(T), S10, S11 | Đúng 1 kết quả | `lastName=Franklin`, repo trả 1 chủ nuôi (id 1) | redirect `/owners/1` | đúng như mong đợi | Đạt |

## 2. `Owner.getPet(String name, boolean ignoreNew)`, V(G) = 4

File: `OwnerGetPetWhiteBoxTests.java` (không dùng Spring).
Điểm quyết định: D1 vòng `for`, D2 `compName != null && compName.equalsIgnoreCase(name)`, D3 `!ignoreNew || !pet.isNew()`.

| ID | Đường đi | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt? |
|---|---|---|---|---|---|---|
| WB-getPet-P1 | D1 không lặp, S3 | Không có thú | chủ nuôi không thú, `"Leo"`, false | `null` | `null` | Đạt |
| WB-getPet-P2 | D1, S1, D2(F), D1, S3 | Một thú tên khác | thú `Max`, tìm `"Leo"`, false | `null` | `null` | Đạt |
| WB-getPet-P3 | D1, S1, D2(T), D3(F), D1, S3 | Thú trùng tên nhưng mới | thú `Leo` chưa lưu (id null), `ignoreNew=true` | `null` | `null` | Đạt |
| WB-getPet-P4 | D1, S1, D2(T), D3(T), S2 | Trùng tên khác hoa thường | thú `Leo` id 1, tìm `"lEO"`, false | trả đúng thú đó | đúng thú đó | Đạt |
| WB-getPet-L0 | Vòng lặp 0 lần | Biên vòng lặp | chủ nuôi không thú | `null` | `null` | Đạt |
| WB-getPet-L1 | Vòng lặp 1 lần | Biên vòng lặp | 1 thú `Max` | `null` | `null` | Đạt |
| WB-getPet-L2 | Vòng lặp 2 lần, không khớp | Biên vòng lặp | `Max`, `Rosy`, tìm `"Leo"` | `null` | `null` | Đạt |
| WB-getPet-Lmatch2 | Khớp ở lần lặp thứ 2 | Biên vòng lặp | `Max`, `Leo`, tìm `"Leo"` | trả `Leo` | trả `Leo` | Đạt |
| WB-getPet-NullName | D2 sai do `compName == null` | Thú có tên `null` | thú tên `null` | `null` | `null` | Đạt |

Ghi chú: P1 và L0 có cùng dữ liệu vì cùng đi qua đường "không lặp"; P2 và L1 cũng tương tự. Hai nhóm vẫn giữ riêng để đối chiếu giữa kiểm thử đường cơ sở và kiểm thử vòng lặp.
