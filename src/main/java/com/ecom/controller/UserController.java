package com.ecom.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecom.model.Cart;
import com.ecom.model.Category;
import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.UserService;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CartService cartService;

    // Common data for all pages
    @ModelAttribute
    public void addCommonAttributes(Principal principal, Model m) {
        if (principal != null) {
            UserDtls user = userService.getUserByEmail(principal.getName());
            m.addAttribute("user", user);

            Integer countCart = cartService.getCountCart(user.getId());
            m.addAttribute("countCart", countCart);
        }
        List<Category> allActiveCategories = categoryService.getAllActiveCategories();
        m.addAttribute("categorys", allActiveCategories);
    }

    // Add to Cart
    @PostMapping("/user/add-to-cart")
    public String addToCart(@RequestParam("productId") Integer productId,
                            Principal principal,
                            RedirectAttributes ra) {
        if (principal == null) {
            ra.addFlashAttribute("errorMsg", "Please login to add product in cart!");
            return "redirect:/signin";
        }

        UserDtls user = userService.getUserByEmail(principal.getName());
        cartService.saveCart(productId, user.getId());

        ra.addFlashAttribute("successMsg", "Product added to cart successfully!");
        return "redirect:/view/" + productId;
    }

    // Show Cart
    @GetMapping("/user/cart")
    public String loadCartPage(Principal p, Model m) {
        UserDtls user = getLoggedInUserDetails(p);
        List<Cart> carts = cartService.getCartByUser(user.getId());

        Double totalOrderPrice = 0.0;
        if (carts != null && !carts.isEmpty()) {
            totalOrderPrice = carts.stream()
                                   .mapToDouble(c -> c.getQuantity() * c.getProduct().getDiscountPrice())
                                   .sum();
        }
        m.addAttribute("carts", carts);
        m.addAttribute("totalOrderPrice", totalOrderPrice);
        return "/user/cart";
    }

    // Increase Quantity
    @PostMapping("/user/cart/increase")
    public String increaseQuantity(@RequestParam("cartId") Integer cartId, Principal principal) {
        UserDtls user = getLoggedInUserDetails(principal);
        Cart cart = cartService.getCartByIdAndUser(cartId, user.getId());
        if (cart != null) {
            cart.setQuantity(cart.getQuantity() + 1);
            cartService.updateCart(cart);
        }
        return "redirect:/user/cart";
    }

    // Decrease Quantity
    @PostMapping("/user/cart/decrease")
    public String decreaseQuantity(@RequestParam("cartId") Integer cartId, Principal principal) {
        UserDtls user = getLoggedInUserDetails(principal);
        Cart cart = cartService.getCartByIdAndUser(cartId, user.getId());
        if (cart != null && cart.getQuantity() > 1) {
            cart.setQuantity(cart.getQuantity() - 1);
            cartService.updateCart(cart);
        }
        return "redirect:/user/cart";
    }

    // Remove Cart Item
    @PostMapping("/user/cart/remove")
    public String removeCartItem(@RequestParam("cartId") Integer cartId, 
                                 Principal principal,
                                 RedirectAttributes ra) {
        if (principal == null) {
            ra.addFlashAttribute("errorMsg", "Please login first!");
            return "redirect:/signin";
        }

        UserDtls user = userService.getUserByEmail(principal.getName());
        cartService.removeCart(cartId, user.getId());

        ra.addFlashAttribute("successMsg", "Product removed from cart successfully!");
        return "redirect:/user/cart";
    }

    // ✅ Checkout Page
    @GetMapping("/user/checkout")
    public String checkoutPage(Principal principal, Model m, RedirectAttributes ra) {
        if (principal == null) {
            ra.addFlashAttribute("errorMsg", "Please login first!");
            return "redirect:/signin";
        }

        UserDtls user = userService.getUserByEmail(principal.getName());
        List<Cart> carts = cartService.getCartByUser(user.getId());

        if (carts == null || carts.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Your cart is empty!");
            return "redirect:/user/cart";
        }

        Double totalOrderPrice = carts.stream()
                                      .mapToDouble(c -> c.getQuantity() * c.getProduct().getDiscountPrice())
                                      .sum();

        m.addAttribute("user", user);
        m.addAttribute("carts", carts);
        m.addAttribute("totalOrderPrice", totalOrderPrice);

        return "user/order"; // Thymeleaf template
    }

    // ✅ Confirm Order / Payment
    @PostMapping("/user/order/confirm")
    public String confirmOrder(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String phone,
                               @RequestParam String address,
                               @RequestParam String paymentMethod,
                               @RequestParam(required = false) String upiId,
                               @RequestParam(required = false) String upiApp,
                               @RequestParam(required = false) String cardNumber,
                               @RequestParam(required = false) String expiry,
                               @RequestParam(required = false) String cvv,
                               @RequestParam(required = false) String cardName,
                               Principal principal,
                               RedirectAttributes ra) {

        if (principal == null) {
            ra.addFlashAttribute("errorMsg", "Please login first!");
            return "redirect:/signin";
        }

        UserDtls user = userService.getUserByEmail(principal.getName());
        List<Cart> carts = cartService.getCartByUser(user.getId());

        if (carts == null || carts.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Your cart is empty!");
            return "redirect:/user/cart";
        }

        // ✅ Save order logic here (create Order entity, save to DB)

        // Clear cart after order
        carts.forEach(c -> cartService.removeCart(c.getId(), user.getId()));

        ra.addFlashAttribute("successMsg", "Your order has been placed successfully!");
        return "redirect:/user/cart"; // redirect to cart page
    }

    // Helper method
    private UserDtls getLoggedInUserDetails(Principal p) {
        String email = p.getName();
        return userService.getUserByEmail(email);
    }
}
