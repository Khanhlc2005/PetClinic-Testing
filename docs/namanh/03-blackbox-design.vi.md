# Thiết kế kiểm thử hộp đen — UC05 Thêm thú cưng và UC06 Sửa thú cưng

**Người phụ trách:** Nam Anh  
**Trạng thái:** Đã thiết kế và thực thi 27 ca; 18 đạt, 9 không đạt  
**Cơ sở yêu cầu:** [SRS UC05–UC06](srs-uc05-uc06.vi.md)  
**Môi trường dự kiến khi thực thi:** Spring PetClinic chạy cấu hình `mysql`, MySQL với dữ liệu mẫu của dự án, trình duyệt Chrome và công cụ gửi yêu cầu HTTP khi cần gửi dữ liệu mà biểu mẫu không cho nhập.

## 1. Phạm vi và quy ước thực thi

Tài liệu này thiết kế **27 ca kiểm thử hộp đen**: 17 ca cho UC05 và 10 ca cho UC06. Con số cao hơn mức 22–25 dự kiến ban đầu để kiểm tra riêng việc lưu tên sau chuẩn hóa và mã chủ nuôi không tồn tại khi sửa. Kết quả mong đợi lấy từ SRS, không lấy từ hành vi hiện tại của mã nguồn. Kết quả thực tế được điền sau khi chạy từng ca trên MySQL mẫu sạch; xem [báo cáo thực thi](09-blackbox-results.vi.md) và bằng chứng kèm theo.

Trước khi chạy mỗi ca, đặt lại dữ liệu MySQL rồi khởi động lại ứng dụng. Có thể thay việc đặt lại toàn bộ bằng một fixture độc lập tái tạo đúng điều kiện trước, nhưng phải ghi lại cách làm. Không dùng dữ liệu do ca trước tạo ra, trừ khi điều kiện trước của ca đó ghi rõ. Sau ca thành công, kiểm tra cả giao diện và dữ liệu đã lưu khi cần chứng minh không tạo trùng hoặc không sửa nhầm thú. Việc đọc dữ liệu bằng HTTP hoặc SQL là để đối chiếu kết quả, không dùng thông tin về nhánh xử lý bên trong để quyết định đạt/không đạt.

**Dữ liệu mẫu MySQL:** chủ nuôi 1 là George Franklin, có thú `Leo` (pet ID 1, loại `cat`); chủ nuôi 2 là Betty Davis, có `Basil`; chủ nuôi 3 là Eduardo Rodriquez, có `Rosy` (pet ID 3) và `Jewel` (pet ID 4), cả hai loại `dog`. Danh sách loại có `cat`, `dog`, `lizard`, `snake`, `bird`, `hamster`. Không giả định ID của thú mới tạo; xác định thú theo chủ nuôi và tên duy nhất.

**Ngày động:** `D` là ngày hiện tại theo môi trường ứng dụng tại thời điểm chạy; `D-1` là hôm qua, `D+1` là ngày mai. Trước khi chạy, ghi ngày thực tế tương ứng theo `yyyy-MM-dd`. Nếu ngày đổi trong lúc chạy, tính lại ba giá trị; không dùng ngày cố định để kiểm tra biên hôm qua/hôm nay/ngày mai.

**Dữ liệu mặc định khi một ca không ghi khác:** tên riêng chưa tồn tại `NamAnhPet_<mã ca>` (thay `<mã ca>` bằng số ca), ngày sinh `D-1`, loại `cat`. Các tên này ngắn hơn 30 ký tự. Với UC06, dữ liệu ban đầu của thú được lấy từ DB mẫu; chỉ thay trường được nêu trong ca. Tên 30 và 31 ký tự lần lượt là `A` lặp 30 và 31 lần.

**Cách thực hiện tham chiếu trong bảng:**

- `A(ownerId)`: mở `/owners/{ownerId}`, chọn **Thêm thú cưng** (nút `Add New Pet`), kiểm tra biểu mẫu và chủ nuôi hiển thị, nhập dữ liệu rồi gửi. Nếu ca chỉ kiểm tra mở biểu mẫu, dừng trước khi gửi.
- `E(ownerId, petId)`: mở `/owners/{ownerId}`, chọn **Sửa thú cưng** (nút `Edit Pet`) của thú chỉ định, kiểm tra dữ liệu được điền sẵn, chỉnh các trường được nêu rồi gửi.
- `POST-A(ownerId)`: gửi HTTP POST tới `/owners/{ownerId}/pets/new` với các trường form `name`, `birthDate`, `type` được ghi trong ca. Trường ghi “không gửi” thực sự bị bỏ khỏi request.
- `POST-E(ownerId, petId)`: gửi HTTP POST tới `/owners/{ownerId}/pets/{petId}/edit` với các trường form tương ứng. Dùng GET form trước để lấy cookie hoặc token nếu môi trường yêu cầu.
- `GET-404`: mở URL được ghi trong ca và kiểm tra mã HTTP cùng trang lỗi.

