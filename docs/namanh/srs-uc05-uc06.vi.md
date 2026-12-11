# Đặc tả yêu cầu phần mềm — UC05 Thêm thú cưng và UC06 Sửa thú cưng

**Dự án:** Kiểm thử phần mềm Spring PetClinic  
**Người phụ trách:** Nam Anh  
**Trạng thái:** Bản cơ sở để ghép tài liệu; các quy tắc được coi là đã thống nhất theo yêu cầu của người dùng  
**Ngày:** 10/12/2026

## 1. Mục đích và phạm vi

Tài liệu này đặc tả hành vi mong đợi khi thêm hoặc sửa thú cưng của một chủ nuôi đã tồn tại. Tác nhân chính là nhân viên phòng khám sử dụng giao diện web PetClinic. Hai ca sử dụng bắt đầu từ trang chi tiết chủ nuôi và, khi lưu thành công, kết thúc tại trang đó. Xóa thú cưng, chuyển thú cưng sang chủ nuôi khác và quản lý lịch khám nằm ngoài phạm vi.

Các yêu cầu dưới đây mô tả hành vi người dùng mong đợi để làm cơ sở kiểm thử; chúng không khẳng định phiên bản ứng dụng hiện tại đã đáp ứng mọi yêu cầu. Mục 7 ghi lại các quy tắc dùng để xác định kết quả mong đợi cho ca kiểm thử.

## 2. Thuật ngữ và quy tắc dữ liệu

| Thuật ngữ hoặc trường | Đặc tả |
| --- | --- |
| Chủ nuôi | Chủ nuôi đã tồn tại trong hệ thống. Thú cưng được quản lý trong phạm vi chủ nuôi đó. |
| Tên thú cưng | Bắt buộc, không được chỉ gồm khoảng trắng. Bỏ khoảng trắng ở đầu và cuối trước khi kiểm tra, so sánh và lưu; tên sau khi bỏ khoảng trắng dài tối đa 30 ký tự. Tên không được trùng với thú khác của cùng chủ nuôi khi bỏ qua chữ hoa/chữ thường, nhưng có phân biệt dấu. Các chủ nuôi khác nhau được phép có thú trùng tên. |
| Ngày sinh | Ngày hợp lệ, bắt buộc nhập theo định dạng `yyyy-MM-dd`. Ngày sinh được là hôm nay hoặc trước đó; ngày tương lai không hợp lệ. |
| Loại thú | Bắt buộc chọn từ danh sách loại thú do ứng dụng cung cấp, cả khi thêm và khi sửa. |
| Dữ liệu gửi không hợp lệ | Form vẫn hiển thị, chỉ rõ trường bị lỗi và không thêm hoặc cập nhật thú. Các giá trị hợp lệ đã nhập được giữ lại để sửa. |
| Lưu thành công | Ứng dụng lưu thú cưng, chuyển về trang chi tiết chủ nuôi, hiển thị thông báo thành công và dữ liệu thú đã lưu. |

Giới hạn 30 ký tự được tính sau khi bỏ khoảng trắng ở đầu và cuối. Ví dụ, ` Leo ` được lưu thành `Leo`; `Leo` và `leo` là tên trùng đối với cùng một chủ nuôi, còn `Leo` và `Léo` là hai tên khác nhau.

## 3. Yêu cầu chức năng

