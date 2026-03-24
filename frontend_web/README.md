# Ứng Dụng Web Frontend Thương Mại Điện Tử

Ứng dụng web hiện đại, responsive được xây dựng với Next.js 14 và TypeScript, tích hợp trợ lý mua sắm AI và gợi ý cá nhân hóa.

## 📋 Tổng Quan

Đây là frontend web cho nền tảng thương mại điện tử, cung cấp trải nghiệm mua sắm liền mạch với thiết kế UI/UX hiện đại, tìm kiếm sản phẩm thời gian thực, trợ lý chatbot AI và gợi ý sản phẩm được hỗ trợ bởi ML.

## 🏗️ Kiến Trúc

### Công Nghệ Sử Dụng

- **Framework**: Next.js 14 (App Router)
- **Ngôn Ngữ**: TypeScript
- **Styling**: Tailwind CSS
- **UI Components**: shadcn/ui
- **Icons**: Lucide React
- **Animations**: Framer Motion
- **Quản Lý State**: React Context API
- **HTTP Client**: Fetch API
- **Form Handling**: React Hook Form (dự kiến)

### Cấu Trúc Dự Án

```
frontend_web/ecommerce-frontend/
├── app/                        # Next.js App Router
│   ├── (auth)/                # Routes xác thực
│   │   ├── login/
│   │   └── register/
│   ├── products/              # Trang sản phẩm
│   │   └── [id]/             # Trang chi tiết sản phẩm
│   ├── categories/            # Trang danh mục
│   │   └── [id]/
│   ├── cart/                  # Giỏ hàng
│   ├── checkout/              # Quy trình thanh toán
│   ├── orders/                # Lịch sử đơn hàng
│   ├── featured/              # Trang sản phẩm nổi bật
│   ├── admin/                 # Bảng quản trị admin
│   ├── layout.tsx             # Layout gốc
│   ├── page.tsx               # Trang chủ
│   └── globals.css            # Styles toàn cục
├── components/                # React components
│   ├── ui/                    # shadcn/ui components
│   │   ├── button.tsx
│   │   ├── card.tsx
│   │   ├── input.tsx
│   │   └── ...
│   ├── ProductCard.tsx        # Component thẻ sản phẩm
│   ├── CategoryCard.tsx       # Component thẻ danh mục
│   ├── RecommendedProducts.tsx # Gợi ý ML
│   ├── ChatbotWidget.tsx      # Chatbot AI
│   ├── Navbar.tsx             # Thanh điều hướng
│   └── Footer.tsx             # Footer
├── lib/                       # Thư viện tiện ích
│   ├── api.ts                 # Hàm API client
│   ├── types.ts               # TypeScript types
│   ├── utils.ts               # Hàm tiện ích
│   ├── cart-context.tsx       # Quản lý state giỏ hàng
│   └── wishlist-context.tsx   # Quản lý state wishlist
├── public/                    # Tài nguyên tĩnh
│   ├── images/
│   └── icons/
├── DESIGN_TOKENS.md           # Design system tokens
├── STYLE_GUIDE.md             # Hướng dẫn UI/UX
├── package.json
├── tsconfig.json
├── tailwind.config.js
└── next.config.js
```

## 🚀 Tính Năng

### Tính Năng Mua Sắm Cơ Bản

- **Duyệt Sản Phẩm**
  - Hiển thị dạng lưới/danh sách
  - Lọc theo danh mục
  - Tìm kiếm thời gian thực với tự động hoàn thành
  - Trang chi tiết sản phẩm với hình ảnh
  - Hiển thị giá với chỉ báo giảm giá

- **Giỏ Hàng**
  - Thêm/xóa sản phẩm
  - Cập nhật số lượng
  - Tính toán giá theo thời gian thực
  - Giỏ hàng lưu trữ (localStorage + backend)
  - Badge hiển thị số lượng sản phẩm

- **Danh Sách Yêu Thích**
  - Lưu sản phẩm yêu thích
  - Thêm/xóa nhanh
  - Lưu trữ qua các phiên

