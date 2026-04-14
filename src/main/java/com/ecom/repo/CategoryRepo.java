 package com.ecom.repo;

 import com.ecom.model.Category;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepo extends JpaRepository<Category, Integer> {
	
	public boolean existsByName(String name);

	public List<Category> findByIsActiveTrue();

}