Nếu trình duyệt chặn dữ liệu sai trước khi gửi (ví dụ trường ngày dạng `date`), dùng yêu cầu HTTP như chỉ dẫn trong ca kiểm thử để kiểm tra phía máy chủ. Không coi việc trình duyệt chặn là bằng chứng rằng máy chủ đã đáp ứng yêu cầu.

## 2. Phân vùng tương đương

| Trường/điều kiện | Phân vùng hợp lệ | Phân vùng không hợp lệ | Ca đại diện |
| --- | --- | --- | --- |
| Tên sau khi bỏ khoảng trắng đầu/cuối | Có chữ, dài 1–30 ký tự, chưa trùng trong cùng chủ | Rỗng; chỉ có khoảng trắng; dài từ 31 ký tự | BB-05-01–05, 17; BB-06-04 |
| Tên trùng trong cùng chủ | Tên mới; khi sửa được giữ tên của chính thú đó | Trùng tên thú khác, kể cả khác hoa/thường; ` Leo ` trùng `Leo` sau chuẩn hóa | BB-05-06, 08; BB-06-02, 03 |
| Dấu trong tên | `Leo` và `Léo` là hai tên khác nhau theo SRS | Không áp dụng một phân vùng lỗi riêng | BB-05-07 |
| Phạm vi chủ nuôi | Tên giống thú của chủ khác vẫn hợp lệ | Tên giống thú trong cùng chủ không hợp lệ | BB-05-06, 15 |
| Ngày sinh | Ngày đúng định dạng, không sau `D` | Không gửi; sai định dạng; sau `D` | BB-05-01, 09–12; BB-06-05, 06 |
| Loại thú | Một giá trị trong danh sách loại | Không gửi; giá trị không có trong danh sách | BB-05-13, 14; BB-06-07 |
| Mã chủ nuôi/thú | Chủ và thú có thật; thú thuộc chủ trên URL | Chủ không tồn tại; thú không tồn tại; thú thuộc chủ khác | BB-05-16; BB-06-08–10 |

## 3. Phân tích giá trị biên

| Biên | Dữ liệu kiểm tra | Kết quả mong đợi | Ca |
| --- | --- | --- | --- |
| Độ dài tên tối đa | `A` lặp 30 lần | Chấp nhận và lưu đúng 30 ký tự | BB-05-04 |
| Vượt độ dài tên | `A` lặp 31 lần | Báo lỗi trường tên, không lưu | BB-05-05 |
| Tên sau chuẩn hóa | ` Leo ` khi chủ 1 đã có `Leo` | Bỏ khoảng trắng, phát hiện trùng, không lưu | BB-05-08 |
| Lưu tên sau chuẩn hóa | `  NamAnhTrim  ` khi chưa có tên đó | Lưu tên `NamAnhTrim`, không lưu khoảng trắng hai đầu | BB-05-17 |
| Ngày trước hôm nay | `D-1` | Chấp nhận | BB-05-01 |
| Ngày đúng hôm nay | `D` | Chấp nhận | BB-05-09 |
| Ngày sau hôm nay | `D+1` | Báo lỗi ngày sinh, không lưu | BB-05-10; BB-06-06 |

## 4. Bảng quyết định

Quy ước: `H` = hợp lệ, `K` = không hợp lệ, `T` = trùng tên thú khác của cùng chủ, `M` = tên mới hoặc tên của chính thú đang sửa, `–` = không ảnh hưởng đến kết luận của quy tắc đó. Với nhiều trường cùng sai, hệ thống báo các lỗi trường tương ứng và không lưu.

### 4.1 UC05 — Thêm thú cưng