- **Xác Thực Người Dùng**
  - Form đăng nhập/đăng ký
  - Quản lý JWT token
  - Routes được bảo vệ
  - Hiển thị hồ sơ người dùng

- **Thanh Toán & Đơn Hàng**
  - Quy trình thanh toán nhiều bước
  - Tóm tắt đơn hàng
  - Lịch sử đơn hàng
  - Theo dõi đơn hàng

### Tính Năng Hỗ Trợ AI

#### 🤖 Chatbot Thông Minh

- **Tính Năng**
  - Widget chat nổi (giao diện đen)
  - Tìm kiếm sản phẩm bằng ngôn ngữ tự nhiên
  - Gợi ý nhận biết danh mục
  - Hỗ trợ tiếng Việt
  - Đề xuất sản phẩm với hình ảnh
  - Thẻ sản phẩm có thể click → chuyển đến trang chi tiết
  - Lưu trữ phiên
  - Lịch sử hội thoại

- **Trải Nghiệm Người Dùng**
  - Cửa sổ chat có thể thu nhỏ
  - Hiệu ứng mượt mà
  - Trạng thái loading
  - Xử lý lỗi với retry
  - Responsive trên mobile

#### 📊 Gợi Ý ML

- **"Dành Cho Bạn" Cá Nhân Hóa** (Đã xóa khỏi trang chủ theo yêu cầu)
  - Dựa trên lịch sử tương tác người dùng
  - Collaborative filtering
  - Cập nhật khi người dùng duyệt

- **Sản Phẩm Nổi Bật**
  - Phát hiện xu hướng được hỗ trợ ML
  - Xếp hạng dựa trên độ phổ biến
  - Trọng số: số lượng mua + đánh giá
  - Cập nhật động

- **Bạn Có Thể Thích**
  - Hiển thị trên trang chi tiết sản phẩm
  - Gợi ý dựa trên người dùng (đã đăng nhập)
  - Dự phòng theo danh mục (khách)
  - Khớp độ tương đồng nội dung

- **Sản Phẩm Tương Tự**
  - Content-based filtering
  - Độ tương đồng TF-IDF
  - Nhận biết danh mục

### Tính Năng UI/UX

- **Thiết Kế Responsive**
  - Tiếp cận mobile-first
  - Tối ưu cho tablet và desktop
  - Tương tác thân thiện với cảm ứng

- **UI Hiện Đại**
  - Thiết kế sạch, tối giản
  - Hiệu ứng mượt mà (Framer Motion)
  - Bảng màu nhất quán
  - Components dễ tiếp cận (shadcn/ui)

- **Hiệu Suất**
  - Next.js App Router cho hiệu suất tối ưu
  - Tối ưu hóa hình ảnh
  - Code splitting
  - Lazy loading

## 📦 Cài Đặt & Thiết Lập

### Yêu Cầu

- Node.js 18+
- npm hoặc yarn
- Backend API chạy tại `http://localhost:8080`
- ML Service chạy tại `http://localhost:8000`

### Các Bước

1. **Điều hướng đến thư mục dự án**

```bash
cd E-commerce/frontend_web/ecommerce-frontend
```

2. **Cài đặt dependencies**

```bash
npm install
# hoặc
yarn install
```

3. **Cấu hình biến môi trường**

Tạo `.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
```

4. **Chạy development server**

```bash
npm run dev
# hoặc
yarn dev
```

5. **Mở trình duyệt**
   Truy cập `http://localhost:3000`

## 🔧 Cấu Hình

### Biến Môi Trường

**`.env.local`**:

```env
# Backend API URL
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1

# Tùy chọn: Analytics
NEXT_PUBLIC_GA_ID=your-google-analytics-id
```

### Cấu Hình API Client

API client được cấu hình trong `lib/api.ts`:

```typescript
const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1";
```

## 📱 Trang & Routes

### Routes Công Khai

