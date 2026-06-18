package com.searchapp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.searchapp.model.Product;
import com.searchapp.model.SearchResult;
import com.searchapp.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;

    @PostConstruct
    public void init() {
        try {
            repository.createIndexIfNotExists();
            // Seed data only if index is empty
            if (repository.getTotalDocuments() == 0) {
                seedData();
            }
        } catch (IOException e) {
            log.error("Failed to initialize Elasticsearch index", e);
        }
    }

    private void seedData() throws IOException {
        List<Product> products = List.of(
            Product.builder().name("Apple MacBook Pro 16").description("Powerful laptop with M3 Pro chip, 16GB RAM, 512GB SSD. Perfect for developers and creative professionals.").category("Laptops").brand("Apple").price(2499.99).rating(4.8).stock(50).tags(Arrays.asList("laptop", "apple", "macbook", "pro")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Dell XPS 15").description("Premium Windows laptop with Intel Core i9, 32GB RAM, OLED display. Ideal for power users.").category("Laptops").brand("Dell").price(1899.99).rating(4.6).stock(30).tags(Arrays.asList("laptop", "dell", "xps", "windows")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Lenovo ThinkPad X1 Carbon").description("Business ultrabook with Intel Core i7, 16GB RAM, lightweight carbon fiber body.").category("Laptops").brand("Lenovo").price(1599.99).rating(4.5).stock(40).tags(Arrays.asList("laptop", "lenovo", "business", "ultrabook")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("ASUS ROG Zephyrus G14").description("Gaming laptop with AMD Ryzen 9, RTX 4060, 165Hz display. Best gaming performance in a portable form.").category("Laptops").brand("ASUS").price(1299.99).rating(4.7).stock(25).tags(Arrays.asList("laptop", "gaming", "asus", "rog")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("HP Spectre x360").description("2-in-1 convertible laptop with Intel Evo platform, OLED touch display, and long battery life.").category("Laptops").brand("HP").price(1399.99).rating(4.4).stock(35).tags(Arrays.asList("laptop", "hp", "2in1", "convertible")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Samsung Galaxy S24 Ultra").description("Flagship Android smartphone with 200MP camera, Snapdragon 8 Gen 3, built-in S Pen.").category("Smartphones").brand("Samsung").price(1299.99).rating(4.7).stock(100).tags(Arrays.asList("phone", "samsung", "android", "flagship")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("iPhone 15 Pro Max").description("Apple's most advanced iPhone with titanium design, A17 Pro chip, 48MP main camera system.").category("Smartphones").brand("Apple").price(1199.99).rating(4.9).stock(150).tags(Arrays.asList("phone", "apple", "iphone", "ios")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Google Pixel 8 Pro").description("Google's flagship phone with Tensor G3 chip, best-in-class AI photography, and pure Android experience.").category("Smartphones").brand("Google").price(999.99).rating(4.6).stock(80).tags(Arrays.asList("phone", "google", "pixel", "android")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("OnePlus 12").description("Speed-focused smartphone with Snapdragon 8 Gen 3, 100W fast charging, and Hasselblad cameras.").category("Smartphones").brand("OnePlus").price(799.99).rating(4.5).stock(60).tags(Arrays.asList("phone", "oneplus", "android", "fast-charging")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Sony Xperia 1 V").description("Professional-grade smartphone with 4K OLED display, dedicated camera controls, and Hi-Res audio.").category("Smartphones").brand("Sony").price(1099.99).rating(4.3).stock(45).tags(Arrays.asList("phone", "sony", "xperia", "professional")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Sony WH-1000XM5").description("Industry-leading noise cancelling headphones with 30-hour battery, multipoint connection, and premium sound.").category("Headphones").brand("Sony").price(349.99).rating(4.8).stock(200).tags(Arrays.asList("headphones", "sony", "noise-cancelling", "wireless")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Apple AirPods Pro 2nd Gen").description("Active noise cancellation, transparency mode, adaptive audio, and up to 30 hours total battery with case.").category("Headphones").brand("Apple").price(249.99).rating(4.7).stock(300).tags(Arrays.asList("earbuds", "apple", "airpods", "noise-cancelling")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Bose QuietComfort 45").description("Quiet and comfortable. World-class noise cancellation meets high-fidelity audio in a refined design.").category("Headphones").brand("Bose").price(279.99).rating(4.6).stock(150).tags(Arrays.asList("headphones", "bose", "noise-cancelling", "wireless")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Sennheiser Momentum 4").description("Premium wireless headphones with 60-hour battery life, adaptive noise cancellation, and audiophile sound.").category("Headphones").brand("Sennheiser").price(319.99).rating(4.5).stock(90).tags(Arrays.asList("headphones", "sennheiser", "premium", "wireless")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Samsung 65\" 4K QLED TV").description("Quantum Dot technology, 4K resolution, 120Hz refresh rate, and smart TV features with Tizen OS.").category("TVs").brand("Samsung").price(1299.99).rating(4.6).stock(40).tags(Arrays.asList("tv", "samsung", "qled", "4k")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("LG OLED C3 55\"").description("Perfect blacks with OLED technology, 120Hz, Dolby Vision, and webOS smart platform. Best for movies.").category("TVs").brand("LG").price(1499.99).rating(4.9).stock(30).tags(Arrays.asList("tv", "lg", "oled", "premium")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Sony Bravia XR A95L").description("QD-OLED panel with cognitive processor XR, excellent colour accuracy and brightness for a truly cinematic experience.").category("TVs").brand("Sony").price(2199.99).rating(4.8).stock(20).tags(Arrays.asList("tv", "sony", "oled", "premium")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Logitech MX Master 3S").description("Advanced wireless mouse with 8K DPI sensor, ultra-fast scroll wheel, and ergonomic design for professionals.").category("Accessories").brand("Logitech").price(99.99).rating(4.8).stock(500).tags(Arrays.asList("mouse", "logitech", "wireless", "ergonomic")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Keychron K2 Mechanical Keyboard").description("Compact wireless mechanical keyboard with hot-swap switches, RGB backlight, and Mac/Windows compatibility.").category("Accessories").brand("Keychron").price(89.99).rating(4.7).stock(200).tags(Arrays.asList("keyboard", "mechanical", "keychron", "wireless")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Anker 65W USB-C Charger").description("GaN technology, compact design, 65W power for fast charging laptops, phones, and tablets simultaneously.").category("Accessories").brand("Anker").price(45.99).rating(4.6).stock(800).tags(Arrays.asList("charger", "anker", "usb-c", "fast-charging")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Samsung T7 Portable SSD").description("USB 3.2 Gen 2 portable SSD with 1TB storage, up to 1050MB/s read speed, and password protection.").category("Storage").brand("Samsung").price(109.99).rating(4.7).stock(300).tags(Arrays.asList("ssd", "samsung", "portable", "storage")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("WD My Passport 4TB").description("Portable hard drive with password protection, hardware encryption, and automatic backup software included.").category("Storage").brand("Western Digital").price(99.99).rating(4.4).stock(250).tags(Arrays.asList("hdd", "wd", "portable", "storage")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("iPad Pro 12.9 M2").description("Apple M2 chip, Liquid Retina XDR display, Thunderbolt port, support for Apple Pencil and Magic Keyboard.").category("Tablets").brand("Apple").price(1099.99).rating(4.8).stock(70).tags(Arrays.asList("tablet", "apple", "ipad", "pro")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Samsung Galaxy Tab S9 Ultra").description("14.6-inch AMOLED display, Snapdragon 8 Gen 2, S Pen included, desktop-like multitasking experience.").category("Tablets").brand("Samsung").price(1199.99).rating(4.7).stock(55).tags(Arrays.asList("tablet", "samsung", "android", "large-screen")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Apple Watch Series 9").description("Advanced health sensors, S9 chip, brighter display, crash detection, and all-day battery life.").category("Wearables").brand("Apple").price(399.99).rating(4.7).stock(180).tags(Arrays.asList("smartwatch", "apple", "health", "wearable")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Samsung Galaxy Watch 6 Classic").description("Premium smartwatch with rotating bezel, comprehensive health tracking, and long battery life.").category("Wearables").brand("Samsung").price(349.99).rating(4.5).stock(120).tags(Arrays.asList("smartwatch", "samsung", "health", "wearable")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Garmin Fenix 7X Pro").description("Adventure GPS smartwatch with solar charging, built-in flashlight, multi-GNSS, and 28-day battery.").category("Wearables").brand("Garmin").price(799.99).rating(4.8).stock(60).tags(Arrays.asList("smartwatch", "garmin", "sports", "gps")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("NVIDIA RTX 4090").description("Flagship GPU with 24GB GDDR6X, Ada Lovelace architecture, DLSS 3, perfect for 4K gaming and AI workloads.").category("Components").brand("NVIDIA").price(1599.99).rating(4.9).stock(20).tags(Arrays.asList("gpu", "nvidia", "gaming", "ai")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("AMD Ryzen 9 7950X").description("16-core/32-thread desktop processor, 5.7GHz boost, PCIe 5.0 support for extreme multitasking and content creation.").category("Components").brand("AMD").price(699.99).rating(4.8).stock(35).tags(Arrays.asList("cpu", "amd", "ryzen", "desktop")).createdAt(LocalDateTime.now()).build(),
            Product.builder().name("Corsair Vengeance 32GB DDR5").description("High-performance DDR5-5600MHz RAM kit, low-profile design, Intel XMP 3.0 optimized for latest platforms.").category("Components").brand("Corsair").price(129.99).rating(4.6).stock(150).tags(Arrays.asList("ram", "corsair", "ddr5", "memory")).createdAt(LocalDateTime.now()).build()
        );

        repository.bulkSave(products);
        log.info("Seeded {} products into Elasticsearch", products.size());
    }

    // ─── CRUD METHODS ─────────────────────────────────────────────────────────

    public Product create(Product product) throws IOException {
        product.setCreatedAt(LocalDateTime.now());
        return repository.save(product);
    }

    public Optional<Product> getById(String id) throws IOException {
        return repository.findById(id);
    }

    public SearchResult search(String query, String category, Double minPrice,
                                Double maxPrice, String sortField, String sortOrder,
                                boolean fuzzy, int page, int pageSize) throws IOException {
        return repository.search(query, category, minPrice, maxPrice, sortField, sortOrder, fuzzy, page, pageSize);
    }

    public Product update(String id, Product product) throws IOException {
        return repository.update(id, product);
    }

    public void delete(String id) throws IOException {
        repository.delete(id);
    }

    public List<String> getCategories() throws IOException {
        return repository.getCategories();
    }

    public long getTotalDocuments() throws IOException {
        return repository.getTotalDocuments();
    }
}
