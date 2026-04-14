package com.ecom.serviceimpl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Product;
import com.ecom.repo.ProductRepo;
import com.ecom.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepo productRepo;

    // ---------------- Helper Method for Safe File Name ----------------
    private String sanitizeFileName(String originalName) {
        if (originalName == null) {
            return "default.png";
        }

        // শুধু letters, numbers, dot, dash, underscore রাখবো
        String cleanName = originalName.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");

        // নাম বেশি বড় হলে শেষের 100 character রাখবো
        if (cleanName.length() > 100) {
            cleanName = cleanName.substring(cleanName.length() - 100);
        }

        // unique করার জন্য timestamp যোগ করবো
        String timeStamp = String.valueOf(System.currentTimeMillis());
        return timeStamp + "_" + cleanName;
    }

    // ---------------- Save Product ----------------
    @Override
    public Product saveProduct(Product product) {
        return productRepo.save(product);
    }

    // ---------------- Get All Products ----------------
    @Override
    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    // ---------------- Delete Product ----------------
    @Override
    public Boolean deleteproduct(Integer id) {
        Product product = productRepo.findById(id).orElse(null);
        if (!ObjectUtils.isEmpty(product)) {
            productRepo.delete(product);
            return true;
        }
        return false;
    }

    // ---------------- Get Product By Id ----------------
    @Override
    public Product getProductById(Integer id) {
        return productRepo.findById(id).orElse(null);
    }

    // ---------------- Update Product ----------------
    @Override
    public Product updateproduct(Product product, MultipartFile image) {

        Product dbProduct = getProductById(product.getId());

        // যদি নতুন image upload করে তাহলে safe নাম generate করবো
        String imageName = dbProduct.getImage();
        if (!image.isEmpty()) {
            imageName = sanitizeFileName(image.getOriginalFilename());
        }

        // Update fields
        dbProduct.setTitle(product.getTitle());
        dbProduct.setDescription(product.getDescription());
        dbProduct.setCategory(product.getCategory());
        dbProduct.setIsActive(product.getIsActive());
        dbProduct.setPrice(product.getPrice());
        dbProduct.setStock(product.getStock());
        dbProduct.setDiscount(product.getDiscount());

        // Discount calculation
        double price = product.getPrice();
        double discount = product.getDiscount();
        double discountPrice = price - ((price * discount) / 100.0);
        dbProduct.setDiscountPrice(discountPrice);

        dbProduct.setImage(imageName);

        Product updatedProduct = productRepo.save(dbProduct);

        // Image save to folder
        if (!ObjectUtils.isEmpty(updatedProduct)) {
            if (!image.isEmpty()) {
                try {
                    File saveFile = new ClassPathResource("static/image/product_img").getFile();

                    if (!saveFile.exists()) {
                        saveFile.mkdirs();
                    }

                    Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + imageName);
                    Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return updatedProduct;
        }

        return null;
    }

    // ---------------- Get Active Products ----------------
    @Override
    public List<Product> getAllActivProducts(String category) {
        List<Product> products = null;

        if (ObjectUtils.isEmpty(category)) {
            products = productRepo.findByIsActiveTrue();
        } else {
            products = productRepo.findByCategory(category);
        }
        return products;
    }
}
