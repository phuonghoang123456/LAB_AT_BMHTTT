# LAB13 — Trao đổi khóa Diffie-Hellman và TCP Socket (Alice – Bob – DESCS – Socket CLI – Socket Swing – SQL Server)
Sinh viên: Hoàng Quang Phương — MSSV 1150080112 — Lớp 11_ĐH_CNPM2.
> Nội dung theo file hướng dẫn `LAB4_HuongDan.pdf` (tên file là LAB4 nhưng đây là bài LAB13).
> Project Maven `LAB4_DHSocket`, package `week_04`, Java 17.

## Bài làm

| Bài | Nội dung | Lớp chính |
|-----|----------|-----------|
| 4.1 | Diffie-Hellman Alice – Bob (DH 2048, vân tay SHA-256 trùng nhau, khóa DES chung), mã DES bằng khóa chung | `frm_Alice`, `frm_Bob`, `frm_DESCS`, `CryptoUtil`, `LocalExchange` |
| 4.2 | TCP Socket: bắt tay DH rồi mã hóa AES-GCM từng thông điệp, CLI và Swing, ngắt rồi kết nối lại vẫn đúng (khóa mới) | `SocketProtocol`, `socket_Server`, `socket_Client`, `ServerWorker`, `frm_socket_Server`, `frm_socket_Client` |
| Tích hợp | Menu chính, kết nối SQL Server, xem lịch sử `dbo.EventHistory` | `frm_Menu`, `frm_KetNoiSQL`, `frm_LichSu`, `DbConfig`, `HistoryDao` |

Lớp dùng chung: `CryptoUtil` (DH 2048, `sharedSecret`, fingerprint SHA-256 16 ký tự,
`deriveDesKey` 8 byte, `deriveAesKey` 16 byte, DES-CBC, AES-GCM), `LocalExchange`
(thư mục `data_lab4`: `A.pub`/`B.pub`/`A.txt`/`B.txt`; khóa riêng KHÔNG ghi file),
`FileTextIO` (mở/lưu tệp `.txt`). Mọi thao tác Generate/Make Secret/Encrypt/Decrypt/
Start/Connect/Send/Receive đều ghi lịch sử qua `HistoryDao.tryInsert` — chỉ lưu
tác nhân, thao tác và thành công/thất bại, không lưu khóa hay bản rõ.

`VerifyLab` là helper kiểm thử headless (không có trong PDF): chạy toàn bộ kiểm thử
không cần giao diện và ghi kết quả ra `Evidence/verify-results.txt`.

## Cấu trúc thư mục

```
LAB13/
├── README.md
├── BaoCao_LAB13.docx
├── Evidence/
│   ├── verify-results.txt      # kết quả chạy VerifyLab (21 PASS, 0 FAIL)
│   ├── socket-server.txt       # output mẫu socket_Server (CLI)
│   ├── socket-client1.txt      # output mẫu socket_Client lần 1
│   ├── socket-client2.txt      # output mẫu socket_Client kết nối lại
│   └── *.png                   # ảnh kết quả thật từ buổi thực hành
├── sql/
│   ├── 01_Tao_CSDL.sql         # tạo database LAB4_DHSocket + bảng dbo.EventHistory
│   └── 03_Kiem_Tra.sql         # truy vấn kiểm tra lịch sử (cuối PDF)
└── LAB4_DHSocket/              # project Maven
    ├── pom.xml                 # groupId vn.edu.lab, dependency duy nhất mssql-jdbc 12.8.1.jre11
    └── src/main/java/week_04/  # 18 file Java
```

## Chuẩn bị SQL Server

Chạy script `sql/01_Tao_CSDL.sql` bằng tài khoản SA (SSMS hoặc sqlcmd).
Login `lab4_user` được tạo bằng tay qua sqlcmd (không nộp file tạo user vì file đó
chứa mật khẩu — xem mục Bảo mật), chỉ có quyền SELECT/INSERT trên
`dbo.EventHistory`, mật khẩu chỉ dùng trên máy cá nhân theo PDF.

## Cách chạy

```bash
cd LAB4_DHSocket
mvn clean package

# Kiểm thử headless toàn bộ (cần biến môi trường LAB4_PASSWORD, xem dưới):
LAB4_PORT=14333 LAB4_PASSWORD='<mật khẩu lab4_user>' \
  java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 \
  -cp target/classes:<đường dẫn mssql-jdbc.jar> week_04.VerifyLab

# Menu chính (mở các form 4.1 - 4.2, kết nối SQL, xem lịch sử):
java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 \
  -cp target/classes:<đường dẫn mssql-jdbc.jar> week_04.frm_Menu

# Socket CLI (2 tiến trình riêng, chạy server trước):
java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 -cp target/classes week_04.socket_Server
java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 -cp target/classes week_04.socket_Client
```

