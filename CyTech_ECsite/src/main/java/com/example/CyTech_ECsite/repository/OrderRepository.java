package com.example.CyTech_ECsite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.Order;
import com.example.CyTech_ECsite.model.User;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    List<Order> findByUser_UserIdOrderByCreateAtDesc(Integer userId);

    List<Order> findByStatus(String status);
    
    List<Order> findByTotalAmountGreaterThanEqual(Integer minAmount);

    List<Order> findByUser_UserIdAndStatus(Integer userId, String status);
    
    List<Order> findByUser(User user);
}
