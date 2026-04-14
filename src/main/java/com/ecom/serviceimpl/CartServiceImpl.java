package com.ecom.serviceimpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.ecom.model.Cart;
import com.ecom.model.Product;
import com.ecom.model.UserDtls;
import com.ecom.repo.CartRepo;
import com.ecom.repo.ProductRepo;
import com.ecom.repo.UserRepo;
import com.ecom.service.CartService;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepo cartRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ProductRepo productRepo;

    @Override
    public Cart saveCart(Integer productId, Integer userId) {
        // Fetch user and product
        UserDtls userDtls = userRepo.findById(userId).orElseThrow(() -> 
            new RuntimeException("User not found with ID: " + userId));
        Product product = productRepo.findById(productId).orElseThrow(() -> 
            new RuntimeException("Product not found with ID: " + productId));

        // Check if the product already exists in the cart
        Cart cart = cartRepo.findByProductIdAndUserId(productId, userId);

        if (ObjectUtils.isEmpty(cart)) {
            // Create new cart entry
            cart = new Cart();
            cart.setProduct(product);
            cart.setUser(userDtls);
            cart.setQuantity(1);
        } else {
            // Increase quantity
            cart.setQuantity(cart.getQuantity() + 1);
        }

        // Set total price
        cart.setTotalPrice(cart.getQuantity() * product.getDiscountPrice());

        return cartRepo.save(cart);
    }

    @Override
    public List<Cart> getCartByUser(Integer userId) {
        List<Cart> carts = cartRepo.findByUserId(userId);
        Double totalOrderPrice = 0.0;
        List<Cart> updatedCarts = new ArrayList<>();

        for (Cart c : carts) {
            Double totalPrice = c.getProduct().getDiscountPrice() * c.getQuantity();
            c.setTotalPrice(totalPrice);

            totalOrderPrice += totalPrice;
            c.setTotalOrderPrice(totalOrderPrice); // if your Cart entity has this field

            updatedCarts.add(c);
        }

        return updatedCarts; // Return the updated list instead of the original
    }

    @Override
    public Integer getCountCart(Integer userId) {
        return cartRepo.countByUserId(userId);
    }

    // 🔹 Get a specific cart item by cartId and userId
    @Override
    public Cart getCartByIdAndUser(Integer cartId, Integer userId) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found with ID: " + cartId));

        if (!cart.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to cart item");
        }
        return cart;
    }

    // 🔹 Update cart item (quantity, price, etc.)
    @Override
    public Cart updateCart(Cart cart) {
        // Recalculate total price before saving
        cart.setTotalPrice(cart.getQuantity() * cart.getProduct().getDiscountPrice());
        return cartRepo.save(cart);
    }

    @Override
    public void removeCart(Integer cartId, Integer userId) {
        Cart cart = getCartByIdAndUser(cartId, userId);
        cartRepo.delete(cart);
    }

}
