# Độ phủ JaCoCo (Khánh Bùi)

Lệnh: `./mvnw verify -Dtest='OwnerControllerWhiteBoxTests,OwnerGetPetWhiteBoxTests'` (JaCoCo đã cấu hình sẵn trong `pom.xml`, báo cáo ở `target/site/jacoco/`).
Chỉ trích số liệu của hai method thuộc phần của Khánh, tính khi chỉ chạy 15 test hộp trắng. Chạy thêm `OwnerControllerTests` có sẵn thì số liệu giống hệt.

| Method | Dòng phủ | Nhánh phủ | Lệnh (instruction) phủ |
|---|---|---|---|
| `OwnerController.processFindForm` | 17/17 (100%) | 12/12 (100%) | 71/71 |
| `Owner.getPet(String, boolean)` | 7/7 (100%) | 10/10 (100%) | 30/30 |

Ghi chú:
- JaCoCo tính độ phức tạp `processFindForm` là 7 vì tách `page < 1 || page > ...` thành 2 nhánh bytecode. Theo cách tính trong tài liệu (điều kiện ghép là một điểm quyết định) V(G) = 6.
- `getPet(String)` phủ đủ vì gọi `getPet(name, false)`. `getPet(Integer)` là method khác, không thuộc phạm vi.
- `./mvnw verify` chạy toàn bộ có 2 test lỗi ở `PostgresIntegrationTests`, là test có sẵn của PetClinic gốc (tự khởi động Postgres bằng docker compose, lỗi do môi trường máy). Không thuộc phần của Khánh nên báo cáo trên chạy riêng các lớp test liên quan.