- `/` - Trang chủ với sản phẩm nổi bật
- `/products` - Tất cả sản phẩm
- `/products/[id]` - Trang chi tiết sản phẩm
- `/categories` - Tất cả danh mục
- `/categories/[id]` - Sản phẩm theo danh mục
- `/featured` - Sản phẩm nổi bật/xu hướng
- `/login` - Đăng nhập
- `/register` - Đăng ký

### Routes Được Bảo Vệ (Yêu cầu xác thực)

- `/cart` - Giỏ hàng
- `/checkout` - Quy trình thanh toán
- `/orders` - Lịch sử đơn hàng
- `/orders/[id]` - Chi tiết đơn hàng
- `/profile` - Hồ sơ người dùng

### Routes Admin (Yêu cầu vai trò ADMIN)

- `/admin` - Bảng quản trị admin
- `/admin/products` - Quản lý sản phẩm
- `/admin/orders` - Quản lý đơn hàng
- `/admin/users` - Quản lý người dùng

## 🎨 Hệ Thống Thiết Kế

### Design Tokens

Được định nghĩa trong `DESIGN_TOKENS.md`:

- Màu sắc (primary, secondary, accent)
- Typography (fonts, sizes, weights)
- Spacing (margins, paddings)
- Shadows và borders
- Breakpoints

### Hướng Dẫn Style

Chi tiết trong `STYLE_GUIDE.md`:

- Mẫu component
- Hướng dẫn layout
- Sử dụng màu sắc
- Quy tắc typography
- Tiêu chuẩn accessibility

### Cấu Hình Tailwind

Cấu hình tùy chỉnh trong `tailwind.config.js`:

```javascript
module.exports = {
  theme: {
    extend: {
      colors: {
        primary: {...},
        secondary: {...},
      },
      fontFamily: {
        sans: ['Inter', 'sans-serif'],
      },
    },
  },
}
```

## 🧩 Components Chính

### ProductCard

Thẻ sản phẩm có thể tái sử dụng với:

- Hình ảnh sản phẩm
- Tên và danh mục
- Giá (với chỉ báo giảm giá)
- Đánh giá và reviews
- Nút thêm vào giỏ
- Toggle wishlist
- Hiệu ứng hover

### RecommendedProducts

Phần gợi ý được hỗ trợ ML:

- Props: `type`, `userId`, `limit`, `title`
- Types: `for-you`, `trending`, `similar`
- Trạng thái loading
- Xử lý lỗi
- Lưới responsive

### ChatbotWidget

Giao diện chatbot AI:

- Nút nổi (góc dưới bên phải)
- Cửa sổ chat có thể mở rộng
- Lịch sử tin nhắn
- Đề xuất sản phẩm
- Thẻ sản phẩm có thể click
- Quản lý phiên
- Giao diện đen

### Navbar

Điều hướng chính:

- Logo và branding
- Thanh tìm kiếm
- Menu danh mục
- Icon giỏ hàng với badge
- Menu người dùng
- Menu mobile responsive

## 🎯 Kết Quả Đạt Được

### Hiệu Suất Frontend

- **First Contentful Paint**: ~1.5s
- **Time to Interactive**: ~2.5s
- **Largest Contentful Paint**: ~2.0s
- **Cumulative Layout Shift**: < 0.1
- **Bundle Size**: Tối ưu với code splitting
- **Image Loading**: Lazy loading với Next.js Image optimization

### Tính Năng UI/UX Hoàn Thiện

- ✅ **25+ React Components**: Reusable, maintainable components
- ✅ **Responsive Design**: Hoạt động mượt mà trên mobile, tablet, desktop
- ✅ **Modern UI**: Tailwind CSS + shadcn/ui cho giao diện đẹp, nhất quán
- ✅ **Smooth Animations**: Framer Motion cho transitions mượt mà
- ✅ **Real-time Updates**: Cart badge, product availability
- ✅ **Error Handling**: User-friendly error messages
- ✅ **Loading States**: Skeleton loaders và loading indicators

### Chatbot Widget

