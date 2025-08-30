package com.example.CyTech_ECsite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.Cart;
import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.User;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    Optional<Cart> findByUserAndProduct(User user, Product product);

    List<Cart> findByUser(User user);
}