| Mã | Yêu cầu | Ca sử dụng |
| --- | --- | --- |
| FR-05-01 | Từ trang chi tiết của một chủ nuôi đã tồn tại, nhân viên có thể mở biểu mẫu **Thêm thú cưng** (nút `Add New Pet`) gắn với chủ nuôi đó. | UC05 |
| FR-05-02 | Form cho nhập tên, ngày sinh và loại thú; cả ba trường đều bắt buộc. Hệ thống bỏ khoảng trắng ở đầu và cuối tên, sau đó kiểm tra tên không rỗng và dài tối đa 30 ký tự. | UC05 |
| FR-05-03 | Hệ thống từ chối thêm thú có tên sau chuẩn hóa trùng với thú đã có của cùng chủ nuôi khi không phân biệt hoa/thường và báo lỗi tại trường tên. Chữ có dấu và không dấu được xem là khác nhau. | UC05 |
| FR-05-04 | Hệ thống từ chối ngày sinh thiếu, sai định dạng hoặc sau ngày hiện tại và báo lỗi tại trường ngày sinh. Ngày hôm nay và ngày trước đó được chấp nhận. | UC05 |
| FR-05-05 | Hệ thống từ chối loại thú để trống hoặc không thuộc danh sách được cung cấp và báo lỗi tại trường loại thú. | UC05 |
| FR-05-06 | Khi dữ liệu hợp lệ, hệ thống lưu đúng một thú mới cho chủ nuôi đã chọn, chuyển về trang chi tiết chủ nuôi và hiển thị thông báo thành công. | UC05 |
| FR-05-07 | Khi dữ liệu không hợp lệ, hệ thống không tạo thú mới; form hiển thị lỗi theo trường để nhân viên sửa và gửi lại. | UC05 |
| FR-05-08 | Nếu mã chủ nuôi không tương ứng với chủ nuôi tồn tại, hệ thống trả trang lỗi 404 rõ ràng và không mở form hoặc tạo thú. | UC05 |
| FR-06-01 | Từ trang chi tiết chủ nuôi, nhân viên có thể mở biểu mẫu **Sửa thú cưng** (nút `Edit Pet`) cho thú thuộc chủ đó; biểu mẫu hiển thị tên, ngày sinh và loại thú hiện tại. | UC06 |
| FR-06-02 | Nhân viên có thể sửa tên, ngày sinh hoặc loại thú. Các quy tắc bắt buộc và độ dài của FR-05-02, quy tắc ngày sinh của FR-05-04 và quy tắc loại thú của FR-05-05 cũng áp dụng khi sửa. | UC06 |
| FR-06-03 | Được phép giữ nguyên tên của thú đang sửa. Nếu đổi sang tên sau chuẩn hóa của thú khác cùng chủ, không phân biệt hoa/thường nhưng có phân biệt dấu, hệ thống từ chối và báo lỗi tại trường tên. | UC06 |
| FR-06-04 | Lần sửa hợp lệ cập nhật đúng thú đã chọn, giữ thú thuộc cùng chủ nuôi và chuyển về trang chi tiết chủ nuôi với thông báo thành công cùng các giá trị mới. Hệ thống không tạo thêm thú. | UC06 |
| FR-06-05 | Lần sửa không hợp lệ không làm thay đổi dữ liệu thú đã lưu. Form hiển thị lỗi theo trường và cho phép sửa lại. | UC06 |
| FR-06-06 | Nếu chủ nuôi hoặc thú đã chọn không tồn tại, hoặc thú không thuộc chủ nuôi đó, hệ thống trả trang lỗi 404 rõ ràng và không cập nhật thú nào. | UC06 |

## 4. UC05 — Thêm thú cưng

| Mục | Nội dung |
| --- | --- |
| Tác nhân chính | Nhân viên phòng khám |
| Mục tiêu | Đăng ký thú cưng mới cho chủ nuôi đã tồn tại |
| Sự kiện kích hoạt | Nhân viên chọn **Thêm thú cưng** (nút `Add New Pet`) trên trang chi tiết chủ nuôi |
| Điều kiện trước | Chủ nuôi tồn tại và nhân viên đang xem trang chi tiết của chủ đó; có danh sách loại thú để lựa chọn |
| Điều kiện sau khi thành công | Đúng một thú với tên, ngày sinh và loại thú đã nhập thuộc về chủ nuôi đã chọn; trang chi tiết chủ nuôi hiển thị thú đó |
| Điều kiện sau khi thất bại | Không có thú mới được lưu; nhân viên có thể sửa form |

### 4.1 Luồng chính

1. Nhân viên chọn **Thêm thú cưng** (nút `Add New Pet`) trên trang chi tiết chủ nuôi.
2. Hệ thống mở form thú cưng trống và cho biết chủ nuôi được chọn.
3. Nhân viên nhập tên, ngày sinh, chọn loại thú và gửi form.
4. Hệ thống kiểm tra các trường, kiểm tra tên đã thuộc về thú khác của cùng chủ nuôi hay chưa (không phân biệt hoa/thường), rồi lưu thú.
5. Hệ thống chuyển về trang chi tiết chủ nuôi, hiển thị thông báo thành công và liệt kê thú mới.

### 4.2 Luồng thay thế và luồng lỗi

