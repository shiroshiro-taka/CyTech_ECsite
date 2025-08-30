package com.example.CyTech_ECsite.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Product getProductById(Integer productId) {
        Optional<Product> product = productRepository.findById(productId);
        return product.orElse(null);
    }
    
    public List<Product> findAll() {
        return productRepository.findAll();
    }
    
    public List<Product> findRecommendedProducts() {
        return productRepository.findAll();
    }

    @Transactional
    public void decreaseStock(Integer productId, int quantity) {
        Product product = getProductById(productId);
        if (product != null) {
            int currentStock = product.getStock();
            if (currentStock >= quantity) {
                product.setStock(currentStock - quantity);
                productRepository.save(product);
            } else {
                throw new IllegalStateException("商品ID: " + productId + " の在庫が不足しています。");
            }
        } else {
            throw new IllegalArgumentException("商品ID: " + productId + " が見つかりません。");
        }
    }
}