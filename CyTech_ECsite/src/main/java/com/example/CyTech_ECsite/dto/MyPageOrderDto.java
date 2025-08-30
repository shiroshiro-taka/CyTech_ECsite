package com.example.CyTech_ECsite.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MyPageOrderDto {
    private Integer orderId;
    private LocalDateTime createAt;
    private int totalAmount;
    private String shippingAddress; 
    private String apartmentName;
    private List<PurchaseItemDto> purchaseItems;
    private boolean isCartPurchase;
}