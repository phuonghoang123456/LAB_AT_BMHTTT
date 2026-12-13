## 1. THÔNG TIN SINH VIÊN
* **Họ và tên:** Hoàng Quang Phương
* **Mã số sinh viên (MSSV):** 1150080112
* **Môn học:** An toàn hệ thống thông tin

# LAB 9: Triển khai Hạ tầng DNS Phân Vùng & Kiểm Thử Phân Giải Baseline

Tài liệu này ghi lại quy trình thiết lập mô hình mạng phân vùng qua tường lửa **pfSense**, triển khai dịch vụ **AUTH-DNS / Race Relay** trên vùng DMZ, cấu hình **DNS Resolver (`DNS-SERVER-LAB9`)**, và xử lý sự cố định tuyến/tường lửa trước khi thực hiện kiểm thử phân giải Baseline từ máy trạm **`Client-B`**.

---

## 1. Kiến trúc Mạng & Danh sách Máy ảo (Topology)

Hệ thống được phân tách thành các phân đoạn mạng (VMnet) độc lập và định tuyến/kiểm soát truy cập tập trung qua **pfSense 2.7.2-RELEASE**:

| Vai trò Hệ thống | Tên Máy ảo (VMware) | Phân đoạn Mạng | Giao diện pfSense | Địa chỉ IP / Subnet | Gateway |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Firewall / Router** | `pfSense` | Đa vùng | `em0`..`em5` | `172.16.6.1/24` (DMZ)<br>`10.9.0.1/24` (DNSLAB)<br>`10.10.0.1/24` (ATTACKNET) | — |
| **AUTH-DNS / Relay** | `Ubuntu64-bit` | `VMnet3` (DMZ) | `em2` (`opt2`) | `172.16.6.20/24` | `172.16.6.1` |
| **Web Server Hợp lệ** | `Metasploitable2-Linux` | `VMnet3` (DMZ) | `em2` (`opt2`) | `172.16.6.10/24` | `172.16.6.1` |
| **Recursive DNS Server** | `DNS-SERVER-LAB9` | `VMnet9` (DNSLAB) | `em4` (`opt3`) | `10.9.0.10/24` | `10.9.0.1` |
| **Máy Nạn nhân (Victim)** | `Client-B` (Windows 10) | `VMnet9` (DNSLAB) | `em4` (`opt3`) | `10.9.0.100/24` | `10.9.0.1` |
| **Máy Tấn công (Attacker)** | `kali-linux-2026.2` | `VMnet10` (ATTACKNET) | `em5` (`opt4`) | `10.10.0.200/24` | `10.10.0.1` |

---

## 2. Nhật ký Triển khai & Xử lý Sự cố (Đã hoàn thành)

### Bước 1: Thiết lập Vùng DMZ (`VMnet3`) — AUTH-DNS & Web Server
* **Đối chiếu ánh xạ card mạng trên pfSense:** Xác nhận cổng `DMZ (opt2)` (`172.16.6.1/24`) gắn với interface `em2` tương ứng **Network Adapter 3** (`Custom: VMnet3`).
* **Cấu hình `Ubuntu64-bit` (`AUTH-DNS`):**
  * Chuyển card mạng sang `Custom (VMnet3)` và gắn thư mục chia sẻ `LAB10` vào `~/LAB10`.
  * Tạo profile mạng tĩnh `dmz-auth` qua `nmcli` để cấp IP tĩnh `172.16.6.20/24`, gateway `172.16.6.1`:
    ```bash
    sudo nmcli con add type ethernet ifname ens33 con-name dmz-auth ipv4.addresses 172.16.6.20/24 ipv4.gateway 172.16.6.1 ipv4.dns 127.0.0.1 ipv4.method manual
    sudo nmcli con up dmz-auth
    ```
  * Tắt tường lửa cục bộ (`sudo ufw disable`) và dừng dịch vụ `bind9` mặc định để giải phóng cổng UDP `53`.
* **Cấu hình `Metasploitable2-Linux` (`DMZ-WEB`):**
  * Chuyển **Network Adapter** từ chế độ `Host-only` sang `Custom (VMnet3)` và gỡ bỏ **Network Adapter 2** để tránh xung đột định tuyến.
  * Gán IP tĩnh `172.16.6.10/24` và định tuyến mặc định qua `172.16.6.1`:
    ```bash
    sudo ifconfig eth0 172.16.6.10 netmask 255.255.255.0 up
    sudo route add default gw 172.16.6.1
    ```

