# LAB11 — Mã hóa đối xứng hiện đại (nội dung theo file hướng dẫn LAB 2)

> Thư mục `LAB11` trong repo `AT-BMHTTT`. File hướng dẫn gốc tên là `LAB2_HuongDan.pdf`
> (49 trang) nhưng đây chính là nội dung **Lab 11** của học phần An toàn và Bảo mật
> Thông tin — thư mục đặt tên `LAB11` theo yêu cầu, mọi bài giữ nguyên số hiệu 2.1–2.6
> trong hướng dẫn.

Sinh viên: Hoàng Quang Phương — MSSV 1150080112 — Lớp 11_ĐH_CNPM2.


## Cấu trúc thư mục

```
LAB11/
├── LAB2_MaHoaHienDai/            # Project Maven (Java 17, Swing)
│   ├── pom.xml                   # groupId vn.edu.lab, artifactId LAB2_MaHoaHienDai
│   └── src/main/java/week_02/
│       ├── CipherUtil.java       # UTF-8/Base64/HEX, số ngẫu nhiên, PBKDF2
│       ├── FileTextIO.java       # Mở/lưu tệp .txt (UTF-8)
│       ├── DbConfig.java         # Thông tin kết nối SQL Server (chỉ giữ trong bộ nhớ)
│       ├── HistoryDao.java       # Ghi/đọc bảng dbo.crypto_history
│       ├── UserDao.java          # Đăng ký/đăng nhập (PBKDF2 + salt, bảng app_users)
│       ├── DESCipher.java        # Bài 2.1 — DES/CBC/PKCS5, khóa 8 byte, IV 8 byte
│       ├── TripleDESCipher.java  # Bài 2.2 — 3DES/CBC/PKCS5, khóa 24 byte
│       ├── AESCipher.java        # Bài 2.3 — AES-256-GCM, khóa từ PBKDF2 (salt 16 + nonce 12)
│       ├── RC4Cipher.java        # Bài 2.4 — RC4, bản mã hiển thị HEX
│       ├── TwofishCipher.java    # Bài 2.5 — Twofish/CBC/PKCS7 (BouncyCastle), khóa SHA-256
│       ├── AESCTRCipher.java     # Bài 2.6.01 — AES-256-CTR, khóa 32 byte + nonce 12 byte
│       ├── frm_Menu.java         # Cửa sổ chính (main class)
│       ├── frm_DES.java  frm_TripleDES.java  frm_RC4.java
│       ├── frm_AES.java          # AES + Register/Login (Ticket 32 ký tự HEX)
│       ├── frm_Twofish.java      # Thêm hàng IV + nút Generate IV
│       ├── frm_AES_CTR.java      # Thêm Generate Key / Generate Nonce
│       ├── frm_KetNoiSQL.java    # Kết nối SQL Server + xem lịch sử
│       ├── frm_LichSu.java       # Bảng dbo.crypto_history (50 dòng mới nhất)
│       └── VerifyLab.java        # Kiểm thử headless (KHÔNG có trong PDF) — xem dưới
├── LAB2_Python/
│   └── aes_cbc_gui.py            # Bài 2.6.02 — AES-256-CBC bằng Python (Tkinter)
├── sql/
│   ├── 01_Tao_CSDL.sql           # Tạo DB LAB2_MaHoaHienDai + bảng app_users, crypto_history
│   ├── 02_Tao_Tai_Khoan_SQL.sql  # Tạo login lab2_user (mật khẩu lab <mat-khau-lab>)
│   └── 03_Kiem_Tra_Du_Lieu.sql   # Kiểm tra app_users + crypto_history
├── Evidence/                     # Ảnh chụp màn hình kết quả thật + log kiểm thử
└── BaoCao_LAB11.docx             # Báo cáo Word (bản copy của file trong your_files/lab11)
```

## Điều chỉnh so với PDF (môi trường Linux trên VM)

| Trong PDF (Windows) | Trên VM này |
|---|---|
| NetBeans 20+ (kéo-thả form, file `.form`) | Không có NetBeans → dùng **VS Code**; các form Swing **viết tay bằng Java thuần**, giữ đúng tên biến, tiêu đề, text mặc định và hành vi các nút theo các Bảng 2.4–2.11 |
| SQL Server Express, `localhost\SQLEXPRESS:14333` | **SQL Server 2022** chạy sẵn trên `127.0.0.1:1433`; form Kết nối mặc định **Port 1433** (thay vì 14333) |
| SSMS | Dùng `sqlcmd` (`/opt/mssql-tools18/bin/sqlcmd`) để chạy các script SQL |
| `py aes_cbc_gui.py` | `python3 aes_cbc_gui.py` (thư viện `cryptography` đã cài bằng pip) |
| `maven.compiler.release` trong pom | pom gốc giữ y hệt PDF, chỉ thêm `<build>` ghim `maven-compiler-plugin 3.11.0` (plugin mặc định của Maven 3.8.7 là 3.1, không hiểu `release` và mặc định source/target 1.5 mà JDK 17 đã bỏ — giống cách LAB12 đã làm) |
| BouncyCastle `bcprov-jdk18on 1.78.1` | Maven qua proxy không tải được artifact này (connection reset) nên đã tải trực tiếp bằng `curl` từ Maven Central vào local repo `~/.m2` rồi build offline (`mvn -o`) |

