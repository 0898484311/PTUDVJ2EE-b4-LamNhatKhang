package com.example.productcrud.services;

import com.example.productcrud.models.Category;
import com.example.productcrud.models.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {

    private static final String DEFAULT_IMAGE = "MT.jpg";

    private final List<Product> listProduct = new ArrayList<>();
    private final List<Category> listCategory = new ArrayList<>();
    private int nextId = 1;

    public ProductService() {
        // Seed some categories
        listCategory.add(new Category(1, "Điện thoại"));
        listCategory.add(new Category(2, "Laptop"));
        listCategory.add(new Category(3, "Phụ kiện"));
    }

    public List<Product> getAll() {
        // Đảm bảo mọi sản phẩm không có ảnh đều dùng ảnh mặc định
        listProduct.forEach(p -> {
            if (p.getImage() == null || p.getImage().isBlank()) {
                p.setImage(DEFAULT_IMAGE);
            }
        });
        return listProduct;
    }

    public List<Category> getAllCategories() {
        return listCategory;
    }

    public Optional<Product> get(int id) {
        return listProduct.stream()
                .filter(p -> p.getId() == id)
                .findFirst();
    }

    public void add(Product product) {
        product.setId(nextId++);
        // Map the full Category object by id (in case only id is bound)
        if (product.getCategory() != null) {
            int catId = product.getCategory().getId();
            listCategory.stream()
                    .filter(c -> c.getId() == catId)
                    .findFirst()
                    .ifPresent(product::setCategory);
        }
        if (product.getImage() == null || product.getImage().isBlank()) {
            product.setImage(DEFAULT_IMAGE);
        }

        listProduct.add(product);
    }

    public void update(Product product) {
        get(product.getId()).ifPresent(existing -> {
            existing.setName(product.getName());
            existing.setPrice(product.getPrice());
            existing.setImage(product.getImage());

            if (product.getCategory() != null) {
                int catId = product.getCategory().getId();
                listCategory.stream()
                        .filter(c -> c.getId() == catId)
                        .findFirst()
                        .ifPresent(existing::setCategory);
            }

            if (existing.getImage() == null || existing.getImage().isBlank()) {
                existing.setImage(DEFAULT_IMAGE);
            }
        });
    }

    /**
     * Lưu file ảnh vào thư mục static/images với tên UUID,
     * trả về tên file đã lưu để lưu trong Product.image.
     * Nếu có lỗi IO, trả về null và bỏ qua ảnh.
     */
    public String updateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
            }

            String newFileName = UUID.randomUUID() + extension;

            // Lưu thẳng vào src/main/resources/static/images
            // Spring Boot sẽ serve trực tiếp thư mục static này khi chạy bằng spring-boot:run
            Path uploadDir = Paths.get("src/main/resources/static/images");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            Path destination = uploadDir.resolve(newFileName);
            file.transferTo(destination.toFile());

            return newFileName;
        } catch (Exception ex) {
            // Có lỗi IO thì bỏ qua, không chặn việc tạo/cập nhật sản phẩm
            ex.printStackTrace();
            return null;
        }
    }
}

