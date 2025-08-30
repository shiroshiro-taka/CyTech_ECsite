package com.example.CyTech_ECsite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {

    Optional<Company> findByCompanyName(String companyName);

    List<Company> findByCompanyNameContaining(String keyword);
    
    List<Company> findByRepresentativeName(String representativeName);
}
