# LAB10 — LAB 1: Mã hóa đối xứng cổ điển
* **Họ và tên sinh viên:** Hoàng Quang Phương
* **Mã số sinh viên (MSSV):** 1150080112
* **Lớp:** 11CNPM2
* Project Maven `LAB1_MaHoaCoDien` (package `week_01`, JDK 17), làm theo hướng dẫn
thực hành LAB 1 — Mã hóa đối xứng cổ điển (file PDF hướng dẫn có tên `LAB1_HuongDan.pdf`).

## Nội dung

- **Phần 1:** `FileTextIO` — mở/lưu tệp `.txt` UTF-8 dùng chung cho mọi form.
- **Phần 2 — 6 thuật toán** (mỗi thuật toán 1 lớp cipher + 1 form Swing):
  1.1 Caesar (`CaesarCipher`, `frm_Caesar`) · 1.2 Vigenère (`VigenereCipher`, `frm_Vigenere`) ·
  1.3 Rail Fence (`RailFenceCipher`, `frm_RailFence`) · 1.4 Playfair (`PlayfairCipher`, `frm_Playfair`) ·
  1.5 Transposition (`TranspositionCipher`, `frm_Transposition`) · 1.6 Autokey (`AutokeyCipher`, `frm_Autokey`).
- **Phần 3 — Nâng cao 01:** `CipherTongHop` + `DbConfig` + `HistoryDao` + `frm_TongHop`
  (chọn 1 trong 6 thuật toán, lưu lịch sử khi đã kết nối SQL) + `frm_KetNoiSQL` + `frm_LichSu`.
  Database SQL Server `LAB1_MaHoaCoDien`, bảng `dbo.history` (xem `sql/01_Tao_CSDL.sql`).
- **Phần 4 — Nâng cao 02:** `AttackDemos` + `frm_TanCong` (vét cạn Caesar, phân tích tần suất,
  suy khóa Vigenère từ cặp bản rõ/bản mã đã biết).
- **Phần 5:** `frm_Menu` — cửa sổ chính, 9 nút mở đúng 9 form (6 form thuật toán, Tổng hợp,
  Tấn công, Kết nối SQL Server).

`VerifyLab.java` (helper kiểm thử headless, không có trong PDF) chạy toàn bộ kiểm thử
bắt buộc Bảng 1.1 + các trường hợp khóa sai + 3 thí nghiệm tấn công + ghi/đọc lịch sử thật
trên SQL Server.

## Build & chạy

```bash
cd LAB10/LAB1_MaHoaCoDien
mvn clean package            # BUILD SUCCESS
# Chạy menu chính (cần cờ -Djava.net.preferIPv4Stack=true, xem ghi chú bên dưới):
java -Djava.net.preferIPv4Stack=true -cp target/classes:target/dependency/* week_01.frm_Menu
# Chạy kiểm thử console (cần SQL Server + biến môi trường LAB1_PASSWORD để kiểm thử DB):
LAB1_PASSWORD='<mat-khau-lab1_user>' java -Djava.net.preferIPv4Stack=true -cp target/classes:target/dependency/* week_01.VerifyLab
```

Lần đầu build cần Internet để Maven tải `mssql-jdbc 12.8.1.jre11` (đã khai báo trong `pom.xml`).
Chạy Java trên VM này phải thêm `-Djava.net.preferIPv4Stack=true` (dùng đường dẫn đầy đủ
của JDK 17, xem bên dưới): mặc định JVM mở socket IPv6 và lưu lượng IPv6 đi qua proxy
giám sát của máy, chặn cổng database; ép IPv4 thì kết nối thẳng tới 127.0.0.1:1433.
JDK 21 trên máy này là bản headless, không chạy được Swing — luôn dùng JDK 17
(`/usr/lib/jvm/java-17-openjdk-amd64/bin/java`).

## SQL Server

```bash
sqlcmd -S 127.0.0.1,1433 -U sa -C -i sql/01_Tao_CSDL.sql        # tạo DB + bảng history
sqlcmd -S 127.0.0.1,1433 -U sa -C -i sql/03_Kiem_Tra_Du_Lieu.sql  # kiểm tra lịch sử
```

Tài khoản ứng dụng `lab1_user` được tạo trực tiếp bằng sqlcmd trên máy (không nộp script
chứa mật khẩu). Mật khẩu theo hướng dẫn lab, nhập trên form Kết nối SQL Server lúc chạy;
**không có mật khẩu nào được ghi cứng trong code hay tệp trong repo này.**
Xem `sql/01_Tao_CSDL.sql` và `sql/03_Kiem_Tra_Du_Lieu.sql` để biết schema/kiểm tra.

## Kết quả kiểm thử bắt buộc (Bảng 1.1 — phải trùng từng ký tự)

| Bài | Plaintext | Key | Ciphertext |
|-----|-----------|-----|------------|
| 1.1 Caesar | HELLO | 3 | KHOOR |
| 1.2 Vigenère | HELLO | KEY | RIJVS |
| 1.3 Rail Fence | HELLO WORLD | 3 | HOREL OLLWD |
| 1.4 Playfair | HELLOWORLD | KEYWORD | GYIZSCOKCFBU |
| 1.5 Transposition | BAOMAT | 2,3,1 | AAOTBM |
| 1.6 Autokey | HELLO | KEY | RIJSS |

Ảnh kết quả thực hiện xem trong thư mục `Evidence/`.

## Điểm khác so với PDF (do môi trường Linux)

- **NetBeans GUI Builder → VS Code + Swing viết tay** bằng code Java thuần (không có
  NetBeans trên Linux, không có file `.form`). Tên biến, tiêu đề, text mặc định và mã các
  nút giữ đúng PDF.
- **Cổng SQL Server 14333 → 1433:** SQL Server 2022 trên máy này chạy sẵn ở
  `127.0.0.1:1433` (cùng instance cũng nghe 14333); ô Port mặc định trên form Kết nối
  là `1433` (giống LAB11/LAB12).
- **SSMS → sqlcmd:** máy Linux không có SSMS; xác minh database bằng `sqlcmd`
  (xem ảnh `Evidence/09_sqlcmd_history.png`).
- **Plugin compiler:** `pom.xml` ghim `maven-compiler-plugin 3.11.0` vì plugin mặc định
  của Maven 3.8.7 không hiểu `<maven.compiler.release>` 17 (giống LAB11/LAB12).
