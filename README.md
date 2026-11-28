# FPS & Touch Optimizer (No Root / No Shizuku)

Ứng dụng Android tối ưu FPS và tinh chỉnh cảm ứng trong giới hạn **không root, không Shizuku**.

## Tính năng
- Yêu cầu **refresh rate cao nhất** mà màn hình hỗ trợ (API 23+, dùng `preferredDisplayModeId`).
- **Overlay FPS** realtime bằng `Choreographer` + `TYPE_APPLICATION_OVERLAY`.
- **Touch tuning** (độ nhạy, debounce, smoothing) áp dụng cho touch trong app/overlay.
- Không đụng `/sys`, không SurfaceFlinger, không root.

## Giới hạn (trung thực)
Android sandbox **không cho phép** app thường ghi vào driver cảm ứng hay SurfaceFlinger.
Không root/Shizuku ⇒ **không thể tinh chỉnh cảm ứng của app khác**.
Mọi app quảng cáo điều đó đều đang lừa hoặc dùng overlay giả.

## Build
```bash
git clone <repo>
cd FpsTouchOptimizer
./gradlew :app:assembleRelease