| Tại bước | Điều kiện | Phản hồi mong đợi |
| --- | --- | --- |
| 3–4 | Thiếu tên, tên chỉ gồm khoảng trắng hoặc dài quá 30 ký tự | Báo lỗi tại trường tên; không lưu; trở lại form. |
| 4 | Tên trùng với thú khác của cùng chủ, kể cả chỉ khác hoa/thường | Báo lỗi trùng tên tại trường tên; không lưu; trở lại form. |
| 3–4 | Thiếu ngày sinh, ngày sai định dạng hoặc ở tương lai | Báo lỗi tại trường ngày sinh; không lưu; trở lại form. |
| 3–4 | Thiếu loại thú hoặc loại không có trong danh sách | Báo lỗi tại trường loại thú; không lưu; trở lại form. |
| 4 | Có nhiều trường không hợp lệ | Hiển thị mọi lỗi trường tương ứng; không lưu. |
| 4 | Dữ liệu được lưu đồng thời gây vi phạm ràng buộc tên trùng | Báo lỗi trùng tên tại trường tên; không tạo thú thứ hai. |
| 1–3 | Mã chủ nuôi không tồn tại | Hiển thị trang lỗi 404 rõ ràng; không tạo thú. |

### 4.3 Biểu đồ hoạt động

```mermaid
flowchart TD
    A([Mở chi tiết chủ nuôi]) --> B[Chọn Thêm thú cưng]
    B --> C[Hiển thị form trống và chủ nuôi]
    C --> D[Nhập tên, ngày sinh và loại thú]
    D --> E[Gửi form]
    E --> F{Các trường hợp lệ?}
    F -- Không --> G[Hiển thị lỗi; giữ form]
    G --> D
    F -- Có --> H{Trùng tên trong cùng chủ nuôi?}
    H -- Có --> I[Báo lỗi tại trường tên; giữ form]
    I --> D
    H -- Không --> J[Lưu thú cho chủ nuôi]
    J --> K{Lỗi ràng buộc tên trùng?}
    K -- Có --> I
    K -- Không --> L[Chuyển về chi tiết chủ nuôi]
    L --> M[Hiển thị thành công và thú mới]
    M --> N([Kết thúc])
```

### 4.4 Biểu đồ tuần tự

```mermaid
sequenceDiagram
    actor NV as Nhân viên
    participant UI as Form thú / trình duyệt
    participant PC as PetController
    participant PV as PetValidator
    participant OR as OwnerRepository
    participant TR as PetTypeRepository
    NV->>UI: Chọn Thêm thú cưng
    UI->>PC: GET /owners/{ownerId}/pets/new
    PC->>OR: Tải chủ nuôi
    OR-->>PC: Chủ nuôi
    PC->>TR: Tải các loại thú
    TR-->>PC: Danh sách loại thú
    PC-->>UI: Form thú cưng trống
    NV->>UI: Nhập dữ liệu và gửi
    UI->>PC: POST /owners/{ownerId}/pets/new
    PC->>OR: Tải chủ nuôi
    OR-->>PC: Chủ nuôi và các thú
    PC->>PV: Kiểm tra tên, loại và ngày sinh
    PV-->>PC: Các lỗi trường nếu có
    PC->>PC: Kiểm tra trùng tên và ngày tương lai
    alt Dữ liệu sai hoặc trùng tên
        PC-->>UI: Form với lỗi theo trường
    else Dữ liệu hợp lệ
        PC->>OR: Lưu chủ nuôi cùng thú mới
        alt Vi phạm ràng buộc tên trùng
            OR-->>PC: Lỗi tên trùng
            PC-->>UI: Form với lỗi tại trường tên
        else Lưu thành công
            OR-->>PC: Dữ liệu đã lưu
            PC-->>UI: Chuyển về chi tiết chủ nuôi; báo thành công
        end
    end
```

## 5. UC06 — Sửa thú cưng

| Mục | Nội dung |
| --- | --- |
| Tác nhân chính | Nhân viên phòng khám |
| Mục tiêu | Sửa thông tin của thú đã tồn tại mà không đổi chủ nuôi |
| Sự kiện kích hoạt | Nhân viên chọn **Sửa thú cưng** (nút `Edit Pet`) cho một thú trên trang chi tiết chủ nuôi |
| Điều kiện trước | Chủ nuôi và thú được chọn tồn tại; thú thuộc về chủ nuôi đó |
| Điều kiện sau khi thành công | Thú được chọn có các giá trị hợp lệ mới, vẫn thuộc cùng chủ nuôi và xuất hiện trên trang chi tiết chủ nuôi |
| Điều kiện sau khi thất bại | Thú đã lưu giữ nguyên giá trị cũ; nhân viên có thể sửa form |

### 5.1 Luồng chính