| Điều kiện / hành động | R1 | R2 | R3 | R4 | R5 | R6 |
| --- | :---: | :---: | :---: | :---: | :---: | :---: |
| Chủ nuôi tồn tại | Có | Có | Có | Có | Có | Không |
| Tên hợp lệ về nội dung/độ dài | H | K | H | H | H | – |
| Tên trùng trong cùng chủ | M | – | T | M | M | – |
| Ngày sinh hợp lệ | H | – | – | K | H | – |
| Loại thú hợp lệ | H | – | – | – | K | – |
| **Kết quả** | **Lưu 1 thú; về chi tiết chủ** | **Báo lỗi tên; không lưu** | **Báo lỗi tên trùng; không lưu** | **Báo lỗi ngày; không lưu** | **Báo lỗi loại; không lưu** | **404; không lưu** |
| Ca kiểm thử tiêu biểu | BB-05-01, 04, 07, 09, 15, 17 | BB-05-02, 03, 05 | BB-05-06, 08 | BB-05-10, 11, 12 | BB-05-13, 14 | BB-05-16 |

### 4.2 UC06 — Sửa thú cưng

| Điều kiện / hành động | R1 | R2 | R3 | R4 | R5 | R6 | R7 |
| --- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Chủ và thú hợp lệ, đúng quan hệ | Có | Có | Có | Có | Có | Có | Không |
| Tên hợp lệ về nội dung/độ dài | H | H | H | K | H | H | – |
| Tên so với thú khác của cùng chủ | M | M (tên cũ) | T | – | M | M | – |
| Ngày sinh hợp lệ | H | H | H | – | K | H | – |
| Loại thú hợp lệ | H | H | H | – | – | K | – |
| **Kết quả** | **Cập nhật đúng thú** | **Chấp nhận dữ liệu không đổi** | **Báo lỗi tên trùng; không sửa** | **Báo lỗi tên; không sửa** | **Báo lỗi ngày; không sửa** | **Báo lỗi loại; không sửa** | **404; không sửa** |
| Ca kiểm thử tiêu biểu | BB-06-01 | BB-06-02 | BB-06-03 | BB-06-04 | BB-06-05, 06 | BB-06-07 | BB-06-08–10 |

## 5. Ca kiểm thử UC05 — Thêm thú cưng (17 ca)

Trong các bảng dưới đây, `—` ở cột mã lỗi nghĩa là ca đạt và không có mã lỗi. `P1` = dữ liệu MySQL mẫu đã đặt lại; `P2` = `P1` và chủ nuôi 1 có `Leo`; `P3` = `P1` và chủ nuôi 3 có `Rosy`, `Jewel`. Cột “Người chạy” ghi người phụ trách dự kiến.

