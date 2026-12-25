# LAB14 — Hàm băm, chứng chỉ số X.509 và BCrypt (MD5 – SHA-1/256/512 – Toàn vẹn tệp – X.509 SHA256withRSA – BCrypt – SQL Server)

> Nội dung theo file hướng dẫn `LAB5_HuongDan.pdf` (tên file là LAB5 nhưng đây là bài LAB14).
> Project Maven `LAB5_HamBam`, package `week_05`, Java 17.

## Bài làm

| Bài | Nội dung | Lớp chính |
|-----|----------|-----------|
| 5.1 | Hàm băm MD5 (128 bit = 32 ký tự HEX), kiểm tra với Bảng 5.1 | `frm_MD5`, `MD5Util`, `HashUtil` |
| 5.2 | Họ hàm băm SHA: SHA-1 (40), SHA-256 (64), SHA-512 (128 ký tự HEX) | `frm_SHA`, `SHAUtil`, `HashUtil` |
| 5.3 | Kiểm tra tính toàn vẹn tệp bằng SHA-256: Save Hash tạo `ten_tep.sha256`, Verify MATCH / MISMATCH | `frm_FileHash`, `FileHashUtil`, `HashUtil` |
| 5.4 | Tạo chứng chỉ X.509 tự ký: RSA 2048 bit, SHA256withRSA, hạn 365 ngày, CN `lab5.local`, xuất PEM, vân tay SHA-256 | `frm_SSL`, `SSLUtil` |
| 5.5 | Băm mật khẩu bằng BCrypt cost 12 (chuỗi 60 ký tự `$2a$12$...`, salt ngẫu nhiên mỗi lần), đăng ký / đăng nhập SQL chỉ lưu chuỗi BCrypt | `frm_BCrypt`, `BCryptUtil`, `UserDao` |
| Tích hợp | Menu chính, kết nối SQL Server, xem lịch sử `dbo.HashHistory` | `frm_Menu`, `frm_KetNoiSQL`, `frm_LichSu`, `DbConfig`, `HistoryDao`, `FileTextIO` |

Lớp dùng chung: `HashUtil` (băm chuỗi UTF-8 / băm tệp từng khối 8 KB, `toHex`),
`FileTextIO` (mở/lưu tệp `.txt` UTF-8), `DbConfig` (giữ thông tin kết nối, mật khẩu chỉ
trong bộ nhớ), `HistoryDao` (ghi/đọc `dbo.HashHistory`, `dbo.CertificateHistory` bằng
PreparedStatement). Mọi thao tác băm / tạo chứng chỉ đều ghi lịch sử qua
`HistoryDao.tryInsertDigest` / `tryInsertCertificate` khi đã kết nối SQL Server.

`VerifyLab` là helper kiểm thử headless (không có trong PDF): chạy toàn bộ kiểm thử
không cần giao diện và ghi kết quả ra `Evidence/verify-results.txt`.

## Cấu trúc thư mục

```
LAB14/
├── README.md
├── BaoCao_LAB14.docx
├── Evidence/
│   ├── verify-results.txt      # kết quả chạy VerifyLab (PASS / FAIL)
│   └── *.png                   # ảnh kết quả thật từ buổi thực hành
├── sql/
│   ├── 01_Tao_CSDL.sql         # tạo database LAB5_HamBam + 3 bảng (mục 1.4 trong PDF)
│   └── 03_Kiem_Tra.sql         # truy vấn kiểm tra 3 bảng (cuối PDF)
└── LAB5_HamBam/                # project Maven
    ├── pom.xml                 # groupId vn.edu.lab; mssql-jdbc 12.8.1.jre11, BouncyCastle bcprov+bcpkix 1.78.1, jbcrypt 0.4
    └── src/main/java/week_05/  # 19 file Java
```

## Chuẩn bị SQL Server

Chạy script `sql/01_Tao_CSDL.sql` bằng tài khoản SA (SSMS hoặc sqlcmd).
Login `lab5_user` được tạo bằng tay qua sqlcmd (không nộp file tạo user vì file đó
chứa mật khẩu — xem mục Bảo mật), chỉ có quyền SELECT/INSERT trên 3 bảng
`dbo.HashHistory`, `dbo.PasswordUsers`, `dbo.CertificateHistory`, mật khẩu chỉ dùng
trên máy cá nhân theo PDF.

