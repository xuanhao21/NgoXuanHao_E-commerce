# Hướng Dẫn Đóng Góp

Cảm ơn bạn quan tâm đến dự án E-Commerce Platform!

## 🔒 Lưu Ý Bảo Mật

**QUAN TRỌNG**: Không bao giờ commit các file chứa thông tin nhạy cảm:

- ❌ `backend/src/main/resources/application.properties`
- ❌ `ml_recommendation_service/.env`
- ❌ `frontend_web/ecommerce-frontend/.env.local`
- ❌ API keys, passwords, database credentials

**Luôn sử dụng file .example**:
- ✅ `application.properties.example`
- ✅ `.env.example`

## 📝 Quy Trình Đóng Góp

### 1. Fork Repository
```bash
# Fork repo về GitHub account của bạn
# Clone về máy local
git clone https://github.com/your-username/E-commerce.git
cd E-commerce
```

### 2. Tạo Branch Mới
```bash
git checkout -b feature/ten-tinh-nang
# hoặc
git checkout -b fix/ten-bug
```

### 3. Thực Hiện Thay Đổi

- Viết code clean, dễ đọc
- Follow coding conventions của project
- Thêm comments khi cần thiết
- Test kỹ trước khi commit

### 4. Commit Changes
```bash
git add .
git commit -m "feat: thêm tính năng xyz"
```

**Commit Message Format**:
- `feat:` - Tính năng mới
- `fix:` - Sửa bug
- `docs:` - Cập nhật documentation
- `style:` - Format code, không thay đổi logic
- `refactor:` - Refactor code
- `test:` - Thêm tests
- `chore:` - Cập nhật build, dependencies

### 5. Push và Tạo Pull Request
```bash
git push origin feature/ten-tinh-nang
```

Sau đó tạo Pull Request trên GitHub.

## 🧪 Testing

Trước khi submit PR, đảm bảo:

- [ ] Backend build thành công: `mvn clean install`
- [ ] Frontend build thành công: `npm run build`
- [ ] ML service chạy không lỗi
- [ ] Test các tính năng đã thay đổi
- [ ] Không có lỗi console/logs

## 📋 Code Style

### Backend (Java)
- Follow Java naming conventions
- Sử dụng Lombok để giảm boilerplate
- Thêm JavaDoc cho public methods
- Xử lý exceptions đúng cách

### Frontend (TypeScript)
- Sử dụng TypeScript strict mode
- Component names: PascalCase
- Function names: camelCase
- Sử dụng functional components với hooks

### ML Service (Python)
- Follow PEP 8 style guide
- Sử dụng type hints
- Thêm docstrings cho functions
- Keep functions small và focused

## 🐛 Báo Lỗi

Khi báo bug, vui lòng cung cấp:

1. **Mô tả bug**: Mô tả ngắn gọn vấn đề
2. **Các bước tái hiện**: 
   - Bước 1...
   - Bước 2...
3. **Kết quả mong đợi**: Điều gì nên xảy ra
4. **Kết quả thực tế**: Điều gì đã xảy ra
5. **Screenshots**: Nếu có
6. **Môi trường**:
   - OS: Windows/Mac/Linux
   - Browser: Chrome/Firefox/Safari
   - Phiên bản: ...

## 💡 Đề Xuất Tính Năng

Khi đề xuất tính năng mới:

1. **Mô tả tính năng**: Giải thích tính năng
2. **Use case**: Tại sao cần tính năng này?
3. **Giải pháp đề xuất**: Cách implement (nếu có ý tưởng)
4. **Alternatives**: Các phương án khác đã xem xét

## 🔍 Code Review

PR của bạn sẽ được review dựa trên:

- ✅ Code quality và readability
- ✅ Performance
- ✅ Security
- ✅ Test coverage
- ✅ Documentation
- ✅ Không có breaking changes

## 📚 Resources

- [Backend README](backend/README.md)
- [Frontend README](frontend_web/README.md)
- [ML Service README](ml_recommendation_service/README.md)
- [Setup Guide](SETUP.md)

## 🤝 Community

- Tôn trọng mọi người
- Giúp đỡ người mới
- Constructive feedback
- Be patient và friendly

---

**Cảm ơn bạn đã đóng góp!** 🙏
