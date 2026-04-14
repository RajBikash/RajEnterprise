package com.ecom.controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Category;
import com.ecom.model.Product;
import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.ProductService;
import com.ecom.service.UserService;
import com.ecom.util.CommonUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {
    
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    /**
     * This method runs for every request to add user and categories to the model
     */
    @ModelAttribute
    public void getUserDetails(Principal principal, Model model) {
        if (principal != null) {
            String email = principal.getName();
            UserDtls userDtls = userService.getUserByEmail(email);

            model.addAttribute("user", userDtls);

            Integer countCart = cartService.getCountCart(userDtls.getId());
            model.addAttribute("countCart", countCart);
        }

        List<Category> activeCategories = categoryService.getAllActiveCategories();
        model.addAttribute("categorys", activeCategories);
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/signin")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/product")
    public String product(Model model, 
                          @RequestParam(value = "category", defaultValue = "") String category) {
        List<Category> categories = categoryService.getAllActiveCategories();
        List<Product> products = productService.getAllActivProducts(category);

        model.addAttribute("categories", categories);
        model.addAttribute("productus", products);
        model.addAttribute("paramValue", category);

        return "product";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable int id, Model model) {
        Product productById = productService.getProductById(id);
        model.addAttribute("product", productById);
        return "view";
    }

    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute UserDtls user,
                           @RequestParam("img") MultipartFile file,
                           HttpSession session) throws IOException {

        String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
        user.setProfileImage(imageName);

        UserDtls savedUser = userService.saveUser(user);

        if (!ObjectUtils.isEmpty(savedUser)) {
            if (!file.isEmpty()) {
                // Upload folder
                String uploadDir = "uploads/profile_img/";
                File uploadPath = new File(uploadDir);
                if (!uploadPath.exists()) {
                    uploadPath.mkdirs(); // create folder if not exists
                }

                Path path = Paths.get(uploadDir + imageName);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }

            session.setAttribute("succMsg", "Register successfully.");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on the server.");
        }

        return "redirect:/register";
    }

    // Forgot Password
    @GetMapping("/forgot-password")
    public String showForgotPassword() {
        return "forgot_password.html";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email,
                                        HttpSession session,
                                        HttpServletRequest request) throws UnsupportedEncodingException, MessagingException {

        UserDtls userByEmail = userService.getUserByEmail(email);

        if (ObjectUtils.isEmpty(userByEmail)) {
            session.setAttribute("errorMsg", "Invalid Email");
        } else {
            String resetToken = UUID.randomUUID().toString();
            userService.updateUserResetToken(email, resetToken);

            String url = CommonUtil.generateUrl(request) + "/reset-password?token=" + resetToken;

            boolean mailSent = commonUtil.sendMail(url, email);
            if (mailSent) {
                session.setAttribute("succMsg", "Please check your email. Password reset link sent!");
            } else {
                session.setAttribute("errorMsg", "Something went wrong! Email not sent.");
            }
        }
        return "redirect:/forgot-password";
    }

    // Reset Password
    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam String token, HttpSession session, Model model) {
        UserDtls userByToken = userService.getUserByToken(token);
        if (userByToken == null) {
            model.addAttribute("msg", "Your link is invalid or expired...");
            return "message";
        }
        model.addAttribute("token", token);
        return "reset_password.html";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {
        UserDtls userByToken = userService.getUserByToken(token);
        if (userByToken == null) {
            model.addAttribute("errorMsg", "Your link is invalid or expired...");
            return "message";
        } else {
            userByToken.setPassword(passwordEncoder.encode(password));
            userByToken.setResetToken(null);
            userService.updaUser(userByToken);

            session.setAttribute("succMsg", "Your password has been reset successfully.");
            model.addAttribute("msg", "Your password has been reset successfully.");
            return "message";
        }
    }
}
