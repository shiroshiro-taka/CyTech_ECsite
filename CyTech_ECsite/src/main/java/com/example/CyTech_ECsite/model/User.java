package com.example.CyTech_ECsite.model;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Data;

@Entity
@Data
@Table(name = "users")
public class User implements UserDetails {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "user_id")
	    private Integer userId;

	    @Column(name = "user_name", nullable = false)
	    private String userName;

	    @Column(name = "user_name_kana")
	    private String userNameKana;

	    @Column(name = "user_address", columnDefinition = "TEXT")
	    private String userAddress;

	    @Column(nullable = false)
	    private String email;

	    @Column(nullable = false)
	    private String phone;

	    @Column(name = "passwords",nullable = false)
	    private String password;
	    
	    @Column(name = "role", nullable = false) 
		 private String role;

	    @Column(name = "create_at", nullable = false, updatable = false)
	    private LocalDateTime createAt;

	    @Column(name = "update_at", nullable = false)
	    private LocalDateTime updateAt;

	    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Order> orders;

	    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Review> reviews;

	    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Cart> carts;
	    
	    @PrePersist
	    protected void onCreate() {
	        this.createAt = LocalDateTime.now();
	        this.updateAt = LocalDateTime.now();
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        this.updateAt = LocalDateTime.now();
	    }
	    
	    @Override
		 public Collection<? extends GrantedAuthority> getAuthorities() {
		 	 return Collections.singletonList(new SimpleGrantedAuthority(this.role));
		 }

		 @Override
		 public String getPassword() {
		 	 return this.password;
		 }

		 @Override
		 public String getUsername() {
		 	 return this.userName;
		 }

		 @Override
		 public boolean isAccountNonExpired() {
		 	 return true;
		 }

		 @Override
		 public boolean isAccountNonLocked() {
		 	 return true;
		 }

		 @Override
		 public boolean isCredentialsNonExpired() {
		 	 return true;
		 }

		 @Override
		 public boolean isEnabled() {
		 	 return true;
		 }
}
