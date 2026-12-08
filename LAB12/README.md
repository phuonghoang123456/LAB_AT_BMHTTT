# LAB12 — Mã hóa khóa công khai (RSA – ECC – Hệ mã lai RSA + AES – Chữ ký số ECDSA – SQL Server)
Sinh viên: Hoàng Quang Phương — MSSV 1150080112 — Lớp 11_ĐH_CNPM2.

> Nội dung theo file hướng dẫn `LAB3_HuongDan.pdf` (tên file là LAB3 nhưng đây là bài LAB12).
> Project Maven `LAB3_MaHoaKhoaCongKhai`, package `week_03`, Java 17.

## Bài làm

| Bài | Nội dung | Lớp chính |
|-----|----------|-----------|
| 3.1 | RSA console: tạo cặp khóa 2048/3072 bit, mã hóa/giải mã `HELLO RSA` | `RSADemo`, `RSACipher` |
| 3.2 | RSA Swing: RSA-OAEP với SHA-256 | `frm_RSA` |
| 3.3 | ECC: secp256r1, ECDH + HKDF-SHA256 + AES-256-GCM, Save/Load Keys | `frm_ECC`, `ECCCipher` |
| 3.4 | Hệ mã lai RSA + AES: AES-256-GCM mã hóa văn bản dài, RSA-OAEP bọc khóa AES | `frm_RSA_AES`, `RSA_AES_Cipher` |
| 3.5 | Chữ ký số ECDSA (SHA256withECDSA) | `frm_ECC_Signature`, `ECCSignature` |
| Tích hợp | Menu chính, kết nối SQL Server, xem lịch sử `dbo.History` | `frm_Menu`, `frm_KetNoiSQL`, `frm_LichSu`, `DbConfig`, `HistoryDao` |

Lớp dùng chung: `CryptoSupport` (Base64, AES-GCM, HKDF, tệp khóa), `FileTextIO`
(mở/lưu tệp `.txt`). Mọi thao tác Encrypt/Decrypt/Sign/Verify đều ghi lịch sử qua
`HistoryDao.tryInsert` — chỉ lưu thuật toán, thao tác, độ dài đầu vào và thành công/thất
bại, không lưu khóa hay bản rõ.

`VerifyLab` là helper kiểm thử headless (không có trong PDF): chạy toàn bộ kiểm thử
không cần giao diện và ghi kết quả ra `Evidence/verify-results.txt`.

## Cấu trúc thư mục

```
LAB12/
├── README.md
├── Evidence/
│   ├── verify-results.txt      # kết quả chạy VerifyLab (20 PASS, 0 FAIL)
│   ├── rsa-demo-2048.txt       # output mẫu RSADemo, khóa 2048 bit
│   └── rsa-demo-3072.txt       # output mẫu RSADemo, khóa 3072 bit
├── sql/
│   ├── 01_Tao_CSDL.sql         # tạo database LAB3_MaHoaKhoaCongKhai + bảng dbo.History
│   ├── 02_Tao_TaiKhoan_LAB.sql # tạo login lab3_user (chỉ SELECT/INSERT dbo.History)
│   └── 03_KiemTra_LichSu.sql   # truy vấn kiểm tra lịch sử
└── LAB3_MaHoaKhoaCongKhai/     # project Maven
    ├── pom.xml                 # groupId vn.edu.lab, dependency duy nhất mssql-jdbc 12.8.1.jre11
    └── src/main/java/week_03/  # 16 file Java
```

## Chuẩn bị SQL Server

Chạy 2 script trong `sql/` bằng tài khoản SA (SSMS hoặc sqlcmd):

```sql
-- 01_Tao_CSDL.sql: tạo database + bảng dbo.History
-- 02_Tao_TaiKhoan_LAB.sql: tạo login lab3_user
```

## Cách chạy

