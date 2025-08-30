package com.example.CyTech_ECsite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.Order;
import com.example.CyTech_ECsite.model.OrderItem;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

    List<OrderItem> findByOrder(Order order);
    
    List<OrderItem> findByOrder_OrderId(Integer orderId);

    List<OrderItem> findByProduct_ProductId(Integer productId);
    
    List<OrderItem> findByOrder_OrderIdOrderByPriceDesc(Integer orderId);
}
