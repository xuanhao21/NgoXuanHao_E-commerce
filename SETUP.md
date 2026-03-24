# Hướng Dẫn Cài Đặt E-Commerce Platform

## 📋 Yêu Cầu Hệ Thống

- **Java**: JDK 17 trở lên
- **Node.js**: v18 trở lên
- **Python**: 3.9 trở lên
- **PostgreSQL**: 12.0 trở lên
- **Maven**: 3.6+
- **npm/yarn**: Phiên bản mới nhất

## 🚀 Hướng Dẫn Cài Đặt Chi Tiết

### 1. Clone Repository

```bash
git clone https://github.com/your-username/E-commerce.git
cd E-commerce
```

### 2. Thiết Lập Database

```bash
# Tạo database PostgreSQL
createdb ecommerce_db

# Hoặc sử dụng psql
psql -U postgres
CREATE DATABASE ecommerce_db;
\q
```

### 3. Cấu Hình Backend

```bash
cd backend

# Copy file cấu hình mẫu
cp src/main/resources/application.properties.example src/main/resources/application.properties

# Chỉnh sửa application.properties với thông tin của bạn:
# - Database credentials
# - JWT secret key
# - Gemini API key
# - Email configuration (nếu cần)

# Build và chạy
mvn clean install
mvn spring-boot:run
```

Backend sẽ chạy tại: `http://localhost:8080`

### 4. Cấu Hình ML Service

```bash
cd ml_recommendation_service

# Tạo virtual environment
python -m venv venv

# Kích hoạt virtual environment
# Windows:
venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

# Cài đặt dependencies
pip install -r requirements.txt

# Copy file cấu hình mẫu
cp .env.example .env

# Chỉnh sửa .env với database URL của bạn

# Chạy service
python -m uvicorn app.main:app --reload --port 5000
```

ML Service sẽ chạy tại: `http://localhost:5000`

### 5. Cấu Hình Frontend

```bash
cd frontend_web/ecommerce-frontend

# Cài đặt dependencies
npm install

# Tạo file .env.local
echo "NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1" > .env.local

# Chạy development server
npm run dev
```

Frontend sẽ chạy tại: `http://localhost:3000`

## 🔑 Cấu Hình API Keys

### Google Gemini API Key

1. Truy cập: https://makersuite.google.com/app/apikey
2. Tạo API key mới
3. Copy key vào `backend/src/main/resources/application.properties`:
   ```
   gemini.api.key=your-api-key-here
   ```

### Email Configuration (Optional)

Nếu muốn sử dụng tính năng email:

1. Tạo App Password cho Gmail: https://myaccount.google.com/apppasswords
2. Cập nhật trong `application.properties`:
   ```
   spring.mail.username=your-email@gmail.com
   spring.mail.password=your-app-password
   ```

## 🧪 Kiểm Tra Cài Đặt

### 1. Kiểm tra Backend
```bash
curl http://localhost:8080/api/v1/categories
```

### 2. Kiểm tra ML Service
```bash
curl http://localhost:5000/api/ml/health
```

### 3. Kiểm tra Frontend
Mở trình duyệt: `http://localhost:3000`

## 📊 Import Dữ Liệu Mẫu (Optional)

```bash
cd backend
# Import database schema và sample data
psql -U postgres -d ecommerce_db -f database_migration.sql
```

## 🔧 Xử Lý Sự Cố

### Backend không kết nối được database
- Kiểm tra PostgreSQL đang chạy
- Xác minh thông tin đăng nhập trong `application.properties`
- Đảm bảo database `ecommerce_db` đã được tạo

### ML Service lỗi "Model not trained"
```bash
# Train model lần đầu
curl -X POST http://localhost:5000/api/ml/train
```

### Frontend không gọi được API
- Kiểm tra `NEXT_PUBLIC_API_URL` trong `.env.local`
- Đảm bảo backend đang chạy tại port 8080
- Kiểm tra CORS configuration trong backend

### Port đã được sử dụng
```bash
# Windows - Kill process trên port
netstat -ano | findstr :8080
taskkill /PID <process_id> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

## 🚀 Chạy Toàn Bộ Hệ Thống

Mở 3 terminal riêng biệt:

**Terminal 1 - Backend:**
```bash
cd backend
mvn spring-boot:run
```

**Terminal 2 - ML Service:**
```bash
cd ml_recommendation_service
venv\Scripts\activate  # Windows
python -m uvicorn app.main:app --reload --port 5000
```

**Terminal 3 - Frontend:**
```bash
cd frontend_web/ecommerce-frontend
npm run dev
```

## 📝 Lưu Ý Quan Trọng

1. **Không commit file có thông tin nhạy cảm**:
   - `application.properties` (backend)
   - `.env` (ML service)
   - `.env.local` (frontend)

2. **Sử dụng file .example**:
   - Luôn có file `.example` để người khác biết cần cấu hình gì
   - Không bao giờ commit API keys hoặc passwords

3. **Database Migration**:
   - Flyway sẽ tự động migrate schema khi chạy backend lần đầu
   - Nếu có lỗi, set `spring.flyway.enabled=false` tạm thời

4. **ML Model Training**:
   - Cần ít nhất 100 user interactions để model hoạt động tốt
   - Train model sau khi import sample data

## 🎯 Tài Khoản Test

Sau khi import sample data, bạn có thể sử dụng:

**Admin:**
- Username: `admin`
- Password: `admin123`

**User:**
- Username: `user`
- Password: `user123`

## 📚 Tài Liệu Bổ Sung

- [Backend README](backend/README.md)
- [Frontend README](frontend_web/README.md)
- [ML Service README](ml_recommendation_service/README.md)
- [Root README](README.md)

## 💡 Tips

- Sử dụng Postman/Thunder Client để test API
- Xem logs để debug issues
- Đọc README của từng service để hiểu rõ hơn
- Join Discord/Slack để được hỗ trợ (nếu có)

---

**Chúc bạn cài đặt thành công!** 🎉