Form Kết nối SQL Server mặc định theo PDF: Server `127.0.0.1`, Port `14333`,
Database `LAB5_HamBam`, User `lab5_user`. Trên máy thực hành Linux, SQL Server
chạy ở cổng `1433` và có socat chuyển tiếp `14333 -> 1433`, nên giữ nguyên mặc
định 14333 trên form vẫn kết nối được. Nếu chạy trên Windows theo đúng PDF
(SQL Server Express, TCP/IP cổng 14333) thì không cần chuyển tiếp.

## Cách chạy

```bash
cd LAB5_HamBam
mvn clean package

# Kiểm thử headless toàn bộ (cần biến môi trường LAB5_PASSWORD, xem dưới):
LAB5_PORT=14333 LAB5_PASSWORD='<mat-khau-lab>' \
  java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 \
  -cp target/classes:<đường dẫn mssql-jdbc.jar>:<đường dẫn bcprov.jar>:<đường dẫn bcpkix.jar>:<đường dẫn jbcrypt.jar> week_05.VerifyLab

# Menu chính (mở các form 5.1 - 5.5, kết nối SQL, xem lịch sử):
java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 \
  -cp target/classes:<đường dẫn mssql-jdbc.jar>:<đường dẫn bcprov.jar>:<đường dẫn bcpkix.jar>:<đường dẫn jbcrypt.jar> week_05.frm_Menu
```

JAR sau khi build nằm ở `target/LAB5_HamBam-1.0-SNAPSHOT.jar`
(cần thêm các thư viện phụ thuộc vào classpath khi chạy, như trên).

## Kết quả kiểm thử (VerifyLab)

Kết quả buổi thực hành 08/12/2026 (chạy trong video demo, xem `Evidence/verify-results.txt`):
**PASS 43 / FAIL 0.**

| Nhóm | Nội dung | Số kiểm thử |
|------|----------|-------------|
| (a) MD5 / SHA | MD5("abc"), SHA-1/256/512("abc") đúng Bảng 5.1; MD5("") đúng giá trị chuẩn; hiệu ứng tuyết lở abc vs abd | 12 |
| (b) Toàn vẹn tệp | hopdong.txt: Save Hash → Verify MATCH; sửa 10.000.000 → 90.000.000 → MISMATCH; sửa trả lại → MATCH | 7 |
| (c) Chứng chỉ X.509 | Tự ký RSA 2048, SHA256withRSA, hạn 365 ngày, CN lab5.local, PEM đúng định dạng, vân tay SHA-256 64 ký tự HEX | 12 |
| (d) BCrypt | Hash 60 ký tự `$2a$12$...`; cùng mật khẩu 2 lần băm khác nhau, cả hai đều verify đúng; sai mật khẩu → SAI; < 8 ký tự bị từ chối | 7 |
| (e) SQL Server | Test Connection, ghi/đọc HashHistory, Register/Login PasswordUsers, ghi CertificateHistory | 5 |

## Khác biệt so với PDF

- Máy thực hành là Linux, không có NetBeans: toàn bộ form Swing viết tay bằng
  `GridBagLayout` (không dùng GUI Builder), giữ đúng tên biến, tiêu đề, văn bản
  mặc định và hành vi nút bấm theo các bảng trong PDF.
- SQL Server 2022 trên Linux thay cho SQL Server Express trên Windows; kiểm tra
  chứng chỉ dùng `openssl` thay cho `certutil` (Windows).
- Form Kết nối giữ mặc định cổng `14333` theo PDF; trên Linux có socat chuyển
  tiếp `14333 -> 1433` (xem mục Chuẩn bị SQL Server).
- Form Lịch sử lần đầu mở chỉ hiện tiêu đề bảng do `JScrollPane` bị co lại khi
  `pack()` với model rỗng: đã sửa trong buổi thực hành (thêm
  `setPreferredScrollableViewportSize(640, 320)` và `weightx/weighty = 1.0`
  cho scroll pane trong `frm_LichSu.java`), build lại và demo lại — bảng hiện
  đủ 3 dòng.

## Bảo mật

Mật khẩu lab chỉ dùng trên máy cá nhân theo PDF và KHÔNG xuất hiện trong bất kỳ
file nào của repo này (code, README, báo cáo Word, log, ảnh chụp): login
`lab5_user` được tạo bằng tay qua sqlcmd, mật khẩu chỉ lưu trong file riêng ngoài
repo với quyền `chmod 600` và truyền qua biến môi trường `LAB5_PASSWORD` khi chạy
`VerifyLab`. Trên form, mật khẩu nhập vào `JPasswordField` (hiện dấu chấm),
không hiển thị dạng text. Bảng `dbo.PasswordUsers` chỉ lưu chuỗi BCrypt
(60 ký tự), không lưu mật khẩu gốc.
