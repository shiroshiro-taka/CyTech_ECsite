package com.example.CyTech_ECsite.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.SaleItem;
import com.example.CyTech_ECsite.repository.SaleItemRepository;

@Service
public class SaleItemService {
    private final SaleItemRepository saleItemRepository;

    public SaleItemService(SaleItemRepository saleItemRepository) {
        this.saleItemRepository = saleItemRepository;
    }

    /**
     * 現在有効なセール商品を取得する
     * @return 有効なセール商品のリスト
     */
    public List<SaleItem> getCurrentSaleItems() {
        Instant now = Instant.now();
        List<SaleItem> saleItems = saleItemRepository.findByStartMonthBeforeAndEndMonthAfter(now);
        
        return saleItems.stream().map(item -> {
            Product originalProduct = item.getProduct();
            if (originalProduct != null) {
                int originalPrice = originalProduct.getIncludeTax();
                int discountRate = item.getDiscountRate();
                int discountedPrice = originalPrice - (int) (originalPrice * discountRate / 100.0);
                item.setDiscountedPrice(discountedPrice);
            }
            return item;
        }).collect(Collectors.toList());
    }

    /**
     * 商品IDから有効なセール商品を取得する
     * @param productId 商品ID
     * @return 有効なセール商品（存在しない場合は空のOptional）
     */
    public Optional<SaleItem> getSaleItemByProductId(Integer productId) {
        Instant now = Instant.now();
        Optional<SaleItem> saleItemOptional = saleItemRepository.findByProduct_ProductIdAndStartMonthBeforeAndEndMonthAfter(
            productId, now);
        
        // Optionalが存在する場合のみ、割引価格を計算します。
        saleItemOptional.ifPresent(saleItem -> {
            Product originalProduct = saleItem.getProduct();
            if (originalProduct != null) {
                int originalPrice = originalProduct.getIncludeTax();
                int discountRate = saleItem.getDiscountRate();
                int discountedPrice = originalPrice - (int) (originalPrice * discountRate / 100.0);
                saleItem.setDiscountedPrice(discountedPrice);
            }
        });
        
        return saleItemOptional;
    }
}
