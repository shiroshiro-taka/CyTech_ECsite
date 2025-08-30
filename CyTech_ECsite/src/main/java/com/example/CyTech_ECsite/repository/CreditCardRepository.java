package com.example.CyTech_ECsite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.CyTech_ECsite.model.CreditCard;

public interface CreditCardRepository extends JpaRepository<CreditCard, Integer> {
    List<CreditCard> findByUserUserId(Integer userId);
}