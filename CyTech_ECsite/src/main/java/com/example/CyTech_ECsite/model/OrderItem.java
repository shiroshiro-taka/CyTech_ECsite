package com.example.CyTech_ECsite.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "order_items")
public class OrderItem {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "order_item_id")
	    private Integer orderItemId;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "order_id", nullable = false)
	    private Order order;

	    @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "product_id", nullable = false)
	    private Product product;

	    @Column(nullable = false)
	    private Integer quantity;

	    @Column(nullable = false)
	    private Integer price;

	    @Column(name = "create_at", nullable = false, updatable = false)
	    private LocalDateTime createAt;

	    @Column(name = "update_at", nullable = false)
	    private LocalDateTime updateAt;
}
