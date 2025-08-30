package com.example.CyTech_ECsite.model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "categories")
public class Category {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "category_id")
	    private Integer categoryId;

	    @Column(name = "category_name", nullable = false)
	    private String categoryName;

	    @Column(columnDefinition = "TEXT")
	    private String description;

	    @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "parent_id")
	    private Category parent;

	    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Category> children;

	    @Column(name = "create_at", nullable = false, updatable = false)
	    private LocalDateTime createAt;

	    @Column(name = "update_at", nullable = false)
	    private LocalDateTime updateAt;

	    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Product> products;
}
