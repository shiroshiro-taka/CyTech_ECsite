package com.example.CyTech_ECsite.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.example.CyTech_ECsite.dto.PurchaseItemDto;
import com.example.CyTech_ECsite.model.Cart;
import com.example.CyTech_ECsite.model.CreditCard;
import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.SaleItem;
import com.example.CyTech_ECsite.model.ShippingInfo;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.CreditCardRepository;
import com.example.CyTech_ECsite.repository.ShippingInfoRepository;
import com.example.CyTech_ECsite.security.LoginUserDetails;
import com.example.CyTech_ECsite.service.CartService;
import com.example.CyTech_ECsite.service.ProductService;
import com.example.CyTech_ECsite.service.PurchaseService;
import com.example.CyTech_ECsite.service.SaleItemService;

@Controller
public class PurchaseController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private ShippingInfoRepository shippingInfoRepository;

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private SaleItemService saleItemService;

    private Optional<User> getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUserDetails) {
            LoginUserDetails userDetails = (LoginUserDetails) authentication.getPrincipal();
            return Optional.of(userDetails.getUser());
        }
        return Optional.empty();
    }

    /**
     * 購入商品詳細画面を表示
     */
    @GetMapping("/purchase_detail")
    public String showPurchaseDetail(
            Model model,
            @RequestParam(value = "productId", required = false) Integer productId,
            @RequestParam(value = "quantity", required = false, defaultValue = "1") Integer quantity,
            HttpServletRequest request) {

        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (!authenticatedUser.isPresent()) {
            return "redirect:/login";
        }

        User user = authenticatedUser.get();
        List<PurchaseItemDto> purchaseItems = new ArrayList<>();
        int totalPrice = 0;
        boolean isCartPurchase = false;

        // RedirectAttributesからのメッセージを取得
        if (RequestContextUtils.getInputFlashMap(request) != null && RequestContextUtils.getInputFlashMap(request).containsKey("purchaseItems")) {
            // FlashAttributeからデータを受け取る（主に購入確認画面から戻った場合）
            purchaseItems = (List<PurchaseItemDto>) RequestContextUtils.getInputFlashMap(request).get("purchaseItems");
            isCartPurchase = (boolean) RequestContextUtils.getInputFlashMap(request).get("isCartPurchase");
            totalPrice = (int) RequestContextUtils.getInputFlashMap(request).get("totalPrice");
        } else if (productId != null) {
            // 単品購入
            Product product = productService.getProductById(productId);
            if (product == null) {
                return "redirect:/products?message=Product not found";
            }
            Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(productId);
            purchaseItems.add(new PurchaseItemDto(null, product, quantity, saleItem.orElse(null)));
            if (saleItem.isPresent()) {
                totalPrice = saleItem.get().getDiscountedPrice() * quantity;
            } else {
                totalPrice = product.getIncludeTax() * quantity;
            }
        } else {
            // カートからの購入
            List<Cart> cartItems = cartService.getCartItemsByUser(user);
            if (cartItems.isEmpty()) {
                return "redirect:/cart?message=Your cart is empty.";
            }
            for (Cart cartItem : cartItems) {
                Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(cartItem.getProduct().getProductId());
                purchaseItems.add(new PurchaseItemDto(cartItem.getCartId(), cartItem.getProduct(), cartItem.getQuantity(), saleItem.orElse(null)));
            }
            totalPrice = purchaseItems.stream()
                    .mapToInt(item -> {
                        if (item.getSaleItem() != null) {
                            return item.getSaleItem().getDiscountedPrice() * item.getQuantity();
                        } else {
                            return item.getProduct().getIncludeTax() * item.getQuantity();
                        }
                    })
                    .sum();
            isCartPurchase = true;
        }

        model.addAttribute("user", user);
        model.addAttribute("purchaseItems", purchaseItems);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("isCartPurchase", isCartPurchase);

        List<ShippingInfo> shippingInfos = shippingInfoRepository.findByUserUserId(user.getUserId());
        model.addAttribute("shippingInfos", shippingInfos);

        List<CreditCard> creditCards = creditCardRepository.findByUserUserId(user.getUserId());
        model.addAttribute("creditCards", creditCards);

        return "purchase_detail";
    }

    /**
     * 購入商品確認画面から編集ボタンで戻る
     */
    @PostMapping("/purchase_edit")
    public String editPurchase(
            @RequestParam(value = "isCartPurchase", required = false, defaultValue = "false") boolean isCartPurchase,
            @RequestParam(value = "productId", required = false) Integer productId,
            @RequestParam(value = "quantity", required = false) Integer quantity,
            RedirectAttributes redirectAttributes) {

        // 単品購入の場合のみ、商品IDと数量を渡す
        if (!isCartPurchase) {
            redirectAttributes.addAttribute("productId", productId);
            redirectAttributes.addAttribute("quantity", quantity);
        }

        return "redirect:/purchase_detail";
    }

    /**
     * 購入商品確認画面を表示
     */
    @PostMapping("/purchase_confirm")
    public String confirmPurchase(Model model,
                                  @RequestParam("addressOption") String addressOption,
                                  @RequestParam(value = "shippingInfoId", required = false) Integer shippingInfoId,
                                  @RequestParam(value = "streetAddress", required = false) String streetAddress,
                                  @RequestParam(value = "apartmentName", required = false) String apartmentName,
                                  @RequestParam("paymentOption") String paymentOption,
                                  @RequestParam(value = "cardId", required = false) Integer cardId,
                                  @RequestParam(value = "creditCardNumber", required = false) String creditCardNumber,
                                  @RequestParam(value = "expirationDate", required = false) String expirationDate,
                                  @RequestParam("isCartPurchase") boolean isCartPurchase,
                                  @RequestParam(value = "productId", required = false) Integer productId,
                                  @RequestParam(value = "quantity", required = false) Integer quantity,
                                  RedirectAttributes redirectAttributes) {

        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (!authenticatedUser.isPresent()) {
            return "redirect:/login";
        }
        User user = authenticatedUser.get();

        List<PurchaseItemDto> purchaseItems = new ArrayList<>();
        int totalPrice = 0;

        if (isCartPurchase) {
            // カート購入時の処理
            List<Cart> cartItems = cartService.getCartItemsByUser(user);
            if (cartItems.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "カートが空のため、購入できません。");
                return "redirect:/purchase_detail";
            }
            for (Cart cartItem : cartItems) {
                Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(cartItem.getProduct().getProductId());
                purchaseItems.add(new PurchaseItemDto(cartItem.getCartId(), cartItem.getProduct(), cartItem.getQuantity(), saleItem.orElse(null)));
            }
        } else {
            // 単品購入時の処理
            if (productId == null || quantity == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "商品情報が不足しています。");
                return "redirect:/purchase_detail";
            }
            Product product = productService.getProductById(productId);
            if (product == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "商品が見つかりません。");
                return "redirect:/purchase_detail";
            }
            Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(productId);
            purchaseItems.add(new PurchaseItemDto(null, product, quantity, saleItem.orElse(null)));
        }

        // 合計金額を再計算
        totalPrice = purchaseItems.stream()
                .mapToInt(item -> {
                    if (item.getSaleItem() != null) {
                        return item.getSaleItem().getDiscountedPrice() * item.getQuantity();
                    } else {
                        return item.getProduct().getIncludeTax() * item.getQuantity();
                    }
                })
                .sum();


        // お届け先情報の処理
        String finalStreetAddress = "";
        String finalApartmentName = "";

        if ("registered".equals(addressOption) && shippingInfoId != null) {
            Optional<ShippingInfo> shippingInfoOpt = shippingInfoRepository.findById(shippingInfoId);
            if (shippingInfoOpt.isPresent()) {
                ShippingInfo info = shippingInfoOpt.get();
                finalStreetAddress = info.getAddress();
                finalApartmentName = info.getApartmentName();
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "無効な配送先情報が選択されました。");
                return "redirect:/purchase_detail";
            }
        } else if ("new".equals(addressOption)) {
            if (streetAddress == null || streetAddress.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "お届け先住所は必須です。");
                return "redirect:/purchase_detail";
            }
            finalStreetAddress = streetAddress;
            finalApartmentName = apartmentName;
        }

        // 支払い情報の処理
        String finalMaskedNumber = "";
        String finalExpirationDate = "";

        if ("registered".equals(paymentOption) && cardId != null) {
            Optional<CreditCard> creditCardOpt = creditCardRepository.findById(cardId);
            if (creditCardOpt.isPresent()) {
                CreditCard card = creditCardOpt.get();
                finalMaskedNumber = card.getMaskedNumber();
                finalExpirationDate = card.getEncryptedExpirationDate();
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "無効な支払い方法が選択されました。");
                return "redirect:/purchase_detail";
            }
        } else if ("new".equals(paymentOption)) {
            // 新しいカードの場合、ダミー情報を使用
            if (creditCardNumber == null || creditCardNumber.trim().isEmpty() || expirationDate == null || expirationDate.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "クレジットカード情報が不足しています。");
                return "redirect:/purchase_detail";
            }
            finalMaskedNumber = "************" + creditCardNumber.substring(creditCardNumber.length() - 4);
            finalExpirationDate = expirationDate;
        }

        model.addAttribute("user", user);
        model.addAttribute("purchaseItems", purchaseItems);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("isCartPurchase", isCartPurchase);
        model.addAttribute("streetAddress", finalStreetAddress);
        model.addAttribute("apartmentName", finalApartmentName);
        model.addAttribute("maskedNumber", finalMaskedNumber);
        model.addAttribute("expirationDate", finalExpirationDate);
        model.addAttribute("creditCardNumber", creditCardNumber);
        model.addAttribute("cardId", cardId);
        
        return "purchase_confirm";
    }

    /**
     * 購入完了処理を実行
     */
    @PostMapping("/purchase_complete")
    public String completePurchase(
            @RequestParam(value = "isCartPurchase", required = false, defaultValue = "false") boolean isCartPurchase,
            @RequestParam(value = "productId", required = false) Integer productId,
            @RequestParam(value = "quantity", required = false) Integer quantity,
            @RequestParam(value = "streetAddress") String streetAddress,
            @RequestParam(value = "apartmentName", required = false) String apartmentName,
            @RequestParam(value = "totalPrice") int totalPrice,
            Model model,
            SessionStatus sessionStatus) {

        Optional<User> authenticatedUser = getAuthenticatedUser();
        if (!authenticatedUser.isPresent()) {
            return "redirect:/login";
        }
        User user = authenticatedUser.get();

        List<PurchaseItemDto> purchaseItems = new ArrayList<>();
        if (isCartPurchase) {
            List<Cart> cartItems = cartService.getCartItemsByUser(user);
            for (Cart cartItem : cartItems) {
                Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(cartItem.getProduct().getProductId());
                purchaseItems.add(new PurchaseItemDto(cartItem.getCartId(), cartItem.getProduct(), cartItem.getQuantity(), saleItem.orElse(null)));
            }
        } else if (productId != null && quantity != null) {
            Product product = productService.getProductById(productId);
            if (product != null) {
                Optional<SaleItem> saleItem = saleItemService.getSaleItemByProductId(productId);
                purchaseItems.add(new PurchaseItemDto(null, product, quantity, saleItem.orElse(null)));
            }
        }

        // データベースへの保存処理
        purchaseService.completePurchase(user, isCartPurchase, productId, quantity, streetAddress, apartmentName);

        // モデルに購入情報を追加
        model.addAttribute("purchaseItems", purchaseItems);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("streetAddress", streetAddress);
        model.addAttribute("apartmentName", apartmentName);

        // セッションの終了
        sessionStatus.setComplete();

        return "purchase_complete";
    }
}