| ID | Mã YC | Kỹ thuật | Mô tả | Điều kiện trước | Các bước | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi | Người chạy |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| BB-05-01 | FR-05-01, 02, 04, 05, 06 | BDT R1; GTB ngày | Thêm thú hợp lệ với ngày sinh hôm qua | P1; chủ 1 tồn tại | `A(1)`; xem form, gửi; mở lại `/owners/1` | Tên mặc định; `D-1`; `cat` | Form ghi George Franklin; lưu đúng 1 thú dưới chủ 1, hiện tên/ngày/loại, thông báo thành công | Lưu 1 thú tên NamAnhPet_0501, ngày D-1, loại cat; thông báo thành công. | Đạt | — | Nam Anh |
| BB-05-02 | FR-05-02, 07 | PVTĐ; BDT R2 | Tên rỗng | P1 | `POST-A(1)`; xem form và `/owners/1` | `name=`; `D-1`; `cat` | Lỗi tại tên; không có thú mới; các giá trị hợp lệ còn trên form | HTTP 200, lỗi tên rỗng; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-03 | FR-05-02, 07 | PVTĐ; BDT R2 | Tên chỉ gồm khoảng trắng | P1 | `A(1)`; gửi; xem lại chủ 1 | `name="   "`; `D-1`; `cat` | Lỗi tại tên sau chuẩn hóa; không có thú mới | Báo lỗi tên chỉ có khoảng trắng; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-04 | FR-05-02, 06 | GTB 30; BDT R1 | Tên đúng 30 ký tự | P1 | `A(1)`; gửi; mở lại chủ 1 | `name="A"×30`; `D-1`; `cat` | Lưu thành công, tên được lưu đủ 30 ký tự, đúng 1 thú mới | Lưu đủ 30 ký tự A; đúng 1 thú mới. | Đạt | — | Nam Anh |
| BB-05-05 | FR-05-02, 07 | GTB 31; BDT R2 | Tên vượt giới hạn | P1 | `A(1)`; gửi; xem lại chủ 1 | `name="A"×31`; `D-1`; `cat` | Lỗi độ dài tại tên; không lưu thú | Báo lỗi tên 31 ký tự; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-06 | FR-05-03, 07 | PVTĐ; BDT R3 | Tên trùng khác hoa/thường | P2 | `A(1)`; gửi; xem lại chủ 1 | `leo`; `D-1`; `cat` | Báo trùng tên tại trường tên; chủ 1 vẫn chỉ có một thú tên Leo | Báo trùng tên leo với Leo; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-07 | FR-05-03, 06 | PVTĐ; BDT R1 | Tên chỉ khác dấu được chấp nhận | P2 | `A(1)`; gửi; mở lại chủ 1 | `Léo`; `D-1`; `cat` | Lưu thành công thú `Léo` bên cạnh `Leo`; không báo trùng | Trang lỗi 500 do MySQL coi Léo trùng Leo; không lưu. | Không đạt | BUG-NA01 | Nam Anh |
| BB-05-08 | FR-05-02, 03, 07 | PVTĐ; GTB chuẩn hóa; BDT R3 | Khoảng trắng quanh tên trùng | P2 | `A(1)`; gửi; xem lại chủ 1 | `name=" Leo "`; `D-1`; `cat` | Bỏ khoảng trắng hai đầu; báo trùng `Leo`; không tạo thú mới | Lưu thêm tên có khoảng trắng hai đầu; trang hiển thị hai Leo. | Không đạt | BUG-NA02 | Nam Anh |
| BB-05-09 | FR-05-04, 06 | GTB ngày; BDT R1 | Ngày sinh đúng hôm nay | P1 | `A(1)`; gửi; mở lại chủ 1 | Tên mặc định; `D`; `cat` | Lưu thành công, ngày sinh đúng `D` | Lưu ngày sinh D; đúng 1 thú mới. | Đạt | — | Nam Anh |
| BB-05-10 | FR-05-04, 07 | GTB ngày; BDT R4 | Ngày sinh ngày mai | P1 | `A(1)`; gửi; xem lại chủ 1 | Tên mặc định; `D+1`; `cat` | Lỗi tại ngày sinh; không lưu thú | Báo lỗi ngày D+1; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-11 | FR-05-04, 07 | PVTĐ; BDT R4 | Không gửi ngày sinh | P1 | `POST-A(1)`; xem form và chủ 1 | Tên mặc định; không gửi `birthDate`; `cat` | Lỗi bắt buộc tại ngày sinh; không lưu thú | HTTP 200, lỗi thiếu ngày sinh; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-12 | FR-05-04, 07 | PVTĐ; BDT R4 | Ngày sinh sai định dạng | P1 | `POST-A(1)`; xem form và chủ 1 | Tên mặc định; `birthDate=2026/12/10`; `cat` | Lỗi định dạng tại ngày sinh; không lưu thú, không trả lỗi 500 | HTTP 200, lỗi sai định dạng ngày; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-13 | FR-05-05, 07 | PVTĐ; BDT R5 | Không gửi loại thú | P1 | `POST-A(1)`; xem form và chủ 1 | Tên mặc định; `D-1`; không gửi `type` | Lỗi bắt buộc tại loại thú; không lưu | HTTP 200, lỗi thiếu loại thú; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-14 | FR-05-05, 07 | PVTĐ; BDT R5 | Loại thú không có trong danh sách | P1 | `POST-A(1)`; xem form và chủ 1 | Tên mặc định; `D-1`; `type=dragon` | Lỗi tại loại thú; không lưu, không trả lỗi 500 | HTTP 200, lỗi loại dragon; MySQL không đổi. | Đạt | — | Nam Anh |
| BB-05-15 | FR-05-03, 06 | PVTĐ; BDT R1 | Tên giống thú của chủ khác | P1; chủ 1 có `Leo`, chủ 2 không có tên này | `A(2)`; gửi; mở lại chủ 2 | `Leo`; `D-1`; `cat` | Chấp nhận và lưu `Leo` cho chủ 2; thú `Leo` của chủ 1 không đổi | Lưu Leo cho chủ 2; Leo của chủ 1 không đổi. | Đạt | — | Nam Anh |
| BB-05-16 | FR-05-08 | PVTĐ ID; BDT R6 | Chủ nuôi không tồn tại | P1; không có chủ 9999 | `GET-404 /owners/9999/pets/new`; thử `POST-A(9999)` | Mã chủ `9999`; dữ liệu khác hợp lệ | Cả mở form và gửi dữ liệu đều trả 404 rõ ràng; không tạo thú | GET và POST chủ 9999 đều trả 500; không tạo thú. | Không đạt | BUG-NA03 | Nam Anh |
| BB-05-17 | FR-05-02, 06 | PVTĐ chuẩn hóa; BDT R1 | Bỏ khoảng trắng rồi lưu tên | P1; chủ 1 chưa có tên `NamAnhTrim` | `A(1)`; gửi; mở lại chủ 1 | `name="  NamAnhTrim  "`; `D-1`; `cat` | Lưu đúng một thú với tên `NamAnhTrim`; không lưu khoảng trắng ở hai đầu | MySQL lưu nguyên hai khoảng trắng đầu/cuối tên NamAnhTrim. | Không đạt | BUG-NA02 | Nam Anh |

