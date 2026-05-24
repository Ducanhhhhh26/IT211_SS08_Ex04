1. Bối cảnh & Nghiệp vụ
   Một nền tảng học trực tuyến đang gặp vấn đề nghiêm trọng về trải nghiệm người dùng trên ứng dụng di động. Khi học viên mở một video bài giảng mà họ chưa mua, hoặc video đã bị xóa khỏi hệ thống, backend ném ra lỗi NullPointerException hoặc lỗi 500 kèm theo một chuỗi StackTrace hệ thống dài dòng, khiến ứng dụng di động bị sập (crash). Hệ thống cần một cơ chế xử lý lỗi tập trung để trả về định dạng JSON chuẩn hóa cho Frontend, đồng thời vẫn đảm bảo ghi log chi tiết cho đội ngũ vận hành.

Thực thể dữ liệu:
Course: id (Long), title (String).
LessonVideo: id (Long), courseId (Long), videoUrl (String), isFree (Boolean).
Quy tắc nghiệp vụ & Khía cạnh cắt ngang:
Khi học viên gọi API lấy link xem video (watchLesson), tầng Service kiểm tra hai điều kiện: (1) Video có tồn tại không? (2) Nếu video không miễn phí, học viên đã mua khóa học chứa video này chưa?
Nếu vi phạm, tầng Service không dùng try-catch, không trả về dữ liệu rỗng mà chủ động ném ra các ngoại lệ tự định nghĩa: ResourceNotFoundException hoặc AccessDeniedException.
Global Exception Handler: Sử dụng một class cấu hình @RestControllerAdvice để gom toàn bộ các ngoại lệ này lại, chuyển đổi chúng thành cấu trúc JSON phản hồi sạch sẽ:
JSON
{

"status": 403,

"error": "Forbidden",

"message": "You have not purchased this course yet.",

"timestamp": "2026-05-19T09:09:28"

}

Silent Logging (@AfterThrowing): Để phục vụ việc sửa lỗi, một Aspect được thiết lập để âm thầm bắt các ngoại lệ này tại tầng Service, trích xuất tên Class, tên Method gây lỗi cùng thông điệp chi tiết để in ra Console hệ thống dưới dạng log bảo mật, trước khi ngoại lệ đi tới bộ xử lý tập trung.
2. Hệ thống Endpoint (REST API)
   Method

Endpoint

Request Headers

Request Param

Mô tả

GET

/api/lessons/watch

X-User

lessonId=105

Lấy link video bài giảng (Xử lý lỗi tập trung).



3. Ràng buộc kỹ thuật & Bẫy dữ liệu
   Bẫy ID không hợp lệ: Người dùng có thể thay đổi tham số trên URL truyền vào lessonId bằng các số âm hoặc số 0 (ví dụ: lessonId=-99). Sinh viên phải cấu hình Validation @Min(1) ngay tại @RequestParam của Controller và cấu hình cấu trúc bắt lỗi ConstraintViolationException trong lớp Advice.
   Kiến trúc siêu sạch (Clean Architecture): Tầng Service tuyệt đối không chứa từ khóa try, catch. Ngoại lệ phải được ném ra một cách tự nhiên để AOP và @RestControllerAdvice làm nhiệm vụ bọc lót.