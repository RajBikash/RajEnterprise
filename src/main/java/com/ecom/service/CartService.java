package com.ecom.service;

import java.util.List;

import com.ecom.model.Cart;

public interface CartService {
	
    // Save new cart entry (or update quantity if product already exists)
    public Cart saveCart(Integer productId, Integer userId);

    // Get all carts for a user
    public List<Cart> getCartByUser(Integer userId);

    // Count total items in user’s cart
    public Integer getCountCart(Integer userId);

    // 🔹 Get a specific cart item by id + user
    public Cart getCartByIdAndUser(Integer cartId, Integer userId);

    // 🔹 Update existing cart (for quantity + / −)
    public Cart updateCart(Cart cart);

    // 🔹 Remove item from cart
    public void removeCart(Integer cartId, Integer userId);
}