- **Floating Interface**: Widget nổi ở góc màn hình, không che khuất nội dung
- **Vietnamese Support**: Giao tiếp hoàn toàn bằng tiếng Việt
- **Product Suggestions**: Hiển thị sản phẩm với hình ảnh, giá
- **Clickable Products**: Click vào sản phẩm → chuyển đến trang chi tiết
- **Session Persistence**: Lưu lịch sử chat trong session
- **Responsive**: Hoạt động tốt trên mobile và desktop
- **Dark Theme**: Giao diện đen hiện đại

### ML Recommendations Integration

- **Featured Products**: Hiển thị sản phẩm xu hướng từ ML service
- **You May Also Like**: Gợi ý cá nhân hóa trên product detail page
- **Similar Products**: Content-based recommendations
- **Fallback Logic**: Hiển thị sản phẩm theo category nếu ML service fail
- **Real-time Data**: Cập nhật recommendations khi user tương tác

### Shopping Experience

- **Product Search**: Tìm kiếm nhanh với autocomplete
- **Category Filtering**: Duyệt sản phẩm theo danh mục
- **Cart Management**: Thêm/xóa/cập nhật số lượng real-time
- **Wishlist**: Lưu sản phẩm yêu thích
- **Order Tracking**: Theo dõi trạng thái đơn hàng
- **Checkout Flow**: Quy trình thanh toán rõ ràng, dễ sử dụng

### Code Quality

- **TypeScript**: Type safety cho toàn bộ codebase
- **Component Structure**: Organized, reusable components
- **State Management**: Context API cho global state
- **API Integration**: Clean API client với error handling
- **Responsive Utilities**: Mobile-first approach
- **Accessibility**: Semantic HTML, ARIA labels

## 🔐 Luồng Xác Thực

1. Người dùng đăng nhập qua `/login`
2. Backend trả về JWT token
3. Token được lưu trong localStorage
4. Token được bao gồm trong API requests (Authorization header)
5. Routes được bảo vệ kiểm tra token hợp lệ
6. Tự động chuyển hướng đến login nếu không được phép

## 🛒 Luồng Mua Sắm

1. Duyệt sản phẩm
2. Thêm vào giỏ hàng
3. Xem giỏ hàng
4. Tiến hành thanh toán
5. Nhập thông tin giao hàng
6. Xác nhận đơn hàng
7. Đơn hàng được đặt
8. Xem lịch sử đơn hàng

## 🐛 Vấn Đề & Hạn Chế Đã Biết

### Hạn Chế Hiện Tại

1. **Hiệu Suất**
   - Danh mục sản phẩm lớn có thể làm chậm tải ban đầu
   - Tối ưu hóa hình ảnh cần cải thiện
   - Chưa có server-side caching

2. **Tính Năng**
   - Tích hợp thanh toán là placeholder
   - Chưa có xác minh email
   - Tính năng admin hạn chế
   - Chưa có đánh giá sản phẩm
   - Tìm kiếm có thể nâng cao hơn

3. **Trải Nghiệm Mobile**
   - Một số hiệu ứng có thể lag trên thiết bị cấp thấp
   - Cử chỉ cảm ứng có thể cải thiện
   - Chưa hỗ trợ chế độ offline

4. **Accessibility**
   - Điều hướng bàn phím cần cải thiện
   - Hỗ trợ screen reader chưa hoàn chỉnh
   - Độ tương phản màu có thể tốt hơn ở một số khu vực

5. **Tương Thích Trình Duyệt**
   - Tối ưu cho trình duyệt hiện đại
   - Không hỗ trợ IE11
   - Một số tính năng yêu cầu JavaScript được bật

### Lỗi Đã Biết

- Badge giỏ hàng đôi khi không cập nhật ngay lập tức
- Chatbot có thể hiển thị dữ liệu sản phẩm cũ
- Tự động hoàn thành tìm kiếm có thể chậm với nhiều kết quả
- Hiệu ứng menu mobile đôi khi bị lỗi

