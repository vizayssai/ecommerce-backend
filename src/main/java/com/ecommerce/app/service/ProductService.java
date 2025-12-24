package com.ecommerce.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.app.entity.Product;
import com.ecommerce.app.repository.ProductRepository;

@Service
public class ProductService {
	@Autowired
	private ProductRepository productRepo;
	
	//add product
	public Product addProduct(Product product) {
		return productRepo.save(product);
	}
	
	//get all products
	
	public List<Product> getAllProducts(){
		return productRepo.findAll();
	}
	
	//get product by id
	
	public Product getProductById(Long id) {
		return productRepo.findById(id).orElse(null);
		
	}
	
	
	
	

}
