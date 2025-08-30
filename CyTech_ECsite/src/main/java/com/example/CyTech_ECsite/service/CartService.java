package com.example.CyTech_ECsite.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.CyTech_ECsite.model.Cart;
import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.CartRepository;


@Service
public class CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartService.class);

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductService productService;

    @Transactional
    public int getTotalPriceByUserId(User user) {
        List<Cart> cartItems = cartRepository.findByUser(user);

        if (cartItems == null || cartItems.isEmpty()) {
            return 0;
        }

        return cartItems.stream()
            .mapToInt(cart -> cart.getProduct().getIncludeTax() * cart.getQuantity())
            .sum();
    }

    @Transactional
    public void addToCart(User user, Integer productId, Integer quantity) {
        try {
            Product product = productService.getProductById(productId);
            if (product != null) {
                Optional<Cart> existingCartOptional = cartRepository.findByUserAndProduct(user, product);

                if (existingCartOptional.isPresent()) {
                    // 既存のアイテムがあれば数量を更新
                    Cart existingCart = existingCartOptional.get();
                    existingCart.setQuantity(existingCart.getQuantity() + quantity);
                    cartRepository.save(existingCart);
                } else {
                    // 新しいアイテムとして追加
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setProduct(product);
                    newCart.setQuantity(quantity);
                    cartRepository.save(newCart);
                }
            }
        } catch (DataIntegrityViolationException e) {
            logger.error("カートへの追加中にデータ整合性違反が発生しました。", e);
        } catch (Exception e) {
            logger.error("カートへの追加中に予期せぬエラーが発生しました。", e);
        }
    }

    @Transactional
    public List<Cart> getCartItemsByUser(User user) {
        return cartRepository.findByUser(user);
    }
    
    public void deleteCartItem(Integer cartId) {
        cartRepository.deleteById(cartId);
    }
    
    public void updateCartItem(Integer cartId, Integer quantity) {
        Optional<Cart> optionalCart = cartRepository.findById(cartId);
        if (optionalCart.isPresent()) {
            Cart cart = optionalCart.get();
            cart.setQuantity(quantity);
            cartRepository.save(cart);
        }
    }
    
    public Optional<Cart> findById(Integer cartId) {
        return cartRepository.findById(cartId);
    }
    
    public void clearCart(User user) {
        List<Cart> cartItems = cartRepository.findByUser(user);
        cartRepository.deleteAll(cartItems);
    }

    public Optional<Cart> getCartItemByUserIdAndProductId(User user, Product product) {
        return cartRepository.findByUserAndProduct(user, product);
    }
}