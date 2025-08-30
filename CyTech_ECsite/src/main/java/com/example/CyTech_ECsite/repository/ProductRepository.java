package com.example.CyTech_ECsite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

	   
	    @Query("SELECT p FROM Product p JOIN FETCH p.category")
	    List<Product> findAllWithCategories();
	    @Query("SELECT p FROM Product p JOIN FETCH p.company")
	    List<Product> findAllWithCompanies();
	    
	    List<Product> findByProductNameContainingOrCompanyCompanyNameContaining(String productName, String companyName);
	    
	    List<Product> findByCategory_CategoryId(Integer categoryId);

	    List<Product> findByProductNameContainingAndCategory_CategoryId(String productName, Integer categoryId);
}