1. Nhân viên chọn **Sửa thú cưng** (nút `Edit Pet`) cho một thú trên trang chi tiết chủ nuôi.
2. Hệ thống mở form với chủ nuôi cùng tên, ngày sinh và loại hiện tại của thú.
3. Nhân viên sửa một hoặc nhiều trường rồi gửi form.
4. Hệ thống kiểm tra các trường và xác định tên mới có thuộc về thú khác của cùng chủ nuôi hay không.
5. Hệ thống cập nhật thú được chọn và chuyển về trang chi tiết chủ nuôi.
6. Trang chi tiết hiển thị thông báo thành công cùng dữ liệu thú mới.

Được phép gửi lại các giá trị hợp lệ mà không thay đổi trường nào; trường hợp này vẫn theo luồng chính.

### 5.2 Luồng thay thế và luồng lỗi

| Tại bước | Điều kiện | Phản hồi mong đợi |
| --- | --- | --- |
| 3–4 | Thiếu tên, tên chỉ gồm khoảng trắng hoặc dài quá 30 ký tự | Báo lỗi tại trường tên; dữ liệu thú đã lưu không đổi. |
| 4 | Tên mới trùng với thú khác cùng chủ, kể cả chỉ khác hoa/thường | Báo lỗi trùng tên tại trường tên; dữ liệu thú đã lưu không đổi. |
| 4 | Tên trùng với chính tên hiện tại của thú đang sửa | Chấp nhận nếu mọi trường khác hợp lệ. |
| 3–4 | Thiếu ngày sinh, ngày sai định dạng hoặc ở tương lai | Báo lỗi tại trường ngày sinh; dữ liệu thú đã lưu không đổi. |
| 3–4 | Thiếu loại thú hoặc loại không có trong danh sách | Báo lỗi tại trường loại thú; dữ liệu thú đã lưu không đổi. |
| 4 | Có nhiều trường không hợp lệ | Hiển thị mọi lỗi trường tương ứng; dữ liệu thú đã lưu không đổi. |
| 5 | Thay đổi đồng thời gây vi phạm ràng buộc tên trùng | Báo lỗi trùng tên tại trường tên; dữ liệu thú đã lưu không đổi. |
| 1–3 | Mã chủ nuôi hoặc mã thú không hợp lệ, hoặc thú thuộc chủ nuôi khác | Hiển thị trang lỗi 404 rõ ràng; không cập nhật thú. |

### 5.3 Biểu đồ hoạt động

```mermaid
flowchart TD
    A([Mở chi tiết chủ nuôi]) --> B[Chọn Sửa thú cưng]
    B --> C[Hiển thị dữ liệu hiện tại]
    C --> D[Sửa hoặc giữ nguyên các giá trị]
    D --> E[Gửi form]
    E --> F{Các trường hợp lệ?}
    F -- Không --> G[Hiển thị lỗi; giữ form]
    G --> D
    F -- Có --> H{Tên thuộc về thú khác cùng chủ?}
    H -- Có --> I[Báo lỗi tại trường tên; giữ form]
    I --> D
    H -- Không --> J[Cập nhật thú được chọn]
    J --> K{Lỗi ràng buộc tên trùng?}
    K -- Có --> I
    K -- Không --> L[Chuyển về chi tiết chủ nuôi]
    L --> M[Hiển thị thành công và dữ liệu mới]
    M --> N([Kết thúc])
```

### 5.4 Biểu đồ tuần tự

```mermaid
sequenceDiagram
    actor NV as Nhân viên
    participant UI as Form thú / trình duyệt
    participant PC as PetController
    participant PV as PetValidator
    participant OR as OwnerRepository
    participant TR as PetTypeRepository
    NV->>UI: Chọn Sửa thú cưng
    UI->>PC: GET /owners/{ownerId}/pets/{petId}/edit
    PC->>OR: Tải chủ nuôi và thú được chọn
    OR-->>PC: Dữ liệu thú hiện tại
    PC->>TR: Tải các loại thú
    TR-->>PC: Danh sách loại thú
    PC-->>UI: Form có dữ liệu hiện tại
    NV->>UI: Sửa dữ liệu và gửi
    UI->>PC: POST /owners/{ownerId}/pets/{petId}/edit
    PC->>OR: Tải chủ nuôi và thú được chọn
    OR-->>PC: Chủ nuôi và các thú
    PC->>PV: Kiểm tra tên, loại và ngày sinh
    PV-->>PC: Các lỗi trường nếu có
    PC->>PC: Kiểm tra tên thú khác và ngày tương lai
    alt Dữ liệu sai hoặc tên thuộc về thú khác
        PC-->>UI: Form với lỗi theo trường
    else Dữ liệu hợp lệ
        PC->>OR: Cập nhật thú và lưu chủ nuôi
        alt Vi phạm ràng buộc tên trùng
            OR-->>PC: Lỗi tên trùng
            PC-->>UI: Form với lỗi tại trường tên
        else Lưu thành công
            OR-->>PC: Dữ liệu thú đã cập nhật
            PC-->>UI: Chuyển về chi tiết chủ nuôi; báo thành công
        end
    end
```