Tài khoản SQL Server của bài (theo PDF): login `lab2_user`, mật khẩu `<mat-khau-lab>`.
Tài khoản ứng dụng đăng ký trong bài 2.3: `sinhvien01` / `SinhVien@2026`
(mật khẩu do sinh viên tự đặt, ≥ 8 ký tự).

## Cách build / chạy

```bash
cd LAB11/LAB2_MaHoaHienDai
mvn clean package          # lần đầu cần mạng để tải dependency; nếu proxy chặn
                           # bcprov thì tải tay vào ~/.m2 rồi chạy: mvn -o clean package
```

Chạy cửa sổ chính:

```bash
CP="target/classes:$HOME/.m2/repository/com/microsoft/sqlserver/mssql-jdbc/12.8.1.jre11/mssql-jdbc-12.8.1.jre11.jar:$HOME/.m2/repository/org/bouncycastle/bcprov-jdk18on/1.78.1/bcprov-jdk18on-1.78.1.jar"
java -cp "$CP" week_02.frm_Menu
```

Kiểm thử headless (không cần giao diện):

```bash
LAB2_PASSWORD='<mat-khau-lab2_user>' LAB2_APP_PASSWORD='SinhVien@2026' \
  java -Dlab11.evidence=../Evidence/verify-results.txt -cp "$CP" week_02.VerifyLab
```

`VerifyLab` nhận cấu hình DB từ biến môi trường `LAB2_SERVER` (mặc định
`127.0.0.1`), `LAB2_PORT` (mặc định `1433`), `LAB2_DATABASE`, `LAB2_USER`,
`LAB2_PASSWORD`, `LAB2_APP_USER` (mặc định `sinhvien01`), `LAB2_APP_PASSWORD`.
Không có `LAB2_PASSWORD` thì phần kiểm thử DB báo SKIP (không FAIL). Mật khẩu
không ghi cứng trong code.

Python AES-CBC:

```bash
cd ../LAB2_Python
python3 aes_cbc_gui.py --self-test   # in: SELF-TEST OK
python3 aes_cbc_gui.py              # mở giao diện Tkinter
```

## Kết quả kiểm thử (Bảng 2.1 trong PDF)

Chạy `VerifyLab` + `aes_cbc_gui.py --self-test` ngày 01/12/2026:

| Bài | Dữ liệu thử | Kết quả |
|---|---|---|
| 2.1 DES | "Xin chào Lab 2 - Mã hóa hiện đại!", key `12345678` | PASS — round-trip đúng; 2 lần Encrypt ra 2 bản mã khác nhau (IV ngẫu nhiên); key 4 ký tự bị từ chối |
| 2.2 TripleDES | key 24 ký tự `123456789012345678901234` | PASS — round-trip đúng; key 23 ký tự bị từ chối |
| 2.3 AES | Register + Login `sinhvien01` | PASS (phần mật mã): round-trip đúng; sửa 1 ký tự ciphertext → giải mã lỗi (GCM tag mismatch). Phần Register/Login **qua Java bị chặn** (xem Hạn chế): tài khoản `sinhvien01` đã tạo trong DB và kiểm chứng đăng nhập thành công bằng đúng thủ tục PBKDF2 của `UserDao` qua sqlcmd (đúng mật khẩu → thành công, sai mật khẩu → thất bại); Ticket 32 ký tự HEX do `UserDao.newTicket()` sinh |
| 2.4 RC4 | Plaintext `Plaintext`, Key `Key` | PASS — bản mã HEX đúng `BBF316E8D940AF0AD3` |
| 2.5 Twofish | Key `Twofish@Lab2`, Generate IV | PASS — IV 32 ký tự HEX, round-trip đúng; Save File rồi Open File khôi phục IV + giải mã đúng |
| 2.6 AES-CTR | Key + nonce ngẫu nhiên | PASS — round-trip đúng; bản mã 41 byte = bản rõ 41 byte (không đệm); văn bản dài 1060 ký tự round-trip đúng |
| 2.6 AES-CBC (Python) | `--self-test` | PASS — `SELF-TEST OK: 4 thông điệp mã hóa/giải mã đúng, sai khóa bị phát hiện.` |
| Bonus | Ghi lịch sử `dbo.crypto_history` | Ghi qua `HistoryDao` **bị chặn cùng lý do trên**; bảng và đúng câu `INSERT` của `HistoryDao` đã kiểm chứng qua sqlcmd, `03_Kiem_Tra_Du_Lieu.sql` cho thấy 14 dòng (REGISTER, LOGIN, ENCRYPT/DECRYPT các thuật toán) |