```bash
cd LAB3_MaHoaKhoaCongKhai
mvn clean package

# Bài 3.1 console (gõ 2048 hoặc 3072, rồi gõ HELLO RSA):
printf '2048\nHELLO RSA\n' | java -Dfile.encoding=UTF-8 -cp target/classes week_03.RSADemo

# Menu chính (mở các form 3.2 - 3.5, kết nối SQL, xem lịch sử):
java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 \
  -cp target/classes:<đường dẫn mssql-jdbc.jar> week_03.frm_Menu

# Kiểm thử headless toàn bộ (cần biến môi trường LAB3_PASSWORD, xem dưới):
LAB3_PORT=1433 LAB3_PASSWORD='<mật khẩu lab3_user>' \
  java -Djava.net.preferIPv4Stack=true -Dfile.encoding=UTF-8 \
  -cp target/classes:<đường dẫn mssql-jdbc.jar> week_03.VerifyLab
```

JAR sau khi build nằm ở `target/LAB3_MaHoaKhoaCongKhai-1.0-SNAPSHOT.jar`
(cần thêm `mssql-jdbc` vào classpath khi chạy, như trên).

## Lưu ý môi trường máy này

- **SQL Server chạy ở cổng 1433**, trong khi form `frm_KetNoiSQL` mặc định theo PDF là
  cổng **14333**. Khi bấm **Test Connection** trên form, sửa ô **Port thành 1433**.
  (Trên máy đã có sẵn một chuyển tiếp 14333 → 1433, nên để 14333 cũng kết nối được,
  nhưng 1433 mới là cổng thật của SQL Server ở đây.)
- **Chạy Java với `-Djava.net.preferIPv4Stack=true`.** JVM mặc định dùng socket IPv6,
  và trên máy này lưu lượng IPv6 của JVM tới các cổng database bị chặn. Không có flag
  này, JDBC báo lỗi pre-login dù SQL Server vẫn chạy bình thường (sqlcmd kết nối được).
  (Cách khác: xin cấp quyền trong Muse settings → Permissions → Direct network protocols
  → databases chuyển từ Deny sang Ask.)
- **Maven qua proxy:** máy này ra Internet qua egress proxy. Maven cần file
  `~/.m2/settings.xml` (chú ý: Maven đọc ở `/root/.m2/settings.xml` khi chạy bằng
  root) khai báo proxy `hatch-egress-proxy:3128` (chỉ 1 entry protocol `http`),
  và build với `MAVEN_OPTS="-Djava.net.preferIPv6Addresses=true"`.

## Bảo mật — không nộp khóa riêng / mật khẩu

- Mật khẩu chỉ nhập trên form `frm_KetNoiSQL` khi chạy, hoặc qua biến môi trường
  `LAB3_PASSWORD` khi chạy `VerifyLab`. **Không ghi mật khẩu vào code hay README này.**
- Khóa thử nghiệm chỉ được sinh lúc chạy (nút Generate Keys); không commit tệp khóa
  (`*_keys.txt`) lên repo. Nếu lưu khóa mẫu thì đó phải là khóa thử nghiệm và phải che
  dòng `PRIVATE=` khi chụp màn hình.
- File `target/` (kết quả build) không nên commit.

## Khác so với PDF

- **Giao diện viết bằng code Java thuần, không có file `.form`:** máy này không có
  NetBeans GUI Builder nên các form được viết tay bằng `GridBagLayout` trong
  `initComponents()`, giữ đúng tên biến, tiêu đề, text mặc định và mã xử lý sự kiện
  trong PDF. Mỗi form có thêm hàm `main` để chạy riêng từng form (tương đương Run File).
- **`pom.xml` ghim thêm `maven-compiler-plugin 3.11.0`:** plugin mặc định của Maven 3.8.7
  (3.1) không hiểu `<maven.compiler.release>` và mặc định về source/target 1.5 mà
  JDK 17 đã bỏ, nên build lỗi `Target option 5 is no longer supported`. Dependency
  và các thuộc tính khác giữ đúng PDF.
- **Thêm `VerifyLab` và `sql/03_KiemTra_LichSu.sql`:** helper kiểm thử headless
  (không có trong PDF, đã ghi rõ trong code) và script kiểm tra lịch sử ở cuối Phần 3
  của PDF.