## 6. Biểu đồ phân rã ca sử dụng nhóm quản lý thú cưng

Biểu đồ này là phần quản lý thú cưng của biểu đồ ca sử dụng chung. Người ghép SRS có thể đặt nó cùng các nhóm chủ nuôi, lịch khám và bác sĩ.

```mermaid
flowchart LR
    NV[Nhân viên phòng khám]
    subgraph QLTC[Quản lý thú cưng]
        UC05([UC05 Thêm thú cưng])
        UC06([UC06 Sửa thú cưng])
    end
    NV --> UC05
    NV --> UC06
    UC05 -. cần .-> CN([Chủ nuôi tồn tại])
    UC06 -. cần .-> TC([Thú thuộc chủ nuôi])
```

## 7. Các quy tắc đã chốt cho bản cơ sở

Các quy tắc sau được sử dụng để xác định kết quả mong đợi khi thiết kế test, kể cả khi chương trình hiện tại có hành vi khác.

| Chủ đề | Quy tắc sử dụng | Hệ quả kiểm thử |
| --- | --- | --- |
| Tên chỉ khác hoa/thường | Từ chối tên trùng trong cùng chủ nuôi. | Thử `Leo` với `leo` của cùng chủ. |
| Tên chỉ khác dấu | Chữ có dấu và không dấu là khác nhau. | Thử `Leo` với `Léo` trên môi trường MySQL đã thống nhất; nếu hệ thống từ chối tên thứ hai thì ghi lỗi. |
| Khoảng trắng ở đầu/cuối tên | Bỏ trước khi kiểm tra độ dài, so sánh trùng và lưu. | Thử ` Leo ` khi đã có `Leo`, và biên 30 ký tự sau khi bỏ khoảng trắng. |
| Ngày sinh đúng hôm nay | Chấp nhận hôm nay, từ chối ngày tương lai. | Thử hôm qua, hôm nay và ngày mai theo ngày chạy test. |
| Thiếu loại thú khi sửa | Từ chối và báo lỗi tại trường loại thú. | Kiểm tra cả thông báo trên form lẫn dữ liệu đã lưu không đổi. |
| Mã chủ nuôi hoặc mã thú không tồn tại | Trả trang lỗi 404 rõ ràng; không thêm hoặc sửa thú. | Thử mã không hợp lệ riêng với các ca kiểm tra form. |

## 8. Kiểm tra tài liệu và truy vết nguồn

Mã Mermaid có thể chỉnh sửa nằm trong Mục 4–6. Các ảnh PNG tiếng Việt để ghép báo cáo gồm:

| Biểu đồ | Ảnh PNG |
| --- | --- |
| Hoạt động UC05 | [uc05-activity.vi.png](diagrams/uc05-activity.vi.png) |
| Tuần tự UC05 | [uc05-sequence.vi.png](diagrams/uc05-sequence.vi.png) |
| Hoạt động UC06 | [uc06-activity.vi.png](diagrams/uc06-activity.vi.png) |
| Tuần tự UC06 | [uc06-sequence.vi.png](diagrams/uc06-sequence.vi.png) |
| Ca sử dụng quản lý thú cưng | [pet-use-cases.vi.png](diagrams/pet-use-cases.vi.png) |

- Mỗi yêu cầu chức năng có mã riêng và có thể liên kết với ít nhất một ca kiểm thử.
- UC05 và UC06 đều có tác nhân, sự kiện kích hoạt, điều kiện trước, luồng chính, luồng lỗi, điều kiện sau, biểu đồ hoạt động và biểu đồ tuần tự.
- Kết quả mong đợi dựa trên các quy tắc ở Mục 7; tài liệu sẵn sàng để ghép vào SRS nhóm.
- Nguồn đã đối chiếu: `PetController.java`, `PetValidator.java`, `Pet.java`, `Owner.java`, `PetTypeFormatter.java`, các template form thú và chi tiết chủ nuôi, cùng lược đồ H2/MySQL/PostgreSQL trong `src/main/resources/db/`.
- Chưa chạy ứng dụng để xác nhận mọi yêu cầu. Khi phát hiện khác biệt, ghi kết quả thực tế hoặc lỗi; không đổi kết quả mong đợi chỉ để test đạt.
