package com.example.CyTech_ECsite.model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "companies")
public class Company {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "company_id")
	    private Integer companyId;

	    @Column(name = "company_name", nullable = false)
	    private String companyName;

	    @Column(name = "street_address", columnDefinition = "TEXT")
	    private String streetAddress;

	    @Column(name = "representative_name", columnDefinition = "TEXT")
	    private String representativeName;

	    @Column(name = "create_at", nullable = false, updatable = false)
	    private LocalDateTime createAt;

	    @Column(name = "update_at", nullable = false)
	    private LocalDateTime updateAt;

	    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Product> products;
	    
	    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<SaleItem> salesItems;
}
