# LuxHome Phiên Dịch V4

Bản thử nghiệm Android độc lập. Mã gói com.luxhome.phiendich.v4 cho phép giữ bản 3.6 trên máy. Tệp ZIP và quy trình blank.yml vẫn dành cho 3.6.

Chọn tiếng của khách rồi nhấn **Tôi nói** hoặc **Khách nói**. Sau khi cấp quyền mic, nhấn lại. Khi tắt tự nhận diện, máy tiếp tục nghe cùng một bên sau khi đọc. Nhấn nút phía kia để chuyển. Nhấn Dừng để đổi ngôn ngữ. Tự nhận diện cần Android 14 trở lên và dịch vụ nhận giọng hỗ trợ cặp ngôn ngữ đã chọn.

ML Kit tải gói dịch qua mạng khi dùng lần đầu. Dịch vụ nhận giọng của hệ thống có thể xử lý âm thanh qua mạng. Lịch sử nằm trong bộ nhớ của màn hình và được giữ khi xoay máy nhưng có thể mất khi đóng ứng dụng. Sao chép sẽ đưa nội dung vào bộ nhớ tạm của hệ thống. Đối chiếu giá, tiền cọc, diện tích và địa chỉ trước khi sử dụng.

## Tạo APK

Dùng JDK 17, Gradle 8.9, Android SDK 35 và Build Tools 35.0.0. Đặt ANDROID_HOME tới SDK rồi chạy:

    gradle testDebugUnitTest assembleDebug

APK thử nghiệm nằm tại build/outputs/apk/debug/. Trên GitHub Actions chọn LuxHome V4 khi workflow đã có trên nhánh mặc định. Kiểm thử thiết bị theo v4/VIETNAMESE_RECOGNITION.md. Kiểm thử đơn vị chỉ kiểm tra trạng thái hội thoại và mã ngôn ngữ.

## 4.0.1-dev

Bật **Duyệt câu** để xác nhận hoặc sửa lời nhận dạng trước khi dịch. Chọn **Nói lại** để bỏ câu vừa nhận. Câu đã sửa và bản gốc đều xuất hiện trong lịch sử và bản sao chép. Tính năng này hỗ trợ kiểm tra lời nói địa phương, chưa có mô hình riêng cho giọng Quảng Trị.

Máy chờ 500 mili giây sau tín hiệu đọc xong trước khi nghe tiếp. Nếu hệ thống báo lỗi đọc hoặc quá thời gian, ứng dụng dừng để người dùng chọn lại bên nói. Thử trên máy thật với loa lớn, ngắt đọc, bấm Dừng trong lúc dịch, đổi bên nói và chuyển ứng dụng khi đang duyệt câu.

## 4.0.2-dev

Chọn **Gõ câu**, nhập nội dung rồi chọn ngôn ngữ của câu vừa gõ. Ứng dụng dịch và đọc mà không mở mic. Nếu đang nghe, chuyển sang gõ sẽ dừng lượt hiện tại.

**Duyệt câu** hiển thị gợi ý từ địa phương cho tiếng Việt. Gợi ý dựa trên từ đơn, có thể không phù hợp ngữ cảnh, không tự sửa nội dung và không thay đổi mô hình nhận giọng. Xoay máy giữ các lượt đã dịch trong bộ nhớ và dừng mic. Xóa lịch sử cần xác nhận.
