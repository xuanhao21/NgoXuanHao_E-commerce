# Hướng Dẫn Push Project Lên GitHub An Toàn

## 🎯 Mục Tiêu

Giữ nguyên project local để phát triển, nhưng push lên GitHub **KHÔNG** có thông tin nhạy cảm.

## 📋 Quy Trình Push An Toàn (3 Bước Đơn Giản)

### **Bước 1: Backup File Cấu Hình** 🔐

```bash
# Chạy script backup (từ thư mục E-commerce)
scripts\backup-secrets.bat
```

Script này sẽ:
- ✅ Backup `application.properties` → `secrets-backup/`
- ✅ Backup `.env` → `secrets-backup/`
- ✅ Backup `.env.local` → `secrets-backup/`

**Kết quả**: Folder `secrets-backup/` chứa tất cả config thật của bạn

---

### **Bước 2: Khởi Tạo Git và Push** 🚀

```bash
# Khởi tạo git repository
git init

# Add tất cả files (gitignore sẽ tự động loại trừ file nhạy cảm)
git add .

# Commit
git commit -m "Initial commit: E-commerce platform with AI chatbot and ML recommendations"

# Tạo repository trên GitHub rồi add remote
git remote add origin https://github.com/your-username/your-repo-name.git

# Push lên GitHub
git branch -M main
git push -u origin main
```

**Kết quả**: Code đã lên GitHub, KHÔNG có thông tin nhạy cảm

---

### **Bước 3: Restore File Cấu Hình** 🔄

```bash
# Chạy script restore
scripts\restore-secrets.bat
```

Script này sẽ:
- ✅ Restore `application.properties` từ backup
- ✅ Restore `.env` từ backup
- ✅ Restore `.env.local` từ backup

**Kết quả**: Project local của bạn hoạt động bình thường với config thật

---

## 🔒 File .gitignore Đã Bảo Vệ

Các file sau **KHÔNG BAO GIỜ** được push lên GitHub:

### Backend
- ❌ `application.properties` (chứa DB password, API keys)
- ❌ `target/` (build files)
- ❌ `.mvn/` (Maven wrapper)

### Frontend
- ❌ `.env.local` (API URLs)
- ❌ `node_modules/` (dependencies)
- ❌ `.next/` (build cache)

### ML Service
- ❌ `.env` (DB credentials)
- ❌ `venv/` (Python virtual environment)
- ❌ `models/*.pkl` (trained models - quá lớn)

### Root
- ❌ `secrets-backup/` (backup của bạn)
- ❌ `.vscode/` (IDE settings)
- ❌ `.windsurf/` (AI coding assistant cache)

---

## ✅ File ĐƯỢC Push Lên GitHub

### Config Templates (An Toàn)
- ✅ `application.properties.example` - Template không có thông tin thật
- ✅ `.env.example` - Template cho ML service
- ✅ `.gitignore` - Bảo vệ file nhạy cảm

### Documentation
- ✅ `README.md` - Tổng quan project
- ✅ `SETUP.md` - Hướng dẫn cài đặt
- ✅ `CONTRIBUTING.md` - Quy tắc đóng góp
- ✅ Backend/Frontend/ML README.md

### Source Code
- ✅ Tất cả code Java, TypeScript, Python
- ✅ `pom.xml`, `package.json`, `requirements.txt`
- ✅ Database migration scripts

---

## 🔄 Quy Trình Làm Việc Hàng Ngày

### Khi Phát Triển Local
```bash
# Làm việc bình thường
# File config thật vẫn còn trong project
# Chạy backend, frontend, ML service như thường
```

### Khi Muốn Push Code Mới
```bash
# 1. Backup (nếu chưa backup)
scripts\backup-secrets.bat

# 2. Commit và push
git add .
git commit -m "feat: thêm tính năng xyz"
git push

# 3. Restore (nếu cần)
scripts\restore-secrets.bat
```

**Lưu ý**: Bạn chỉ cần backup 1 lần duy nhất. Sau đó chỉ cần git add, commit, push bình thường.

---

## 🆘 Xử Lý Sự Cố

### "Git không ignore file application.properties"

**Nguyên nhân**: File đã được track trước khi có .gitignore

**Giải pháp**:
```bash
# Xóa khỏi git tracking (nhưng giữ file local)
git rm --cached backend/src/main/resources/application.properties
git rm --cached ml_recommendation_service/.env

# Commit
git commit -m "chore: remove sensitive files from git"
git push
```

### "Mất file config sau khi pull code"

**Giải pháp**:
```bash
# Restore từ backup
scripts\restore-secrets.bat

# Hoặc copy từ .example và điền thông tin
cp backend/src/main/resources/application.properties.example backend/src/main/resources/application.properties
# Sau đó edit file và điền thông tin thật
```

### "Người khác clone về không chạy được"

**Đúng rồi!** Đó là mục đích. Họ cần:

1. Clone repo
2. Copy file `.example` thành file thật
3. Điền thông tin của họ (DB, API keys, etc.)
4. Đọc `SETUP.md` để biết cách cài đặt

---

## 📊 Kiểm Tra Trước Khi Push

```bash
# Kiểm tra file nào sẽ được commit
git status

# Kiểm tra nội dung sẽ được commit
git diff --cached

# Đảm bảo KHÔNG thấy:
# ❌ Database passwords
# ❌ API keys
# ❌ Email passwords
# ❌ JWT secrets
```

---

## 🎯 Tóm Tắt

| Thao Tác | Local | GitHub |
|----------|-------|--------|
| **Config Files** | ✅ Có thông tin thật | ❌ Chỉ có .example |
| **Source Code** | ✅ Đầy đủ | ✅ Đầy đủ |
| **Dependencies** | ✅ node_modules, venv | ❌ Không push |
| **Build Files** | ✅ target, .next | ❌ Không push |
| **Secrets Backup** | ✅ Trong secrets-backup/ | ❌ KHÔNG BAO GIỜ push |

---

## 🔐 Bảo Mật Tối Đa

### Những Gì KHÔNG BAO GIỜ Được Commit

1. **Passwords**: Database, email, API keys
2. **Secrets**: JWT secret, encryption keys
3. **Personal Info**: Email addresses, phone numbers
4. **Large Files**: Models (*.pkl), node_modules, venv
5. **Build Artifacts**: target/, .next/, dist/

### Những Gì NÊN Commit

1. **Source Code**: Java, TypeScript, Python files
2. **Config Templates**: *.example files
3. **Documentation**: README, SETUP, CONTRIBUTING
4. **Dependencies List**: pom.xml, package.json, requirements.txt
5. **Git Config**: .gitignore

---

## 🚀 Sẵn Sàng Push!

Sau khi làm theo 3 bước trên:

✅ Project local của bạn: Hoạt động bình thường với config thật  
✅ Project trên GitHub: An toàn, không có thông tin nhạy cảm  
✅ Người khác clone về: Có hướng dẫn đầy đủ để setup  

**Chúc bạn push thành công!** 🎉
