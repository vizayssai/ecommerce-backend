package com.ecommerce.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.app.entity.Product;
import com.ecommerce.app.service.ProductService;

@RestController
@RequestMapping("/api/products")

public class ProductController {
	@Autowired
	private ProductService productSer;
	
	//add product
	@PostMapping("/add")
	public Product addproduct(@RequestBody Product product) {
		return productSer.addProduct(product);
		
	}
	
	//get all products
	@GetMapping
	public List<Product> getAllProducts(){
		return productSer.getAllProducts();
	}
	@GetMapping("/{id}")
	public Product getProductById(@PathVariable Long id) {
		return productSer.getProductById(id);
	}

}