JAR sau khi build nằm ở `target/LAB4_DHSocket-1.0-SNAPSHOT.jar`
(cần thêm `mssql-jdbc` vào classpath khi chạy, như trên).

## Kết quả kiểm thử (VerifyLab, 21 PASS / 0 FAIL)

| Nhóm | PASS | Nội dung |
|------|------|----------|
| (a) DH số nhỏ | 3 | p=23, g=5, a=6, b=15 → A=8, B=19, K=2 hai bên bằng nhau |
| (b) DH 2048 thật | 4 | sharedSecret 256 byte bằng nhau, fingerprint bằng nhau, khóa DES bằng nhau |
| (c) DES | 3 | roundtrip đúng; sửa 1 ký tự key/ciphertext thì giải mã thất bại |
| (d) AES-GCM | 4 | khóa AES 16 byte bằng nhau; roundtrip tiếng Việt có dấu đúng; sửa bản mã thì thất bại |
| (e) Socket loopback | 5 | vân tay AES hai bên bằng nhau; nhận đúng từng ký tự; kết nối lại khóa mới khác nhưng vẫn đúng |
| (f) SQL Server | 2 | Test Connection thành công; insert + đọc lại lịch sử được |

## Lưu ý môi trường máy này

- **SQL Server chạy ở cổng 1433**, trong khi form `frm_KetNoiSQL` mặc định theo PDF là
  cổng **14333**. Khi bấm **Test Connection** trên form, để 14333 (qua chuyển tiếp
  14333 → 1433 có sẵn trên máy) hoặc sửa thành 1433. Cả hai đều kết nối được.
- **Chạy Java với `-Djava.net.preferIPv4Stack=true`.** JVM mặc định dùng socket IPv6,
  và trên máy này lưu lượng IPv6 của JVM tới các cổng database bị chặn. Không có flag
  này, JDBC báo lỗi pre-login dù SQL Server vẫn chạy bình thường (sqlcmd kết nối được).
- **Maven qua proxy:** máy này ra Internet qua egress proxy. Maven cần file
  `~/.m2/settings.xml` (chú ý: Maven đọc ở `/root/.m2/settings.xml` khi chạy bằng
  root) khai báo proxy `hatch-egress-proxy:3128` (chỉ 1 entry protocol `http`),
  và build với `MAVEN_OPTS="-Djava.net.preferIPv6Addresses=true"`.

## Bảo mật — không nộp khóa riêng / mật khẩu

- Mật khẩu chỉ nhập trên form `frm_KetNoiSQL` khi chạy, hoặc qua biến môi trường
  `LAB4_PASSWORD` khi chạy `VerifyLab`. **Không ghi mật khẩu vào code hay README này.**
- Thư mục `sql/` chỉ có 2 file: `01_Tao_CSDL.sql` (tạo database + bảng) và
  `03_Kiem_Tra.sql` (truy vấn kiểm tra). **Không nộp file `02_Tao_User_SQL.sql`** vì
  file đó chứa mật khẩu lab4_user; login được tạo bằng tay qua sqlcmd, mật khẩu chỉ
  dùng trên máy cá nhân theo PDF.
- Khóa thử nghiệm chỉ được sinh lúc chạy (nút Generate); không commit tệp khóa
  (`data_lab4/*.pub`, `data_lab4/*.txt`) lên repo. File `target/` (kết quả build)
  không nên commit.

## Khác so với PDF

- **Giao diện viết bằng code Java thuần, không có file `.form`:** máy này không có
  NetBeans GUI Builder nên các form được viết tay bằng `GridBagLayout` trong
  `initComponents()`, giữ đúng tên biến, tiêu đề, text mặc định và mã xử lý sự kiện
  trong PDF. Mỗi form có thêm hàm `main` để chạy riêng từng form (tương đương Run File).
- **`pom.xml` ghim thêm `maven-compiler-plugin 3.11.0`:** plugin mặc định của Maven 3.8.7
  (3.1) không hiểu `<maven.compiler.release>` và mặc định về source/target 1.5 mà
  JDK 17 đã bỏ, nên build lỗi `Target option 5 is no longer supported`. Dependency
  và các thuộc tính khác giữ đúng PDF.
- **Thêm `VerifyLab`:** helper kiểm thử headless (không có trong PDF, đã ghi rõ trong
  code) và script `03_Kiem_Tra.sql` ở cuối Phần 3 của PDF.
- **Không nộp file `02_Tao_User_SQL.sql`:** theo yêu cầu nộp bài, chỉ nộp tệp `.sql`
  tạo database và truy vấn; tệp chứa mật khẩu không được nộp kèm.