### Bước 2: Khắc phục Sự cố Mạng & Định tuyến trên `DNS-SERVER-LAB9` (`VMnet9`)
* **Triệu chứng:** Lệnh `nslookup www.example.lab10.test 10.9.0.10` từ `Client-B` báo `DNS request timed out`; lệnh `dig @10.9.0.10 www.example.lab10.test` trả về `SERVFAIL` (`EDE: 22 - No Reachable Authority`); lệnh `ping 172.16.6.20` báo `Network is unreachable`.
* **Nguyên nhân & Khắc phục:**
  1. Card mạng `ens33` trên `DNS-SERVER-LAB9` bị mất địa chỉ IP tĩnh và thiếu Default Gateway trỏ về `10.9.0.1`. Đã cấu hình lại profile tĩnh `dnslab-static`:
     ```bash
     sudo nmcli con add type ethernet ifname ens33 con-name dnslab-static ipv4.addresses 10.9.0.10/24 ipv4.gateway 10.9.0.1 ipv4.dns 127.0.0.1 ipv4.method manual
     sudo nmcli con up dnslab-static
     sudo systemctl restart bind9
     ```
  2. Tường lửa `pfSense` chặn lưu lượng liên vùng từ `DNSLAB` sang `DMZ`. Đã bổ sung rule **Pass** trên **Firewall > Rules > DNSLAB** cho phép giao thông từ `DNSLAB subnets` (`10.9.0.0/24`) đi tới `DMZ subnets` (`172.16.6.0/24`).
  3. **Kết quả xác nhận:** `ping -c 2 172.16.6.20` từ `DNS-SERVER-LAB9` thông tuyến hoàn toàn (`0% packet loss`, `ttl=63`).

### Bước 3: Cấu hình Firewall Rules cho Vùng `ATTACKNET` trên `pfSense`
* Đã thiết lập các luật kiểm soát trên **Firewall > Rules > ATTACKNET** cho máy tấn công `10.10.0.200`:
  * **Pass** ICMP tới `10.10.0.1` (kiểm tra kết nối gateway).
  * **Pass** TCP/UDP port `53 (DNS)` tới `10.9.0.10` (*Remote attacker triggers resolver*).
  * **Pass** UDP port `5300` tới `172.16.6.20` (*Lab-only TXID race relay*).
  * **Block** toàn bộ truy cập trái phép sang các vùng `LAN` (`10.6.0.0/24`), `MGMT` (`192.168.56.0/24`) và `WAN`.

---

## 3. Trạng thái Hiện tại & Bước Tiếp theo (Pending)

* **Tình trạng hiện tại:** Kết nối tầng mạng giữa `DNSLAB` (`10.9.0.0/24`) và `DMZ` (`172.16.6.0/24`) đã thông suốt, nhưng dịch vụ `AUTH-DNS` (`172.16.6.20`) chưa phản hồi trên cổng UDP `53` và `5300` (`dig @172.16.6.20` bị `timed out`).
* **Tác vụ cần thực hiện ngay:**
  1. **Trên `Ubuntu64-bit` (`172.16.6.20`):** Tắt `ufw` cục bộ (`sudo ufw disable`) và khởi chạy script dịch vụ tên miền có thẩm quyền:
     ```bash
     sudo python3 ~/LAB10/LAB10_Resources/04_AUTH_DNS_RELAY/auth_dns_relay_lab10.py
     ```
  2. **Trên `DNS-SERVER-LAB9` (`10.9.0.10`):** Xác nhận phân giải nội bộ chuyển sang trạng thái `NOERROR` và trả về IP `172.16.6.10`:
     ```bash
     dig @10.9.0.10 www.example.lab10.test
     ```
  3. **Trên `Client-B` (`10.9.0.100`):** Thực hiện kiểm tra phân giải Baseline và lưu ảnh minh chứng báo cáo:
     ```cmd
     ipconfig /flushdns
     nslookup www.example.lab10.test 10.9.0.10
     curl.exe [http://www.example.lab10.test](http://www.example.lab10.test)
     ```
