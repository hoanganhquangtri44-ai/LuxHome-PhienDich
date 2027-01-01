# LuxHome Phiên Dịch V4

## 4.0.5 — Chỉ hiển thị chữ

Không bao giờ đọc thành tiếng. Mic nhận lời nói, phía đối diện hiện bản dịch bằng chữ. Ứng dụng nghe lượt tiếp theo ngay khi có bản dịch cuối, không đợi phát âm thanh. Gõ câu cũng chỉ xuất chữ và giữ mic tắt.

Bản thử nghiệm Android độc lập. Mã gói com.luxhome.phiendich.v4 cho phép giữ bản 3.6 trên máy. Tệp ZIP và quy trình blank.yml vẫn dành cho 3.6.

## Midnight 4.0.3 — bố cục đã chốt

Hai vùng bằng nhau, trên dành cho khách xoay 180°, dưới dành cho chủ. Mỗi vùng hiện tên ngôn ngữ bằng tiếng tương ứng, hai dòng lịch sử cuộn riêng và câu mới màu trắng có hiệu ứng đánh máy. Nền xanh đêm pha xám. Không logo lớn.

Thanh giữa rộng 100%, cao 6% diện tích hiển thị theo chiều dọc, mỗi vùng hội thoại 47%. Sáu nút cách đều từ trái sang phải gồm Cài đặt, Dừng, Sao chép, Mic, cờ khách và cờ chủ. Không nhãn chữ trên thanh, không nút AUTO. Chạm cờ để nghe cố định tiếng đó, nhấn giữ để đổi tiếng. Nhấn Mic để trở lại chế độ đã chọn trong Cài đặt (mặc định tự động). Chọn trùng phía kia sẽ đổi chỗ. Máy lưu cặp gần nhất. Mặc định Nga và Anh. Danh sách tạm dùng Việt, Nga, Anh, Trung, Hàn, chờ xác nhận.

Nhấn mic một lần để bắt đầu. Tự nhận diện bật mặc định, cần Android 14 và dịch vụ giọng nói hỗ trợ cả hai tiếng. Máy ưu tiên tiếng của chủ trước rồi ưu tiên bên đối diện sau mỗi lượt. Khi không có tín hiệu nhận diện, máy dùng tiếng đang được ưu tiên. Để chọn thủ công, vào Cài đặt tắt tự nhận diện rồi nhấn mic chọn người nói. Để đổi bên thủ công, nhấn Dừng rồi nhấn mic. Duyệt câu, Gõ câu và Xóa lịch sử nằm trong Cài đặt. Sao chép lấy toàn bộ hội thoại kể cả cặp cũ.

ML Kit tải gói dịch qua mạng khi dùng lần đầu. Dịch vụ nhận giọng của hệ thống có thể xử lý âm thanh qua mạng. Lịch sử nằm trong bộ nhớ của màn hình và được giữ khi xoay máy nhưng có thể mất khi đóng ứng dụng. Sao chép sẽ đưa nội dung vào bộ nhớ tạm của hệ thống. Đối chiếu giá, tiền cọc, diện tích và địa chỉ trước khi sử dụng.

## Tạo APK

Dùng JDK 17, Gradle 8.9, Android SDK 35 và Build Tools 35.0.0. Đặt ANDROID_HOME tới SDK rồi chạy:

    gradle testDebugUnitTest assembleDebug

APK thử nghiệm nằm tại build/outputs/apk/debug/. Trên GitHub Actions chọn LuxHome V4 khi workflow đã có trên nhánh mặc định. Kiểm thử thiết bị theo v4/VIETNAMESE_RECOGNITION.md. Kiểm thử đơn vị chỉ kiểm tra trạng thái hội thoại và mã ngôn ngữ.

## 4.0.1-dev

Bật **Duyệt câu** để xác nhận hoặc sửa lời nhận dạng trước khi dịch. Chọn **Nói lại** để bỏ câu vừa nhận. Câu đã sửa và bản gốc đều xuất hiện trong lịch sử và bản sao chép. Tính năng này hỗ trợ kiểm tra lời nói địa phương, chưa có mô hình riêng cho giọng Quảng Trị.


## 4.0.2-dev

Chọn **Gõ câu**, nhập nội dung rồi chọn ngôn ngữ của câu vừa gõ. Ứng dụng dịch và hiển thị chữ mà không mở mic. Nếu đang nghe, chuyển sang gõ sẽ dừng lượt hiện tại.

**Duyệt câu** hiển thị gợi ý từ địa phương cho tiếng Việt. Gợi ý dựa trên từ đơn, có thể không phù hợp ngữ cảnh, không tự sửa nội dung và không thay đổi mô hình nhận giọng. Xoay máy giữ các lượt đã dịch trong bộ nhớ và dừng mic. Xóa lịch sử cần xác nhận.

## 4.0.4 — Dịch tạm trong khi nói

