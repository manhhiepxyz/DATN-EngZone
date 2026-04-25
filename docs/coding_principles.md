# Nguyên tắc lập trình (Coding Principles) - English Zone

Tài liệu này lưu trữ các nguyên tắc cốt lõi về chất lượng code và khả năng bảo trì mà đội ngũ phát triển (bao gồm cả AI) phải tuân thủ. Khi viết code, hãy tự đặt ra các câu hỏi sau để đánh giá chất lượng:

## 1. Khả năng đọc và Sự mệt mỏi (Readability & Cognitive Load)
- **Câu hỏi**: "Nếu ngày mai chính mình quay lại sửa đoạn code này mình có sợ không? Đọc đoạn code này có mệt không?"
- **Dấu hiệu mệt mỏi**: Phải zoom ra zoom vào liên tục để đọc các file liên quan, phải đọc đi đọc lại một đoạn logic vì nó quá rối, hoặc phải nhồi nhét quá nhiều biến/trạng thái vào đầu cùng một lúc.
- **Yêu cầu**: Code phải trôi chảy, logic rõ ràng, tránh lồng ghép quá sâu.

## 2. Tính rõ ràng của Tên gọi (Clear Naming)
- **Câu hỏi**: "Tên biến, tên hàm có nói lên ý định của nó không?"
- **Yêu cầu**: Tránh để người đọc sau phải đoán mò. Tên phải phản ánh đúng chức năng và ý định (Intent-revealing names).

## 3. Nguyên tắc Đơn nhiệm (Single Responsibility)
- **Câu hỏi**: "Mỗi hàm, mỗi module có một mục đích duy nhất và rõ ràng hay không?"
- **Yêu cầu**: Tuân thủ nguyên tắc "Làm một việc và làm tốt việc đó". Nếu một hàm làm quá nhiều việc, hãy chia nhỏ nó ra.

## 4. Bán kính thay đổi (Radius of Change)
- **Câu hỏi**: "Nếu có thay đổi tiếp theo ập đến, nó sẽ đau ở chỗ nào? Việc sửa một chỗ có làm thay đổi một loạt ở chỗ khác không?"
- **Yêu cầu**: Code phải có tính đóng gói tốt. Giảm thiểu sự phụ thuộc lẫn nhau (coupling) để khi thay đổi không gây ra phản ứng dây chuyền đáng sợ ở các vùng code cũ.

## 5. Khả năng Kiểm thử (Testability)
- **Câu hỏi**: "Code này có test được không?"
- **Yêu cầu**: Code dễ dàng viết Unit Test hoặc Integration Test. Nếu code khó test, thường là do nó đang vi phạm nguyên tắc Đơn nhiệm hoặc có quá nhiều phụ thuộc cứng.

## 6. Tìm kiếm "Quả bom nổ chậm" (Time Bombs)
- **Yêu cầu**: Luôn rà soát để tìm các bug tiềm ẩn, các trường hợp biên (edge cases) chưa được xử lý, hoặc các giả định nguy hiểm có thể gây lỗi trong tương lai.

## 7. Tính Trung thực của Code (Code Honesty)
- **Câu hỏi**: "Code này có trung thực không?"
- **Dấu hiệu bất lương**: Tên đặt sai mục đích (nói dối), comment lỗi thời/chỉ sai đường, interface đánh lừa người sử dụng.
- **Yêu cầu**: Tên gọi, comment và interface phải đồng nhất với logic thực tế bên trong.

---
**Ghi chú cho AI**: Luôn đọc và tuân thủ các nguyên tắc này trước khi đề xuất bất kỳ thay đổi code nào.
