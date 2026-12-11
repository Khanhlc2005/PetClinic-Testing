# Kết quả thực thi 27 ca hộp đen UC05–UC06

**Người thực hiện:** Nam Anh  
**Ngày chạy:** 10/12/2026 (giờ Việt Nam)  
**Mã nguồn:** commit `2a22575` cùng mã test chưa commit trong workspace.  
**Kết quả cuối:** 18 đạt, 9 không đạt, 0 ca chưa chạy.

## Môi trường và cách chạy

- PetClinic chạy profile `mysql` trên `http://localhost:8081`, kết nối MySQL riêng của dự án tại `jdbc:mysql://localhost:3307/petclinic`; Chrome 154, Java 21.
- Trước **mỗi ca**, bộ chạy đặt lại MySQL bằng `PETCLINIC_MYSQL_PORT=3307 ./scripts/reset-db.sh`, khởi động lại ứng dụng, đợi `/owners/1` trả HTTP 200 rồi mới chạy đúng một phương thức JUnit.
- Test kiểm tra giao diện hoặc mã HTTP và đối chiếu dữ liệu MySQL bằng truy vấn chỉ đọc. Các yêu cầu POST cố ý bỏ trường thực sự không chứa trường đó; HTTP client không tự theo redirect.
- Lệnh chạy đủ 27 ca từ thư mục gốc: `./scripts/run-namanh-blackbox.sh`. Lệnh chạy riêng: `SKIP_BUILD=true ./scripts/run-namanh-blackbox.sh BB_05_07` (thay mã ca). Web đang dùng cổng `8081` cần được dừng trước khi chạy script.
- [Tổng hợp 27 ca](blackbox-runs/tong-hop-27-ca.tsv) cho biết trạng thái từng ca. [Tệp nhật ký nén](blackbox-runs/nhat-ky-27-ca.tar.gz) giữ nguyên báo cáo Surefire, log ứng dụng, log reset và log test trong các thư mục `BB_.../`. Xem một báo cáo bằng `tar -xOzf docs/namanh/blackbox-runs/nhat-ky-27-ca.tar.gz BB_05_07/ket-qua.txt` (thay mã ca). [Bảng thiết kế đã điền kết quả thực tế](03-blackbox-design.vi.md) giữ mã yêu cầu, dữ liệu và kỳ vọng của từng hàng.

## Tổng hợp

| Chức năng | Số ca | Đạt | Không đạt |
| --- | ---: | ---: | ---: |
| UC05 — Thêm thú cưng | 17 | 13 | 4 |
| UC06 — Sửa thú cưng | 10 | 5 | 5 |
| **Tổng** | **27** | **18** | **9** |

**Ca đạt UC05:** BB-05-01–06, 09–15.  
**Ca không đạt UC05:** BB-05-07, 08, 16, 17.  
**Ca đạt UC06:** BB-06-01–04, 06.  
**Ca không đạt UC06:** BB-06-05, 07–10.

BB-06-03 bị đánh dấu sai ở lượt đầu vì mã test yêu cầu `Rosy`, `Jewel` theo thứ tự cố định dù SRS không quy định thứ tự. Sau khi sửa điều kiện thành không phụ thuộc thứ tự, ca đã chạy lại riêng trên MySQL mẫu sạch và **đạt**. Không tính lượt lỗi mã test thành lỗi ứng dụng.

## Chín ca không đạt và bằng chứng

| Ca | Quan sát thực tế khác SRS | Mã lỗi tạm | Bằng chứng chính |
| --- | --- | --- | --- |
| BB-05-07 | Thêm `Léo` khi đã có `Leo` gây lỗi ràng buộc MySQL và trang HTTP 500; không lưu thú mới. | BUG-NA01 | [ảnh 500](screenshots/BB_05_07.png), [log ứng dụng](blackbox-evidence/BB_05_07_app.log), [MySQL sau ca](blackbox-evidence/BB_05_07_db.tsv) |
| BB-05-08 | Tên ` Leo ` được lưu thành thú thứ hai; giao diện hiển thị hai `Leo` thay vì báo trùng. | BUG-NA02 | [ảnh](screenshots/BB_05_08.png), [MySQL sau ca](blackbox-evidence/BB_05_08_db.tsv) |
| BB-05-16 | GET và POST với chủ nuôi `9999` đều trả 500 thay vì 404. | BUG-NA03 | [GET](blackbox-evidence/BB_05_16_GET.txt), [POST](blackbox-evidence/BB_05_16_POST.txt) |
| BB-05-17 | Tên `  NamAnhTrim  ` được lưu nguyên khoảng trắng đầu/cuối, không chuẩn hóa. | BUG-NA02 | [MySQL sau ca](blackbox-evidence/BB_05_17_db.tsv), báo cáo test trong tệp nhật ký nén |
| BB-06-05 | POST sửa thú bỏ hẳn `birthDate` trả 302 thành công, không báo lỗi bắt buộc; ngày cũ được giữ. | BUG-NA04 | [POST](blackbox-evidence/BB_06_05_POST.txt), [MySQL sau ca](blackbox-evidence/BB_06_05_db.tsv) |
| BB-06-07 | POST sửa thú bỏ hẳn `type` trả 302 thành công, không báo lỗi bắt buộc; loại cũ được giữ. | BUG-NA04 | [POST](blackbox-evidence/BB_06_07_POST.txt), [MySQL sau ca](blackbox-evidence/BB_06_07_db.tsv) |
| BB-06-08 | GET và POST sửa pet `9999` đều trả 500 thay vì 404. | BUG-NA05 | [GET](blackbox-evidence/BB_06_08_GET.txt), [POST](blackbox-evidence/BB_06_08_POST.txt) |
| BB-06-09 | GET và POST sửa pet 3 dưới chủ 1 đều trả 500 thay vì 404; pet 3 thuộc chủ 3. | BUG-NA05 | [GET](blackbox-evidence/BB_06_09_GET.txt), [POST](blackbox-evidence/BB_06_09_POST.txt) |
| BB-06-10 | GET và POST sửa thú dưới chủ `9999` đều trả 500 thay vì 404. | BUG-NA03 | [GET](blackbox-evidence/BB_06_10_GET.txt), [POST](blackbox-evidence/BB_06_10_POST.txt) |

Mã BUG-NA là mã **tạm** để Trung gộp và đổi sang mã lỗi chung của nhóm. Năm nhóm lỗi được mô tả trong [danh sách lỗi UC05–UC06](10-bugs.vi.md).

## Giới hạn và bước bàn giao

- Bộ chạy trả mã thoát khác 0 khi có ca không đạt; đây là kết quả kiểm thử đúng, không phải lỗi đóng gói hoặc thiếu ca. Mỗi ca vẫn có báo cáo riêng.
- Ảnh chẩn đoán của lượt đầu và ảnh thành công lặp lại đã được bỏ khỏi thư mục ảnh; kết quả từng ca vẫn còn trong bảng tổng hợp và tệp nhật ký nén. BB-06-03 từng lỗi do mã test phụ thuộc thứ tự; lượt chạy lại đã đạt.
- Dữ liệu MySQL sau ca cuối là dữ liệu mẫu của ca đó; trước khi làm đợt kiểm thử khác, đặt lại MySQL và khởi động lại ứng dụng theo môi trường đã chọn.
