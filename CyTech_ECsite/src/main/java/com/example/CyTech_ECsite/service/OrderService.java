package com.example.CyTech_ECsite.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.CyTech_ECsite.model.Order;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.OrderRepository;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUser(user);
    }
}