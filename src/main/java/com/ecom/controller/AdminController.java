package com.ecom.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Category;
import com.ecom.model.Product;
import com.ecom.model.UserDtls;
import com.ecom.service.CategoryService;
import com.ecom.service.ProductService;
import com.ecom.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    // Upload directories (persistent outside src/main/resources)
    private final String CATEGORY_UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/Category_img/";
    private final String PRODUCT_UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/Product_img/";

    @ModelAttribute
    public void getUserDetails(Principal p, Model m) {
        if (p != null) {
            String email = p.getName();
            UserDtls userDtls = userService.getUserByEmail(email);
            m.addAttribute("user", userDtls);
        }
        List<Category> allActiveCategory = categoryService.getAllActiveCategories();
        m.addAttribute("categorys", allActiveCategory);
    }

    @GetMapping("/")
    public String index() {
        return "admin/index";
    }

    @GetMapping("/loadAddproduct")
    public String loadAddproduct(Model m) {
        m.addAttribute("categories", categoryService.getAllCategories());
        return "admin/add_product";
    }

    @GetMapping("/category")
    public String category(Model m) {
        m.addAttribute("categorys", categoryService.getAllCategories());
        return "admin/category";
    }

    // ---------------- Category ----------------

    @PostMapping("/saveCategory")
    public String saveCategory(@ModelAttribute Category category,
                               @RequestParam("file") MultipartFile file,
                               HttpSession session) throws IOException {

        String imgName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        category.setImageName(imgName);

        if (categoryService.existCategory(category.getName())) {
            session.setAttribute("errorMsg", "Category name already exists");
        } else {
            Category savedCategory = categoryService.saveCategory(category);
            if (ObjectUtils.isEmpty(savedCategory)) {
                session.setAttribute("errorMsg", "Not saved! Internal server error.");
            } else {
                saveFile(file, CATEGORY_UPLOAD_DIR, imgName);
                session.setAttribute("succMsg", "Saved successfully.");
            }
        }

        return "redirect:/admin/category";
    }

    @GetMapping("/deleteCategory/{id}")
    public String deleteCategory(@PathVariable int id, HttpSession session) {
        Boolean deleteCategory = categoryService.deleteCategory(id);
        if (deleteCategory) {
            session.setAttribute("succMsg", "Category deleted successfully");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on server");
        }
        return "redirect:/admin/category";
    }

    @GetMapping("/loadEditCategory/{id}")
    public String loadEditCategory(@PathVariable int id, Model m) {
        m.addAttribute("category", categoryService.getCategoryById(id));
        return "admin/edit_category";
    }

    @PostMapping("/updateCategory")
    public String updateCategory(@ModelAttribute Category category,
                                 @RequestParam("file") MultipartFile file,
                                 HttpSession session) throws IOException {

        Category oldCategory = categoryService.getCategoryById(category.getId());
        if (!ObjectUtils.isEmpty(oldCategory)) {
            oldCategory.setName(category.getName());
            oldCategory.setIsActive(category.getIsActive());
            if (!file.isEmpty()) {
                String imgName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                oldCategory.setImageName(imgName);
                saveFile(file, CATEGORY_UPLOAD_DIR, imgName);
            }
            categoryService.saveCategory(oldCategory);
            session.setAttribute("succMsg", "Category updated successfully.");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on server");
        }

        return "redirect:/admin/loadEditCategory/" + category.getId();
    }

    // ---------------- Product ----------------

    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("file") MultipartFile image,
                              HttpSession session) throws IOException {

        String imageName = image.isEmpty() ? "default.jpg" : System.currentTimeMillis() + "_" + image.getOriginalFilename();
        product.setImage(imageName);
        product.setDiscount(0);
        product.setDiscountPrice(product.getPrice());

        Product savedProduct = productService.saveProduct(product);

        if (!ObjectUtils.isEmpty(savedProduct) && !image.isEmpty()) {
            saveFile(image, PRODUCT_UPLOAD_DIR, imageName);
            session.setAttribute("succMsg", "Product saved successfully!");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on server!");
        }

        return "redirect:/admin/loadAddproduct";
    }

    @GetMapping("/products")
    public String loadViewProduct(Model m) {
        m.addAttribute("products", productService.getAllProducts());
        return "admin/products";
    }

    @GetMapping("/deleteproduct/{id}")
    public String deleteproduct(@PathVariable int id, HttpSession session) {
        Boolean deleteproduct = productService.deleteproduct(id);
        if (deleteproduct) {
            session.setAttribute("succMsg", "Product deleted successfully");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on server");
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/editproduct/{id}")
    public String editproduct(@PathVariable int id, Model m) {
        m.addAttribute("product", productService.getProductById(id));
        m.addAttribute("categories", categoryService.getAllCategories());
        return "admin/edit_product";
    }

    @PostMapping("/updateProduct")
    public String updateProduct(@ModelAttribute Product product,
                                @RequestParam("file") MultipartFile image,
                                HttpSession session) throws IOException {

        if (product.getDiscount() < 0 || product.getDiscount() > 100) {
            session.setAttribute("errorMsg", "Invalid Discount");
        } else {
            Product updatedProduct = productService.updateproduct(product, image);
            if (!ObjectUtils.isEmpty(updatedProduct)) {
                if (!image.isEmpty()) {
                    String imgName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                    updatedProduct.setImage(imgName);
                    saveFile(image, PRODUCT_UPLOAD_DIR, imgName);
                    productService.saveProduct(updatedProduct);
                }
                session.setAttribute("succMsg", "Product updated successfully");
            } else {
                session.setAttribute("errorMsg", "Something went wrong on server");
            }
        }

        return "redirect:/admin/editproduct/" + product.getId();
    }

    // ---------------- Users ----------------

    @GetMapping("/users")
    public String getAllUsers(Model m) {
        m.addAttribute("users", userService.getUsers("ROLE_USER"));
        return "/admin/users";
    }

    @GetMapping("/updatestatus")
    public String updateUserAccountStatus(@RequestParam Boolean status, @RequestParam Integer id, HttpSession session) {
        Boolean f = userService.updateAccountStatus(id, status);
        if (f) {
            session.setAttribute("succMsg", "Account Status Updated");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on server");
        }
        return "redirect:/admin/users";
    }

    // ---------------- Helper Method ----------------
    private void saveFile(MultipartFile file, String uploadDir, String fileName) throws IOException {
        File uploadPath = new File(uploadDir);
        if (!uploadPath.exists()) {
            uploadPath.mkdirs(); // persistent folder create
        }
        Path filePath = Paths.get(uploadDir + fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
    }
}
