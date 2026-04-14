package com.ecom.repo;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.Cart;


public interface CartRepo extends JpaRepository<Cart, Integer> {


    public List<Cart>findByUserId(Integer userId);

	public Integer countByUserId(Integer userId);
	public Cart findByProductIdAndUserId(Integer productId, Integer userId);
}
