package com.example.CyTech_ECsite.dto;

import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.SaleItem;

import lombok.Getter;
import lombok.Setter;

/**
 * 購入処理で使用するアイテム情報のDTOクラス。
 * データベースのCartエンティティとは独立しており、
 * ビューに渡すデータを統一するために使用します。
 */
@Getter
@Setter
public class PurchaseItemDto {

    private Integer cartId;
    private Product product;
    private Integer quantity;
    private Integer price;
    private SaleItem saleItem;

    // コンストラクタ
    public PurchaseItemDto(Integer cartId, Product product, Integer quantity) {
        this.cartId = cartId;
        this.product = product;
        this.quantity = quantity;
    }

    // 新しいコンストラクタ: order_itemsテーブルのpriceを反映させる
    public PurchaseItemDto(Integer cartId, Product product, Integer quantity, Integer price) {
        this.cartId = cartId;
        this.product = product;
        this.quantity = quantity;
        this.price = price;
    }

    // セール情報を追加した新しいコンストラクタ
    public PurchaseItemDto(Integer cartId, Product product, Integer quantity, SaleItem saleItem) {
        this.cartId = cartId;
        this.product = product;
        this.quantity = quantity;
        this.saleItem = saleItem;
    }
}