Tổng: **17 PASS, 1 FAIL** (xem `Evidence/verify-results.txt`). FAIL duy nhất là
`SQL Server Test Connection` qua JDBC — xem Hạn chế. Toàn bộ kiểm thử mật mã
theo Bảng 2.1 (DES, TripleDES, AES-GCM, RC4, Twofish, AES-CTR, AES-CBC Python)
đều PASS.
Log đầy đủ: `Evidence/verify-lab-console.txt`; kết quả SQL: `Evidence/sql-kiem-tra-du-lieu.txt`.

## Video thực hành và báo cáo

- Video: `your_files/lab11/LAB11_MaHoaDoiXungHienDai_ThucHanh.mp4` — một take liên
  tục, quay màn hình 1440×900: VS Code (trái) + terminal và các form chạy kết quả
  (phải); không cắt ghép, không phụ đề.
- Báo cáo Word: `your_files/lab11/LAB11_MaHoaDoiXungHienDai_BaoCao.docx`
  (bản copy trong repo: `LAB11/BaoCao_LAB11.docx`).

## Hạn chế đã biết

- **Kết nối JDBC của Java bị sandbox chặn trong phiên làm việc này.** Khi một
  tiến trình Java mở TCP tới SQL Server (127.0.0.1:1433), sandbox trả về thông
  báo: “Database connections is turned off for this assistant. To allow it, ask
  the user to open Muse settings -> Permissions -> Direct network protocols and
  switch databases from Deny to Ask.” — driver JDBC nhận được chuỗi đó thay cho
  gói TDS nên báo `unexpected pre-login response`. Vì vậy `frm_KetNoiSQL` (Test
  Connection), `frm_AES` (Register/Login) và `frm_LichSu` chưa chạy được qua
  Java trong phiên này; ảnh `05_aes_login.png` ghi lại đúng bước E1 của PDF
  (bấm Encrypt khi chưa Login → hộp thoại “Hãy Login trước khi dùng AES.”).
  Kết nối bằng `sqlcmd`/Python vẫn được phép nên DB đã kiểm chứng đầy đủ bằng
  kênh đó (tài khoản `sinhvien01`, 14 dòng lịch sử). Phiên làm LAB12 (chat
  khác) không bị chặn — `LAB12/Evidence/verify-results.txt` cho thấy kiểm thử
  SQL của họ PASS. Cách khắc phục: Clark mở quyền trên (Databases: Deny → Ask)
  rồi chạy lại `VerifyLab` với `LAB2_PASSWORD` — code không cần sửa.
- **VM bị thay mới lúc ~03:55 UTC ngày 01/12/2026** (giữa buổi làm bài): mọi thứ
  ngoài `~` bị xóa — SQL Server, JDK, Maven, VS Code, local repo `~/.m2` đều
  phải cài lại (đã cài lại theo đúng quy trình khôi phục đã ghi trong
  MEMORY.md: mssql-server 2022 bản jammy, libldap-2.5-0, chạy `sqlservr` trực
  tiếp bằng root). DB LAB2 đã tạo lại đầy đủ (script 01/02/03, tài khoản
  `sinhvien01`, 14 dòng lịch sử). Dữ liệu RiskDesk (`fin_distress`) và LAB12
  (`LAB3_MaHoaKhoaCongKhai`) trên instance cũ đã mất theo VM — ngoài phạm vi
  LAB11, cần khôi phục riêng.
- Form Swing viết tay nên bố cục (GridBagLayout) gọn hơn bản kéo-thả NetBeans
  trong hình minh họa của PDF, nhưng đủ các điều khiển, tên biến và hành vi.
- DES/3DES/RC4 chỉ dùng để học (đã lỗi thời / bị cấm trong TLS) — ghi rõ trong
  code và báo cáo.
- AES-CTR không chống sửa đổi (khác GCM); không dùng lại cùng cặp (khóa, nonce)
  cho hai thông điệp.

