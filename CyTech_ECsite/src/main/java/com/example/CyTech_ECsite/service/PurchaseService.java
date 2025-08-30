package com.example.CyTech_ECsite.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.CyTech_ECsite.dto.PurchaseItemDto;
import com.example.CyTech_ECsite.model.Cart;
import com.example.CyTech_ECsite.model.Order;
import com.example.CyTech_ECsite.model.OrderItem;
import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.SaleItem;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.OrderItemRepository;
import com.example.CyTech_ECsite.repository.OrderRepository;

@Service
@Transactional
public class PurchaseService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private SaleItemService saleItemService;

    public void saveOrder(User user, List<PurchaseItemDto> purchaseItems, String streetAddress, String apartmentName) {

        // 合計金額を再計算
        int totalPrice = purchaseItems.stream()
                .mapToInt(item -> {
                    if (item.getSaleItem() != null) {
                        return item.getSaleItem().getDiscountedPrice() * item.getQuantity();
                    } else {
                        return item.getProduct().getIncludeTax() * item.getQuantity();
                    }
                })
                .sum();

        // 注文情報（Order）を登録
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalPrice); 
        order.setStatus("完了");

        // 修正箇所: 住所情報をセットする
        order.setShippingAddress(streetAddress);
        order.setApartmentName(apartmentName);

        order.setCreateAt(LocalDateTime.now());
        order.setUpdateAt(LocalDateTime.now());

        // 注文を保存し、IDを生成
        Order savedOrder = orderRepository.save(order);

        // 注文アイテム（OrderItem）を登録
        for (PurchaseItemDto itemDto : purchaseItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(itemDto.getProduct());
            orderItem.setQuantity(itemDto.getQuantity());
            // 価格をセール価格か通常価格かによってセット
            if (itemDto.getSaleItem() != null) {
                orderItem.setPrice(itemDto.getSaleItem().getDiscountedPrice());
            } else {
                orderItem.setPrice(itemDto.getProduct().getIncludeTax());
            }
            orderItem.setCreateAt(LocalDateTime.now());
            orderItem.setUpdateAt(LocalDateTime.now());
            orderItemRepository.save(orderItem);

            // 在庫を減らす処理
            productService.decreaseStock(itemDto.getProduct().getProductId(), itemDto.getQuantity());
        }
    }

    /**
     * 購入を完了し、注文履歴を登録する（カート購入と単品購入を統合）
     */
    public void completePurchase(User user, boolean isCartPurchase, Integer productId, Integer quantity, String streetAddress, String apartmentName) {
        List<PurchaseItemDto> purchaseItems = new ArrayList<>();
        
        if (isCartPurchase) {
            // カートからの購入
            List<Cart> cartItems = cartService.getCartItemsByUser(user);
            for (Cart cartItem : cartItems) {
                Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(cartItem.getProduct().getProductId());
                purchaseItems.add(new PurchaseItemDto(cartItem.getCartId(), cartItem.getProduct(), cartItem.getQuantity(), saleItem.orElse(null)));
            }
        } else {
            // 単品購入
            if (productId == null || quantity == null) {
                throw new IllegalArgumentException("単品購入には商品IDと数量が必要です。");
            }
            Product product = productService.getProductById(productId);
            Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(productId);
            purchaseItems.add(new PurchaseItemDto(null, product, quantity, saleItem.orElse(null)));
        }

        // 注文履歴の保存と在庫の削減
        saveOrder(user, purchaseItems, streetAddress, apartmentName);
        
        // カート購入の場合はカートを空にする
        if (isCartPurchase) {
            cartService.clearCart(user);
        }
    }
}