## 🚀 Cải Tiến Tương Lai

- [ ] Thêm đánh giá và xếp hạng sản phẩm
- [ ] Triển khai bộ lọc tìm kiếm nâng cao
- [ ] Thêm tính năng so sánh sản phẩm
- [ ] Cải thiện tải hình ảnh (lazy load, blur placeholder)
- [ ] Thêm skeleton loaders cho UX tốt hơn
- [ ] Triển khai infinite scroll cho danh sách sản phẩm
- [ ] Thêm breadcrumb navigation
- [ ] Cải thiện thông báo lỗi

- [ ] Thêm đăng nhập xã hội (Google, Facebook)
- [ ] Triển khai thông báo thời gian thực
- [ ] Thêm zoom sản phẩm khi hover
- [ ] Tạo tính năng chia sẻ wishlist
- [ ] Thêm sản phẩm đã xem gần đây
- [ ] Triển khai framework A/B testing
- [ ] Thêm hỗ trợ đa ngôn ngữ
- [ ] Cải thiện tối ưu SEO

## 🧪 Kiểm Thử

### Kiểm Thử Thủ Công

```bash
npm run dev
```

Sau đó test các tính năng thủ công trong trình duyệt.

### Kiểm Thử Dự Kiến

- [ ] Unit tests (Jest + React Testing Library)
- [ ] Integration tests
- [ ] E2E tests (Playwright/Cypress)
- [ ] Visual regression tests
- [ ] Performance testing

## 🔧 Build & Deployment

### Development Build

```bash
npm run dev
```

### Production Build

```bash
npm run build
npm run start
```

### Static Export (nếu cần)

```bash
npm run build
npm run export
```

### Builds Theo Môi Trường

```bash
# Staging
NEXT_PUBLIC_API_URL=https://staging-api.example.com npm run build

# Production
NEXT_PUBLIC_API_URL=https://api.example.com npm run build
```

## 📊 Chỉ Số Hiệu Suất

### Hiệu Suất Hiện Tại

- First Contentful Paint: ~1.5s
- Time to Interactive: ~2.5s
- Largest Contentful Paint: ~2.0s
- Cumulative Layout Shift: <0.1

### Mục Tiêu Tối Ưu

- FCP < 1.0s
- TTI < 2.0s
- LCP < 1.5s
- CLS < 0.05

## 🔍 Tối Ưu SEO

### Đã Triển Khai

- Meta tags cho tất cả trang
- Open Graph tags
- Semantic HTML
- Tạo sitemap
- Robots.txt

### Dự Kiến

- Structured data (JSON-LD)
- Meta tags động cho từng sản phẩm
- Phần blog/nội dung
- Cải thiện liên kết nội bộ

## 📝 Hướng Dẫn Phát Triển

### Code Style

- Sử dụng TypeScript cho type safety
- Tuân theo best practices của React
- Sử dụng functional components với hooks
- Triển khai error boundaries đúng cách
- Viết tên component có ý nghĩa

### Hướng Dẫn Component

- Giữ components nhỏ và tập trung
- Sử dụng composition thay vì inheritance
- Triển khai prop validation đúng cách
- Thêm trạng thái loading và error
- Làm cho components có thể tái sử dụng

### Quản Lý State

- Sử dụng Context API cho global state
- Giữ local state khi có thể
- Tránh prop drilling
- Sử dụng custom hooks cho logic tái sử dụng

## 🤝 Đóng Góp

### Quy Trình Phát Triển

1. Tạo feature branch
2. Triển khai thay đổi
3. Test kỹ lưỡng
4. Tạo pull request
5. Code review
6. Merge vào main

### Commit Messages

Tuân theo conventional commits:

```
feat: thêm tính năng so sánh sản phẩm
fix: sửa lỗi cập nhật badge giỏ hàng
docs: cập nhật README với tính năng mới
style: format code với prettier
refactor: đơn giản hóa logic product card
```

**Phát triển bởi**: Solo Developer với AI-assisted coding
