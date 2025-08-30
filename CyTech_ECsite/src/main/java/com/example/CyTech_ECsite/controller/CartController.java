package com.example.CyTech_ECsite.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.CyTech_ECsite.model.Cart;
import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.SaleItem;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.security.LoginUserDetails;
import com.example.CyTech_ECsite.service.CartService;
import com.example.CyTech_ECsite.service.ProductService;
import com.example.CyTech_ECsite.service.SaleItemService; 

@Controller
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private SaleItemService saleItemService; 

    /**
     * 商品をカートに追加する
     */
    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam("productId") Integer productId, @RequestParam("quantity") Integer quantity, RedirectAttributes redirectAttributes) {
        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (authenticatedUser.isPresent()) {
            User user = authenticatedUser.get();
            
            Product product = productService.getProductById(productId);
            if (product == null) {
                return "redirect:/error"; 
            }

            // カート内の既存の数量を取得
            Optional<Cart> existingCartItemOptional = cartService.getCartItemByUserIdAndProductId(user, product);
            int currentCartQuantity = existingCartItemOptional.isPresent() ? existingCartItemOptional.get().getQuantity() : 0;
            int newTotalQuantity = currentCartQuantity + quantity;
            
            // 在庫チェック
            if (newTotalQuantity > product.getStock()) {
                redirectAttributes.addFlashAttribute("errorMessage", "在庫数を超える数量は追加できません。現在の在庫は" + product.getStock() + "個です。");
                return "redirect:/products/" + productId;
            }

            cartService.addToCart(user, productId, quantity);
            return "redirect:/cart/add?productId=" + productId + "&quantity=" + quantity;
        }
        return "redirect:/login";
    }

    /**
     * カート追加後の確認画面を表示
     */
    @GetMapping("/cart/add")
    public String showCartAdd(Model model, @RequestParam("productId") Integer productId, @RequestParam("quantity") Integer quantity) {
        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (authenticatedUser.isPresent()) {
            Product addedProduct = productService.getProductById(productId);
            // セール情報を取得
            Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(productId); 

            int totalPrice = cartService.getTotalPriceByUserId(authenticatedUser.get());

            model.addAttribute("addedProduct", addedProduct);
            model.addAttribute("addedQuantity", quantity);
            model.addAttribute("totalPrice", totalPrice);
            model.addAttribute("saleItem", saleItem.orElse(null));
            return "cart_add";
        }
        return "redirect:/login";
    }

    /**
     * カート詳細画面を表示する処理。
     */
    @Transactional
    @GetMapping("/cart")
    public String showCartDetail(Model model) {
        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (authenticatedUser.isPresent()) {
            User user = authenticatedUser.get();
            List<Cart> cartItems = cartService.getCartItemsByUser(user);

            // 各カートアイテムにセール情報を追加
            cartItems.forEach(item -> {
                Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(item.getProduct().getProductId()); 
                if (saleItem.isPresent()) {
                    item.setSaleItem(saleItem.get()); 
                }
            });

            // 合計価格を再計算
            int totalPrice = 0;
            for (Cart item : cartItems) {
                if (item.getSaleItem() != null) {
                    totalPrice += item.getSaleItem().getDiscountedPrice() * item.getQuantity();
                } else {
                    totalPrice += item.getProduct().getIncludeTax() * item.getQuantity();
                }
            }

            int totalQuantity = cartItems.stream()
                .mapToInt(Cart::getQuantity)
                .sum();

            model.addAttribute("cartItems", cartItems);
            model.addAttribute("totalPrice", totalPrice);
            model.addAttribute("totalQuantity", totalQuantity);

            return "cart";
        }
        return "redirect:/login";
    }

    /**
     * カート商品の数量を更新または削除する処理。
     */
    @PostMapping("/cart/update")
    public String updateCartItem(@RequestParam("cartId") Integer cartId, @RequestParam("decrementQuantity") Integer decrementQuantity) {
        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (authenticatedUser.isPresent()) {
            Optional<Cart> optionalCart = cartService.findById(cartId);
            if (optionalCart.isPresent()) {
                Cart cart = optionalCart.get();
                int newQuantity = cart.getQuantity() - decrementQuantity;
                if (newQuantity <= 0) {
                    cartService.deleteCartItem(cartId);
                } else {
                    cartService.updateCartItem(cartId, newQuantity);
                }
            }
            return "redirect:/cart";
        }
        return "redirect:/login";
    }
    
    /**
     * カートから商品を削除する処理。
     */
    @PostMapping("/cart/delete")
    public String deleteCartItem(@RequestParam("cartId") Integer cartId) {
        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (authenticatedUser.isPresent()) {
            cartService.deleteCartItem(cartId);
            return "redirect:/cart";
        }
        
        return "redirect:/login";
    }

    /**
     * カートの内容をそのまま購入する処理を開始する
     * @return PurchaseControllerの購入詳細画面へリダイレクト
     */
    @PostMapping("/purchase-from-cart")
    public String purchaseFromCart() {
        return "redirect:/purchase_detail";
    }
    
    /**
     * 認証済みのユーザー情報を取得するヘルパーメソッド
     */
    private Optional<User> getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUserDetails) {
            LoginUserDetails userDetails = (LoginUserDetails) authentication.getPrincipal();
            return Optional.of(userDetails.getUser());
        }
        return Optional.empty();
    }
}