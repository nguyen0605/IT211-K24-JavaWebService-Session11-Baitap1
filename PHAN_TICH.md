# BT1 - Phần 1: Phân tích logic tính phí vận chuyển

## Lỗi liên quan đến cân nặng (số lẻ)

Quy tắc nghiệp vụ: **mỗi kg tiếp theo (hoặc phân số của kg)** tính thêm 10.000 VND. Nghĩa là phần vượt quá 1 kg phải được làm tròn **lên** theo từng kg (ví dụ 0,1 kg cũng tính như 1 kg phụ).

Mã hiện tại dùng `Math.floor(weightKg - 1)`:

- Với **1,5 kg**: `floor(0,5) = 0` → chỉ thu 50.000 VND (như gói ≤ 1 kg), **thiếu** 10.000 VND.
- Với **2,3 kg**: `floor(1,3) = 1` → chỉ cộng 1 × 10.000, trong khi đúng ra phải `ceil(1,3) = 2` → thiếu thêm 10.000 VND.

**Nguyên nhân:** `floor` làm tròn xuống, bỏ qua phần lẻ; nghiệp vụ yêu cầu `ceil` để mọi phân số kg vượt ngưỡng đều bị tính phí.

## Lỗi liên quan đến khoảng cách (ngưỡng biên)

Mã hiện tại nhân **toàn bộ** `distanceKm` với đơn giá của bậc:

| Khoảng cách | Mã sai | Hệ quả |
|-------------|--------|--------|
| 10–49 km | `distanceKm * 5000` | Tính cả km đầu (0–9 km) chưa được miễn phí |
| ≥ 50 km | `distanceKm * 4000` | Bỏ qua bậc 5.000/km cho đoạn 10–49 km |

Ví dụ **49 km**: sai = `49 × 5000 = 245.000`; đúng = `(49 - 10) × 5000 = 195.000` (chỉ tính km từ 10 trở đi, dưới 10 km miễn phí).

Ví dụ **50 km**: nhảy sang nhánh `else` và tính `50 × 4000 = 200.000` cho **cả** quãng đường, trong khi đúng ra phải tách bậc: `40 × 5000 + (50 - 50) × 4000 = 200.000` (tại đúng 50 km có thể trùng số tùy cách làm tròn, nhưng với **51 km** sai lệch rõ: sai `204.000` vs đúng `204.000` nếu chỉ nhân 51×4000 = 204.000 nhưng 55 km: sai `220.000` vs đúng `200.000 + 20.000 = 220.000` — tại các km lớn logic nhánh `else` che mất bậc trung).

**Nguyên nhân:** Không trừ 10 km miễn phí và không chia bậc 10–49 km (5.000/km) với ≥ 50 km (4.000/km cho phần vượt 50).

## Hướng sửa

- Cân nặng: `50000 + Math.ceil(weightKg - 1) * 10000` khi `weightKg > 1`.
- Khoảng cách: `< 10` → 0; `10 ≤ d < 50` → `(d - 10) × 5000`; `d ≥ 50` → `40 × 5000 + (d - 50) × 4000`.
