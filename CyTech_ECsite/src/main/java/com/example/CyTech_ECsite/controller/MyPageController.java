package com.example.CyTech_ECsite.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.CyTech_ECsite.dto.MyPageOrderDto;
import com.example.CyTech_ECsite.dto.PurchaseItemDto;
import com.example.CyTech_ECsite.model.Order;
import com.example.CyTech_ECsite.model.OrderItem;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.OrderItemRepository;
import com.example.CyTech_ECsite.security.LoginUserDetails;
import com.example.CyTech_ECsite.service.OrderService;

@Controller
public class MyPageController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderItemRepository orderItemRepository;

    @GetMapping("/mypage")
    @Transactional
    public String showMyPage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUserDetails) {
            LoginUserDetails userDetails = (LoginUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();
            model.addAttribute("user", user);

            // 注文履歴を取得
            List<Order> orders = orderService.getOrdersByUser(user);
            
            // 注文詳細情報を含むDTOリストを作成
            List<MyPageOrderDto> myPageOrders = orders.stream()
                .map(order -> {
                    // OrderItemRepositoryを使用して注文商品を取得
                    List<OrderItem> orderItems = orderItemRepository.findByOrder(order);
                    List<PurchaseItemDto> purchaseItems = orderItems.stream()
                        .map(item -> new PurchaseItemDto(null, item.getProduct(), item.getQuantity(), item.getPrice()))
                        .collect(Collectors.toList());
                    
                    // 注文がカート購入か単品購入かを判定
                    boolean isCartPurchase = purchaseItems.size() > 1;

                    return new MyPageOrderDto(
                        order.getOrderId(),
                        order.getCreateAt(),
                        order.getTotalAmount(),
                        order.getShippingAddress(),
                        order.getApartmentName(),
                        purchaseItems,
                        isCartPurchase
                    );
                })
                .collect(Collectors.toList());

            model.addAttribute("myPageOrders", myPageOrders);
        }
        return "mypage";
    }
}