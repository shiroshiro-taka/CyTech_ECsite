package com.example.CyTech_ECsite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.CyTech_ECsite.model.ShippingInfo;

public interface ShippingInfoRepository extends JpaRepository<ShippingInfo, Integer> {
    List<ShippingInfo> findByUserUserId(Integer userId);
    
    Optional<ShippingInfo> findByUserUserIdAndAddress(Integer user_id, String address);
}