## 6. Ca kiểm thử UC06 — Sửa thú cưng (10 ca)

| ID | Mã YC | Kỹ thuật | Mô tả | Điều kiện trước | Các bước | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi | Người chạy |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| BB-06-01 | FR-06-01, 02, 04 | BDT R1; PVTĐ | Sửa hợp lệ một thú | P3 | `E(3,3)`; kiểm tra form; đổi tên và loại; mở lại chủ 3 | `Rosy` → `Rosa`; ngày cũ; `dog` → `cat` | Form có dữ liệu cũ; chỉ pet ID 3 thành `Rosa`/`cat`; `Jewel` giữ nguyên; không tạo thú thứ ba; báo thành công | Pet ID 3 thành Rosa/cat; Jewel giữ nguyên; không thêm thú. | Đạt | — | Nam Anh |
| BB-06-02 | FR-06-02, 03, 04 | BDT R2 | Gửi lại dữ liệu không đổi | P3 | `E(3,3)`; giữ nguyên form; gửi; mở lại chủ 3 | `Rosy`; `2001-04-17`; `dog` | Chấp nhận; pet ID 3 vẫn là `Rosy` với dữ liệu cũ; không tạo thú mới | Giữ Rosy/dog, pet ID 3; không thêm thú. | Đạt | — | Nam Anh |
| BB-06-03 | FR-06-03, 05 | PVTĐ; BDT R3 | Đổi tên sang thú khác, khác hoa/thường | P3 | `E(3,3)`; đổi tên; gửi; mở lại chủ 3 | `Rosy` → `jEwEl`; ngày/loại cũ | Báo trùng tên tại trường tên; pet ID 3 vẫn là `Rosy`; `Jewel` không đổi | Báo trùng jEwEl; Rosy và Jewel không đổi. | Đạt | — | Nam Anh |
| BB-06-04 | FR-06-02, 05 | PVTĐ; BDT R4 | Sửa tên thành rỗng | P3 | `E(3,3)`; xóa tên; gửi; mở lại chủ 3 | `name=`; ngày/loại cũ | Báo lỗi bắt buộc tại tên; pet ID 3 vẫn là `Rosy` | Báo lỗi tên rỗng; Rosy không đổi. | Đạt | — | Nam Anh |
| BB-06-05 | FR-06-02, 05; FR-05-04 | PVTĐ; BDT R5 | Sửa nhưng bỏ ngày sinh | P3 | `POST-E(3,3)`; xem form và chủ 3 | `Rosy`; không gửi `birthDate`; `dog` | Báo lỗi bắt buộc tại ngày sinh; pet ID 3 giữ ngày cũ, không tạo thú | POST thiếu birthDate trả 302, không báo lỗi; dữ liệu cũ giữ nguyên. | Không đạt | BUG-NA04 | Nam Anh |
| BB-06-06 | FR-06-02, 05; FR-05-04 | GTB ngày; BDT R5 | Sửa ngày sinh thành ngày mai | P3 | `E(3,3)`; đổi ngày; gửi; mở lại chủ 3 | `Rosy`; `D+1`; `dog` | Báo lỗi tại ngày sinh; pet ID 3 giữ ngày cũ | Báo lỗi ngày D+1; Rosy không đổi. | Đạt | — | Nam Anh |
| BB-06-07 | FR-06-02, 05; FR-05-05 | PVTĐ; BDT R6 | Sửa thú với loại để trống | P3 | `POST-E(3,3)`; xem form và chủ 3 | `Rosy`; ngày cũ; không gửi `type` | Báo lỗi tại loại thú; pet ID 3 giữ loại `dog`, không trả 500 | POST thiếu type trả 302, không báo lỗi; dữ liệu cũ giữ nguyên. | Không đạt | BUG-NA04 | Nam Anh |
| BB-06-08 | FR-06-06 | PVTĐ ID; BDT R7 | ID thú không tồn tại | P3; chủ 3 không có pet 9999 | `GET-404 /owners/3/pets/9999/edit`; thử `POST-E(3,9999)` | Pet ID `9999`; dữ liệu còn lại hợp lệ | Cả mở form và gửi dữ liệu trả 404 rõ ràng; không sửa hoặc thêm thú | GET và POST pet 9999 đều trả 500; dữ liệu không đổi. | Không đạt | BUG-NA05 | Nam Anh |
| BB-06-09 | FR-06-06 | PVTĐ quan hệ; BDT R7 | ID thú có thật nhưng thuộc chủ khác | P1; pet ID 3 thuộc chủ 3, không thuộc chủ 1 | `GET-404 /owners/1/pets/3/edit`; thử `POST-E(1,3)` | Owner ID `1`, pet ID `3`; dữ liệu còn lại hợp lệ | Cả mở form và gửi dữ liệu trả 404 rõ ràng; không sửa pet ID 3 hoặc thêm thú cho chủ 1 | GET và POST pet 3 dưới chủ 1 đều trả 500; dữ liệu không đổi. | Không đạt | BUG-NA05 | Nam Anh |
| BB-06-10 | FR-06-06 | PVTĐ ID; BDT R7 | ID chủ nuôi không tồn tại khi sửa thú | P1; không có chủ 9999 | `GET-404 /owners/9999/pets/3/edit`; thử `POST-E(9999,3)` | Owner ID `9999`, pet ID `3`; dữ liệu còn lại hợp lệ | Cả mở form và gửi dữ liệu trả 404 rõ ràng; pet ID 3 không đổi | GET và POST chủ 9999 đều trả 500; dữ liệu không đổi. | Không đạt | BUG-NA03 | Nam Anh |

