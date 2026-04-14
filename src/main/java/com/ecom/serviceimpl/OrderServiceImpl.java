package com.ecom.serviceimpl;

import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecom.model.Cart;
import com.ecom.model.ProductOrder;
import com.ecom.repo.CartRepo;
import com.ecom.repo.ProductOrderRepo;
import com.ecom.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	private ProductOrderRepo orderRepo;
	@Autowired
	private CartRepo cartRepo;
	@Override
	public ProductOrder saveOrder(Integer userid) {
		List<Cart> carts = cartRepo.findByUserId(userid);
		for(Cart cart:carts)
		{
			
		}
		
		return null;
	}

}
