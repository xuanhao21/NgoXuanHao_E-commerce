package com.ecommerce.backend.config;

import com.ecommerce.backend.entity.Category;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.repository.CategoryRepository;
import com.ecommerce.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            initializeData();
        }
    }
    
    private void initializeData() {
        // Tạo categories với số lượng sản phẩm chính xác
        Category phones = createCategory("Phones", "Điện thoại và phụ kiện", "📱", 25);
        Category headphones = createCategory("Headphones", "Tai nghe và âm thanh", "🎧", 25);
        Category watches = createCategory("Watches", "Đồng hồ thông minh", "⌚", 25);
        Category cameras = createCategory("Cameras", "Camera và thiết bị quay", "📷", 25);
        Category laptops = createCategory("Laptops", "Máy tính xách tay", "💻", 25);
        Category speakers = createCategory("Speakers", "Loa và âm thanh", "🔊", 25);
        
        // PHONES - 25 products
        createProduct("iPhone 15 Pro Max", "Latest flagship smartphone with A17 Pro chip", 1299.00, 1199.00, 4.8, 245, "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop", 50, phones, true);
        createProduct("Samsung Galaxy S24 Ultra", "Premium Android phone with S Pen", 1299.00, 1199.00, 4.7, 198, "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400&h=400&fit=crop", 45, phones, true);
        createProduct("Google Pixel 8 Pro", "Best camera phone with AI features", 999.00, 899.00, 4.6, 156, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400&h=400&fit=crop", 60, phones, false);
        createProduct("OnePlus 12", "Fast charging flagship killer", 899.00, 799.00, 4.5, 134, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop", 70, phones, false);
        createProduct("Xiaomi 14 Pro", "Leica camera system phone", 899.00, 799.00, 4.6, 167, "https://images.unsplash.com/photo-1585060544812-6b45742d762f?w=400&h=400&fit=crop", 55, phones, true);
        createProduct("iPhone 14 Plus", "Large screen iPhone with great battery", 899.00, 799.00, 4.7, 189, "https://images.unsplash.com/photo-1556656793-08538906a9f8?w=400&h=400&fit=crop", 80, phones, false);
        createProduct("Samsung Galaxy Z Fold 5", "Foldable phone innovation", 1799.00, 1699.00, 4.5, 98, "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=400&h=400&fit=crop", 30, phones, true);
        createProduct("Oppo Find X6 Pro", "Hasselblad camera phone", 999.00, 899.00, 4.4, 87, "https://images.unsplash.com/photo-1574944985070-8f3ebc6b79d2?w=400&h=400&fit=crop", 40, phones, false);
        createProduct("Vivo X100 Pro", "Zeiss optics flagship", 899.00, 849.00, 4.5, 112, "https://images.unsplash.com/photo-1567581935884-3349723552ca?w=400&h=400&fit=crop", 50, phones, false);
        createProduct("Realme GT 5 Pro", "Gaming phone powerhouse", 799.00, 699.00, 4.3, 145, "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=400&h=400&fit=crop", 65, phones, false);
        createProduct("Motorola Edge 40 Pro", "Clean Android experience", 799.00, 699.00, 4.4, 76, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400&h=400&fit=crop", 45, phones, false);
        createProduct("Nothing Phone 2", "Unique glyph interface", 699.00, 649.00, 4.5, 134, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop", 55, phones, false);
        createProduct("Asus ROG Phone 7", "Ultimate gaming phone", 999.00, 899.00, 4.6, 89, "https://images.unsplash.com/photo-1585060544812-6b45742d762f?w=400&h=400&fit=crop", 35, phones, false);
        createProduct("Sony Xperia 1 V", "Professional photography phone", 1199.00, 1099.00, 4.5, 67, "https://images.unsplash.com/photo-1556656793-08538906a9f8?w=400&h=400&fit=crop", 25, phones, false);
        createProduct("Honor Magic 6 Pro", "AI-powered flagship", 899.00, 849.00, 4.4, 98, "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=400&h=400&fit=crop", 50, phones, false);
        createProduct("iPhone SE 2024", "Compact powerful iPhone", 549.00, 499.00, 4.6, 234, "https://images.unsplash.com/photo-1574944985070-8f3ebc6b79d2?w=400&h=400&fit=crop", 90, phones, false);
        createProduct("Samsung Galaxy A54", "Mid-range excellence", 449.00, 399.00, 4.5, 312, "https://images.unsplash.com/photo-1567581935884-3349723552ca?w=400&h=400&fit=crop", 100, phones, false);
        createProduct("Google Pixel 7a", "Budget flagship camera", 499.00, 449.00, 4.6, 267, "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=400&h=400&fit=crop", 85, phones, false);
        createProduct("OnePlus Nord 3", "Fast mid-ranger", 449.00, 399.00, 4.4, 189, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=400&h=400&fit=crop", 75, phones, false);
        createProduct("Xiaomi Redmi Note 13 Pro", "Value champion", 349.00, 299.00, 4.5, 456, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop", 120, phones, false);
        createProduct("Realme 11 Pro+", "Curved display beauty", 399.00, 349.00, 4.3, 178, "https://images.unsplash.com/photo-1585060544812-6b45742d762f?w=400&h=400&fit=crop", 95, phones, false);
        createProduct("Motorola Moto G84", "Smooth 120Hz display", 349.00, 299.00, 4.4, 234, "https://images.unsplash.com/photo-1556656793-08538906a9f8?w=400&h=400&fit=crop", 110, phones, false);
        createProduct("Nokia G60", "Sustainable phone", 349.00, 299.00, 4.2, 145, "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=400&h=400&fit=crop", 70, phones, false);
        createProduct("TCL 40 XE", "Budget friendly", 249.00, 199.00, 4.0, 267, "https://images.unsplash.com/photo-1574944985070-8f3ebc6b79d2?w=400&h=400&fit=crop", 130, phones, false);
        createProduct("Infinix Note 30", "Large battery phone", 249.00, 229.00, 4.1, 198, "https://images.unsplash.com/photo-1567581935884-3349723552ca?w=400&h=400&fit=crop", 105, phones, false);
        
        // HEADPHONES - 25 products
        createProduct("Sony WH-1000XM5", "Industry-leading noise cancellation", 399.00, 349.00, 4.8, 567, "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400&h=400&fit=crop", 60, headphones, true);
        createProduct("Bose QuietComfort Ultra", "Premium comfort headphones", 429.00, 399.00, 4.7, 445, "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=400&h=400&fit=crop", 50, headphones, true);
        createProduct("Apple AirPods Max", "Spatial audio excellence", 599.00, 549.00, 4.6, 389, "https://images.unsplash.com/photo-1606841837239-c5a1a4a07af7?w=400&h=400&fit=crop", 40, headphones, true);
        createProduct("Sennheiser Momentum 4", "Audiophile wireless", 379.00, 329.00, 4.7, 234, "https://images.unsplash.com/photo-1545127398-14699f92334b?w=400&h=400&fit=crop", 55, headphones, false);
        createProduct("Bowers & Wilkins PX8", "Luxury sound", 699.00, 649.00, 4.8, 156, "https://images.unsplash.com/photo-1528148343865-51218c4a13e6?w=400&h=400&fit=crop", 30, headphones, false);
        createProduct("Beats Studio Pro", "Stylish bass headphones", 349.00, 299.00, 4.5, 478, "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400&h=400&fit=crop", 70, headphones, false);
        createProduct("JBL Tour One M2", "Smart ANC headphones", 299.00, 249.00, 4.4, 312, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop", 65, headphones, false);
        createProduct("Anker Soundcore Space Q45", "Budget ANC champion", 149.00, 129.00, 4.6, 789, "https://images.unsplash.com/photo-1487215078519-e21cc028cb29?w=400&h=400&fit=crop", 100, headphones, false);
        createProduct("Audio-Technica ATH-M50xBT2", "Studio monitor wireless", 199.00, 179.00, 4.7, 445, "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400&h=400&fit=crop", 80, headphones, false);
        createProduct("Jabra Elite 85h", "Business travel headphones", 249.00, 199.00, 4.5, 267, "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=400&h=400&fit=crop", 45, headphones, false);
        createProduct("AKG N700NC M2", "Reference sound", 299.00, 249.00, 4.4, 198, "https://images.unsplash.com/photo-1606841837239-c5a1a4a07af7?w=400&h=400&fit=crop", 50, headphones, false);
        createProduct("Shure AONIC 50", "Professional audio", 399.00, 349.00, 4.6, 145, "https://images.unsplash.com/photo-1545127398-14699f92334b?w=400&h=400&fit=crop", 35, headphones, false);
        createProduct("Bang & Olufsen Beoplay H95", "Ultimate luxury", 899.00, 799.00, 4.8, 89, "https://images.unsplash.com/photo-1528148343865-51218c4a13e6?w=400&h=400&fit=crop", 20, headphones, false);
        createProduct("Master & Dynamic MW75", "Premium materials", 599.00, 549.00, 4.7, 112, "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400&h=400&fit=crop", 25, headphones, false);
        createProduct("Focal Bathys", "Hi-Fi wireless", 699.00, 649.00, 4.8, 78, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop", 30, headphones, false);
        createProduct("Sony WH-CH720N", "Affordable ANC", 149.00, 129.00, 4.5, 534, "https://images.unsplash.com/photo-1487215078519-e21cc028cb29?w=400&h=400&fit=crop", 90, headphones, false);
        createProduct("Edifier W820NB Plus", "Budget friendly", 79.00, 69.00, 4.3, 678, "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400&h=400&fit=crop", 120, headphones, false);
        createProduct("Skullcandy Crusher ANC 2", "Bass lovers", 229.00, 199.00, 4.4, 389, "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=400&h=400&fit=crop", 60, headphones, false);
        createProduct("1MORE SonoFlow", "Hi-Res certified", 99.00, 89.00, 4.5, 456, "https://images.unsplash.com/photo-1606841837239-c5a1a4a07af7?w=400&h=400&fit=crop", 95, headphones, false);
        createProduct("Soundcore Life Q30", "Value ANC", 99.00, 79.00, 4.6, 892, "https://images.unsplash.com/photo-1545127398-14699f92334b?w=400&h=400&fit=crop", 110, headphones, false);
        createProduct("Tribit QuietPlus 78", "Budget noise cancelling", 59.00, 49.00, 4.2, 567, "https://images.unsplash.com/photo-1528148343865-51218c4a13e6?w=400&h=400&fit=crop", 130, headphones, false);
        createProduct("TaoTronics SoundSurge 90", "Long battery life", 69.00, 59.00, 4.3, 445, "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400&h=400&fit=crop", 100, headphones, false);
        createProduct("Mpow H21", "Hybrid ANC", 89.00, 79.00, 4.1, 389, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop", 85, headphones, false);
        createProduct("Cowin E7", "Entry level ANC", 69.00, 49.00, 4.0, 678, "https://images.unsplash.com/photo-1487215078519-e21cc028cb29?w=400&h=400&fit=crop", 140, headphones, false);
        createProduct("Monoprice BT-600ANC", "Best value", 99.00, 89.00, 4.4, 312, "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400&h=400&fit=crop", 75, headphones, false);
        
        // WATCHES - 25 products
        createProduct("Apple Watch Series 9", "Most advanced smartwatch", 449.00, 399.00, 4.8, 1234, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop", 70, watches, true);
        createProduct("Samsung Galaxy Watch 6", "Premium Android watch", 349.00, 299.00, 4.7, 890, "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=400&h=400&fit=crop", 65, watches, true);
        createProduct("Garmin Fenix 7", "Ultimate outdoor watch", 699.00, 649.00, 4.9, 567, "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=400&h=400&fit=crop", 40, watches, true);
        createProduct("Fitbit Sense 2", "Health focused smartwatch", 299.00, 249.00, 4.5, 678, "https://images.unsplash.com/photo-1434494878577-86c23bcb06b9?w=400&h=400&fit=crop", 80, watches, false);
        createProduct("Amazfit GTR 4", "Long battery smartwatch", 199.00, 179.00, 4.6, 789, "https://images.unsplash.com/photo-1524805444758-089113d48a6d?w=400&h=400&fit=crop", 90, watches, false);
        createProduct("Huawei Watch GT 4", "Elegant design watch", 249.00, 229.00, 4.5, 445, "https://images.unsplash.com/photo-1533139502658-0198f920d8e8?w=400&h=400&fit=crop", 75, watches, false);
        createProduct("TicWatch Pro 5", "Dual display innovation", 349.00, 299.00, 4.4, 312, "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?w=400&h=400&fit=crop", 50, watches, false);
        createProduct("Polar Vantage V3", "Training powerhouse", 599.00, 549.00, 4.7, 234, "https://images.unsplash.com/photo-1509048191080-d2984bad6ae5?w=400&h=400&fit=crop", 35, watches, false);
        createProduct("Suunto 9 Peak Pro", "Adventure ready", 569.00, 519.00, 4.6, 198, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop", 30, watches, false);
        createProduct("Coros Apex 2 Pro", "Ultra endurance", 499.00, 449.00, 4.8, 167, "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=400&h=400&fit=crop", 45, watches, false);
        createProduct("Withings ScanWatch", "Medical grade health", 299.00, 279.00, 4.5, 289, "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=400&h=400&fit=crop", 55, watches, false);
        createProduct("Fossil Gen 6", "Classic smartwatch", 299.00, 249.00, 4.3, 445, "https://images.unsplash.com/photo-1434494878577-86c23bcb06b9?w=400&h=400&fit=crop", 60, watches, false);
        createProduct("Skagen Falster Gen 6", "Minimalist design", 295.00, 245.00, 4.4, 312, "https://images.unsplash.com/photo-1524805444758-089113d48a6d?w=400&h=400&fit=crop", 50, watches, false);
        createProduct("Casio G-Shock GBD-H2000", "Rugged smartwatch", 399.00, 349.00, 4.6, 234, "https://images.unsplash.com/photo-1533139502658-0198f920d8e8?w=400&h=400&fit=crop", 40, watches, false);
        createProduct("Xiaomi Watch S2", "Affordable premium", 199.00, 179.00, 4.5, 567, "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?w=400&h=400&fit=crop", 85, watches, false);
        createProduct("Oppo Watch 3 Pro", "Fast charging watch", 299.00, 269.00, 4.4, 389, "https://images.unsplash.com/photo-1509048191080-d2984bad6ae5?w=400&h=400&fit=crop", 55, watches, false);
        createProduct("OnePlus Watch 2", "Dual engine performance", 299.00, 279.00, 4.5, 312, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop", 60, watches, false);
        createProduct("Realme Watch S2", "Budget smartwatch", 99.00, 89.00, 4.2, 678, "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=400&h=400&fit=crop", 110, watches, false);
        createProduct("Noise ColorFit Ultra 2", "Feature packed", 79.00, 69.00, 4.1, 890, "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=400&h=400&fit=crop", 130, watches, false);
        createProduct("boAt Wave Call 2", "Calling watch", 59.00, 49.00, 4.0, 1234, "https://images.unsplash.com/photo-1434494878577-86c23bcb06b9?w=400&h=400&fit=crop", 150, watches, false);
        createProduct("Fire-Boltt Phoenix Ultra", "Large display", 69.00, 59.00, 3.9, 789, "https://images.unsplash.com/photo-1524805444758-089113d48a6d?w=400&h=400&fit=crop", 140, watches, false);
        createProduct("Amazfit Bip 5", "Ultra light", 89.00, 79.00, 4.3, 567, "https://images.unsplash.com/photo-1533139502658-0198f920d8e8?w=400&h=400&fit=crop", 120, watches, false);
        createProduct("Xiaomi Mi Band 8", "Best fitness tracker", 59.00, 49.00, 4.5, 1567, "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?w=400&h=400&fit=crop", 160, watches, false);
        createProduct("Fitbit Charge 6", "Advanced fitness band", 159.00, 139.00, 4.6, 890, "https://images.unsplash.com/photo-1509048191080-d2984bad6ae5?w=400&h=400&fit=crop", 95, watches, false);
        createProduct("Garmin Venu 3", "AMOLED fitness watch", 449.00, 399.00, 4.7, 445, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop", 50, watches, false);
        
        // CAMERAS - 25 products
        createProduct("Sony A7 IV", "Hybrid full-frame camera", 2499.00, 2399.00, 4.9, 567, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 30, cameras, true);
        createProduct("Canon EOS R6 Mark II", "Professional mirrorless", 2499.00, 2399.00, 4.8, 445, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 25, cameras, true);
        createProduct("Nikon Z8", "8K video powerhouse", 3999.00, 3899.00, 4.9, 312, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 20, cameras, true);
        createProduct("Fujifilm X-T5", "Retro design excellence", 1699.00, 1599.00, 4.7, 389, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 35, cameras, false);
        createProduct("Panasonic Lumix S5 II", "Hybrid shooter", 1999.00, 1899.00, 4.6, 267, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 30, cameras, false);
        createProduct("OM System OM-1", "Compact pro camera", 2199.00, 1999.00, 4.7, 198, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 25, cameras, false);
        createProduct("Canon EOS R7", "APS-C flagship", 1499.00, 1399.00, 4.6, 312, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 40, cameras, false);
        createProduct("Sony ZV-E1", "Vlogging camera", 2199.00, 2099.00, 4.8, 445, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 30, cameras, false);
        createProduct("Nikon Z fc", "Retro APS-C", 959.00, 899.00, 4.5, 534, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 45, cameras, false);
        createProduct("Fujifilm X-S20", "Compact hybrid", 1299.00, 1199.00, 4.6, 389, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 35, cameras, false);
        createProduct("Canon EOS R50", "Entry mirrorless", 679.00, 629.00, 4.5, 678, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 60, cameras, false);
        createProduct("Sony A6700", "Advanced APS-C", 1399.00, 1299.00, 4.7, 312, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 40, cameras, false);
        createProduct("Nikon Z30", "Vlogging starter", 709.00, 659.00, 4.4, 445, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 50, cameras, false);
        createProduct("Panasonic Lumix GH6", "5.7K video camera", 2199.00, 1999.00, 4.8, 234, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 20, cameras, false);
        createProduct("Ricoh GR IIIx", "Street photography", 999.00, 949.00, 4.7, 289, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 30, cameras, false);
        createProduct("DJI Osmo Action 4", "Action camera", 399.00, 379.00, 4.6, 789, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 70, cameras, false);
        createProduct("GoPro Hero 12 Black", "Adventure camera", 399.00, 349.00, 4.7, 1234, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 80, cameras, false);
        createProduct("Insta360 X3", "360 camera", 449.00, 399.00, 4.5, 567, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 50, cameras, false);
        createProduct("Canon PowerShot G7 X III", "Vlogging compact", 749.00, 699.00, 4.4, 678, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 45, cameras, false);
        createProduct("Sony RX100 VII", "Premium compact", 1298.00, 1198.00, 4.7, 445, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 25, cameras, false);
        createProduct("Fujifilm X100V", "Hybrid viewfinder", 1399.00, 1299.00, 4.8, 890, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 20, cameras, false);
        createProduct("Polaroid Now+", "Instant camera", 149.00, 129.00, 4.3, 567, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 90, cameras, false);
        createProduct("Fujifilm Instax Mini 12", "Fun instant camera", 79.00, 69.00, 4.5, 1234, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=400&h=400&fit=crop", 120, cameras, false);
        createProduct("Kodak Printomatic", "Digital instant", 69.00, 59.00, 4.1, 789, "https://images.unsplash.com/photo-1495121553079-4c61bcce1894?w=400&h=400&fit=crop", 100, cameras, false);
        createProduct("Leica Q3", "Luxury compact", 6295.00, 5995.00, 4.9, 145, "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=400&h=400&fit=crop", 10, cameras, false);
        
        // LAPTOPS - 25 products
        createProduct("MacBook Pro 16 M3 Max", "Ultimate creative laptop", 3699.00, 3499.00, 4.9, 678, "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop", 25, laptops, true);
        createProduct("Dell XPS 15 9530", "Premium Windows laptop", 1899.00, 1799.00, 4.7, 567, "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop", 30, laptops, true);
        createProduct("Lenovo ThinkPad X1 Carbon", "Business ultrabook", 1799.00, 1699.00, 4.8, 445, "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400&h=400&fit=crop", 35, laptops, true);
        createProduct("HP Spectre x360 14", "Convertible premium", 1499.00, 1399.00, 4.6, 389, "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=400&h=400&fit=crop", 40, laptops, false);
        createProduct("Asus ROG Zephyrus G14", "Compact gaming laptop", 1649.00, 1549.00, 4.7, 789, "https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=400&h=400&fit=crop", 30, laptops, false);
        createProduct("Microsoft Surface Laptop 5", "Elegant productivity", 1299.00, 1199.00, 4.5, 312, "https://images.unsplash.com/photo-1484788984921-03950022c9ef?w=400&h=400&fit=crop", 45, laptops, false);
        createProduct("Razer Blade 15", "Gaming powerhouse", 2499.00, 2299.00, 4.6, 445, "https://images.unsplash.com/photo-1593642632823-8f785ba67e45?w=400&h=400&fit=crop", 20, laptops, false);
        createProduct("LG Gram 17", "Ultra lightweight", 1699.00, 1599.00, 4.5, 267, "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop", 25, laptops, false);
        createProduct("Acer Swift 3", "Value ultrabook", 699.00, 649.00, 4.4, 678, "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop", 60, laptops, false);
        createProduct("MSI Creator Z16", "Content creation", 1999.00, 1899.00, 4.6, 234, "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400&h=400&fit=crop", 20, laptops, false);
        createProduct("Gigabyte Aero 16", "Creator laptop", 2199.00, 1999.00, 4.5, 198, "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=400&h=400&fit=crop", 18, laptops, false);
        createProduct("Framework Laptop 13", "Modular repairable", 1049.00, 999.00, 4.7, 312, "https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=400&h=400&fit=crop", 35, laptops, false);
        createProduct("Samsung Galaxy Book 3 Pro", "AMOLED display laptop", 1449.00, 1349.00, 4.5, 289, "https://images.unsplash.com/photo-1484788984921-03950022c9ef?w=400&h=400&fit=crop", 30, laptops, false);
        createProduct("Asus Zenbook 14 OLED", "Compact OLED laptop", 899.00, 849.00, 4.6, 445, "https://images.unsplash.com/photo-1593642632823-8f785ba67e45?w=400&h=400&fit=crop", 50, laptops, false);
        createProduct("Lenovo Yoga 9i", "Premium 2-in-1", 1399.00, 1299.00, 4.5, 312, "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop", 25, laptops, false);
        createProduct("HP Envy x360 15", "Versatile convertible", 999.00, 899.00, 4.4, 534, "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop", 40, laptops, false);
        createProduct("Acer Predator Helios 300", "Gaming value", 1299.00, 1199.00, 4.5, 678, "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400&h=400&fit=crop", 30, laptops, false);
        createProduct("Dell Inspiron 15", "Everyday laptop", 649.00, 599.00, 4.3, 890, "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=400&h=400&fit=crop", 70, laptops, false);
        createProduct("Lenovo IdeaPad 5 Pro", "Productivity laptop", 799.00, 749.00, 4.4, 567, "https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=400&h=400&fit=crop", 55, laptops, false);
        createProduct("HP Pavilion 15", "Budget friendly", 549.00, 499.00, 4.2, 1234, "https://images.unsplash.com/photo-1484788984921-03950022c9ef?w=400&h=400&fit=crop", 80, laptops, false);
        createProduct("Asus VivoBook 15", "Entry level laptop", 449.00, 399.00, 4.1, 789, "https://images.unsplash.com/photo-1593642632823-8f785ba67e45?w=400&h=400&fit=crop", 90, laptops, false);
        createProduct("Acer Aspire 5", "Student laptop", 499.00, 449.00, 4.2, 1567, "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop", 100, laptops, false);
        createProduct("Lenovo Chromebook Duet", "Portable Chrome OS", 299.00, 279.00, 4.3, 678, "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop", 75, laptops, false);
        createProduct("HP Chromebook x360", "Convertible Chromebook", 399.00, 349.00, 4.4, 445, "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=400&h=400&fit=crop", 65, laptops, false);
        createProduct("Acer Chromebook Spin 714", "Premium Chromebook", 729.00, 679.00, 4.5, 312, "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=400&h=400&fit=crop", 40, laptops, false);
        
        // SPEAKERS - 25 products
        createProduct("Sonos Era 300", "Spatial audio speaker", 499.00, 449.00, 4.7, 445, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 40, speakers, true);
        createProduct("Bose SoundLink Revolve+", "Portable 360 sound", 329.00, 299.00, 4.6, 678, "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=400&h=400&fit=crop", 50, speakers, true);
        createProduct("JBL Charge 5", "Waterproof powerbank speaker", 179.00, 159.00, 4.7, 1234, "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=400&h=400&fit=crop", 80, speakers, true);
        createProduct("Ultimate Ears Megaboom 3", "Party speaker", 199.00, 179.00, 4.6, 890, "https://images.unsplash.com/photo-1558584673-c834fb1cc3ca?w=400&h=400&fit=crop", 70, speakers, false);
        createProduct("Sony SRS-XB43", "Extra bass speaker", 249.00, 219.00, 4.5, 567, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 55, speakers, false);
        createProduct("Marshall Emberton II", "Vintage design speaker", 169.00, 149.00, 4.7, 445, "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=400&h=400&fit=crop", 60, speakers, false);
        createProduct("Bang & Olufsen Beosound A1", "Luxury portable", 299.00, 279.00, 4.8, 234, "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=400&h=400&fit=crop", 35, speakers, false);
        createProduct("Harman Kardon Onyx Studio 8", "Designer speaker", 479.00, 429.00, 4.6, 312, "https://images.unsplash.com/photo-1558584673-c834fb1cc3ca?w=400&h=400&fit=crop", 30, speakers, false);
        createProduct("Anker Soundcore Motion+", "Hi-Res portable", 99.00, 89.00, 4.6, 789, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 90, speakers, false);
        createProduct("Tribit StormBox Blast", "Loud outdoor speaker", 199.00, 179.00, 4.5, 445, "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=400&h=400&fit=crop", 50, speakers, false);
        createProduct("JBL Flip 6", "Compact waterproof", 129.00, 119.00, 4.7, 1567, "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=400&h=400&fit=crop", 100, speakers, false);
        createProduct("Sony SRS-XG300", "Portable party speaker", 349.00, 299.00, 4.5, 389, "https://images.unsplash.com/photo-1558584673-c834fb1cc3ca?w=400&h=400&fit=crop", 40, speakers, false);
        createProduct("Bose SoundLink Flex", "Rugged portable", 149.00, 129.00, 4.6, 678, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 75, speakers, false);
        createProduct("UE Wonderboom 3", "Tiny mighty speaker", 99.00, 89.00, 4.5, 890, "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=400&h=400&fit=crop", 85, speakers, false);
        createProduct("Marshall Kilburn II", "Rock and roll speaker", 299.00, 269.00, 4.7, 445, "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=400&h=400&fit=crop", 35, speakers, false);
        createProduct("Klipsch The Three Plus", "Retro hi-fi speaker", 599.00, 549.00, 4.8, 234, "https://images.unsplash.com/photo-1558584673-c834fb1cc3ca?w=400&h=400&fit=crop", 20, speakers, false);
        createProduct("Audio Pro Addon C5A", "Scandinavian design", 399.00, 349.00, 4.6, 198, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 25, speakers, false);
        createProduct("Edifier R1280T", "Bookshelf speakers", 99.00, 89.00, 4.5, 1234, "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=400&h=400&fit=crop", 95, speakers, false);
        createProduct("Audioengine A2+", "Desktop speakers", 269.00, 249.00, 4.7, 445, "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=400&h=400&fit=crop", 40, speakers, false);
        createProduct("Anker Soundcore 3", "Budget bluetooth", 49.00, 44.00, 4.4, 1567, "https://images.unsplash.com/photo-1558584673-c834fb1cc3ca?w=400&h=400&fit=crop", 120, speakers, false);
        createProduct("Tribit XSound Go", "Ultra portable", 35.00, 29.00, 4.3, 2345, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 150, speakers, false);
        createProduct("JBL Go 3", "Pocket speaker", 39.00, 34.00, 4.5, 1890, "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=400&h=400&fit=crop", 140, speakers, false);
        createProduct("OontZ Angle 3", "Value speaker", 29.00, 25.00, 4.2, 3456, "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=400&h=400&fit=crop", 160, speakers, false);
        createProduct("Sony SRS-XB13", "Compact bass", 59.00, 49.00, 4.4, 1234, "https://images.unsplash.com/photo-1558584673-c834fb1cc3ca?w=400&h=400&fit=crop", 110, speakers, false);
        createProduct("Bose SoundLink Micro", "Tiny waterproof", 119.00, 99.00, 4.6, 890, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop", 80, speakers, false);
        
        System.out.println("✅ Đã khởi tạo 150 sản phẩm (25 sản phẩm cho mỗi 6 categories)");
    }
    
    private Category createCategory(String name, String description, String icon, int productCount) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setIcon(icon);
        category.setProductCount(productCount);
        return categoryRepository.save(category);
    }
    
    private Product createProduct(String name, String description, double originalPrice, 
                                 double salePrice, double rating, int reviewCount, 
                                 String imageUrl, int stockQuantity, Category category, boolean isFeatured) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setOriginalPrice(BigDecimal.valueOf(originalPrice));
        product.setSalePrice(BigDecimal.valueOf(salePrice));
        product.setRating(BigDecimal.valueOf(rating));
        product.setReviewCount(reviewCount);
        product.setImageUrl(imageUrl);
        product.setStockQuantity(stockQuantity);
        product.setCategory(category);
        product.setIsFeatured(isFeatured);
        return productRepository.save(product);
    }
}