## 7. Ma trận truy vết yêu cầu và ca kiểm thử

| Yêu cầu | Ca kiểm thử bao phủ |
| --- | --- |
| FR-05-01 | BB-05-01 |
| FR-05-02 | BB-05-01–05, BB-05-08, 17 |
| FR-05-03 | BB-05-06–08, BB-05-15 |
| FR-05-04 | BB-05-01, BB-05-09–12 |
| FR-05-05 | BB-05-01, BB-05-13–14 |
| FR-05-06 | BB-05-01, 04, 07, 09, 15, 17 |
| FR-05-07 | BB-05-02, 03, 05, 06, 08, 10–14 |
| FR-05-08 | BB-05-16 |
| FR-06-01 | BB-06-01, 02 |
| FR-06-02 | BB-06-01, 02, 04–07 |
| FR-06-03 | BB-06-02, 03 |
| FR-06-04 | BB-06-01, 02 |
| FR-06-05 | BB-06-03–07 |
| FR-06-06 | BB-06-08–10 |

## 8. Điểm cần kiểm tra khi chuyển sang giai đoạn chạy

- Ghi ngày `D`, phiên bản trình duyệt, profile ứng dụng, cách đặt lại dữ liệu và commit đang chạy.
- Test `Leo`/`Léo`, tên có khoảng trắng và loại thú trống khi sửa được đánh giá theo SRS; nếu ứng dụng xử lý khác, giữ nguyên kết quả mong đợi và ghi lỗi có bằng chứng.
- Ca `POST` trực tiếp phải kiểm tra cả phản hồi HTTP/form và dữ liệu sau đó. Không kết luận đạt chỉ vì request không trả lỗi.
- Với ca 404, kiểm tra cả mã HTTP lẫn trang lỗi dễ hiểu; phản hồi 500 là không đạt.
- Với ca sửa thất bại, tải lại trang chi tiết để chứng minh thú giữ dữ liệu cũ; nếu cần, đối chiếu thêm bảng `pets`.
- Bảng này đã được bổ sung kết quả thực tế và mã lỗi tạm sau khi chạy. Chi tiết log, ảnh và bản ghi MySQL được liên kết trong [báo cáo thực thi](09-blackbox-results.vi.md).
