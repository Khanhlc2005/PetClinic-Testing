# Độ phủ JaCoCo (Trung)

Lệnh: `./mvnw verify -DrunKnownBugs=true -Dmaven.test.failure.ignore=true -Dtest='VisitControllerWhiteBoxTests,VetControllerWhiteBoxTests,PetTypeFormatterWhiteBoxTests'` (JaCoCo đã cấu hình sẵn trong `pom.xml`, báo cáo ở `target/site/jacoco/`). `-Dmaven.test.failure.ignore=true` cần thiết vì có 1 test không đạt (BUG-T01); nếu không báo cáo JaCoCo không được tạo.
Số liệu trích từ `target/site/jacoco/jacoco.xml` cho đúng 4 hàm, tính khi chỉ chạy 28 test hộp trắng của Trung.

| Hàm | Dòng phủ | Nhánh phủ | Lệnh (instruction) phủ | Độ phức tạp JaCoCo | V(G) của nhóm |
|---|---|---|---|---|---|
| `VisitController.processNewVisitForm` | 8/8 (100%) | 6/6 (100%) | 34/34 | 4 | 3 |
| `VisitController.loadPetWithVisit` | 10/10 (100%) | 2/2 (100%) | 45/45 | 2 | 3 |
| `VetController.showVetList` | 5/5 (100%) | 4/4 (100%) | 27/27 | 3 | 2 |
| `PetTypeFormatter.parse` | 6/6 (100%) | 4/4 (100%) | 29/29 | 3 | 3 |

Ghi chú về độ phức tạp JaCoCo khác V(G) của nhóm (theo quy ước ghi trong báo cáo, không phải mâu thuẫn):
- `processNewVisitForm` và `showVetList`: JaCoCo tách `&&` và `||` thành nhiều nhánh bytecode (4 và 3), còn nhóm tính điều kiện ghép là một điểm quyết định (3 và 2).
- `loadPetWithVisit`: `orElseThrow` không tạo nhánh bytecode trong hàm (phần ném lỗi nằm trong lambda), nên JaCoCo tính 2; nhóm tính `orElseThrow` là một điểm quyết định (3).
- `parse`: vòng `for` và `if` cho 3 bằng nhau.

Độ phủ nhánh đạt 100% vì lớp test có cả test cho `date == null` (WB-processNewVisitForm-P1_nullDate, hiện đang không đạt); độ phủ đo việc đường được thực thi, không phản ánh test đạt hay không.
Chỉ chạy lớp test của Trung; không chạy `./mvnw verify` toàn bộ (có các test có sẵn dùng Docker như `PostgresIntegrationTests`, không thuộc phần việc này và máy này không có Docker).