Khi dịch vụ nhận giọng gửi kết quả từng phần, hai màn hình hiện bản tạm có dấu …, ưu tiên câu mới nhất. Chỉ câu cuối mới được lưu. Bật Duyệt câu sẽ ngừng dịch tạm cho đến khi bạn xác nhận. Hiệu ứng đánh máy tối đa 170 ms mỗi lần cập nhật, độc lập với thời gian nhận giọng và dịch. Chưa đo độ trễ đầu cuối trên thiết bị.

## 4.0.6 — Thứ tự màn hình và nhận giọng Việt

Lần đầu cập nhật, hai ngôn ngữ đổi chỗ một lần. Cài đặt → Đổi chỗ hai ngôn ngữ để đảo lại. Cờ đầu vẫn điều khiển màn khách phía trên, cờ sau điều khiển màn chủ phía dưới.

Chế độ tự động ưu tiên vi-VN khi có tiếng Việt, không ép đổi tiếng sau từng câu. Ứng dụng xét độ tin cậy Android và chữ viết để chọn chiều dịch. Android 13 trở lên có thể dùng gợi ý từ vựng bất động sản. Không sửa tự động nội dung nhận được.

Trong môi trường ồn, có thể bật Mic chỉ nghe tiếng Việt. Tắt tùy chọn này để nghe hai phía. Duyệt câu cho phép chọn phương án khác khi dịch vụ trả nhiều kết quả. Chưa đo độ chính xác giọng Quảng Trị hoặc thêm bộ lọc âm thanh riêng.

## 4.0.7 — Hiển thị câu gốc

Tên ngôn ngữ đang nhận lời hiện màu xanh sáng. Câu gốc hiện ngay khi nhận kết quả, bản dịch vẫn có hiệu ứng đánh máy.

## 4.0.8 — Lịch sử

Chạm tay kéo giữa lịch sử và câu mới để mở nửa vùng hoặc thu về hai dòng. Kéo về phía người đọc để mở rộng đến 75% phần nội dung. Hai bên điều chỉnh và cuộn riêng. Cỡ chữ lịch sử tăng từ 14 lên 17 sp.

## 4.0.9 — Giảm tiếng ồn (thử nghiệm)

Android 13 trở lên: mở Cài đặt → Giảm tiếng ồn (thử nghiệm). Tùy chọn mặc định tắt. Dùng tín hiệu mono 16 kHz, lọc bớt tiếng ù trầm dưới khoảng 80 Hz và yêu cầu NoiseSuppressor nếu máy hỗ trợ. Ứng dụng chuyển âm thanh trực tiếp tới dịch vụ nhận giọng Android, không lưu bản ghi. Dịch vụ có thể xử lý qua mạng. Nếu bộ lọc lỗi, hết thời gian hoặc không nhận được câu, ứng dụng chuyển lại mic thường. Có thể bật lại trong Cài đặt.

Kiểm thử tín hiệu tổng hợp không đo độ chính xác phiên âm. So sánh cùng các câu trong VIETNAMESE_RECOGNITION.md ở cùng khoảng cách và mức ồn, khi bật và tắt bộ lọc. Kiểm tra đặc biệt số tiền, đơn vị, tên và phủ định. Dừng mic sau khi thử.

### Chạm cờ một lần

Cờ đang chọn có nền sáng, dấu chấm và gạch xanh. Chạm tạo hiệu ứng thu phóng và phản hồi rung nếu được thiết bị hỗ trợ. Mic giữ nguyên tiếng đã chọn qua nhiều câu. Chạm lại cùng cờ không ngắt lượt đang nghe. Chạm cờ kia để chuyển, nhấn giữ để chọn tiếng khác. Nút Dừng kết thúc phiên. Bản web dừng khi ẩn trang, dùng trình nhận giọng của trình duyệt và không tự phân biệt hai tiếng.

Khi nhận giọng, viền xanh chạy quanh cờ của người đang nói. Khi ngừng nói, viền dừng nhưng dấu chọn ngôn ngữ vẫn giữ nguyên.

## 4.1.0 — Trình diễn trên Android

Không cần khóa API hay thuê bao. Nhấn giữ hai cờ để đặt tiếng khách và chủ. Trước khi trình diễn, dùng Wi-Fi, mở Cài đặt → Tải trước gói dịch. Khi gói đã sẵn sàng, nhấn cờ Việt Nam rồi nói chậm, rõ. Đổi cờ để khách trả lời. Mic dùng chế độ nhận diện đã chọn trong Cài đặt. Chỉ hiển thị chữ.

Nhận diện mặc định dùng dịch vụ của Android có thể cần mạng. Tùy chọn **Chỉ nhận giọng trên máy** yêu cầu Android 12 trở lên, dịch vụ tương thích và gói giọng nói phù hợp. Khi bật, ứng dụng không tự chuyển sang dịch vụ mạng nếu thiếu gói. Gói dịch ML Kit và gói nhận giọng Android là hai thành phần riêng. Kiểm tra thực tế giọng nói, ngôn ngữ tự động, mic và độ trễ trên thiết bị trước khi dùng cho giao dịch.

Bản thử web ở preview/index.html dùng giao diện Web Speech của trình duyệt, không đại diện cho chất lượng bản Android.
